package cs.mimicry.mimicryfrontend.userInterface.UserProfile.Bestiary;

/**
 * @author Corbyn Huynh
 * This class is mainly used for BestiaryActivity. Represents a particular user's bestiary entry.
 */
public class BestiaryBeastModel {

    final private long beastId; // id of beast
    final private String name; // name of beast
    final private String description; // description of monster
    final private String item; // item of monster
    final private String beastImgPath; // image path for monster
    final private String itemImgPath; // image path for monster's item
    final private boolean discovered; // true if discovered, false if not
    final private int killCount; // player kill count for this particular monster

    /**
     * Constructor for bestiary entry
     * @param id
     * @param name
     * @param description
     * @param item
     * @param beastImgPath
     * @param itemImgPath
     * @param discovered
     * @param killCount
     */
    public BestiaryBeastModel(long id, String name, String description, String item, String beastImgPath, String itemImgPath, boolean discovered, int killCount) {
        this.beastId = id;
        this.name = name;
        this.description = description;
        this.item = item;
        this.beastImgPath = beastImgPath;
        this.itemImgPath = itemImgPath;
        this.discovered = discovered;
        this.killCount = killCount;
    }

    // Getter methods for bestiary entry

    public long getId() {return beastId;}
    public String getName() {return name;}
    public String getDescription() {return description;}
    public String getItem() {return item;}
    public String getBeastImgPath() {return beastImgPath;}
    public String getItemImgPath() {return itemImgPath;}
    public boolean getDiscovered() {return discovered;}
    public int getKillCount() {return killCount;}
}
