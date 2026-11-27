package com.smyu.stocksignal.pattern.dao;

import com.smyu.stocksignal.domain.pattern.entity.StockPatternStreak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockPatternStreakRepository extends JpaRepository<StockPatternStreak, StockPatternStreak.Pk> {
}
