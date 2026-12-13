package src.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import src.model.Fish;
import src.model.FishingRod;
import src.model.Location;
import src.model.Player;
import src.model.Rarity;

public class FishingEngine {
    private Random random;

    public FishingEngine() {
        this.random = new Random();
    }

    public FishingEngine(Random random) {
        if (random != null) {
            this.random = random;
        } else {
            this.random = new Random();
        }
    }

    // Main fishing method: catches a fish at the player's current location using their equipped rod,
    // then inserts the caught fish into player's inventory sorted by goldValue descending.
    public Fish catchFish(Player player, List<Fish> availableFish) {
        if (player == null || availableFish == null || availableFish.isEmpty()) {
            return null;
        }

        String locationName = player.getCurrentLocationName();
        FishingRod rod = player.getEquippedRod();

        Fish caughtFish = generateCatch(locationName, rod, availableFish);
        if (caughtFish != null) {
            insertFishSorted(player.getInventory(), caughtFish);
        }

        return caughtFish;
    }

    // Overload accepting a Location object, FishingRod, and available fish list directly
    public Fish catchFish(Location location, FishingRod rod, List<Fish> availableFish) {
        if (location == null) {
            return null;
        }
        return generateCatch(location.getName(), rod, availableFish);
    }

    // Generates a caught Fish for a given location name, rod, and list of available fish species
    private Fish generateCatch(String locationName, FishingRod rod, List<Fish> availableFish) {
        if (locationName == null || availableFish == null || availableFish.isEmpty()) {
            return null;
        }

        // Step 1: Collect all fish species available in the player's current location
        List<Fish> locationFish = getFishByLocation(locationName, availableFish);
        if (locationFish.isEmpty()) {
            return null;
        }

        // Step 2: Roll a rarity based on the equipped rod's luckBonus
        Rarity rolledRarity = rollRarity(rod);

        // Step 3: Find species at this location matching the rolled rarity
        List<Fish> matchingFish = new ArrayList<Fish>();
        for (int i = 0; i < locationFish.size(); i++) {
            Fish species = locationFish.get(i);
            if (species.getRarity() == rolledRarity) {
                matchingFish.add(species);
            }
        }

        // Fallback: if this location has no fish of the rolled rarity, pick from all fish at this location
        if (matchingFish.isEmpty()) {
            matchingFish = locationFish;
        }

        // Step 4: Randomly choose one species from the matching list
        int randomIndex = random.nextInt(matchingFish.size());
        Fish chosenSpecies = matchingFish.get(randomIndex);

        // Step 5: Generate random fish weight (scaled by rod weightMultiplier) and gold value
        double caughtWeight = generateWeight(chosenSpecies, rod);
        int goldValue = calculateGoldValue(chosenSpecies, caughtWeight);

        // Step 6: Create and return the caught Fish instance
        return new Fish(
                chosenSpecies.getName(),
                chosenSpecies.getRarity(),
                caughtWeight,
                goldValue,
                chosenSpecies.getLocationName()
        );
    }

    // Filters the full fish species list to only fish found at the given location
    public List<Fish> getFishByLocation(String locationName, List<Fish> availableFish) {
        List<Fish> result = new ArrayList<Fish>();
        if (locationName == null || availableFish == null) {
            return result;
        }

        for (int i = 0; i < availableFish.size(); i++) {
            Fish fish = availableFish.get(i);
            if (fish != null && fish.getLocationName() != null
                    && fish.getLocationName().equalsIgnoreCase(locationName.trim())) {
                result.add(fish);
            }
        }

        return result;
    }

    // Rolls a Rarity using java.util.Random.
    // Base chances from Rarity enum: Common 60%, Uncommon 25%, Rare 12%, Legendary 3%.
    // Higher rod luckBonus shifts probability away from Common toward rarer fish.
    public Rarity rollRarity(FishingRod rod) {
        double luckBonus = 0.0;
        if (rod != null) {
            luckBonus = rod.getLuckBonus();
        }

        // Keep luckBonus in a safe range so probabilities stay valid
        if (luckBonus < 0.0) {
            luckBonus = 0.0;
        } else if (luckBonus > 50.0) {
            luckBonus = 50.0;
        }

        double legendaryChance = Rarity.LEGENDARY.getDropWeight() + (luckBonus * 0.3);
        double rareChance = Rarity.RARE.getDropWeight() + (luckBonus * 0.5);
        double uncommonChance = Rarity.UNCOMMON.getDropWeight() + (luckBonus * 0.2);

        // Roll a random number between 0.0 (inclusive) and 100.0 (exclusive)
        double roll = random.nextDouble() * 100.0;

        if (roll < legendaryChance) {
            return Rarity.LEGENDARY;
        } else if (roll < legendaryChance + rareChance) {
            return Rarity.RARE;
        } else if (roll < legendaryChance + rareChance + uncommonChance) {
            return Rarity.UNCOMMON;
        } else {
            return Rarity.COMMON;
        }
    }

    // Generates a random weight between the species minWeight and maxWeight,
    // scaled by the rod's weightMultiplier and rounded to 2 decimal places.
    public double generateWeight(Fish species, FishingRod rod) {
        double minWeight = species.getMinWeight();
        double maxWeight = species.getMaxWeight();

        double weightMultiplier = 1.0;
        if (rod != null && rod.getWeightMultiplier() > 0.0) {
            weightMultiplier = rod.getWeightMultiplier();
        }

        double baseWeight = minWeight + (random.nextDouble() * (maxWeight - minWeight));
        double finalWeight = baseWeight * weightMultiplier;

        // Round to 2 decimal places
        finalWeight = Math.round(finalWeight * 100.0) / 100.0;
        if (finalWeight <= 0.0) {
            finalWeight = 0.01;
        }

        return finalWeight;
    }

    // Calculates goldValue based on the species baseGold and how heavy the caught fish is
    // compared to the average weight of that species.
    public int calculateGoldValue(Fish species, double caughtWeight) {
        double averageWeight = (species.getMinWeight() + species.getMaxWeight()) / 2.0;

        double weightRatio = 1.0;
        if (averageWeight > 0.0) {
            weightRatio = caughtWeight / averageWeight;
        }

        int goldValue = (int) Math.round(species.getBaseGold() * weightRatio);
        if (goldValue < 1) {
            goldValue = 1;
        }

        return goldValue;
    }

    // Inserts a newly caught fish into the player's inventory while keeping it sorted
    // by goldValue in descending order using manual Insertion Sort (duplicates are kept).
    public void insertFishSorted(List<Fish> inventory, Fish newFish) {
        if (inventory == null || newFish == null) {
            return;
        }

        inventory.add(newFish);
        sortInventoryByGoldDescending(inventory);
    }

    // Manual Insertion Sort (descending by goldValue, keeping duplicate values)
    public void sortInventoryByGoldDescending(List<Fish> inventory) {
        if (inventory == null || inventory.size() <= 1) {
            return;
        }

        for (int i = 1; i < inventory.size(); i++) {
            Fish currentFish = inventory.get(i);
            int j = i - 1;

            // Move fish with smaller goldValue one position to the right
            while (j >= 0 && inventory.get(j).getGoldValue() < currentFish.getGoldValue()) {
                inventory.set(j + 1, inventory.get(j));
                j = j - 1;
            }

            inventory.set(j + 1, currentFish);
        }
    }
}
