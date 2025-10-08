package com.shadhinlab.springsecurityjwt.service;

import com.shadhinlab.springsecurityjwt.entity.User;
import com.shadhinlab.springsecurityjwt.repository.UserRepository;
import com.shadhinlab.springsecurityjwt.security.CurrentUserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final CurrentUserService currentUserService = new CurrentUserService();

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAllUsers() {
        var userId = currentUserService.id().orElseThrow(() -> new IllegalStateException("No user"));
        User currentUser = userRepository.findById(userId).orElseThrow();
        System.out.println("current user: " + currentUser);
        System.out.println("user id: " + userId);


        return userRepository.findAll();
    }

    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public User updateUser(Long id, User updatedUser) {
        User existingUser = findUserById(id);
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setFirstName(updatedUser.getFirstName());
        existingUser.setLastName(updatedUser.getLastName());
        existingUser.setRole(updatedUser.getRole());
        return userRepository.save(existingUser);
    }

    @Transactional
    public User updateUserStatus(Long id, boolean enabled) {
        User user = findUserById(id);
        user.setEnabled(enabled);
        return userRepository.save(user);
    }
}
