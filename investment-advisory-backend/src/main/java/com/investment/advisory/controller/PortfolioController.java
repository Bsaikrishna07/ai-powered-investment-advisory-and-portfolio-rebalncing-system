package com.investment.advisory.controller;

import com.investment.advisory.entity.Investment;
import com.investment.advisory.entity.Portfolio;
import com.investment.advisory.entity.Recommendation;
import com.investment.advisory.service.InvestmentService;
import com.investment.advisory.service.PortfolioService;
import com.investment.advisory.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final InvestmentService investmentService;
    private final RecommendationService recommendationService;

    // View Portfolio for a User
    @GetMapping("/view/{userId}")
    public ResponseEntity<?> viewPortfolio(@PathVariable Long userId) {
        try {
            Portfolio portfolio = portfolioService.getPortfolioByUserId(userId);
            // Refresh Risk Level
            recommendationService.calculateRisk(portfolio);
            return ResponseEntity.ok(portfolio);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Add an Investment
    @PostMapping("/add/{userId}")
    public ResponseEntity<?> addInvestment(@PathVariable Long userId, @RequestBody Investment investment) {
        try {
            Investment saved = investmentService.addInvestment(userId, investment);
            recommendationService.generateRecommendations(userId); // generate new recs
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Delete an Investment
    @DeleteMapping("/delete/{userId}/{investmentId}")
    public ResponseEntity<?> deleteInvestment(@PathVariable Long userId, @PathVariable Long investmentId) {
        try {
            investmentService.deleteInvestment(investmentId);
            recommendationService.generateRecommendations(userId); // update recs
            return ResponseEntity.ok("Deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Update (Replace an investment) just an example implementation
    @PutMapping("/update/{userId}/{investmentId}")
    public ResponseEntity<?> updateInvestment(@PathVariable Long userId, @PathVariable Long investmentId, @RequestBody Investment updateData) {
        // Can be developed later, for now we can just rely on delete and re-add.
        return ResponseEntity.ok("Endpoint supported in future version.");
    }

    // Recommendations
    @GetMapping("/recommendation/{userId}")
    public ResponseEntity<?> getRecommendations(@PathVariable Long userId) {
        try {
            recommendationService.generateRecommendations(userId);
            List<Recommendation> recs = recommendationService.getRecommendations(userId);
            return ResponseEntity.ok(recs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/rebalance/{userId}")
    public ResponseEntity<?> getRebalanceSuggestions(@PathVariable Long userId) {
        try {
            Portfolio portfolio = portfolioService.getPortfolioByUserId(userId);
            String riskLevel = recommendationService.calculateRisk(portfolio);
            return ResponseEntity.ok("Your portfolio risk level is " + riskLevel + ". Consider adjusting your asset allocation.");
        } catch (Exception e) {
             return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
