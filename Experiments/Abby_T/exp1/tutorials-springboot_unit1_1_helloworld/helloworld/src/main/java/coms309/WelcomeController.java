package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;

/*
@author Abby Taylor
@date 9/7/2025 (last edited)

This is the controller for my experiment 1 run. In this controller, you'll find three different
applications all pertaining to different forms of http://localhost:8080/param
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
