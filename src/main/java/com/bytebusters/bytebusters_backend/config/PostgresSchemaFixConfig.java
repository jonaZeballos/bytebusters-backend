package com.bytebusters.bytebusters_backend.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class PostgresSchemaFixConfig {

    @Bean
    public CommandLineRunner authProviderConstraintUpdater(JdbcTemplate jdbcTemplate) {
        return args -> jdbcTemplate.execute("""
                DO $$
                BEGIN
                    IF EXISTS (
                        SELECT 1
                        FROM information_schema.columns
                        WHERE table_name = 'users'
                          AND column_name = 'auth_provider'
                    ) THEN
                        ALTER TABLE users
                        DROP CONSTRAINT IF EXISTS users_auth_provider_check;

                        ALTER TABLE users
                        ADD CONSTRAINT users_auth_provider_check
                        CHECK (auth_provider IN ('LOCAL', 'GOOGLE', 'GITHUB'));
                    END IF;
                END $$;
                """);
    }
}
