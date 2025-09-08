package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;

@RestController
class WelcomeController {

    @GetMapping("/hello")
    public String welcome() {
        return "Hello and welcome to COMS 309";
    }
    
    @GetMapping("/{name}")
    public String welcome(@PathVariable String name) {
        return "Hello and welcome to COMS 309: " + name;
    }

    @GetMapping("/date/{name}")
    public String date (@PathVariable String name){
        LocalDate today = LocalDate.now();
        return "Hello and welcome to COMS 309, " + name + ". Today's date is: " + today;
    }



}
