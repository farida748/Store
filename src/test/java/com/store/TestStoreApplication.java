package com.store;

import org.springframework.boot.SpringApplication;

// runs the real application on a temporary database: mvnw spring-boot:test-run
public class TestStoreApplication {

    public static void main(String[] args) {
        SpringApplication.from(StoreApplication::main).with(EmbeddedPostgresConfig.class).run(args);
    }
}
