package com.mimicry.Maps;

import com.mimicry.Lobbies.ActiveGameStatus;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "maps")
public class Maps {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "map_name", nullable = false)
    private String name;

    @ElementCollection
    @CollectionTable(name = "map_bitmap_codes",
            joinColumns = @JoinColumn(name = "map_id"))
    @Column(name = "code")
    private List<Integer> bitmapCodes = new ArrayList<>();

    //bidirectional relationship if needed for certain entities
    // @OneToMany(mappedBy = "map", cascade = CascadeType.ALL, orphanRemoval = true)
    // private List<YourEntity> entities = new ArrayList<>();

    public Maps() {
    }

    public Maps(String name, List<Integer> bitmapCodes) {
        this.name = name;
        this.bitmapCodes = bitmapCodes != null ? new ArrayList<>(bitmapCodes) : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public List<Integer> getBitmapCodes() {
        return bitmapCodes;
    }
    public void setBitmapCodes(List<Integer> bitmapCodes) {
        this.bitmapCodes = bitmapCodes != null ? new ArrayList<>(bitmapCodes) : new ArrayList<>();
    }

    public void remove(Long gameId) {
    }
}

