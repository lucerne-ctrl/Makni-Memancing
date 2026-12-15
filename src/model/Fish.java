package src.model;

/**
 * Merepresentasikan data ikan di dalam game "Makni Memancing".
 * Kelas ini digunakan untuk dua peran:
 * 1. Templat spesies ikan yang dimuat dari berkas resources/fish.txt (memiliki minWeight, maxWeight, baseGold).
 * 2. Ikan hasil tangkapan di inventaris pemain (memiliki id urutan tangkap, weight aktual, dan goldValue aktual).
 */
public class Fish {
    // ID unik berurutan (auto-increment) yang mencatat urutan tangkap ikan (Catch Order)
    private int id;
    private String name;
    private Rarity rarity;
    private double weight;
    private int goldValue;
    private String locationName;

    // Atribut templat spesies ikan (dimuat dari berkas resources/fish.txt)
    private double minWeight;
    private double maxWeight;
    private int baseGold;

    /**
     * Konstruktor untuk ikan hasil tangkapan yang disimpan di inventaris pemain atau berkas save.
     */
    public Fish(String name, Rarity rarity, double weight, int goldValue, String locationName) {
        this.name = name;
        this.rarity = rarity;
        this.weight = weight;
        this.goldValue = goldValue;
        this.locationName = locationName;
        this.minWeight = weight;
        this.maxWeight = weight;
        this.baseGold = goldValue;
    }

    /**
     * Konstruktor untuk definisi spesies ikan yang dimuat dari resources/fish.txt.
     */
    public Fish(String locationName, String name, Rarity rarity, double minWeight, double maxWeight, int baseGold) {
        this.locationName = locationName;
        this.name = name;
        this.rarity = rarity;
        this.minWeight = minWeight;
        this.maxWeight = maxWeight;
        this.baseGold = baseGold;
        this.weight = minWeight;
        this.goldValue = baseGold;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public double getWeight() {
        return weight;
    }

    public int getGoldValue() {
        return goldValue;
    }

    public String getLocationName() {
        return locationName;
    }

    public double getMinWeight() {
        return minWeight;
    }

    public double getMaxWeight() {
        return maxWeight;
    }

    public int getBaseGold() {
        return baseGold;
    }

    @Override
    public String toString() {
        return name + " [" + rarity.getDisplayName() + "] - "
                + String.format("%.2f", weight) + " kg - "
                + goldValue + " Gold (" + locationName + ")";
    }
}
