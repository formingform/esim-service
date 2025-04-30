package com.topos.esim.common;

public class CurrencyConverter {

    public static String convertToUSDT(String currency){
        if(currency.equals("USD")){
            return "USDT";
        }else{
            return currency;
        }
    }
}
