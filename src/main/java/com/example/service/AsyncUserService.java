package com.example.service;

import com.example.model.User;
import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
public class AsyncUserService {

    @Autowired
    private UserRepository userRepository;

    @Async("userTaskExecutor")
    public CompletableFuture<Optional<User>> getUserByIdAsync(Long id) {
        return CompletableFuture.completedFuture(userRepository.findById(id));
    }

    @Async("userTaskExecutor")
    public CompletableFuture<User> createUserAsync(User user) {
        User saved = userRepository.save(user);
        return CompletableFuture.completedFuture(saved);
    }

    @Async("userTaskExecutor")
    public CompletableFuture<Boolean> deleteUserAsync(Long id) {
        if (!userRepository.existsById(id)) {
            return CompletableFuture.completedFuture(false);
        }
        userRepository.deleteById(id);
        return CompletableFuture.completedFuture(true);
    }

    @Async("userTaskExecutor")
    public CompletableFuture<List<User>> getAllUsersAsync() {
        return CompletableFuture.completedFuture(userRepository.findAll());
    }
}