package com.hostel.tracker.common;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Stops a public VM from booting with the local demo secret or passwords.
 * Runs before {@code DataSeeder} so those values are never written.
 */
@Component
@Profile("prod")
@Order(0)
public class ProductionSecretsGuard implements ApplicationRunner {

    private static final String DEV_JWT = "dev-only-change-me-please-use-a-long-secret-key-32b";

    private final AppProperties properties;

    public ProductionSecretsGuard(AppProperties properties) {
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (isWeakSecret(properties.getJwt().getSecret())) {
            throw new IllegalStateException(
                    "Refusing to start with profile prod. Set APP_JWT_SECRET to a random value of at least 32 characters."
            );
        }
        if (isWeakPassword(properties.getSeed().getAdminPassword())
                || isWeakPassword(properties.getSeed().getViewerPassword())) {
            throw new IllegalStateException(
                    "Refusing to start with profile prod. Set APP_SEED_ADMIN_PASSWORD and APP_SEED_VIEWER_PASSWORD. "
                            + "The local demo passwords are not allowed."
            );
        }
    }

    private static boolean isWeakSecret(String secret) {
        if (secret == null || secret.trim().length() < 32) {
            return true;
        }
        return isPlaceholder(secret) || DEV_JWT.equals(secret.trim());
    }

    private static boolean isWeakPassword(String password) {
        if (password == null || password.trim().length() < 8) {
            return true;
        }
        String value = password.trim().toLowerCase();
        return isPlaceholder(value)
                || value.equals("admin123")
                || value.equals("viewer123")
                || value.equals("password");
    }

    private static boolean isPlaceholder(String value) {
        String normalized = value.trim().toLowerCase();
        return normalized.contains("change-me")
                || normalized.contains("changeme")
                || normalized.contains("replace-")
                || normalized.contains("replace_this");
    }
}
