package com.kenza.order;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EventOrderSystemApplication {
    public static void main(String[] args) { SpringApplication.run(EventOrderSystemApplication.class, args); }
}
