//package com.mimicry.Beastiary;
//
//import com.mimicry.Monster.Monster;
//import com.mimicry.Monster.MonsterRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.boot.autoconfigure.domain.EntityScan;
//import org.springframework.context.annotation.Bean;
//import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
//import java.util.Arrays;
//
//
//@SpringBootApplication
//@EntityScan(basePackages = {"Beastiary", "Monster", "User"})
//@EnableJpaRepositories(basePackages = {"Beastiary", "Monster", "User"})
//public class BeastiaryTableApplication {
//    public static void main(String[] args) {
//        SpringApplication.run(BeastiaryTableApplication.class, args);
//    }
//    @Bean
//    public CommandLineRunner loadData(MonsterRepository monsterRepository) {
//        return args -> {
//            if (monsterRepository.count() == 0) {
//                monsterRepository.saveAll(Arrays.asList(Monster.defaultMonsters()));
//            }
//        };
//    }
//}