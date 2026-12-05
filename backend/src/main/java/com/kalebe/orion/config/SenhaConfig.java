package com.kalebe.orion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * RN05: as senhas são guardadas só como hash BCrypt.
 * Quem precisa de um PasswordEncoder (o AuthService) recebe este.
 */
@Configuration
public class SenhaConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
