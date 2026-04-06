package com.investment.advisory.service;

import com.investment.advisory.entity.Investment;
import com.investment.advisory.entity.Portfolio;
import com.investment.advisory.repository.InvestmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestmentService {

    private final InvestmentRepository investmentRepository;
    private final PortfolioService portfolioService;

    public Investment addInvestment(Long userId, Investment investment) {
        Portfolio portfolio = portfolioService.getPortfolioByUserId(userId); 
        investment.setPortfolio(portfolio);
        investment.setInvestmentDate(LocalDate.now());
        Investment saved = investmentRepository.save(investment);
        
        portfolioService.recalculatePortfolioValue(portfolio.getId());
        
        return saved;
    }

    public List<Investment> getInvestmentsByPortfolio(Long portfolioId) {
        return investmentRepository.findByPortfolioId(portfolioId);
    }
    
    public void deleteInvestment(Long id) {
        Investment investment = investmentRepository.findById(id).orElseThrow();
        Long portfolioId = investment.getPortfolio().getId();
        investmentRepository.delete(investment);
        portfolioService.recalculatePortfolioValue(portfolioId);
    }
}
