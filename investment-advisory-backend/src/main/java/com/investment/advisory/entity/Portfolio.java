package com.investment.advisory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "portfolio")
@Data
@NoArgsConstructor
public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private User user;
    
    private Double totalValue;
    private String riskLevel; // High, Medium, Low
    
    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL)
    private java.util.List<Investment> investments = new java.util.ArrayList<>();
    
    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL)
    private java.util.List<Recommendation> recommendations = new java.util.ArrayList<>();
}
