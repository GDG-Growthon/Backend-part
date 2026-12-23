package com.gdg.textalk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TextalkApplication {

    public static void main(String[] args) {
        SpringApplication.run(TextalkApplication.class, args);
    }

}
