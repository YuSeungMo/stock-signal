package com.smyu.stocksignal.pattern.task;

import com.smyu.stocksignal.domain.pattern.constant.PatternType;
import com.smyu.stocksignal.domain.pattern.entity.StockPatternStreak;
import com.smyu.stocksignal.pattern.dto.StreakSourceDto;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class PriceVolumeDeclineProcessor implements ItemProcessor<StreakSourceDto, StockPatternStreak> {

    @Override
    public StockPatternStreak process(StreakSourceDto s) {
        // 이미 이 날짜까지 반영된 종목이면 건너뜀 (재실행 중복 방지)
        if (s.lastTradeDate() != null && !s.lastTradeDate().isBefore(s.tradeDate())) {
            return null;
        }

        boolean declined = s.close() < s.prevClose() && s.volume() < s.prevVolume();
        int current = s.currentCount() == null ? 0 : s.currentCount();

        return StockPatternStreak.builder()
                .stockCode(s.stockCode())
                .patternType(PatternType.FIVE_DAY_DECLINE)
                .streakCount(declined ? current + 1 : 0)
                .lastTradeDate(s.tradeDate())
                .build();
    }
}
