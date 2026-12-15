package src.model;

/**
 * Merepresentasikan joran pancing (FishingRod) milik pemain.
 * Atribut joran memengaruhi mekanika memancing (peluang kelangkaan melalui luckBonus
 * dan ukuran ikan melalui weightMultiplier), akses pulau (level), serta biaya upgrade di toko.
 */
public class FishingRod {
    // Nama jenis joran (misalnya: Wooden Rod, Bamboo Rod, Carbon Rod, Golden Rod)
    private String name;
    // Tingkatan level joran (menentukan akses ke pulau tertentu)
    private int level;
    // Bonus keberuntungan untuk meningkatkan peluang mendapatkan ikan langka
    private double luckBonus;
    // Pengali berat ikan yang tertangkap
    private double weightMultiplier;
    // Biaya dalam gold untuk meningkatkan joran ke tingkat berikutnya
    private int upgradeCost;

    /**
     * Membuat objek FishingRod baru dengan seluruh atribut statistiknya.
     */
    public FishingRod(String name, int level, double luckBonus, double weightMultiplier, int upgradeCost) {
        this.name = name;
        this.level = level;
        this.luckBonus = luckBonus;
        this.weightMultiplier = weightMultiplier;
        this.upgradeCost = upgradeCost;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public double getLuckBonus() {
        return luckBonus;
    }

    public double getWeightMultiplier() {
        return weightMultiplier;
    }

    public int getUpgradeCost() {
        return upgradeCost;
    }

    @Override
    public String toString() {
        return name + " (Lv." + level
                + ", Luck +" + luckBonus
                + ", Weight x" + weightMultiplier
                + ", Upgrade: " + upgradeCost + " Gold)";
    }
}
