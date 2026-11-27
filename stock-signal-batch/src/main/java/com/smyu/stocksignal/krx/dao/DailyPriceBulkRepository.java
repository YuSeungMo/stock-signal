package com.smyu.stocksignal.krx.dao;

import com.smyu.stocksignal.domain.krx.entity.DailyPrice;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class DailyPriceBulkRepository {
    private final JdbcTemplate jdbcTemplate;

    private static final String SQL = """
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
            """;

    public void upsertAll(List<DailyPrice> prices, int chunkSize) {
        jdbcTemplate.batchUpdate(SQL, prices, chunkSize, (ps, p) -> {
            ps.setString(1, p.getStockCode());
            ps.setObject(2, p.getTradeDate());
            ps.setString(3, p.getStockName());
            ps.setString(4, p.getMarket());
            ps.setString(5, p.getSectionType());
            ps.setLong(6, p.getClosePrice());
            ps.setLong(7, p.getPriceChange());
            ps.setBigDecimal(8, p.getChangeRate());
            ps.setLong(9, p.getOpenPrice());
            ps.setLong(10, p.getHighPrice());
            ps.setLong(11, p.getLowPrice());
            ps.setLong(12, p.getVolume());
            ps.setLong(13, p.getTradeValue());
            ps.setLong(14, p.getMarketCap());
            ps.setLong(15, p.getListedShares());
        });
    }
}
