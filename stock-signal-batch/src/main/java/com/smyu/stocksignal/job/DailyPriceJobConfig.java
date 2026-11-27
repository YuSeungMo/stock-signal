package com.smyu.stocksignal.job;

import com.smyu.stocksignal.domain.krx.entity.DailyPrice;
import com.smyu.stocksignal.domain.krx.entity.Stock;
import com.smyu.stocksignal.global.config.KafkaTopicConfig;
import com.smyu.stocksignal.kafka.dto.TelegramMessage;
import com.smyu.stocksignal.krx.community.KrxCommunicator;
import com.smyu.stocksignal.krx.constant.KrxApiEnum;
import com.smyu.stocksignal.krx.dto.KrxDailyPriceDto;
import com.smyu.stocksignal.krx.dto.KrxStockInfoDto;
import com.smyu.stocksignal.telegram.community.TelegramCommunicator;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DailyPriceJobConfig {

    private final KrxCommunicator krxCommunicator;
    private static final int CHUNK_SIZE = 1000;
    private final KafkaTemplate<String, TelegramMessage> kafkaTemplate;

    @Bean
    public Job dailyPriceJob(JobRepository jobRepository, JobFailureNotifyListener jobFailureNotifyListener, Step stockInfoStep, Step dailyPriceStep, Step sendCompleteMessageStep) {
        return new JobBuilder("dailyPriceJob", jobRepository)
                .listener(jobFailureNotifyListener)
                .start(stockInfoStep)
                .next(dailyPriceStep)
                .next(sendCompleteMessageStep)
                .build();
    }

    @Bean
    public Step stockInfoStep(JobRepository jobRepository,
                              PlatformTransactionManager transactionManager,
                              ItemReader<KrxStockInfoDto.Item> stockInfoReader,
                              ItemWriter<Stock> stockInfoWriter) {
        return new StepBuilder("stockInfoStep", jobRepository)
                .<KrxStockInfoDto.Item, Stock>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(stockInfoReader)
                .processor(KrxStockInfoDto.Item::toEntity)
                .writer(stockInfoWriter)
                .build();
    }

    @Bean
    @StepScope
    public ListItemReader<KrxStockInfoDto.Item> stockInfoReader(
            @Value("#{jobParameters['baseDate']}") LocalDate baseDate) {
        List<KrxStockInfoDto.Item> items = new ArrayList<>();
        items.addAll(krxCommunicator.fetchStocks(KrxApiEnum.STK_ISU_BASE_INFO.getUrl(), baseDate));
        items.addAll(krxCommunicator.fetchStocks(KrxApiEnum.KSQ_ISU_BASE_INFO.getUrl(), baseDate));
        return new ListItemReader<>(items);
    }

    @Bean
    public JdbcBatchItemWriter<Stock> stockInfoWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<Stock>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO stock
                            (stock_code, standard_code, name, short_name, english_name,
                             market, security_group, section_type, stock_type,
                             listed_date, par_value, listed_shares)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (stock_code) DO UPDATE SET
                            standard_code  = EXCLUDED.standard_code,
                            name           = EXCLUDED.name,
                            short_name     = EXCLUDED.short_name,
                            english_name   = EXCLUDED.english_name,
                            market         = EXCLUDED.market,
                            security_group = EXCLUDED.security_group,
                            section_type   = EXCLUDED.section_type,
                            stock_type     = EXCLUDED.stock_type,
                            listed_date    = EXCLUDED.listed_date,
                            par_value      = EXCLUDED.par_value,
                            listed_shares  = EXCLUDED.listed_shares
                        """)
                .itemPreparedStatementSetter((s, ps) -> {
                    ps.setString(1, s.getStockCode());
                    ps.setString(2, s.getStandardCode());
                    ps.setString(3, s.getName());
                    ps.setString(4, s.getShortName());
                    ps.setString(5, s.getEnglishName());
                    ps.setString(6, s.getMarket());
                    ps.setString(7, s.getSecurityGroup());
                    ps.setString(8, s.getSectionType());
                    ps.setString(9, s.getStockType());
                    ps.setObject(10, s.getListedDate());
                    ps.setObject(11, s.getParValue());
                    ps.setObject(12, s.getListedShares());
                })
                .assertUpdates(false)
                .build();
    }

    @Bean
    public Step dailyPriceStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
                               ItemReader<KrxDailyPriceDto.Item> dailyPriceReader, ItemWriter<DailyPrice> dailyPriceWriter) {
        return new StepBuilder("dailyPriceStep", jobRepository)
                .<KrxDailyPriceDto.Item, DailyPrice>chunk(CHUNK_SIZE)
                .transactionManager(transactionManager)
                .reader(dailyPriceReader)
                .processor(KrxDailyPriceDto.Item::toEntity)
                .writer(dailyPriceWriter)
                .build();
    }

    @Bean
    @StepScope
    public ListItemReader<KrxDailyPriceDto.Item> dailyPriceReader(@Value("#{jobParameters['baseDate']}") LocalDate baseDate) {
        List<KrxDailyPriceDto.Item> items = new ArrayList<>();
        items.addAll(krxCommunicator.fetch(KrxApiEnum.STK_BYDD_TRD.getUrl(), baseDate));
        items.addAll(krxCommunicator.fetch(KrxApiEnum.KSQ_BYDD_TRD.getUrl(), baseDate));
        return new ListItemReader<>(items);
    }

    @Bean
    public JdbcBatchItemWriter<DailyPrice> dailyPriceWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<DailyPrice>()
                .dataSource(dataSource)
                .sql("""
                        INSERT INTO daily_price
                            (stock_code, trade_date, stock_name, market, section_type,
                             close_price, price_change, change_rate,
                             open_price, high_price, low_price,
                             volume, trade_value, market_cap, listed_shares)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (stock_code, trade_date) DO UPDATE SET
                            stock_name    = EXCLUDED.stock_name,
                            market        = EXCLUDED.market,
                            section_type  = EXCLUDED.section_type,
                            close_price   = EXCLUDED.close_price,
                            price_change  = EXCLUDED.price_change,
                            change_rate   = EXCLUDED.change_rate,
                            open_price    = EXCLUDED.open_price,
                            high_price    = EXCLUDED.high_price,
                            low_price     = EXCLUDED.low_price,
                            volume        = EXCLUDED.volume,
                            trade_value   = EXCLUDED.trade_value,
                            market_cap    = EXCLUDED.market_cap,
                            listed_shares = EXCLUDED.listed_shares
                        """)
                .itemPreparedStatementSetter((p, ps) -> {
                    ps.setString(1, p.getStockCode());
                    ps.setObject(2, p.getTradeDate());
                    ps.setString(3, p.getStockName());
                    ps.setString(4, p.getMarket());
                    ps.setString(5, p.getSectionType());
                    ps.setObject(6, p.getClosePrice());
                    ps.setObject(7, p.getPriceChange());
                    ps.setBigDecimal(8, p.getChangeRate());
                    ps.setObject(9, p.getOpenPrice());
                    ps.setObject(10, p.getHighPrice());
                    ps.setObject(11, p.getLowPrice());
                    ps.setObject(12, p.getVolume());
                    ps.setObject(13, p.getTradeValue());
                    ps.setObject(14, p.getMarketCap());
                    ps.setObject(15, p.getListedShares());
                })
                .assertUpdates(false)
                .build();
    }

    @Bean
    public Step sendCompleteMessageStep(JobRepository jobRepository,
                                        PlatformTransactionManager transactionManager) {
        return new StepBuilder("sendCompleteMessageStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    StepExecution current = chunkContext.getStepContext().getStepExecution();
                    JobExecution jobExecution = current.getJobExecution();
                    LocalDate baseDate = jobExecution.getJobParameters().getLocalDate("baseDate");

                    StringBuilder msg = new StringBuilder("[stock-signal] %s 수집 완료\n".formatted(baseDate != null ? baseDate.toString() : null));
                    jobExecution.getStepExecutions().stream()
                            .filter(step -> !step.getStepName().equals(current.getStepName()))
                            .forEach(step -> msg.append("- %s: %,d건\n"
                                    .formatted(step.getStepName(), step.getWriteCount())));

                    //telegramCommunicator.sendMessage(msg.toString());
                    // Step 안에서
                    kafkaTemplate.send(KafkaTopicConfig.SEND_TELEGRAM_TOPIC, new TelegramMessage(msg.toString())).join();
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}
