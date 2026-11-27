package com.smyu.stocksignal.krx.dao;

import com.smyu.stocksignal.domain.krx.entity.DailyPrice;
import com.smyu.stocksignal.domain.krx.entity.DailyPriceId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyPriceRepository extends JpaRepository<DailyPrice, DailyPriceId> {

}
