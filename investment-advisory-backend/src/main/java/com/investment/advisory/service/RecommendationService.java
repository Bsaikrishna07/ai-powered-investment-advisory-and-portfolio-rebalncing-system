package com.investment.advisory.service;

import com.investment.advisory.entity.Investment;
import com.investment.advisory.entity.Portfolio;
import com.investment.advisory.entity.Recommendation;
import com.investment.advisory.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final PortfolioService portfolioService;

    public String calculateRisk(Portfolio portfolio) {
        List<Investment> investments = portfolio.getInvestments();
        if (investments == null || investments.isEmpty()) {
            portfolio.setRiskLevel("Low");
            portfolioService.savePortfolio(portfolio);
            return "Low";
        }

        double totalValue = portfolio.getTotalValue();
        if(totalValue == 0) return "Low";
        
        double stockValue = investments.stream()
                .filter(i -> "Stock".equalsIgnoreCase(i.getAssetType()))
                .mapToDouble(Investment::getAmountInvested)
                .sum();

        double stockPercentage = (stockValue / totalValue) * 100;

        String riskLevel = "Low";
        if (stockPercentage > 70) {
            riskLevel = "High";
        } else if (stockPercentage >= 40) {
            riskLevel = "Medium";
        }

        portfolio.setRiskLevel(riskLevel);
        portfolioService.savePortfolio(portfolio);
        return riskLevel;
    }

    public void generateRecommendations(Long userId) {
        Portfolio portfolio = portfolioService.getPortfolioByUserId(userId);
        String riskLevel = calculateRisk(portfolio);
        
        // Remove old recommendations
        List<Recommendation> oldRecs = recommendationRepository.findByPortfolioId(portfolio.getId());
        recommendationRepository.deleteAll(oldRecs);

        List<Investment> investments = portfolio.getInvestments();
        if (investments == null || investments.isEmpty()) return;

        double totalValue = portfolio.getTotalValue();
        if(totalValue == 0) return;

        double stockValue = 0, cryptoValue = 0, bondValue = 0, mutualFundValue = 0;
        
        for (Investment inv : investments) {
            String type = inv.getAssetType().toLowerCase();
            if (type.contains("stock")) stockValue += inv.getAmountInvested();
            else if (type.contains("crypto")) cryptoValue += inv.getAmountInvested();
            else if (type.contains("bond")) bondValue += inv.getAmountInvested();
            else mutualFundValue += inv.getAmountInvested();
            
            // Single Asset Concentration Risk
            if (inv.getAmountInvested() / totalValue > 0.40) {
                createRecommendation(portfolio, 
                    "Your position in " + inv.getAssetName() + " is over 40% of your portfolio. Consider taking profits to reduce single-asset concentration risk.",
                    "Sell " + inv.getAssetName());
            }
        }

        double stockPercentage = (stockValue / totalValue) * 100;
        double cryptoPercentage = (cryptoValue / totalValue) * 100;
        double safePercentage = ((bondValue + mutualFundValue) / totalValue) * 100;

        // Overall Allocation Recommendations
        if (cryptoPercentage > 25) {
            createRecommendation(portfolio, 
                "Crypto exposure is extremely high (" + String.format("%.1f", cryptoPercentage) + "%). High volatility detected. Rotate into stable assets like Bonds or ETFs.",
                "Sell Crypto / Buy Bonds");
        }
        
        if (stockPercentage > 80 && safePercentage < 10) {
            createRecommendation(portfolio, 
                "Aggressive equity weighting (" + String.format("%.1f", stockPercentage) + "% Stocks). You have very little downside protection.",
                "Sell Stocks / Buy Bonds");
        } else if (safePercentage > 70) {
            createRecommendation(portfolio, 
                "Portfolio is highly conservative (" + String.format("%.1f", safePercentage) + "% Safe Assets). Inflation may outpace your returns.",
                "Buy Stocks / Crypto");
        } else if (stockPercentage >= 40 && stockPercentage <= 70 && cryptoPercentage <= 15) {
            createRecommendation(portfolio, 
                "Portfolio allocation is well-balanced across asset classes. Risk-adjusted returns are optimized.",
                "Hold / Accumulate");
        }
    }
    
    private void createRecommendation(Portfolio portfolio, String text, String action) {
        Recommendation recommendation = new Recommendation();
        recommendation.setPortfolio(portfolio);
        recommendation.setSuggestedDate(LocalDate.now());
        recommendation.setSuggestionText(text);
        recommendation.setActionType(action);
        recommendationRepository.save(recommendation);
    }
    
    public List<Recommendation> getRecommendations(Long userId) {
        Portfolio portfolio = portfolioService.getPortfolioByUserId(userId);
        return recommendationRepository.findByPortfolioId(portfolio.getId());
    }
}
