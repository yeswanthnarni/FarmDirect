package com.farmermarket.service;

import com.farmermarket.model.User;
import com.farmermarket.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User registerUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Admin and Buyers are approved immediately; Farmers need admin approval
        if (user.getRole() == User.Role.FARMER) {
            user.setStatus(User.AccountStatus.PENDING);
        } else {
            user.setStatus(User.AccountStatus.APPROVED);
        }
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllFarmers() {
        return userRepository.findByRole(User.Role.FARMER);
    }

    public List<User> getPendingFarmers() {
        return userRepository.findByRoleAndStatus(User.Role.FARMER, User.AccountStatus.PENDING);
    }

    public List<User> getAllBuyers() {
        return userRepository.findByRole(User.Role.BUYER);
    }

    public User approveFarmer(Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        farmer.setStatus(User.AccountStatus.APPROVED);
        return userRepository.save(farmer);
    }

    public User rejectFarmer(Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));
        farmer.setStatus(User.AccountStatus.REJECTED);
        return userRepository.save(farmer);
    }

    public User updateProfile(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public long countFarmers() {
        return userRepository.findByRole(User.Role.FARMER).size();
    }

    public long countBuyers() {
        return userRepository.findByRole(User.Role.BUYER).size();
    }
}
