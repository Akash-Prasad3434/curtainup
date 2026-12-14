package com.cfs.BMS.config;

import com.cfs.BMS.entity.User;
import com.cfs.BMS.enums.Role;
import com.cfs.BMS.repository.UserRepository;
import com.cfs.BMS.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Runs once at every startup. Old users (e.g. from BMS.sql) have plain-text
// passwords and no role - this fixes them so they can log in with the new system.
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        int fixed = 0;
        for (User user : userRepository.findAll()) {
            boolean changed = false;
            if (!UserService.isHashed(user.getPassword())) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
                changed = true;
            }
            if (user.getRole() == null) {
                user.setRole(Role.USER);
                changed = true;
            }
            if (changed) {
                userRepository.save(user);
                fixed++;
            }
        }
        if (fixed > 0) {
            log.info("Upgraded {} user(s): passwords hashed with BCrypt / default role set", fixed);
        }
    }
}
