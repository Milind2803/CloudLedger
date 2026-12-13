package com.cloudledger.config;

import com.cloudledger.entity.Category;
import com.cloudledger.entity.User;
import com.cloudledger.repository.CategoryRepository;
import com.cloudledger.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** Creates the default categories and the first admin account on start-up. */
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {
    private final CategoryRepository categories;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(CategoryRepository categories, UserRepository users, PasswordEncoder encoder,
                           @Value("${app.admin.email}") String adminEmail,
                           @Value("${app.admin.password}") String adminPassword) {
        this.categories = categories;
        this.users = users;
        this.encoder = encoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (categories.count() == 0) {
            categories.saveAll(List.of(
                    new Category("Salary", "INCOME"), new Category("Other Income", "INCOME"),
                    new Category("Rent", "EXPENSE"), new Category("Food", "EXPENSE"),
                    new Category("Transport", "EXPENSE"), new Category("Utilities", "EXPENSE"),
                    new Category("Shopping", "EXPENSE"), new Category("Entertainment", "EXPENSE"),
                    new Category("Health", "EXPENSE")));
            log.info("Default categories created.");
        }
        if (!users.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setFullName("Admin User");
            admin.setEmail(adminEmail);
            admin.setPassword(encoder.encode(adminPassword));
            admin.setRole("ADMIN");
            users.save(admin);
            log.warn("Admin account created: {} - change the default password!", adminEmail);
        }
    }
}
