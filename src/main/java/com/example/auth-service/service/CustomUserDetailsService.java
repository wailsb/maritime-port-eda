package com.maritime.auth.service;

import com.maritime.auth.model.Admin;
import com.maritime.auth.model.Manager;
import com.maritime.auth.model.User;
import com.maritime.auth.repository.AdminRepository;
import com.maritime.auth.repository.ManagerRepository;
import com.maritime.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * UserDetailsService implementation that checks all user types
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final ManagerRepository managerRepository;
    private final AdminRepository adminRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to find admin first
        Optional<Admin> admin = adminRepository.findByUsername(username);
        if (admin.isPresent()) {
            return admin.get();
        }

        // Try to find manager
        Optional<Manager> manager = managerRepository.findByUsername(username);
        if (manager.isPresent()) {
            return manager.get();
        }

        // Try to find regular user (carrier)
        Optional<User> user = userRepository.findByUsername(username);
        if (user.isPresent()) {
            return user.get();
        }

        throw new UsernameNotFoundException("User not found: " + username);
    }
}
