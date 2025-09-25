package onetoone;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import onetoone.Characters.Character;
import onetoone.Characters.CharacterRepository;
import onetoone.Items.Items;

/*
@Author: Abby Taylor
@Date: 9/24/2025

This file is based on the example provided by Vivek. Each time the program runs, it initializes the database with the
information in the main function in the CommandLineRunner.
 */
@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    CommandLineRunner initData(CharacterRepository characterRepository) {
        return args -> {
            //create each character
            Character character1 = new Character("wizard_lover", 10, 2, 5);
            Character character2 = new Character("battleOn", 10, 2, 5);
            Character character3 = new Character("bruhbruhbruh", 10, 2, 5);

            //create each item
            Items item1 = new Items("Storm Breaker", "Hammer", 3, 10);
            Items item2 = new Items("Shield", "Defence", 0, 5);
            Items item3 = new Items("Poison Potion", "Attack", 2, 1);

            //assign the characters with the items
            character1.addItem(item1);
            character2.addItem(item2);
            character3.addItem(item3);

            //save the characters in the repo
            characterRepository.save(character1);
            characterRepository.save(character2);
            characterRepository.save(character3);

            System.out.println("Initial characters and items saved successfully!");
        };
    }
}


