package src.model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private String name;
    private int currentGold;
    private int totalGoldEarned;
    private String currentLocationName;
    private FishingRod equippedRod;
    private List<Fish> inventory;

    // Constructor for starting a new game
    public Player(String name) {
        this.name = name;
        this.currentGold = 0;
        this.totalGoldEarned = 0;
        this.currentLocationName = "Keputih";
        this.equippedRod = new FishingRod("Wooden Rod", 1, 0.0, 1.0, 100);
        this.inventory = new ArrayList<Fish>();
    }

    // Full constructor (useful when loading saved player data)
    public Player(String name, int currentGold, int totalGoldEarned,
                  String currentLocationName, FishingRod equippedRod, List<Fish> inventory) {
        this.name = name;
        this.currentGold = currentGold;
        this.totalGoldEarned = totalGoldEarned;
        this.currentLocationName = currentLocationName;
        this.equippedRod = equippedRod;
        if (inventory != null) {
            this.inventory = inventory;
        } else {
            this.inventory = new ArrayList<Fish>();
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCurrentGold() {
        return currentGold;
    }

    public void setCurrentGold(int currentGold) {
        this.currentGold = currentGold;
    }

    public int getTotalGoldEarned() {
        return totalGoldEarned;
    }

    public void setTotalGoldEarned(int totalGoldEarned) {
        this.totalGoldEarned = totalGoldEarned;
    }

    public String getCurrentLocationName() {
        return currentLocationName;
    }

    public void setCurrentLocationName(String currentLocationName) {
        this.currentLocationName = currentLocationName;
    }

    // Convenience aliases so TravelManager can use either getCurrentLocation or getCurrentLocationName
    public String getCurrentLocation() {
        return currentLocationName;
    }

    public void setCurrentLocation(String locationName) {
        this.currentLocationName = locationName;
    }

    public void setCurrentLocation(Location location) {
        if (location != null) {
            this.currentLocationName = location.getName();
        }
    }

    public FishingRod getEquippedRod() {
        return equippedRod;
    }

    public void setEquippedRod(FishingRod equippedRod) {
        this.equippedRod = equippedRod;
    }

    public List<Fish> getInventory() {
        return inventory;
    }

    public void setInventory(List<Fish> inventory) {
        if (inventory != null) {
            this.inventory = inventory;
        } else {
            this.inventory = new ArrayList<Fish>();
        }
    }

    // Helper methods
    public void addGold(int amount) {
        if (amount > 0) {
            this.currentGold += amount;
            this.totalGoldEarned += amount;
        }
    }

    public boolean deductGold(int amount) {
        if (amount > 0 && this.currentGold >= amount) {
            this.currentGold -= amount;
            return true;
        }
        return false;
    }

    public void addFish(Fish fish) {
        if (fish != null) {
            this.inventory.add(fish);
        }
    }

    public Fish removeFish(int index) {
        if (index >= 0 && index < this.inventory.size()) {
            return this.inventory.remove(index);
        }
        return null;
    }

    public void clearInventory() {
        this.inventory.clear();
    }

    @Override
    public String toString() {
        return "Player: " + name
                + " | Gold: " + currentGold
                + " (Total Earned: " + totalGoldEarned + ")"
                + " | Location: " + currentLocationName
                + " | Rod: " + equippedRod.getName() + " (Lv." + equippedRod.getLevel() + ")"
                + " | Fish in Bag: " + inventory.size();
    }
}
