## Backend Work

## Developers
Hello! Our backend developers are Abby Taylor and Anna Hlusak, and we are both juniors and students here at Iowa State University! We both have a interest in data formatting, and thus is why we decided that Backend would be best for us!

## What You Will Find
In this folder, you will find our mimicry_backend package that contains all code for our backend development from our Users implementation to our Game WebSocket for the multi-player use! All code is up to date as of 12/10/2025 which is when we had our final demo for COMS 3090: Software Development Practices!

For our server, the name is http://coms-3090-035.class.las.iastate.edu:8080/__" which can be used for implementation of SQL databse on our server.

If you want to see our API Documentation via the Springboot Swagger UI, this is the link for it: http://coms-3090-035.class.las.iastate.edu:8080/swagger-ui/index.html

## Classes, Controllers, and WebSockets
We have a total of 12 classes for all of our Backend implementation! Each is as follows: Beastiary, Friendship, Game, GameParticipants, Lobbies, LobbiesParticipants, LobbyToGame, Maps, Monster, Notifications, Profile, and User. Each is a vital piece of our Backend inner-workings and the following are our WebSockets with each other class having a basic REST endpoint via a controller:
    
    Notifications:
    - A comprehensive raw WebSocket taking in Notification message objects with NotificationTypes
    - Directly connected to Friendship classes to properly implement the Friendship system and Notifications combined to deliver a great Friendship-making experience

    Lobbies:
    - Connects not only the Game to the Lobbies, but also connects a Game specific LobbiesParticipants and a LobbyToGame service!
    - Each Lobby is unique and can be public or private. Each has it's own unique owner and people can join public via a public list of lobbies and private is joined via code only
        - For private lobbies specifically, we rely on outside services to communicate codes between friends such as texting and such as we do not possess a chatbot in this game (yet perhaps)
    
    Game:
    - A extensive and interactive experience between Frontend and Backend implementations!
        - As our GameEngine is custom made in Java but stored in our Frontend, we have to have extensive communication via WebSocket for all of the above
    - Handles everything from Lobbies ready states for all players, their point accumulation during their rounds, standings in a global spec of points and kills, their specific discovery and kills in Beastiary, items, etc.
        - We also have a dynamic coordinate system implemented from Frontend to Backend to communicate and verify multi-player movement, hitboxes, and collisions

## Pipeline Implementation
As per our CI/CD unit for COMS 3090, we implemented a pipeline system where each person has their own CI/CD branch for auto testing and deploy, as well as having an auto-deploy pipeline within our main pushes and pulls for deploying our server with the updated Backend jar. This makes it so the game and Frontend uses can be used all the time via the server URL without having to have a computer open and running!

When a push it to the Backend, three stages run in our pipeline. We see each stage complete something different:
    - mavenbuild: makes sure the jar can build and does not error at any mistakes or polymorphism issues
    - maventest: tests that the mvn clean install and such works such as the build function
    - auto-deploy: auto-deploys the jar to our server

## Testing Implementation
Our testing is meant to be a comprehensive (70% of higher coverage) end-to-end system testing! Both Anna and Abby worked on seperate class tests as follows:

    Anna
    - Profile
    - Beastiary (inherits Monster since they are connected)
    - Lobbies and Games (the Lobbies to Game process of rendering the Game)
    - Friendship
    
    Abby
    - User
    - Lobbies (simple testing for making and testing if they exist and contain the correct information)
    - Notifications (which inherits Friendship due to the relationship)


