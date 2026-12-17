package com.compuredes.psicologia.mcsvhistoriasclinicas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableKafka
@EnableScheduling
@SpringBootApplication
public class McsvHistoriasClinicasApplication {

    public static void main(String[] args) {
        SpringApplication.run(McsvHistoriasClinicasApplication.class, args);
    }

}
