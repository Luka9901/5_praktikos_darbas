package com.example.a5_praktikos_darbas;

public class CurrencyRate {
    private String code;
    private String rate;

    public CurrencyRate(String code, String rate) {
        this.code = code;
        this.rate = rate;
    }
    public String getCode() {
        return code;
    }
    public String getRate() {
        return rate;
    }
    @Override
    public String toString() {
        return code + " - " + rate;
    }
}
