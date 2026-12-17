package src.model;

// Tingkat kelangkaan ikan (urutan ordinal: COMMON=0, UNCOMMON=1, RARE=2, LEGENDARY=3)
public enum Rarity {
    COMMON("Common", 60),
    UNCOMMON("Uncommon", 25),
    RARE("Rare", 12),
    LEGENDARY("Legendary", 3);

    private String displayName;
    private int dropWeight;

    Rarity(String displayName, int dropWeight) {
        this.displayName = displayName;
        this.dropWeight = dropWeight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDropWeight() {
        return dropWeight;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
