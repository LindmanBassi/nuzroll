package dev.lindmanbassi.nuzroll.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;
import java.util.random.RandomGenerator;

@Configuration
public class AleatorioConfig {

    @Bean
    public RandomGenerator randomGenerator() {
        return new Random();
    }
}
