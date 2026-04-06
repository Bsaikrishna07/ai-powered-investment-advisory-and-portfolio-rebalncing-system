package com.investment.advisory.service;

import com.investment.advisory.entity.User;
import com.investment.advisory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PortfolioService portfolioService;

    @org.springframework.transaction.annotation.Transactional
    public User registerUser(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }
        User savedUser = userRepository.save(user);
        portfolioService.createPortfolio(savedUser);
        return savedUser;
    }

    @org.springframework.transaction.annotation.Transactional
    public User login(String email, String password) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (userOptional.isPresent() && userOptional.get().getPassword().equals(password)) {
            User user = userOptional.get();
            user.setLastLogin(java.time.LocalDateTime.now());
            return userRepository.save(user);
        }
        throw new RuntimeException("Invalid credentials");
    }

    public User updateProfile(Long id, User updateDetails) {
        User user = getUserById(id);
        if (updateDetails.getName() != null) user.setName(updateDetails.getName());
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }
}
