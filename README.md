# 2_muzakker_2

## Welcome to Mimicry!

## Description
As a team (2muzakker2), we decided to develop a fun game using Android Studio and IntelliJ simutaneously to bring a fun and unqiue experience to all! This is a 4 player PVP format adventure/combat game involving the mechanics of our custom Java game engine. More to come further in development... 

## Project status
We are currently in development and use for Demo3 for COMS 3090. The current notion for Demo3 is four more main features (Lobby Waiting Room, Game Engine, Map Table and Distribution, and Player Profile and Friends System) and two websockets (one for the Player Profile and Friends, one for the Lobby Waiting Room). 

## Visuals
Coming soon...

## Installation
For this project, we have used Android Studio and IntelliJ as our main development IDEs. mySQL was used in order to keep track of and make sure our database is running/updating on our custom team server. Before pulling the code, please download Android Studio to be able to access the screen emulator. If you are curious about playing with the database and http's seperatley, please download both IntelliJ and Postman. 

## Android Studio Set-Up instructions:

## IntelliJ Set-Up Instructions: 
While using IntelliJ, we have already imported all Maven dependecies within the project. However, we are currently directly connected to our server database and we ask any external developers, whom aren't included in our group and TA, to use a H2 database instead. Below should be the correct implementation to make it a H2 instead of a mySQL, which please just comment out the mySQL related dependcies and copy and paste this one:

    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <version>1.4.200</version>
    </dependency>

Once that dependency is in, you should be able to run "mvn clean install" into the terminal within your IntelliJ project. Make sure you are in the folder CONTAINING the pom.xml file, which is our root folder mimicry_backend. You should see something like this: 

    WARNING: A terminally deprecated method in sun.misc.Unsafe has been called
    WARNING: sun.misc.Unsafe::staticFieldBase has been called by com.google.inject.internal.aop.HiddenClassDefiner (file:/opt/homebrew/Cellar/maven/3.9.11/libexec/lib/guice-5.1.0-classes.jar)
    WARNING: Please consider reporting this to the maintainers of class com.google.inject.internal.aop.HiddenClassDefiner
    WARNING: sun.misc.Unsafe::staticFieldBase will be removed in a future release
    [INFO] Scanning for projects...
    [INFO] 
    [INFO] ---------------< 2_muzakker_2:user-table_implementation >---------------
    [INFO] Building user_table 0.0.1-SNAPSHOT
    [INFO]   from pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO] 
    [INFO] --- clean:3.4.1:clean (default-clean) @ user-table_implementation ---
    [INFO] Deleting /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/target
    [INFO] 
    [INFO] --- resources:3.3.1:resources (default-resources) @ user-table_implementation ---
    [INFO] Copying 1 resource from src/main/resources to target/classes
    [INFO] Copying 0 resource from src/main/resources to target/classes
    [INFO] 
    [INFO] --- compiler:3.14.0:compile (default-compile) @ user-table_implementation ---
    [INFO] Recompiling the module because of changed source code.
    [INFO] Compiling 15 source files with javac [debug parameters release 21] to target/classes
    [INFO] 
    [INFO] --- resources:3.3.1:testResources (default-testResources) @ user-table_implementation ---
    [INFO] skip non existing resourceDirectory /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/src/test/resources
    [INFO] 
    [INFO] --- compiler:3.14.0:testCompile (default-testCompile) @ user-table_implementation ---
    [INFO] No sources to compile
    [INFO] 
    [INFO] --- surefire:3.5.4:test (default-test) @ user-table_implementation ---
    [INFO] No tests to run.
    [INFO] 
    [INFO] --- jar:3.4.2:jar (default-jar) @ user-table_implementation ---
    [INFO] Building jar: /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/target/user-table_implementation-0.0.1-SNAPSHOT.jar
    [INFO] 
    [INFO] --- spring-boot:3.5.6:repackage (repackage) @ user-table_implementation ---
    [INFO] Replacing main artifact /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/target/user-table_implementation-0.0.1-SNAPSHOT.jar with repackaged archive, adding nested dependencies in BOOT-INF/.
    [INFO] The original artifact has been renamed to /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/target/user-table_implementation-0.0.1-SNAPSHOT.jar.original
    [INFO] 
    [INFO] --- install:3.1.4:install (default-install) @ user-table_implementation ---
    [INFO] Installing /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/pom.xml to /Users/abbytaylormac/.m2/repository/2_muzakker_2/user-table_implementation/0.0.1-SNAPSHOT/user-table_implementation-0.0.1-SNAPSHOT.pom
    [INFO] Installing /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/target/user-table_implementation-0.0.1-SNAPSHOT.jar to /Users/abbytaylormac/.m2/repository/2_muzakker_2/user-table_implementation/0.0.1-SNAPSHOT/user-table_implementation-0.0.1-SNAPSHOT.jar
    [INFO] ------------------------------------------------------------------------
    [INFO] BUILD SUCCESS
    [INFO] ------------------------------------------------------------------------
    [INFO] Total time:  1.625 s
    [INFO] Finished at: 2025-10-08T11:48:28-05:00
    [INFO] ------------------------------------------------------------------------

