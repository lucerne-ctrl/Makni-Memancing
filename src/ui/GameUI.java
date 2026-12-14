package src.ui;

import java.io.IOException;
import java.util.List;

import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;

import src.graph.TravelManager;
import src.graph.WorldMap;
import src.model.Fish;
import src.model.FishingRod;
import src.model.Location;
import src.model.Player;
import src.model.Rarity;
import src.service.ShopService;
import src.storage.SaveManager;

public class GameUI {

    // Clears both the visible terminal screen and scrollback history using ANSI escape codes.
    public static void clearScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    // Displays the game title banner at startup
    public void displayWelcomeBanner() {
        System.out.println("============================================================");
        System.out.println("                      MAKNI MEMANCING                       ");
        System.out.println("       Cast your line, explore islands, earn gold!          ");
        System.out.println("============================================================");
    }

    // Displays the Save Slot selection screen (Slots 1 to 3, Delete option, Exit
    // option)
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

    // Plays an interactive 2-phase fishing animation using JLine raw mode.
    // Reeling difficulty and bite hint scale with the caught fish's Rarity.
    public static void playFishingAnimation(Rarity rarity) {
        Terminal terminal = InputHelper.getTerminal();
        if (terminal == null) {
            return;
        }

        // Set reeling speed and bite hint based on fish rarity
        int passiveGain = 5;
        int spaceBoost = 25;
        String biteMessage = "A light tug! Press [SPACE] to reel it in!";

        if (rarity != null) {
            switch (rarity) {
                case COMMON:
                    passiveGain = 5;
                    spaceBoost = 25;
                    biteMessage = "A light tug! Press [SPACE] to reel it in!";
                    break;
                case UNCOMMON:
                    passiveGain = 4;
                    spaceBoost = 18;
                    biteMessage = "Something bit! Press [SPACE] to reel it in!";
                    break;
                case RARE:
                    passiveGain = 3;
                    spaceBoost = 12;
                    biteMessage = "A strong pull! Mash [SPACE] to reel it in!";
                    break;
                case LEGENDARY:
                default:
                    passiveGain = 1;
                    spaceBoost = 6;
                    biteMessage = "MASSIVE BITE! THE LINE IS STRAINING — MASH [SPACE]!";
                    break;
            }
        }

        String[] waveFrames = {
                "~ ~ ~ [o] ~ ~ ~ Waiting for a bite .    ",
                " ~ ~ ~ [o] ~ ~ ~ Waiting for a bite ..  ",
                "~ ~ ~ [o] ~ ~ ~ Waiting for a bite ...  ",
                " ~ ~ ~ [o] ~ ~ ~ Waiting for a bite ....",
                "~ ~ ~ [o] ~ ~ ~ Waiting for a bite .    ",
                "~ ~ ~ [!] ~ ~ ~ Something is nibbling!  "
        };

        Attributes originalAttributes = terminal.enterRawMode();
        NonBlockingReader reader = terminal.reader();

        try {
            // Phase 1: Casting the line (~0.6s)
            System.out.print("========================= FISHING ==========================\r\n");
            System.out.print(" Casting your line");
            System.out.flush();
            for (int i = 0; i < 3; i++) {
                Thread.sleep(200);
                System.out.print(".");
                System.out.flush();
                InputHelper.drainJLineBuffer(reader);
            }
            System.out.print(" Splash!\r\n");
            System.out.flush();

            // Phase 1: Waiting for a bite (~2.4s, total Phase 1 ~3.0s)
            for (int i = 0; i < waveFrames.length; i++) {
                System.out.print("\r " + waveFrames[i]);
                System.out.flush();
                Thread.sleep(400);
                InputHelper.drainJLineBuffer(reader);
            }
            System.out.print("\r\n");

            // Discard any early keypresses right before Phase 2 starts
            InputHelper.drainJLineBuffer(reader);

            // Phase 2: Interactive Reeling Progress Bar (Press SPACE)
            System.out.print(" " + biteMessage + "\r\n");
            System.out.flush();

            int progress = 0;
            System.out.print("\r " + buildProgressBar(progress) + "   ");
            System.out.flush();

            while (progress < 100) {
                int key = reader.read(150);

                if (key == ' ') {
                    progress = progress + spaceBoost;
                } else if (key == NonBlockingReader.READ_EXPIRED) {
                    progress = progress + passiveGain;
                } else if (key == NonBlockingReader.EOF) {
                    Thread.sleep(150);
                    progress = progress + passiveGain;
                }

                if (progress > 100) {
                    progress = 100;
                }

                if (progress < 100) {
                    System.out.print("\r " + buildProgressBar(progress) + "   ");
                    System.out.flush();
                }
            }

            System.out.print("\r " + buildProgressBar(100) + " - Caught!\r\n");
            System.out.print("============================================================\r\n");
            System.out.flush();

            // Brief pause and drain leftover Spacebar presses so next prompt is not skipped
            Thread.sleep(600);
            InputHelper.drainJLineBuffer(reader);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            System.out.print("\r\nFishing animation interrupted.\r\n");
            System.out.flush();
        } finally {
            // ALWAYS restore original terminal attributes so normal Scanner input keeps
            // working
            if (originalAttributes != null) {
                terminal.setAttributes(originalAttributes);
            }
        }
    }

    // Builds a 20-character progress bar string for the reeling phase
    private static String buildProgressBar(int progress) {
        int clamped = progress;
        if (clamped < 0) {
            clamped = 0;
        }
        if (clamped > 100) {
            clamped = 100;
        }

        int filledCount = clamped / 5;
        String bar = "";
        for (int i = 0; i < 20; i++) {
            if (i < filledCount) {
                bar = bar + "#";
            } else {
                bar = bar + "-";
            }
        }

        return "Reeling: [" + bar + "] " + clamped + "%";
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
        System.out.println();
        System.out.println("=========================== FISH INVENTORY ===========================");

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

    // Displays reachable islands, shortest distance in meters, and travel fare in
    // gold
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

    // Displays the end-of-session summary table comparing Current Gold vs. Total
    // Gold Earned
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
