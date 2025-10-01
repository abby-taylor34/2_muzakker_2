package User;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Contains the main class for the User table implementation and run.
 */
@SpringBootApplication
public class UserTableApplication {
    //produces the table to connect and be able to be manipulated
	public static void main(String[] args) {
		SpringApplication.run(UserTableApplication.class, args);
	}

}
