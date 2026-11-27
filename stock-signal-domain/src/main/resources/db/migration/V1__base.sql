CREATE TABLE stock (
     stock_code     varchar(12)  not null primary key,
     standard_code  varchar(12),
     name           varchar(200) not null,
     short_name     varchar(100),
     english_name   varchar(200),
     market         varchar(20),
     security_group varchar(50),
     section_type   varchar(50),
     stock_type     varchar(50),
     listed_date    date,
     par_value      bigint,
     listed_shares  bigint       not null
);

create table daily_price
(
    stock_code    varchar(12) not null
        constraint fk_daily_price_on_stock_code
            references stock,
    trade_date    date        not null,
    stock_name    varchar(100),
    market        varchar(20),
    section_type  varchar(50),
    close_price   bigint      not null,
    price_change  bigint      not null,
    change_rate   numeric(8, 2),
    open_price    bigint      not null,
    high_price    bigint      not null,
    low_price     bigint      not null,
    volume        bigint      not null,
    trade_value   bigint      not null,
    market_cap    bigint      not null,
    listed_shares bigint      not null,
    primary key (stock_code, trade_date)
);