Once that runs and is successful, please run the MimicryMain by right clicking on it and clicking "Run". This should start with the following below: 

    .   ____          _            __ _ _
    /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
    ( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
    \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
    '  |____| .__|_| |_|_| |_\__, | / / / /
    =========|_|==============|___/=/_/_/_/

    :: Spring Boot ::                (v3.5.6)

    2025-10-08T11:50:33.810-05:00  INFO 20864 --- [           main] com.mimicry.MimicryMain                  : Starting MimicryMain using Java 21.0.2 with PID 20864 (/Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend/target/classes started by abbytaylormac in /Users/abbytaylormac/Desktop/git_repos/git_309_repo/2_muzakker_2/Backend/mimicry_backend)
    2025-10-08T11:50:33.827-05:00  INFO 20864 --- [           main] com.mimicry.MimicryMain                  : No active profile set, falling back to 1 default profile: "default"
    2025-10-08T11:50:34.148-05:00  INFO 20864 --- [           main] .s.d.r.c.RepositoryConfigurationDelegate : Bootstrapping Spring Data JPA repositories in DEFAULT mode.
    2025-10-08T11:50:34.168-05:00  INFO 20864 --- [           main] .s.d.r.c.RepositoryConfigurationDelegate : Finished Spring Data repository scanning in 15 ms. Found 4 JPA repository interfaces.
    2025-10-08T11:50:34.485-05:00  INFO 20864 --- [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat initialized with port 8080 (http)
    2025-10-08T11:50:34.491-05:00  INFO 20864 --- [           main] o.apache.catalina.core.StandardService   : Starting service [Tomcat]
    2025-10-08T11:50:34.492-05:00  INFO 20864 --- [           main] o.apache.catalina.core.StandardEngine    : Starting Servlet engine: [Apache Tomcat/10.1.46]
    2025-10-08T11:50:34.509-05:00  INFO 20864 --- [           main] o.a.c.c.C.[Tomcat].[localhost].[/]       : Initializing Spring embedded WebApplicationContext
    2025-10-08T11:50:34.510-05:00  INFO 20864 --- [           main] w.s.c.ServletWebServerApplicationContext : Root WebApplicationContext: initialization completed in 644 ms
    2025-10-08T11:50:34.635-05:00  INFO 20864 --- [           main] o.hibernate.jpa.internal.util.LogHelper  : HHH000204: Processing PersistenceUnitInfo [name: default]
    2025-10-08T11:50:34.660-05:00  INFO 20864 --- [           main] org.hibernate.Version                    : HHH000412: Hibernate ORM core version 6.6.29.Final
    2025-10-08T11:50:34.675-05:00  INFO 20864 --- [           main] o.h.c.internal.RegionFactoryInitiator    : HHH000026: Second-level cache disabled
    2025-10-08T11:50:34.806-05:00  INFO 20864 --- [           main] o.s.o.j.p.SpringPersistenceUnitInfo      : No LoadTimeWeaver setup: ignoring JPA class transformer
    2025-10-08T11:50:34.820-05:00  INFO 20864 --- [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
    2025-10-08T11:50:34.932-05:00  INFO 20864 --- [           main] com.zaxxer.hikari.pool.HikariPool        : HikariPool-1 - Added connection com.mysql.cj.jdbc.ConnectionImpl@2c0dca15
    2025-10-08T11:50:34.933-05:00  INFO 20864 --- [           main] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Start completed.
    2025-10-08T11:50:34.943-05:00  WARN 20864 --- [           main] org.hibernate.orm.deprecation            : HHH90000025: MySQL8Dialect does not need to be specified explicitly using 'hibernate.dialect' (remove the property setting and it will be selected by default)
    2025-10-08T11:50:34.943-05:00  WARN 20864 --- [           main] org.hibernate.orm.deprecation            : HHH90000026: MySQL8Dialect has been deprecated; use org.hibernate.dialect.MySQLDialect instead
    2025-10-08T11:50:34.950-05:00  INFO 20864 --- [           main] org.hibernate.orm.connections.pooling    : HHH10001005: Database info:
        Database JDBC URL [Connecting through datasource 'HikariDataSource (HikariPool-1)']
        Database driver: undefined/unknown
        Database version: 8.0
        Autocommit mode: undefined/unknown
        Isolation level: undefined/unknown
        Minimum pool size: undefined/unknown
        Maximum pool size: undefined/unknown
    2025-10-08T11:50:35.337-05:00  INFO 20864 --- [           main] o.h.e.t.j.p.i.JtaPlatformInitiator       : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
    2025-10-08T11:50:35.411-05:00  INFO 20864 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
    2025-10-08T11:50:35.568-05:00  WARN 20864 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
    2025-10-08T11:50:35.747-05:00  INFO 20864 --- [           main] o.s.b.a.e.web.EndpointLinksResolver      : Exposing 1 endpoint beneath base path '/actuator'
    2025-10-08T11:50:35.786-05:00  INFO 20864 --- [           main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port 8080 (http) with context path '/'
    2025-10-08T11:50:35.798-05:00  INFO 20864 --- [           main] com.mimicry.MimicryMain                  : Started MimicryMain in 2.324 seconds (process running for 2.628)

This means the application is running! Of course some of your lines will be different if using the H2 database like we suggested, but now you are ready to go into Postman. Using Postman is easy! Please use "http://localhost:8080" as your URL in Postman. We will list below in the README what each link will do for you according to our backend code. 

If you recieve a Port:8080 error due to something already running, run these following commands in your local machine terminal: 

    lsof -i:8080
    kill -9 PID (listed in the thing that comes up when running lsof)



## Usage
See Frontend and Backend README's for the information you seek!

## Support
We have four primary developers and one head TA. For backend and frontend, two people are in charge of each.

Backend contacts:

    abbyt34@iastate.edu
    hlusak@iastate.edu

Frontend Contacts:

    cflick@iastate.edu
    huynh05@iastate.edu

## Roadmap
We are currently preparing for Demo2 for COMS 3090. For this demo, we have implemented User, Lobbies, Beastiary, and Monster classes/tables/screens. This creates a signup, login, edit, and delete process for our app. 

For Full Development: 

    We are current in development of all maps for the game as well as finishing/implementing the Game Engine within the server. 

    We are also working towards developing full README's for each aspect of the project tabs (Frontend, Backend, Experiments, and Documents).

For Backend Development: 

    Anna is currently working directly with the Profile, Friends, and Game Engine tables. She is also involved with developing the websocket for the Lobby Waiting Room and designing the Waypoint Critter map.

    Abby is currently developing the first of our Maps based on the Stone Golem mob as well as the Maps table. She is also involved with developing the websocket for the Player Profile and developing the Lobby Waiting Room. 

For Frontend Development: 

    Cole is currently working on and finishing his own Java Game Engine. He will also be involved in the development of the possible Map Discovery Screen and the websocket pertaining to the Lobby Waiting Room. 

    Corbyn is working on pixel art, buttons, and screens as well as development for the Profile screen and the Lobby Waiting room. He is also involved in the websocket for the Player Profile and Friends List. 

## Contributing
We are not currently open to contributions. 

## Authors and acknowledgment
We are incredibly grateful for this opportunity to be able to development an incredible app in tandem with a very useful class! We would love to thank the various professors and TAs that have helped us develop this project so far. -Anna, Abby, Cole, Corbyn

