package com.futurehome;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Future Home Backend Application
 * 
 * A comprehensive real estate platform with smart customization features,
 * 3D visualization, and flexible payment plans.
 * 
 * @author Future Home Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
public class FutureHomeApplication {

    public static void main(String[] args) {
        System.out.println("HASH_admin123: " + new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(12).encode("admin123"));
        SpringApplication.run(FutureHomeApplication.class, args);
    }
}