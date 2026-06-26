package com.trading.trackingSignalApp.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class BinanceClient {


    private static final RestClient restClient = RestClient.create();

    public BigDecimal getCurrentPrice(String symbol){

        String url = "https://api.binance.com/api/v3/ticker/price?symbol=" + symbol;

        Map<String, String> response = restClient.get()
                .uri(url)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        System.out.println("Binance Response : " + response);


        return new BigDecimal(response.get("price"));
    }
}
