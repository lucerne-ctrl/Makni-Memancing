package src.ui;

import java.util.List;

import src.graph.TravelManager;
import src.graph.WorldMap;
import src.model.Fish;
import src.model.FishingRod;
import src.model.Location;
import src.model.Player;
import src.service.ShopService;
import src.storage.SaveManager;

public class GameUI {

    // Clears the terminal screen using ANSI escape codes.
    // Note: If ANSI codes do not render in an older IDE console,
    // you can replace this with a for-loop that prints 50 blank lines.
    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    // Displays the game title banner at startup
    public void displayWelcomeBanner() {
        System.out.println("============================================================");
        System.out.println("                      MAKNI MEMANCING                       ");
        System.out.println("       Cast your line, explore islands, earn gold!          ");
        System.out.println("============================================================");
    }

    // Displays the Save Slot selection screen (Slots 1 to 3, Delete option, Exit option)
    public void displaySaveSlots(SaveManager saveManager) {
        System.out.println();
        System.out.println("======================== SAVE SLOTS ========================");
        for (int slot = 1; slot <= 3; slot++) {
            System.out.println("  " + saveManager.getSlotSummary(slot));
        }
        System.out.println("------------------------------------------------------------");
        System.out.println("  1-3. Choose a save slot (1-3)");
        System.out.println("  4. Delete a Save File");
        System.out.println("  0. Exit");
        System.out.println("============================================================");
    }

    // Displays the player's current status header before each menu prompt
    public void displayPlayerStatus(Player player) {
        FishingRod rod = player.getEquippedRod();
        String rodInfo = "None";
        if (rod != null) {
            rodInfo = rod.getName() + " (Lv." + rod.getLevel() + ")";
        }

        System.out.println();
        System.out.println("------------------------------------------------------------");
        System.out.printf(" Player   : %-20s | Gold : %d Gold%n", player.getName(), player.getCurrentGold());
        System.out.printf(" Location : %-20s | Rod  : %s%n", player.getCurrentLocationName(), rodInfo);
        System.out.println("------------------------------------------------------------");
    }

    // Displays the main game menu
    public void displayMainMenu() {
        System.out.println("Main Menu:");
        System.out.println("  1. Fish");
        System.out.println("  2. Inventory");
        System.out.println("  3. Shop");
        System.out.println("  4. Travel");
        System.out.println("  5. Save & Exit");
        System.out.println("------------------------------------------------------------");
    }

    // Displays the result after casting a fishing line
    public void displayCatchResult(Fish caughtFish) {
        System.out.println();
        if (caughtFish == null) {
            System.out.println("No fish bit your hook at this location.");
            return;
        }

        System.out.println("************************************************************");
        System.out.println(" You caught a fish!");
        System.out.printf("  Fish     : %s%n", caughtFish.getName());
        System.out.printf("  Rarity   : %s%n", caughtFish.getRarity().getDisplayName());
        System.out.printf("  Weight   : %.2f kg%n", caughtFish.getWeight());
        System.out.printf("  Value    : %d Gold%n", caughtFish.getGoldValue());
        System.out.printf("  Location : %s%n", caughtFish.getLocationName());
        System.out.println("************************************************************");
    }

    // Displays the player's fish inventory in a formatted table
    public void displayInventory(List<Fish> inventory) {
        displayInventory(inventory, null);
    }

    // Displays the player's fish inventory with an optional active sort header
    public void displayInventory(List<Fish> inventory, String sortLabel) {
        System.out.println();
        System.out.println("=========================== FISH INVENTORY ===========================");
        if (sortLabel != null) {
            System.out.println(" Sorted by: " + sortLabel);
            System.out.println("----------------------------------------------------------------------");
        }

        if (inventory == null || inventory.isEmpty()) {
            System.out.println(" Your inventory is currently empty. Go catch some fish!");
            System.out.println("======================================================================");
            return;
        }

        System.out.printf("%-4s %-20s %-11s %-10s %-10s %-12s%n",
                "No.", "Fish Name", "Rarity", "Weight", "Value", "Location");
        System.out.println("----------------------------------------------------------------------");

        int totalValue = 0;
        for (int i = 0; i < inventory.size(); i++) {
            Fish fish = inventory.get(i);
            totalValue = totalValue + fish.getGoldValue();
            System.out.printf("%-4d %-20s %-11s %-10s %-10s %-12s%n",
                    (i + 1),
                    fish.getName(),
                    fish.getRarity().getDisplayName(),
                    String.format("%.2f kg", fish.getWeight()),
                    fish.getGoldValue() + " Gold",
                    fish.getLocationName());
        }

        System.out.println("----------------------------------------------------------------------");
        System.out.printf(" Total Fish: %d | Total Inventory Value: %d Gold%n", inventory.size(), totalValue);
        System.out.println("======================================================================");
    }

