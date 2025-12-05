## Backend Work

## Developers
Hello! Our backend developers are Abby Taylor and Anna Hlusak, and we are both juniors and students here at Iowa State University! We both have a interest in data formatting, and thus is why we decided that Backend would be best for us!

## What You Will Find
In this folder, you will find our mimicry_backend package that contains all code for User, Lobbies, Beastiary, and Monster implementations/controllers. Our current work is up-to-date as of 10/09/2025 in conjunction with our upcoming Demo_2 for COMS 3090: Software Development Practices. The README contains all link implementations for our UserController, LobbiesController, and BeastiaryController. 

For our server, the name is http://coms-3090-035.class.las.iastate.edu:8080/__" which can be used for implementation of SQL databse on our server.

If you want to see our API Documentation via the Springboot Swagger UI, this is the link for it: http://coms-3090-035.class.las.iastate.edu:8080/swagger-ui/index.html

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

GET Functions: 

    getAllUsers() is a function which returns an entire List of all User objects within the repository. 
    This function can be found via using "http://localhost:8080/user"

    getUserById() is a function for getting a specific User by their specific Id object. 
    This function can be found via using "http://localhost:8080/user/{id}"

    getUserByUsername() is a function for getting a specific User by their unique username. This implementation is used for more Frontend development. 
    This function can be found via using "http://localhost:8080/user/byUser/{username}"

DELETE Functions: 

    deleteUserById() is a function which deletes a specific User by their unqiue Id. 
    This function can be found via using "http://localhost:8080/user/{id}"

    deleteAllUsers() is a function used for a mass User database wipe. This function is only used for testing and can be used in the future in case of a server restart. 
    This function can be found via using "http://localhost:8080/user/nasswipe"

## Lobbies Controller and Implementations 
POST Functions: 

    createLobby() is a function used to create a random Lobbies object with a unique Id and code. It is public by standard and can be edited to private later. 
    This function can be found using "http://localhost:8080/lobbies"

    createPrivateLobbu() is a function used to create a random Lobbies object with a unique Id and code. It is privata by standard with a boolean and can be edited to public later. 
    This function can be found using "http://localhost:8080/lobbies/private/{ownerId}"

    joinLobby() is a function used to gives the User a gateway to connect to a specific lobby by it's unqiue code. 
    This function can be found using "http://localhost:8080/lobbies/join/{lobbyCode}"

    leaveLobby() is a function used to give the User a gateway to leave a specific lobby they are apart of by the unique code. 
    This function can be found using "http://localhost:8080/lobbies/leave/{lobbyCode}"

PUT Functions: 

    makePrivate() is a function used to make a public lobby into a private one. This makes the boolean true. 
    This function can be found using "http://localhost:8080/lobbies/{id}/makePrivate"

    makePublic() is a function used to make a private lobby into a public one. This makes the boolean false. 
    This function can be found using "http://localhost:8080/lobbies/{id}/makePublic"

GET Functions: 

    getAllLobbies() is a function used to get a list of all Lobbies in the repository regardless of it's public or private status. 
    This function can be found using "http://localhost:8080/lobbies"

    getPrivateRoomsByOwner() is a function used to get a list of all Lobbies in the repository that are private and owned by a specific ownerId.
    This function can be found using "http://localhost:8080/lobbies/private/{ownerId}"

    getLobbies() is a function used to get a Lobbies object based on it's specific lobbyCode regardless of it's a private or public Lobbies object. 
    This function can be found using "http://localhost:8080/lobbies/{lobbyCode}"

    getPrivateRooms() is a function used to get a all Lobbies that are labeled as private in the repository. 
    This function can be found using "http://localhost:8080/lobbies/private"

DELETE Functions: 

    deletePublicLobby() is a function used to delete a specific public Lobbies object in the repository. 
    This function can be found using "http://localhost:8080/lobbies/public/{id}"

    deletePrivateLobby() is a function used to delete a specific private Lobbies object in the repository. 
    This function can be found using "http://localhost:8080/lobbies/private/{id}/{ownerId}"

    deleteAllLobbies() is a function used to delete all Lobbies in the repository. This is used for testing purposes only. 
    This function can be found using "http://localhost:8080/lobbies/masswipe"

## Beastiary Controller and Implementations 
POST Functions: 

    discoverMonster() is a function used when a player encounters a Monster so they can see which Monsters they have encountered and fought in their Beastiary. 
    This function can be found using "http://localhost:8080/beastiary/player/{playerId}/discover/{monsterId}"

PUT Functions: 

    incrementKillCount() is a function used when a player kills a certain Monster so they can see which Monsters they have encountered and killed in their Beastiary.
    This function can be found using "http://localhost:8080/beastiary/player/{playerId}/kill/{monsterId}

GET Functions: 

    getBeastiary() is a function used to get the specific playerId's Beastiary book with all their information in it. 
    This function can be found using "http://localhost:8080/beastiary/player/{playerId}"

DELETE Functions: 

    eraseAll() is a function used to erase all kill counters and discoveries for a specifc players Beastiary.
    This function can be found using "http://localhost:8080/beastiary/player/{playerId}/erase-all"

    eraseSpecific() is a function used to reset a specic class of kill count and discovery. 
    This function can be found using "http://localhost:8080/beastiary/player/{playerId}/erase-specific/{monsterId}"
