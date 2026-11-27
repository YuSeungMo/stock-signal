package com.smyu.stocksignal.krx.constant;

public enum KrxApiEnum {
    //코스닥 일별매매정보
    KSQ_BYDD_TRD("ksq_bydd_trd"),
    //코스닥 종목기본정보
    KSQ_ISU_BASE_INFO("ksq_isu_base_info"),
    //유가증권 일별매매정보
    STK_BYDD_TRD("stk_bydd_trd"),
    //유가증권 종목기본정보
    STK_ISU_BASE_INFO("stk_isu_base_info");

    private String url;

    KrxApiEnum(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
