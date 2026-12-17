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

/**
 * Titik masuk utama (entry point).
 * Mengintegrasikan seluruh modul: graf peta pulau ({@link WorldMap},
 * {@link TravelManager}),
 * mekanika memancing dan toko ({@link FishingEngine}, {@link ShopService}),
 * persistensi
 * 3 slot simpanan dengan auto-save ({@link SaveManager}), serta antarmuka
 * terminal ({@link GameUI}, {@link InputHelper}).
 */
public class Main {

    private static final String LOCATION_FILE_PATH = "resources/location.txt";
    private static final String FISH_FILE_PATH = "resources/fish.txt";

    public static void main(String[] args) {
        // Inisialisasi antarmuka UI, pembantu input, dan seluruh layanan inti permainan
        GameUI gameUI = new GameUI();
        InputHelper inputHelper = new InputHelper();
        SaveManager saveManager = new SaveManager();
        FishingEngine fishingEngine = new FishingEngine();
        ShopService shopService = new ShopService();

        // Bangun graf peta dunia (Adjacency List) dari berkas resources/location.txt
        WorldMap worldMap = new WorldMap();
        worldMap.loadFromFile(LOCATION_FILE_PATH);
        TravelManager travelManager = new TravelManager(worldMap);

        // Muat katalog spesies ikan dari berkas resources/fish.txt
        List<Fish> availableFish = saveManager.loadFishSpecies(FISH_FILE_PATH);

        // Loop menu awal pemilihan Slot Simpanan (1-3: Main, 4: Hapus Simpanan, 0:
        // Keluar)
        Player player = null;
        int selectedSlot = -1;
        String activeSavePath = null;

        while (player == null) {
            GameUI.clearScreen();
            gameUI.displayWelcomeBanner();
            gameUI.displaySaveSlots(saveManager);
            int menuChoice = inputHelper.readInt("Choose an option (0-4): ", 0, 4);

            if (menuChoice == 0) {
                System.out.println("Thank you for playing Makni Memancing! See you next time!");
                inputHelper.close();
                return;
            } else if (menuChoice == 4) {
                handleDeleteSaveSlot(saveManager, inputHelper);
                InputHelper.pressEnterToContinue();
            } else {
                selectedSlot = menuChoice;
                activeSavePath = saveManager.getSlotFilePath(selectedSlot);

                if (saveManager.slotExists(selectedSlot)) {
                    System.out.println("Slot " + selectedSlot + " contains a saved game.");
                    System.out.println("  1. Load Save");
                    System.out.println("  2. Start New Game (Overwrite Slot " + selectedSlot + ")");
                    int slotAction = inputHelper.readInt("Choose an option (1-2): ", 1, 2);

                    if (slotAction == 1) {
                        player = saveManager.loadPlayer(activeSavePath);
                        if (player != null) {
                            System.out.println("Welcome back, " + player.getName()
                                    + "! Your saved game from Slot " + selectedSlot + " has been loaded.");
                        } else {
                            System.out.println("Could not load save data. Starting a new game in Slot "
                                    + selectedSlot + ".");
                            player = createNewPlayer(inputHelper, worldMap);
                            autoSave(saveManager, player, activeSavePath, selectedSlot);
                        }
                    } else {
                        System.out.println("Starting a new game in Slot " + selectedSlot + "...");
                        player = createNewPlayer(inputHelper, worldMap);
                        autoSave(saveManager, player, activeSavePath, selectedSlot);
                    }
                } else {
                    System.out.println("Slot " + selectedSlot
                            + " is empty. Let's start a new Makni Memancing game!");
                    player = createNewPlayer(inputHelper, worldMap);
                    autoSave(saveManager, player, activeSavePath, selectedSlot);
                }

                InputHelper.pressEnterToContinue();
            }
        }

        // Loop utama permainan
        boolean isRunning = true;
        while (isRunning) {
            GameUI.clearScreen();
            gameUI.displayPlayerStatus(player);
            gameUI.displayMainMenu();

            int choice = inputHelper.readInt("Choose an option (1-5): ", 1, 5);

            switch (choice) {
                case 1:
                    // Memancing di lokasi pulau pemain saat ini
                    Fish caughtFish = fishingEngine.catchFish(player, availableFish);
                    gameUI.displayCatchResult(caughtFish);
                    if (caughtFish != null) {
                        autoSave(saveManager, player, activeSavePath, selectedSlot);
                    }
                    InputHelper.pressEnterToContinue();
                    break;

                case 2:
                    // Melihat dan mengurutkan inventaris ikan (Insertion Sort)
                    handleInventoryMenu(player, gameUI, inputHelper,
                            saveManager, activeSavePath, selectedSlot);
                    break;

                case 3:
                    // Membuka menu Toko (jual ikan atau upgrade joran)
                    handleShopMenu(player, shopService, gameUI, inputHelper,
                            saveManager, activeSavePath, selectedSlot);
                    break;

                case 4:
                    // Membuka menu Perjalanan (navigasi pulau menggunakan BFS & Algoritma Dijkstra)
                    handleTravelMenu(player, worldMap, travelManager, gameUI, inputHelper,
                            saveManager, activeSavePath, selectedSlot);
                    break;

                case 5:
                    // Simpan progres permainan ke slot aktif lalu keluar
                    GameUI.clearScreen();
                    boolean saved = saveManager.savePlayer(player, activeSavePath);
                    if (saved) {
                        System.out.println("Game progress saved successfully to Slot " + selectedSlot
                                + " (" + activeSavePath + ").");
                    } else {
                        System.out.println("Warning: Could not save game progress.");
                    }
                    gameUI.displaySessionSummary(player);
                    isRunning = false;
                    break;

                default:
                    System.out.println("Invalid menu choice. Please try again.");
                    InputHelper.pressEnterToContinue();
                    break;
            }
        }

        inputHelper.close();
    }

