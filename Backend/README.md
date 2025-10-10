## Backend Work

## Developers
Hello! Our backend developers are Abby Taylor and Anna Hlusak, and we are both juniors and students here at Iowa State University! We both have a interest in data formatting, and thus is why we decided that Backend would be best for us!

## What You Will Find
In this folder, you will find our mimicry_backend package that contains all code for User, Lobbies, Beastiary, and Monster implementations/controllers. Our current work is up-to-date as of 10/09/2025 in conjunction with our upcoming Demo_2 for COMS 3090: Software Development Practices. The README contains all link implementations for our UserController, LobbiesController, and BeastiaryController. 

For our server, the name is http://coms-3090-035.class.las.iastate.edu:8080/__" which can be used for implementation of SQL databse on our server.

## UserContoller Links and Implementations 
POST Functions: 

    addUser() is a function used for posting a User to the H2 or server SQL database based on a JSON object that looks like below: 
        {
            "username" : "example",
            "email" : "example@example.com",
            "password" : "123"
        }
    This function can be found via using "http://localhost:8080/user"


PUT Functions: 

    updateUser() is a function used for updating a specific user by their Id object. You edit a similar JSON object to a POST function. 
    This function can be found via using "http://localhost:8080/user/{id}"

    isAdmin() is a function used to update the given user by Id to an admin status. We use a boolean object to signify if they are a admin or not. 
    This function can be found via using "http://localhost:8080/user/{id}/isAdmin"

    isNotAdmin() is a function used to update the given user to NOT be of admin status. This signifies the boolean object to be false. 
    This function can be found via using "http://localhost:8080/user/{id}/isNotAdmin"


