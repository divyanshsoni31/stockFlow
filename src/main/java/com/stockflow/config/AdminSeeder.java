package com.stockflow.config;

import com.stockflow.entity.User;
import com.stockflow.enums.Role;
import com.stockflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.email}")
    private String email;

    @Value("${admin.password}")
    private String password;

    @Override
    public void run(ApplicationArguments args){
        if(userRepository.count() > 0) return;

        if(email.isBlank() || password.isBlank()){
            log.warn("No user exist and ADMIN_EMAIL/ADMIN_PASSWORD are not set - skipping admin creation");
        }

        User admin = new User();
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setFullName("System Admin");
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
        log.info("Created initial admin user {}",admin.getEmail());
    }
}
