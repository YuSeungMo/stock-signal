package com.smyu.stocksignal.job;

import com.smyu.stocksignal.domain.pattern.entity.StockPatternStreak;
import com.smyu.stocksignal.global.config.KafkaTopicConfig;
import com.smyu.stocksignal.kafka.dto.TelegramMessage;
import com.smyu.stocksignal.pattern.task.PriceVolumeDeclineProcessor;
import com.smyu.stocksignal.pattern.dto.SignalRowDto;
import com.smyu.stocksignal.pattern.dto.StreakSourceDto;
import com.smyu.stocksignal.telegram.community.TelegramCommunicator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class PriceVolumeDeclineJobConfig {

    private static final int CHUNK_SIZE = 1000;
    private final KafkaTemplate<String, TelegramMessage> kafkaTemplate;

    @Bean
    public Job priceVolumeDeclineJob(JobRepository jobRepository, JobFailureNotifyListener jobFailureNotifyListener, Step priceVolumeDeclineStep, Step sendPriceVolumeDeclineNotificationStep) {
        return new JobBuilder("priceVolumeDeclineJob", jobRepository)
                .listener(jobFailureNotifyListener)
                .start(priceVolumeDeclineStep)
                .next(sendPriceVolumeDeclineNotificationStep)
                .build();
    }

    @Bean
    public Step priceVolumeDeclineStep(JobRepository jobRepository,
                                       PlatformTransactionManager transactionManager,
                                       JdbcCursorItemReader<StreakSourceDto> priceVolumeDeclineReader,
                                       PriceVolumeDeclineProcessor priceVolumeDeclineProcessor,
                                       ItemWriter<StockPatternStreak> stockPatternStreakWriter) {
        return new StepBuilder("priceVolumeDeclineStep", jobRepository)
                .<StreakSourceDto, StockPatternStreak>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(priceVolumeDeclineReader)
                .processor(priceVolumeDeclineProcessor)
                .writer(stockPatternStreakWriter)
                .build();
    }

    @Bean
    @StepScope
    public JdbcCursorItemReader<StreakSourceDto> priceVolumeDeclineReader(
            DataSource dataSource,
            @Value("#{jobParameters['baseDate']}") LocalDate baseDate) {
        return new JdbcCursorItemReaderBuilder<StreakSourceDto>()
                .name("priceVolumeDeclineReader")
                .dataSource(dataSource)
                .fetchSize(CHUNK_SIZE)
                .sql("""
                        SELECT t.stock_code, t.trade_date, t.close_price, t.volume,
                               y.close_price AS prev_close, y.volume AS prev_volume,
                               s.streak_count, s.last_trade_date
                        FROM daily_price t
                        JOIN daily_price y
                          ON y.stock_code = t.stock_code
                         AND y.trade_date = (SELECT MAX(trade_date) FROM daily_price WHERE trade_date < ?)
                        LEFT JOIN stock_pattern_streak s
                          ON s.stock_code = t.stock_code AND s.pattern_type = 'FIVE_DAY_DECLINE'
                        WHERE t.trade_date = ?
                        ORDER BY t.stock_code
                        """)
                .preparedStatementSetter(ps -> {
                    ps.setObject(1, baseDate);
                    ps.setObject(2, baseDate);
                })
                .rowMapper((rs, i) -> new StreakSourceDto(
                        rs.getString("stock_code"),
                        rs.getObject("trade_date", LocalDate.class),
                        rs.getLong("close_price"),
                        rs.getLong("volume"),
                        rs.getLong("prev_close"),
                        rs.getLong("prev_volume"),
                        (Integer) rs.getObject("streak_count"),
                        rs.getObject("last_trade_date", LocalDate.class)))
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<StockPatternStreak> stockPatternStreakWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<StockPatternStreak>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO stock_pattern_streak
                            (stock_code, pattern_type, streak_count, last_trade_date)
                        VALUES (?, ?, ?, ?)
                        ON CONFLICT (stock_code, pattern_type) DO UPDATE SET
                            streak_count    = EXCLUDED.streak_count,
                            last_trade_date = EXCLUDED.last_trade_date,
                            updated_at      = now()
                        WHERE stock_pattern_streak.last_trade_date < EXCLUDED.last_trade_date
                        """)
                .itemPreparedStatementSetter((item, ps) -> {
                    ps.setString(1, item.getStockCode());
                    ps.setString(2, item.getPatternType().name());
                    ps.setInt(3, item.getStreakCount());
                    ps.setObject(4, item.getLastTradeDate());
                })
                .assertUpdates(false)
                .build();
    }

    @Bean
    public Step sendPriceVolumeDeclineNotificationStep(JobRepository jobRepository,
                                                       PlatformTransactionManager transactionManager,
                                                       JdbcTemplate jdbcTemplate) {
        return new StepBuilder("sendPriceVolumeDeclineNotificationStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    LocalDate baseDate = chunkContext.getStepContext().getStepExecution()
                            .getJobParameters().getLocalDate("baseDate");

                    // 1. 오늘 5가 된 종목을 신호 이력에 기록 (재실행해도 중복 없음)
                    jdbcTemplate.update("""
                            INSERT INTO pattern_signal (stock_code, pattern_type, signal_date, close_price)
                            SELECT s.stock_code, s.pattern_type, s.last_trade_date, d.close_price
                            FROM stock_pattern_streak s
                            JOIN daily_price d
                              ON d.stock_code = s.stock_code AND d.trade_date = s.last_trade_date
                            WHERE s.pattern_type = 'FIVE_DAY_DECLINE'
                              AND s.streak_count = 5
                              AND s.last_trade_date = ?
                            ON CONFLICT (stock_code, pattern_type, signal_date) DO NOTHING
                            """, baseDate);

                    // 2. 아직 안 보낸 신호 조회
                    List<SignalRowDto> rows = jdbcTemplate.query("""
                                    SELECT p.id, p.stock_code, d.stock_name, d.market, p.close_price, d.change_rate
                                    FROM pattern_signal p
                                    JOIN daily_price d
                                      ON d.stock_code = p.stock_code AND d.trade_date = p.signal_date
                                    WHERE p.pattern_type = 'FIVE_DAY_DECLINE'
                                      AND p.signal_date = ?
                                      AND p.notified = false
                                    ORDER BY d.market, d.stock_name
                                    """,
                            (rs, i) -> new SignalRowDto(
                                    rs.getLong("id"),
                                    rs.getString("stock_code"),
                                    rs.getString("stock_name"),
                                    rs.getString("market"),
                                    rs.getLong("close_price"),
                                    rs.getBigDecimal("change_rate")),
                            baseDate);

                    if (rows.isEmpty()) {
                        log.info("5일 연속 하락 종목 없음: {}", baseDate);
                        return RepeatStatus.FINISHED;
                    }

                    // 3. 메시지 작성
                    StringBuilder msg = new StringBuilder()
                            .append("[5일 연속 가격·거래량 하락] ").append(baseDate).append('\n')
                            .append("KRX 정규장 기준 · ").append(rows.size()).append("종목\n\n");
                    rows.forEach(r -> msg.append("- %s(%s) %s %,d원 %s%%\n".formatted(
                            r.name(), r.code(), r.market(), r.close(), r.changeRate())));

                    // 4. 발송 성공 시 notified = true
                    try {
                        kafkaTemplate.send(KafkaTopicConfig.SEND_TELEGRAM_TOPIC,
                                        new TelegramMessage(msg.toString()))
                                .join();

                        List<Long> ids = rows.stream().map(SignalRowDto::id).toList();
                        jdbcTemplate.batchUpdate(
                                "UPDATE pattern_signal SET notified = true WHERE id = ?",
                                ids, ids.size(), (ps, id) -> ps.setLong(1, id));

                        log.info("패턴 신호 {}건 발행 완료: {}", ids.size(), baseDate);
                    } catch (Exception e) {
                        log.error("패턴 신호 발행 실패: {}", baseDate, e);
                        throw e;
                    }
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}
