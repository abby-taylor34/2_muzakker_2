## Backend Work

## Developers
Hello! Our backend developers are Abby Taylor and Anna Hlusak, and we are both juniors and students here at Iowa State University! We both have a interest in data formatting, and thus is why we decided that Backend would be best for us!

## What You Will Find
In this folder, you will find our mimicry_backend package that contains all code for User, Lobbies, Beastiary, and Monster implementations/controllers. Our current work is up-to-date as of 10/09/2025 in conjunction with our upcoming Demo_2 for COMS 3090: Software Development Practices. The README contains all link implementations for our UserController, LobbiesController, and BeastiaryController. 

## UserContoller Links and Implementations 
POST Functions: 

    addUser() is a function used for posting a User to the H2 or server SQL database based on a JSON object that looks like below: 

    {
        "username" : "example"
        "email" : "example@example.com"
        "password" : "123" 
    }

    