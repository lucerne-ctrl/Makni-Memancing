package src.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Merepresentasikan data pemain beserta inventaris hasil tangkapan ikannya.
 * Selain menyimpan profil (nama, gold, lokasi saat ini, joran terpasang), kelas ini
 * mengimplementasikan pengurutan inventaris menggunakan algoritma Insertion Sort
 * (Pengurutan Sisip) berdasarkan 4 kriteria: Urutan Tangkap (ID), Rarity, Berat, dan Nilai Gold.
 *
 * Alasan pemilihan Insertion Sort:
 * 1. Bersifat stabil (stable sort): perbandingan ketat ('<' atau '>') memastikan ikan dengan
 *    nilai kriteria yang sama tetap mempertahankan urutan relatif sebelumnya.
 * 2. Efisien untuk daftar yang sudah hampir terurut atau berukuran kecil–menengah (kompleksitas
 *    terbaik O(n) saat data sudah terurut, terburuk O(n^2)).
 * 3. Bekerja secara in-place pada ArrayList dengan kompleksitas memori tambahan O(1).
 */
public class Player {
    // Konstanta pilihan kriteria pengurutan inventaris
    public static final String SORT_CATCH_ORDER = "CATCH_ORDER";
    public static final String SORT_RARITY = "RARITY";
    public static final String SORT_WEIGHT = "WEIGHT";
    public static final String SORT_VALUE = "VALUE";

    private String name;
    private int currentGold;
    private int totalGoldEarned;
    private String currentLocationName;
    private FishingRod equippedRod;
    private List<Fish> inventory;
    // Penghitung ID otomatis (auto-increment) untuk mencatat urutan tangkap tiap ikan
    private int nextFishId;
    // Status kriteria dan arah pengurutan aktif (Ascending = true, Descending = false)
    private String currentSortType;
    private boolean sortAscending;

    /**
     * Konstruktor untuk memulai permainan baru dari pulau awal "Keputih" dengan Wooden Rod Lv.1.
     */
    public Player(String name) {
        this.name = name;
        this.currentGold = 0;
        this.totalGoldEarned = 0;
        this.currentLocationName = "Keputih";
        this.equippedRod = new FishingRod("Wooden Rod", 1, 0.0, 1.0, 100);
        this.inventory = new ArrayList<Fish>();
        this.nextFishId = 1;
        this.currentSortType = SORT_CATCH_ORDER;
        this.sortAscending = true;
    }

    /**
     * Konstruktor lengkap yang digunakan saat memuat data pemain dari berkas simpanan (save file).
     */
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
        refreshNextFishId();
        this.currentSortType = SORT_CATCH_ORDER;
        this.sortAscending = true;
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

