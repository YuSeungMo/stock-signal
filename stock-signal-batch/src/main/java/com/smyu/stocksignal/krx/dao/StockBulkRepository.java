package com.smyu.stocksignal.krx.dao;

import com.smyu.stocksignal.domain.krx.entity.Stock;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class StockBulkRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String SQL = """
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
            """;

    public void upsertAll(List<Stock> stocks, int chunkSize) {
        jdbcTemplate.batchUpdate(SQL, stocks, chunkSize, (ps, s) -> {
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
            ps.setLong(12, s.getListedShares());
        });
    }
}