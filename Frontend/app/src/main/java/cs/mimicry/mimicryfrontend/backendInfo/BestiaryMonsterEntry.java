package cs.mimicry.mimicryfrontend.backendInfo;

public class BestiaryMonsterEntry {
    final private long id;
    final private String name;
    final private String description;
    final private String item;
    final private String beastImgPath;
    final private String itemImgPath;
    final private boolean discovered;
    final private int killCount;

    public BestiaryMonsterEntry(long id, String name, String description, String item, String beastImgPath, String itemImgPath, boolean discovered, int killCount) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.item = item;
        this.beastImgPath = beastImgPath;
        this.itemImgPath = itemImgPath;
        this.discovered = discovered;
        this.killCount = killCount;
    }

    public long getId() {return id;}
    public String getName() {return name;}
    public String getDescription() {return description;}
    public String getItem() {return item;}
    public String getBeastImgPath() {return beastImgPath;}
    public String getItemImgPath() {return itemImgPath;}
    public boolean getDiscovered() {return discovered;}
    public int getKillCount() {return killCount;}
}