    // Alias praktis agar TravelManager dapat memanggil getCurrentLocation atau getCurrentLocationName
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
        refreshNextFishId();
    }

    // Memastikan seluruh ikan di inventaris memiliki ID valid dan menyelaraskan nilai nextFishId
    private void refreshNextFishId() {
        int maxId = 0;
        for (int i = 0; i < this.inventory.size(); i++) {
            Fish fish = this.inventory.get(i);
            if (fish != null && fish.getId() > maxId) {
                maxId = fish.getId();
            }
        }
        this.nextFishId = maxId + 1;

        for (int i = 0; i < this.inventory.size(); i++) {
            Fish fish = this.inventory.get(i);
            if (fish != null && fish.getId() <= 0) {
                fish.setId(this.nextFishId);
                this.nextFishId = this.nextFishId + 1;
            }
        }
    }

    // Method bantu untuk pengelolaan gold dan daftar inventaris ikan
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
            if (fish.getId() <= 0) {
                fish.setId(this.nextFishId);
                this.nextFishId = this.nextFishId + 1;
            } else if (fish.getId() >= this.nextFishId) {
                this.nextFishId = fish.getId() + 1;
            }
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

    public String getCurrentSortType() {
        return currentSortType;
    }

    public boolean isSortAscending() {
        return sortAscending;
    }

    /**
     * Mengembalikan label deskriptif dari kriteria dan arah pengurutan yang sedang aktif
     * (contoh: "Weight (Descending ↓)" atau "Catch Order (Ascending ↑)").
     */
    public String getSortLabel() {
        String criterionName;
        if (SORT_RARITY.equals(currentSortType)) {
            criterionName = "Rarity";
        } else if (SORT_WEIGHT.equals(currentSortType)) {
            criterionName = "Weight";
        } else if (SORT_VALUE.equals(currentSortType)) {
            criterionName = "Value";
        } else {
            criterionName = "Catch Order";
        }

        if (sortAscending) {
            return criterionName + " (Ascending ↑)";
        } else {
            return criterionName + " (Descending ↓)";
        }
    }

    /**
     * Menerapkan pilihan pengurutan inventaris dengan mekanisme pembalikan arah otomatis:
     * - Jika pemain memilih kriteria yang sama dengan kriteria aktif, arah urutan dibalik
     *   (Ascending <-> Descending).
     * - Jika pemain memilih kriteria berbeda, arah urutan diatur ulang ke arah default alami:
     *   Catch Order -> Ascending (terlama ke terbaru), sedangkan Rarity/Weight/Value -> Descending
     *   (tertinggi/terlangka lebih dahulu).
     */
    public void applyInventorySort(String chosenSort) {
        if (chosenSort == null) {
            return;
        }

        if (chosenSort.equals(this.currentSortType)) {
            // Membalik arah pengurutan (Ascending <-> Descending)
            this.sortAscending = !this.sortAscending;
        } else {
            this.currentSortType = chosenSort;
            if (SORT_CATCH_ORDER.equals(chosenSort)) {
                this.sortAscending = true;
            } else {
                this.sortAscending = false;
            }
        }

        if (SORT_RARITY.equals(this.currentSortType)) {
            sortInventoryByRarity(this.sortAscending);
        } else if (SORT_WEIGHT.equals(this.currentSortType)) {
            sortInventoryByWeight(this.sortAscending);
        } else if (SORT_VALUE.equals(this.currentSortType)) {
            sortInventoryByValue(this.sortAscending);
        } else {
            sortInventoryByCatchOrder(this.sortAscending);
        }
    }

    // Mengurutkan inventaris berdasarkan Rarity secara Descending (default) dengan Insertion Sort
    public void sortInventoryByRarity() {
        this.currentSortType = SORT_RARITY;
        this.sortAscending = false;
        sortInventoryByRarity(false);
    }

    /**
     * Mengurutkan inventaris ikan berdasarkan tingkat kelangkaan (Rarity) menggunakan
     * Insertion Sort secara stabil.
     * Elemen 'key' disisipkan ke posisi tepat di sub-daftar kiri yang sudah terurut dengan
     * membandingkan nilai ordinal() (COMMON=0 .. LEGENDARY=3). Operator ketat '>' / '<'
     * memastikan ikan dengan Rarity sama tidak saling bertukar posisi (stable).
     */
    public void sortInventoryByRarity(boolean ascending) {
        for (int i = 1; i < inventory.size(); i++) {
            Fish key = inventory.get(i);
            int j = i - 1;

            while (j >= 0) {
                int currentRank = inventory.get(j).getRarity().ordinal();
                int keyRank = key.getRarity().ordinal();
                boolean shouldShift;
                if (ascending) {
                    shouldShift = currentRank > keyRank;
                } else {
                    shouldShift = currentRank < keyRank;
                }

                if (shouldShift) {
                    inventory.set(j + 1, inventory.get(j));
                    j = j - 1;
                } else {
                    break;
                }
            }
            inventory.set(j + 1, key);
        }
    }

    // Mengurutkan inventaris berdasarkan berat ikan secara Descending (default) dengan Insertion Sort
    public void sortInventoryByWeight() {
        this.currentSortType = SORT_WEIGHT;
        this.sortAscending = false;
        sortInventoryByWeight(false);
    }

    /**
     * Mengurutkan inventaris ikan berdasarkan berat (weight) menggunakan Insertion Sort secara stabil.
     * Mendukung arah Ascending (teringan dulu) maupun Descending (terberat dulu) dengan
     * perbandingan ketat '>' / '<' agar ikan berbobot sama mempertahankan urutan relatifnya.
     */
    public void sortInventoryByWeight(boolean ascending) {
        for (int i = 1; i < inventory.size(); i++) {
            Fish key = inventory.get(i);
            int j = i - 1;

            while (j >= 0) {
                double currentWeight = inventory.get(j).getWeight();
                double keyWeight = key.getWeight();
                boolean shouldShift;
                if (ascending) {
                    shouldShift = currentWeight > keyWeight;
                } else {
                    shouldShift = currentWeight < keyWeight;
                }

                if (shouldShift) {
                    inventory.set(j + 1, inventory.get(j));
                    j = j - 1;
                } else {
                    break;
                }
            }
            inventory.set(j + 1, key);
        }
    }

    // Mengurutkan inventaris berdasarkan nilai gold secara Descending (default) dengan Insertion Sort
    public void sortInventoryByValue() {
        this.currentSortType = SORT_VALUE;
        this.sortAscending = false;
        sortInventoryByValue(false);
    }

    /**
     * Mengurutkan inventaris ikan berdasarkan nilai jual (goldValue) menggunakan Insertion Sort
     * secara stabil. Mendukung arah Ascending (termurah dulu) maupun Descending (termahal dulu).
     */
    public void sortInventoryByValue(boolean ascending) {
        for (int i = 1; i < inventory.size(); i++) {
            Fish key = inventory.get(i);
            int j = i - 1;

            while (j >= 0) {
                int currentValue = inventory.get(j).getGoldValue();
                int keyValue = key.getGoldValue();
                boolean shouldShift;
                if (ascending) {
                    shouldShift = currentValue > keyValue;
                } else {
                    shouldShift = currentValue < keyValue;
                }

                if (shouldShift) {
                    inventory.set(j + 1, inventory.get(j));
                    j = j - 1;
                } else {
                    break;
                }
            }
            inventory.set(j + 1, key);
        }
    }

    // Mengurutkan inventaris berdasarkan urutan tangkap (ID) secara Ascending (default) dengan Insertion Sort
    public void sortInventoryByCatchOrder() {
        this.currentSortType = SORT_CATCH_ORDER;
        this.sortAscending = true;
        sortInventoryByCatchOrder(true);
    }

    /**
     * Mengurutkan inventaris ikan berdasarkan urutan tangkap (Fish ID) menggunakan Insertion Sort.
     * Arah Ascending menampilkan ikan yang lebih dulu ditangkap, sedangkan Descending menampilkan
     * ikan yang paling baru ditangkap.
     */
    public void sortInventoryByCatchOrder(boolean ascending) {
        for (int i = 1; i < inventory.size(); i++) {
            Fish key = inventory.get(i);
            int j = i - 1;

            while (j >= 0) {
                int currentId = inventory.get(j).getId();
                int keyId = key.getId();
                boolean shouldShift;
                if (ascending) {
                    shouldShift = currentId > keyId;
                } else {
                    shouldShift = currentId < keyId;
                }

                if (shouldShift) {
                    inventory.set(j + 1, inventory.get(j));
                    j = j - 1;
                } else {
                    break;
                }
            }
            inventory.set(j + 1, key);
        }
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
