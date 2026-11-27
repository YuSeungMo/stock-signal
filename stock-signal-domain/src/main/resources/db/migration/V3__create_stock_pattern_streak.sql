CREATE TABLE stock_pattern_streak (
    stock_code      VARCHAR(12)  NOT NULL,
    pattern_type    VARCHAR(50)  NOT NULL,
    streak_count    INT          NOT NULL DEFAULT 0,
    last_trade_date DATE         NOT NULL,
    updated_at      TIMESTAMP    NOT NULL DEFAULT now(),
    PRIMARY KEY (stock_code, pattern_type)
);

CREATE INDEX idx_streak_pattern_date_count
    ON stock_pattern_streak (pattern_type, last_trade_date, streak_count);

COMMENT ON TABLE  stock_pattern_streak IS '종목별 패턴 연속 일수 카운터';
COMMENT ON COLUMN stock_pattern_streak.pattern_type    IS '패턴 종류 (예: FIVE_DAY_DECLINE)';
COMMENT ON COLUMN stock_pattern_streak.streak_count    IS '조건을 연속으로 만족한 거래일 수, 깨지면 0';
COMMENT ON COLUMN stock_pattern_streak.last_trade_date IS '마지막으로 반영한 거래일 (중복 반영 방지)';


CREATE TABLE pattern_signal (
    id            BIGSERIAL    PRIMARY KEY,
    stock_code    VARCHAR(12)  NOT NULL,
    pattern_type  VARCHAR(50)  NOT NULL,
    signal_date   DATE         NOT NULL,
    close_price   BIGINT       NOT NULL,
    notified      BOOLEAN      NOT NULL DEFAULT false,
    created_at    TIMESTAMP    NOT NULL DEFAULT now(),
    UNIQUE (stock_code, pattern_type, signal_date)
);