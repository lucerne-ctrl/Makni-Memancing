package src.model;

// Data joran pancing (level, bonus luck, pengali berat, dan biaya upgrade)
public class FishingRod {
    private String name;
    private int level;
    private double luckBonus;
    private double weightMultiplier;
    private int upgradeCost;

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
