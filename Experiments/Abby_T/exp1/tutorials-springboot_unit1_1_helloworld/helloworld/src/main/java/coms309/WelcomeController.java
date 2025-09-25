package coms309;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

/*
@author Abby Taylor
@date 9/7/2025 (last edited)

This is the controller for my experiment 1 run. In this WelcomeController, you will find different applications
for the first simple Hello and welcome to COMS 309 function which include your name being added and the current
date being added as well.

In the Mimicry Controller, you will find a welcome page, instructions page, and a randomly generated
encounter page for combat and other situations that may arise during your time at Mimicry!
 */
@RestController
class WelcomeController {

    /*
    some simple commands for this project:
    - mvn clean install/package (1)
    - java -jar helloworld-1.0.0.jar
    - or mvn springboot:run (2)

    run the application through the Application file

    if encounter errors based on the port being open, make sure the application is
    stopped and then if it still doesn't work, use the following lines in the
    actual OS terminal:
    - lsof -i:8080
    - kill -9 PID (PID is displayed right after "java" in the output ran by the lsof function)
     */

    /*
    when the page is opened (http://localhost:8080/hello), "Hello and welcome to COMS 309"
    should be displayed
    */
    @GetMapping("/hello") //http://localhost:8080/hello
    public String welcome() {
        //standard return concept
        return "Hello and welcome to COMS 309";
    }

    /*
    when the page is opened (http://localhost:8080/_name_), "Hello and welcome to
    COMS 309: _name_" should be displayed
     */
    @GetMapping("/{name}") //http://localhost:8080/name
    public String welcome(@PathVariable String name) {
        //use the name param to return the concept
        return "Hello and welcome to COMS 309: " + name;
    }

    /*
    when the page is opened (http://localhost:8080/data/_name_), "Hello and welcome
    to COMS 309, _name_. Today's date in _date_" should be displayed
     */
    @GetMapping("/date/{name}") //http://localhost:8080/date/name
    public String date (@PathVariable String name){
        //find the current date
        LocalDate today = LocalDate.now();
        //return the concept
        return "Hello and welcome to COMS 309, " + name + ". Today's date is: " + today;
    }

}

/*
In this controller, we introduce the baseline groundwork for some admin parts of Mimicry.
We see a start screen that tells you what can be accomplished in this controller, a encounter screen
where it randomly generates an encounter, and a instructions screen that can be personalized with a name
of the player.
 */
@RestController
@RequestMapping("/mimicry") //http://localhost:8080/mimicry/____
class MimicryController {

    /*
    Start screen where it says hello and welcome and tells you what can lie ahead if you so
    choose it!
     */
    @GetMapping("/start")
    public String start() { //http://localhost:8080/mimicry/start
        return "Hello and welcome to Mimicry! From here, you can start your journey by finding the instructions " +
                "or picking a random encounter!";
    }

    /*
    Randomly generates an encounter from an array of handpicked encounter Strings.
     */
    @GetMapping("/encounter")
    public String encounter(){ //http://localhost:8080/mimicry/encounter
        //new String[] encounters for the random encounter
        String[] encounters = new String[5];
        //each handpicked for the array
        encounters[0] = "You have opened a chest!";
        encounters[1] = "Time for a battle...";
        encounters[2] = "You picked up a coin!";
        encounters[3] = "Sword added to inventory";
        encounters[4] = "Cannot open yet; level 10 needed";
        //new Random generator
        Random rand = new Random();
        //encounterNum is going to be the array address to be picked
        int encounterNum = rand.nextInt(4);
        //new String using the encounters and the encounterNum
        String newEncounter = encounters[encounterNum];
        //return String newEncounter
        return newEncounter;
    }

    /*
    Generates the instructions with a personal touch of your name!
     */
    @GetMapping("/instructions/{name}")
    public String instructions(@PathVariable String name){ //http://localhost:8080/mimicry/instructions/_name_
        return "Hello " + name + " and welcome to Mimicry! We here at Mimicry are so glad " +
                "you have came! Your adventure starts soon, but before hand, we must help " +
                "get you prepared for the journey ahead! Some basic rules are necessary for you" +
                " to have the grandest time. First, we ask that you remain respectful to all" +
                " you are playing with! It is a classic PvP after all! Second, there are bounds for the map." +
                " Going beyond them is not possible. Third, and final, have some fun! Now get out there "
                + name + " and have some fun!";
    }
}
