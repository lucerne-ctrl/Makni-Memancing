package src;

import java.util.ArrayList;
import java.util.List;

import src.graph.TravelManager;
import src.graph.WorldMap;
import src.model.Fish;
import src.model.Location;
import src.model.Player;
import src.service.FishingEngine;
import src.service.ShopService;
import src.storage.SaveManager;
import src.ui.GameUI;
import src.ui.InputHelper;

public class Main {

    private static final String LOCATION_FILE_PATH = "resources/location.txt";
    private static final String FISH_FILE_PATH = "resources/fish.txt";
    private static final String SAVE_FILE_PATH = "data/save.txt";

    public static void main(String[] args) {
        // Initialize UI, input helper, and core game services
        GameUI gameUI = new GameUI();
        InputHelper inputHelper = new InputHelper();
        SaveManager saveManager = new SaveManager();
        FishingEngine fishingEngine = new FishingEngine();
        ShopService shopService = new ShopService();

        // Initialize WorldMap from resources/location.txt
        WorldMap worldMap = new WorldMap();
        worldMap.loadFromFile(LOCATION_FILE_PATH);
        TravelManager travelManager = new TravelManager(worldMap);

        // Load available fish species from resources/fish.txt
        List<Fish> availableFish = saveManager.loadFishSpecies(FISH_FILE_PATH);

        // Show welcome banner
        gameUI.displayWelcomeBanner();

        // Load existing Player from SaveManager, or create a new Player
        Player player = saveManager.loadPlayer(SAVE_FILE_PATH);
        if (player != null) {
            System.out.println("Welcome back, " + player.getName() + "! Your saved game has been loaded.");
            fishingEngine.sortInventoryByGoldDescending(player.getInventory());
        } else {
            System.out.println("No saved game found. Let's start a new Makni Memancing game!");
            String playerName = readValidPlayerName(inputHelper);
            player = new Player(playerName);

            // Make sure starting location exists on the loaded map
            Location startLocation = worldMap.getLocationByName(player.getCurrentLocationName());
            if (startLocation == null && worldMap.getLocationByIndex(0) != null) {
                player.setCurrentLocation(worldMap.getLocationByIndex(0));
            }

            System.out.println("Welcome, " + player.getName() + "! You start your journey in "
                    + player.getCurrentLocationName() + ".");
        }

        // Main game loop
        boolean isRunning = true;
        while (isRunning) {
            gameUI.displayPlayerStatus(player);
            gameUI.displayMainMenu();

            int choice = inputHelper.readInt("Choose an option (1-5): ", 1, 5);

            switch (choice) {
                case 1:
                    // Fish at the player's current location
                    Fish caughtFish = fishingEngine.catchFish(player, availableFish);
                    gameUI.displayCatchResult(caughtFish);
                    break;

                case 2:
                    // View player's fish inventory
                    gameUI.displayInventory(player.getInventory());
                    break;

                case 3:
                    // Open shop menu (sell fish or upgrade rod)
                    handleShopMenu(player, shopService, gameUI, inputHelper);
                    break;

                case 4:
                    // Open travel menu (travel to reachable islands)
                    handleTravelMenu(player, worldMap, travelManager, gameUI, inputHelper);
                    break;

                case 5:
                    // Save player progress and exit
                    boolean saved = saveManager.savePlayer(player, SAVE_FILE_PATH);
                    if (saved) {
                        System.out.println("Game progress saved successfully to " + SAVE_FILE_PATH + ".");
                    } else {
                        System.out.println("Warning: Could not save game progress.");
                    }
                    gameUI.displaySessionSummary(player);
                    isRunning = false;
                    break;

                default:
                    System.out.println("Invalid menu choice. Please try again.");
                    break;
            }
        }

        inputHelper.close();
    }

    // Reads a player name without commas so CSV save data stays valid
    private static String readValidPlayerName(InputHelper inputHelper) {
        while (true) {
            String name = inputHelper.readString("Enter your angler name: ");
            if (name.contains(",")) {
                System.out.println("Name cannot contain commas (,). Please try again.");
            } else {
                return name;
            }
        }
    }

    // Handles the Shop sub-menu loop
    private static void handleShopMenu(Player player, ShopService shopService,
            GameUI gameUI, InputHelper inputHelper) {
        boolean inShop = true;
        while (inShop) {
            gameUI.displayShopMenu(player, shopService);
            int shopChoice = inputHelper.readInt("Choose a shop option (0-3): ", 0, 3);

            switch (shopChoice) {
                case 1:
                    List<Fish> inventory = player.getInventory();
                    if (inventory.isEmpty()) {
                        System.out.println("Your inventory is empty. Nothing to sell.");
                    } else {
                        gameUI.displayInventory(inventory);
                        int fishChoice = inputHelper.readInt(
                                "Enter fish number to sell (0 to cancel): ", 0, inventory.size());
                        if (fishChoice > 0) {
                            shopService.sellFish(player, fishChoice - 1);
                        }
                    }
                    break;

                case 2:
                    shopService.sellAllFish(player);
                    break;

                case 3:
                    shopService.upgradeRod(player);
                    break;

                case 0:
                    inShop = false;
                    break;

                default:
                    System.out.println("Invalid shop option.");
                    break;
            }
        }
    }

    // Handles the Travel sub-menu
    private static void handleTravelMenu(Player player, WorldMap worldMap, TravelManager travelManager,
            GameUI gameUI, InputHelper inputHelper) {
        Location currentLocation = worldMap.getLocationByName(player.getCurrentLocationName());
        if (currentLocation == null) {
            System.out.println("Error: Current location was not found on the map.");
            return;
        }

        List<Location> reachable = worldMap.getReachableLocations(currentLocation);
        List<Location> destinations = new ArrayList<Location>();

        // Collect all reachable islands except the player's current location
        for (int i = 0; i < reachable.size(); i++) {
            Location loc = reachable.get(i);
            if (!loc.equals(currentLocation)) {
                destinations.add(loc);
            }
        }

        if (destinations.isEmpty()) {
            System.out.println("There are no other islands reachable from " + currentLocation.getName() + ".");
            return;
        }

        gameUI.displayTravelMenu(currentLocation, destinations, worldMap, travelManager);
        int travelChoice = inputHelper.readInt(
                "Choose a destination (0 to cancel): ", 0, destinations.size());

        if (travelChoice > 0) {
            Location selectedDestination = destinations.get(travelChoice - 1);
            travelManager.travel(player, selectedDestination);
        }
    }
}