    // Displays the Inventory action menu with default Catch Order active
    public void displayInventoryMenu() {
        displayInventoryMenu(Player.SORT_CATCH_ORDER);
    }

    // Displays the Inventory sort menu, marking the currently active option
    public void displayInventoryMenu(String currentSortType) {
        System.out.println("Sort Inventory:");
        System.out.println("  1. Catch Order" + getActiveSortTag(Player.SORT_CATCH_ORDER, currentSortType));
        System.out.println("  2. Rarity" + getActiveSortTag(Player.SORT_RARITY, currentSortType));
        System.out.println("  3. Weight" + getActiveSortTag(Player.SORT_WEIGHT, currentSortType));
        System.out.println("  4. Value" + getActiveSortTag(Player.SORT_VALUE, currentSortType));
        System.out.println("  0. Back to Main Menu");
        System.out.println("----------------------------------------------------------------------");
    }

    private String getActiveSortTag(String optionType, String currentSortType) {
        if (optionType.equals(currentSortType)) {
            return " [Active - press again to reverse]";
        }
        return "";
    }

    // Displays the shop menu along with current rod upgrade info
    public void displayShopMenu(Player player, ShopService shopService) {
        FishingRod currentRod = player.getEquippedRod();
        FishingRod nextRod = shopService.getNextRod(currentRod);
        int upgradeCost = shopService.getNextUpgradeCost(player);

        System.out.println();
        System.out.println("=========================== SHOP ===========================");
        System.out.printf(" Current Gold : %d Gold%n", player.getCurrentGold());
        System.out.printf(" Fish in Bag  : %d%n", player.getInventory().size());

        if (currentRod != null) {
            System.out.printf(" Current Rod  : %s (Lv.%d, Luck +%.1f, Weight x%.2f)%n",
                    currentRod.getName(),
                    currentRod.getLevel(),
                    currentRod.getLuckBonus(),
                    currentRod.getWeightMultiplier());
        }

        if (nextRod != null) {
            System.out.printf(" Next Upgrade : %s (Lv.%d, Luck +%.1f, Weight x%.2f) - %d Gold%n",
                    nextRod.getName(),
                    nextRod.getLevel(),
                    nextRod.getLuckBonus(),
                    nextRod.getWeightMultiplier(),
                    upgradeCost);
        } else {
            System.out.println(" Next Upgrade : MAX LEVEL REACHED!");
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("  1. Sell One Fish");
        System.out.println("  2. Sell All Fish");
        System.out.println("  3. Upgrade Fishing Rod");
        System.out.println("  0. Back to Main Menu");
        System.out.println("============================================================");
    }

    // Displays reachable islands, shortest distance in meters, and travel fare in gold
    public void displayTravelMenu(Location currentLocation, List<Location> destinations,
                                  WorldMap worldMap, TravelManager travelManager) {
        System.out.println();
        System.out.println("======================= TRAVEL MENU ========================");
        System.out.println(" Current Location: " + currentLocation.getName());
        System.out.println("------------------------------------------------------------");
        System.out.printf("%-4s %-20s %-16s %-14s%n",
                "No.", "Island", "Distance (m)", "Fare (Gold)");
        System.out.println("------------------------------------------------------------");

        for (int i = 0; i < destinations.size(); i++) {
            Location dest = destinations.get(i);
            int distance = worldMap.findShortestDistance(currentLocation, dest);
            int fare = travelManager.calculateFare(distance);

            System.out.printf("%-4d %-20s %-16s %-14s%n",
                    (i + 1),
                    dest.getName(),
                    distance + " m",
                    fare + " Gold");
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("  0. Back to Main Menu");
        System.out.println("============================================================");
    }

    // Displays the end-of-session summary table comparing Current Gold vs. Total Gold Earned
    public void displaySessionSummary(Player player) {
        FishingRod rod = player.getEquippedRod();
        String rodText = "None";
        if (rod != null) {
            rodText = rod.getName() + " (Lv." + rod.getLevel() + ")";
        }

        System.out.println();
        System.out.println("===================== SESSION SUMMARY ======================");
        System.out.printf(" %-24s : %s%n", "Player Name", player.getName());
        System.out.printf(" %-24s : %s%n", "Final Location", player.getCurrentLocationName());
        System.out.printf(" %-24s : %s%n", "Equipped Rod", rodText);
        System.out.printf(" %-24s : %d%n", "Fish in Inventory", player.getInventory().size());
        System.out.println("------------------------------------------------------------");
        System.out.printf(" %-24s | %-24s%n", "Current Gold", "Total Gold Earned");
        System.out.println("------------------------------------------------------------");
        System.out.printf(" %-24s | %-24s%n",
                player.getCurrentGold() + " Gold",
                player.getTotalGoldEarned() + " Gold");
        System.out.println("============================================================");
        System.out.println(" Thank you for playing Makni Memancing! See you next time!");
    }
}
