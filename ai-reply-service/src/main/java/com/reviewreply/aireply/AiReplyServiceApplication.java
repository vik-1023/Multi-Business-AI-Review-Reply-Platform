package com.reviewreply.aireply;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.reviewreply.aireply", "com.reviewreply.common"})
@EntityScan(basePackages = "com.reviewreply.aireply.entity")
public class AiReplyServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiReplyServiceApplication.class, args);
    }
}
