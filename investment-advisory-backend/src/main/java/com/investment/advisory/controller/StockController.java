package com.investment.advisory.controller;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "*")
public class StockController {

    @GetMapping("/live")
    public ResponseEntity<?> getLiveStocks() {
        List<Map<String, Object>> stocks = new ArrayList<>();
        
        String[] tickers = {"AAPL", "GOOGL", "MSFT", "TSLA", "AMZN", "META", "NVDA", "NFLX", "AMD", "INTC", "V", "JPM", "WMT", "DIS", "BTC-USD", "ETH-USD", "SOL-USD"};
        String[] displayTickers = {"AAPL", "GOOGL", "MSFT", "TSLA", "AMZN", "META", "NVDA", "NFLX", "AMD", "INTC", "V", "JPM", "WMT", "DIS", "BTC", "ETH", "SOL"};
        String[] companies = {
            "Apple Inc.", "Alphabet Inc.", "Microsoft Corp.", "Tesla Inc.", "Amazon.com", 
            "Meta Platforms", "NVIDIA Corp.", "Netflix Inc.", "AMD", "Intel Corp.", 
            "Visa Inc.", "JPMorgan Chase", "Walmart Inc.", "Walt Disney Co.", 
            "Bitcoin", "Ethereum", "Solana"
        };
        
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();
        
        for (int i = 0; i < tickers.length; i++) {
            Map<String, Object> stock = new HashMap<>();
            stock.put("symbol", displayTickers[i]);
            stock.put("company", companies[i]);
            
            try {
                String url = "https://query2.finance.yahoo.com/v8/finance/chart/" + tickers[i];
                HttpHeaders headers = new HttpHeaders();
                headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
                HttpEntity<String> entity = new HttpEntity<>("parameters", headers);
                
                ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
                JsonNode root = mapper.readTree(response.getBody());
                JsonNode results = root.path("chart").path("result");
                
                if (results.isArray() && results.size() > 0) {
                    JsonNode meta = results.get(0).path("meta");
                    
                    double currentPrice = meta.path("regularMarketPrice").asDouble();
                    double previousClose = meta.path("chartPreviousClose").asDouble();
                    double changePercent = 0.0;
                    if (previousClose != 0) {
                        changePercent = ((currentPrice - previousClose) / previousClose) * 100.0;
                    }
                    
                    stock.put("price", Math.round(currentPrice * 100.0) / 100.0);
                    stock.put("change", Math.round(changePercent * 100.0) / 100.0);
                } else {
                    throw new RuntimeException("No results found in API response");
                }
            } catch (Exception e) {
                // Graceful fallback to zero if individual API fails
                stock.put("price", 0.0);
                stock.put("change", 0.0);
            }
            stocks.add(stock);
        }
        
        return ResponseEntity.ok(stocks);
    }
}
