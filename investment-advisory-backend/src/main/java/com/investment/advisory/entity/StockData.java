package com.investment.advisory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "stock_data")
@Data
@NoArgsConstructor
public class StockData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String tickerSymbol;
    private String companyName;
    private Double currentPrice;
    private Double marketCap;
    private Double peRatio;
}
