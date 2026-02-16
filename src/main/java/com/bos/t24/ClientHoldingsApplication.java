package com.bos.t24;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling  
@SpringBootApplication
public class ClientHoldingsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClientHoldingsApplication.class, args);
    }

}
