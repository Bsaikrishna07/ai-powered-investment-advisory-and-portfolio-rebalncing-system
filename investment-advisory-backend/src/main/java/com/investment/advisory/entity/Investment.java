package com.investment.advisory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "investment")
@Data
@NoArgsConstructor
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "portfolio_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Portfolio portfolio;
    
    private String assetName;
    private String assetType; // Stock, Bond, Mutual Fund, Crypto
    private Double amountInvested;
    private Double currentYield;
    private LocalDate investmentDate;
}
