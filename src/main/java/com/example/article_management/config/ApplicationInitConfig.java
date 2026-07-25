package com.example.article_management.config;

import com.example.article_management.entity.Role;
import com.example.article_management.entity.User;
import com.example.article_management.enums.Status;
import com.example.article_management.repository.RoleRepository;
import com.example.article_management.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class ApplicationInitConfig {
    PasswordEncoder passwordEncoder;
    @Bean
    ApplicationRunner applicationRunner(UserRepository userRepository, RoleRepository roleRepository){
        return args -> {
            if (userRepository.findByEmail("hoa573898@gmail.com").isEmpty()){
                Role adminRole = roleRepository.findByName("ADMIN").orElseThrow(()-> new RuntimeException("Role admin not found"));
                User user = User.builder()
                        .role(adminRole)
                        .email("hoa573898@gmail.com")
                        .fullName("admin")
                        .gender(1)
                        .dateOfBirth(LocalDate.parse("2005-01-01"))
                        .phone("0967606518")
                        .status(Status.ACTIVE)
                        .password(passwordEncoder.encode("admin"))
                        .build();
                userRepository.save(user);
                System.out.println("Admin created");
            }
        };
    }

}
