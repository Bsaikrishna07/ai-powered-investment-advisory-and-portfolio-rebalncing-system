package com.investment.advisory.service;

import com.investment.advisory.entity.Portfolio;
import com.investment.advisory.entity.User;
import com.investment.advisory.repository.PortfolioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;

    public Portfolio createPortfolio(User user) {
        Portfolio portfolio = new Portfolio();
        portfolio.setUser(user);
        portfolio.setTotalValue(0.0);
        portfolio.setRiskLevel("Low"); // Default
        return portfolioRepository.save(portfolio);
    }

    public Portfolio getPortfolioByUserId(Long userId) {
        return portfolioRepository.findByUserId(userId).orElseThrow(() -> new RuntimeException("Portfolio not found for user: " + userId));
    }

    public Portfolio savePortfolio(Portfolio portfolio) {
        return portfolioRepository.save(portfolio);
    }

    public void recalculatePortfolioValue(Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId).orElseThrow();
        double totalValue = portfolio.getInvestments().stream()
                .mapToDouble(i -> i.getAmountInvested())
                .sum(); // Assume current price integration later
        portfolio.setTotalValue(totalValue);
        portfolioRepository.save(portfolio);
    }
}