    // Menangani penghapusan slot simpanan dengan konfirmasi ganda (double
    // confirmation)
    private static void handleDeleteSaveSlot(SaveManager saveManager, InputHelper inputHelper) {
        int slotToDelete = inputHelper.readInt(
                "Choose a save slot to delete (1-3, 0 to cancel): ", 0, 3);
        if (slotToDelete == 0) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (!saveManager.slotExists(slotToDelete)) {
            System.out.println("Slot " + slotToDelete + " is already empty.");
            return;
        }

        boolean confirmed = inputHelper.doubleConfirm(
                "Are you sure you want to delete Slot " + slotToDelete + "? (Y/N): ",
                "This cannot be undone. Confirm delete Slot " + slotToDelete + "? (Y/N): ");

        if (confirmed) {
            boolean deleted = saveManager.deleteSlot(slotToDelete);
            if (deleted) {
                System.out.println("Slot " + slotToDelete + " has been deleted.");
            } else {
                System.out.println("Error: Could not delete Slot " + slotToDelete + ".");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // Membuat objek Player baru dan memastikan lokasi awalnya terdaftar pada graf
    // peta
    private static Player createNewPlayer(InputHelper inputHelper, WorldMap worldMap) {
        String playerName = readValidPlayerName(inputHelper);
        Player player = new Player(playerName);

        // Pastikan lokasi awal tersedia di dalam graf WorldMap yang dimuat
        Location startLocation = worldMap.getLocationByName(player.getCurrentLocationName());
        if (startLocation == null && worldMap.getLocationByIndex(0) != null) {
            player.setCurrentLocation(worldMap.getLocationByIndex(0));
        }

        System.out.println("Welcome, " + player.getName() + "! You start your journey in "
                + player.getCurrentLocationName() + ".");
        return player;
    }

    // Menyimpan progres pemain secara otomatis ke slot aktif setelah aksi penting
    private static void autoSave(SaveManager saveManager, Player player, String activeSavePath, int activeSlot) {
        boolean saved = saveManager.savePlayer(player, activeSavePath);
        if (saved) {
            System.out.println("[Auto-saved to Slot " + activeSlot + "]");
        } else {
            System.out.println("[Warning: Could not auto-save to Slot " + activeSlot + "]");
        }
    }

    // Membaca nama pemain tanpa tanda koma agar format berkas CSV tetap valid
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

    // Menangani sub-menu Inventaris (melihat dan mengurutkan ikan dengan Insertion
    // Sort + toggle arah)
    private static void handleInventoryMenu(Player player, GameUI gameUI, InputHelper inputHelper,
            SaveManager saveManager, String activeSavePath, int activeSlot) {
        boolean inInventory = true;
        String statusMessage = null;

        while (inInventory) {
            GameUI.clearScreen();
            gameUI.displayInventory(player.getInventory(), player.getSortLabel());

            if (statusMessage != null) {
                System.out.println(" " + statusMessage);
                System.out.println("----------------------------------------------------------------------");
                statusMessage = null;
            }

            if (player.getInventory().isEmpty()) {
                InputHelper.pressEnterToContinue();
                return;
            }

            gameUI.displayInventoryMenu(player.getCurrentSortType());
            int invChoice = inputHelper.readInt("Choose an option (0-4): ", 0, 4);

            String chosenSort = null;
            if (invChoice == 1) {
                chosenSort = Player.SORT_CATCH_ORDER;
            } else if (invChoice == 2) {
                chosenSort = Player.SORT_RARITY;
            } else if (invChoice == 3) {
                chosenSort = Player.SORT_WEIGHT;
            } else if (invChoice == 4) {
                chosenSort = Player.SORT_VALUE;
            } else if (invChoice == 0) {
                inInventory = false;
            } else {
                statusMessage = "Invalid inventory option.";
            }

            if (chosenSort != null) {
                player.applyInventorySort(chosenSort);
                if (saveManager.savePlayer(player, activeSavePath)) {
                    statusMessage = "Sorted by " + player.getSortLabel()
                            + "! [Auto-saved to Slot " + activeSlot + "]";
                } else {
                    statusMessage = "Sorted by " + player.getSortLabel() + "!";
                }
            }
        }
    }

    // Menangani loop sub-menu Toko (jual satu ikan, jual semua ikan, dan upgrade
    // joran)
    private static void handleShopMenu(Player player, ShopService shopService,
            GameUI gameUI, InputHelper inputHelper,
            SaveManager saveManager, String activeSavePath, int activeSlot) {
        boolean inShop = true;
        while (inShop) {
            GameUI.clearScreen();
            gameUI.displayShopMenu(player, shopService);
            int shopChoice = inputHelper.readInt("Choose a shop option (0-3): ", 0, 3);

            switch (shopChoice) {
                case 1:
                    List<Fish> inventory = player.getInventory();
                    if (inventory.isEmpty()) {
                        System.out.println("Your inventory is empty. Nothing to sell.");
                        InputHelper.pressEnterToContinue();
                    } else {
                        GameUI.clearScreen();
                        gameUI.displayInventory(inventory);
                        int fishChoice = inputHelper.readInt(
                                "Enter fish number to sell (0 to cancel): ", 0, inventory.size());
                        if (fishChoice > 0) {
                            int earned = shopService.sellFish(player, fishChoice - 1);
                            if (earned > 0) {
                                autoSave(saveManager, player, activeSavePath, activeSlot);
                            }
                            InputHelper.pressEnterToContinue();
                        }
                    }
                    break;

                case 2:
                    if (player.getInventory().isEmpty()) {
                        System.out.println("Your inventory is empty. Nothing to sell.");
                    } else {
                        boolean confirmed = inputHelper.confirmYesNo(
                                "Sell ALL fish in your inventory? (Y/N): ");
                        if (confirmed) {
                            int totalEarned = shopService.sellAllFish(player);
                            if (totalEarned > 0) {
                                autoSave(saveManager, player, activeSavePath, activeSlot);
                            }
                        } else {
                            System.out.println("Sell all cancelled.");
                        }
                    }
                    InputHelper.pressEnterToContinue();
                    break;

                case 3:
                    boolean upgraded = shopService.upgradeRod(player);
                    if (upgraded) {
                        autoSave(saveManager, player, activeSavePath, activeSlot);
                    }
                    InputHelper.pressEnterToContinue();
                    break;

                case 0:
                    inShop = false;
                    break;

                default:
                    System.out.println("Invalid shop option.");
                    InputHelper.pressEnterToContinue();
                    break;
            }
        }
    }

    // Menangani sub-menu Perjalanan: menampilkan pulau terjangkau (BFS) beserta
    // jarak/tarif (Dijkstra)
    private static void handleTravelMenu(Player player, WorldMap worldMap, TravelManager travelManager,
            GameUI gameUI, InputHelper inputHelper,
            SaveManager saveManager, String activeSavePath, int activeSlot) {
        GameUI.clearScreen();

        Location currentLocation = worldMap.getLocationByName(player.getCurrentLocationName());
        if (currentLocation == null) {
            System.out.println("Error: Current location was not found on the map.");
            InputHelper.pressEnterToContinue();
            return;
        }

        // Ambil seluruh pulau yang dapat dijangkau dari simpul lokasi saat ini melalui
        // BFS
        List<Location> reachable = worldMap.getReachableLocations(currentLocation);
        List<Location> destinations = new ArrayList<Location>();

        // Kumpulkan seluruh pulau terjangkau selain lokasi tempat pemain berada saat
        // ini
        for (int i = 0; i < reachable.size(); i++) {
            Location loc = reachable.get(i);
            if (!loc.equals(currentLocation)) {
                destinations.add(loc);
            }
        }

        if (destinations.isEmpty()) {
            System.out.println("There are no other islands reachable from " + currentLocation.getName() + ".");
            InputHelper.pressEnterToContinue();
            return;
        }

        gameUI.displayTravelMenu(currentLocation, destinations, worldMap, travelManager);
        int travelChoice = inputHelper.readInt(
                "Choose a destination (0 to cancel): ", 0, destinations.size());

        if (travelChoice > 0) {
            Location selectedDestination = destinations.get(travelChoice - 1);
            int fare = travelManager.calculateFare(currentLocation, selectedDestination);
            boolean confirmed = inputHelper.confirmYesNo(
                    "Travel to " + selectedDestination.getName() + " for " + fare + " Gold? (Y/N): ");
            if (confirmed) {
                boolean traveled = travelManager.travel(player, selectedDestination);
                if (traveled) {
                    autoSave(saveManager, player, activeSavePath, activeSlot);
                }
            } else {
                System.out.println("Travel cancelled.");
            }
            InputHelper.pressEnterToContinue();
        }
    }
}
