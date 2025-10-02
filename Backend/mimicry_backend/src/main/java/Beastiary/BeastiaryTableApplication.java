package Beastiary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"Beastiary", "Monster", "User"})
@EnableJpaRepositories(basePackages = {"Beastiary", "Monster", "User"})
public class BeastiaryTableApplication {
    public static void main(String[] args) {
        SpringApplication.run(BeastiaryTableApplication.class, args);
    }
}