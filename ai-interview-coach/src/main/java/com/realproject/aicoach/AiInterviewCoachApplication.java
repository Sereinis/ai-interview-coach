package com.realproject.aicoach;

import com.realproject.aicoach.knowledge.config.StorageProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(StorageProperties.class)
public class AiInterviewCoachApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiInterviewCoachApplication.class, args);
    }
}
