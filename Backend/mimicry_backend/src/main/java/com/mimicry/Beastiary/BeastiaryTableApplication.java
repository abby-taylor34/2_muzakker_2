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
//// In order to run this table application, ensure user table application is also running simultaneously.
//// Within run configurations, establish a CLI argument "--server.port=8080" for the beastiary and "--server.port=8081" for the user!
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