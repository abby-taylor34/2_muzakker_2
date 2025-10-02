package Lobbies;


import jakarta.persistence.*;

@Entity
@Table(name = "lobbies")
public class Lobbies {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int playerCount;

    private int lobbyCode;


}
