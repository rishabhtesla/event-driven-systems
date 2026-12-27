package com.rishabh.events;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Spring Boot entry point used by the embedded Kafka and observability chapters. */
@SpringBootApplication
public class EventDrivenSystemsApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventDrivenSystemsApplication.class, args);
    }
}
