package src.model;

/**
 * Enumerasi tingkat kelangkaan (Rarity) ikan dari yang paling umum hingga paling langka.
 * Urutan deklarasi (nilai {@code ordinal()}: COMMON=0, UNCOMMON=1, RARE=2, LEGENDARY=3)
 * digunakan langsung oleh algoritma Insertion Sort untuk mengurutkan inventaris berdasarkan Rarity.
 */
public enum Rarity {
    COMMON("Common", 60),
    UNCOMMON("Uncommon", 25),
    RARE("Rare", 12),
    LEGENDARY("Legendary", 3);

    // Nama tampilan yang ramah dibaca pada antarmuka terminal
    private String displayName;
    // Bobot peluang kemunculan dasar (persentase sebelum ditambah bonus keberuntungan joran)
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
