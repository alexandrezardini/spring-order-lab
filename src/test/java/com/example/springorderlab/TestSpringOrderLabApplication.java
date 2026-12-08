package com.example.springorderlab;

import org.springframework.boot.SpringApplication;

public class TestSpringOrderLabApplication {

    public static void main(String[] args) {
        SpringApplication.from(SpringOrderLabApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }

}
