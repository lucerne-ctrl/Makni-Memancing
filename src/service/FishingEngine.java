package src.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import src.model.Fish;
import src.model.FishingRod;
import src.model.Location;
import src.model.Player;
import src.model.Rarity;

/**
 * Mesin utama mekanika memancing pada "Makni Memancing".
 * Mengelola penyaringan spesies ikan berdasarkan lokasi pulau saat ini, penentuan
 * tingkat kelangkaan (RNG berbobot dengan luckBonus joran), perhitungan berat dan
 * nilai gold ikan, serta menyediakan utilitas pengurutan Insertion Sort untuk inventaris.
 */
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

    /**
     * Method utama memancing: menangkap satu ikan di lokasi pemain saat ini menggunakan
     * joran yang terpasang, lalu menambahkannya ke inventaris sesuai urutan tangkap
     * (dengan pemberian ID auto-increment otomatis melalui Player.addFish).
     */
    public Fish catchFish(Player player, List<Fish> availableFish) {
        if (player == null || availableFish == null || availableFish.isEmpty()) {
            return null;
        }

        String locationName = player.getCurrentLocationName();
        FishingRod rod = player.getEquippedRod();

        Fish caughtFish = generateCatch(locationName, rod, availableFish);
        if (caughtFish != null) {
            player.addFish(caughtFish);
        }

        return caughtFish;
    }

    // Overload yang menerima langsung objek Location, FishingRod, dan daftar spesies ikan
    public Fish catchFish(Location location, FishingRod rod, List<Fish> availableFish) {
        if (location == null) {
            return null;
        }
        return generateCatch(location.getName(), rod, availableFish);
    }

    // Menghasilkan satu objek Fish hasil tangkapan berdasarkan lokasi, joran, dan daftar spesies
    private Fish generateCatch(String locationName, FishingRod rod, List<Fish> availableFish) {
        if (locationName == null || availableFish == null || availableFish.isEmpty()) {
            return null;
        }

        // Langkah 1: Kumpulkan seluruh spesies ikan yang tersedia di pulau pemain saat ini
        List<Fish> locationFish = getFishByLocation(locationName, availableFish);
        if (locationFish.isEmpty()) {
            return null;
        }

        // Langkah 2: Acak tingkat kelangkaan (Rarity) dipengaruhi bonus keberuntungan (luckBonus) joran
        Rarity rolledRarity = rollRarity(rod);

        // Langkah 3: Saring spesies di pulau ini yang cocok dengan Rarity hasil acakan
        List<Fish> matchingFish = new ArrayList<Fish>();
        for (int i = 0; i < locationFish.size(); i++) {
            Fish species = locationFish.get(i);
            if (species.getRarity() == rolledRarity) {
                matchingFish.add(species);
            }
        }

        // Cadangan (fallback): jika pulau tidak memiliki ikan pada Rarity tersebut, pilih dari semua spesies pulau
        if (matchingFish.isEmpty()) {
            matchingFish = locationFish;
        }

        // Langkah 4: Pilih satu spesies secara acak dari daftar yang cocok
        int randomIndex = random.nextInt(matchingFish.size());
        Fish chosenSpecies = matchingFish.get(randomIndex);

        // Langkah 5: Hitung berat acak (diskalakan weightMultiplier joran) dan nilai jual gold
        double caughtWeight = generateWeight(chosenSpecies, rod);
        int goldValue = calculateGoldValue(chosenSpecies, caughtWeight);

        // Langkah 6: Buat dan kembalikan objek Fish hasil tangkapan
        return new Fish(
                chosenSpecies.getName(),
                chosenSpecies.getRarity(),
                caughtWeight,
                goldValue,
                chosenSpecies.getLocationName()
        );
    }

    // Menyaring seluruh daftar spesies ikan agar hanya tersisa ikan dari lokasi tertentu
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

    /**
     * Mengacak tingkat kelangkaan (Rarity) menggunakan java.util.Random.
     * Peluang dasar dari enum Rarity: Common 60%, Uncommon 25%, Rare 12%, Legendary 3%.
     * Semakin tinggi luckBonus joran, peluang bergeser dari Common menuju ikan lebih langka.
     */
    public Rarity rollRarity(FishingRod rod) {
        double luckBonus = 0.0;
        if (rod != null) {
            luckBonus = rod.getLuckBonus();
        }

        // Batasi rentang luckBonus agar distribusi probabilitas tetap valid
        if (luckBonus < 0.0) {
            luckBonus = 0.0;
        } else if (luckBonus > 50.0) {
            luckBonus = 50.0;
        }

        double legendaryChance = Rarity.LEGENDARY.getDropWeight() + (luckBonus * 0.3);
        double rareChance = Rarity.RARE.getDropWeight() + (luckBonus * 0.5);
        double uncommonChance = Rarity.UNCOMMON.getDropWeight() + (luckBonus * 0.2);

        // Bangkitkan angka acak antara 0.0 (inklusif) hingga 100.0 (eksklusif)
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

    // Menghitung berat ikan acak antara minWeight dan maxWeight, dikalikan weightMultiplier joran
    public double generateWeight(Fish species, FishingRod rod) {
        double minWeight = species.getMinWeight();
        double maxWeight = species.getMaxWeight();

        double weightMultiplier = 1.0;
        if (rod != null && rod.getWeightMultiplier() > 0.0) {
            weightMultiplier = rod.getWeightMultiplier();
        }

        double baseWeight = minWeight + (random.nextDouble() * (maxWeight - minWeight));
        double finalWeight = baseWeight * weightMultiplier;

        // Bulatkan hingga 2 angka di belakang koma
        finalWeight = Math.round(finalWeight * 100.0) / 100.0;
        if (finalWeight <= 0.0) {
            finalWeight = 0.01;
        }

        return finalWeight;
    }

    // Menghitung nilai gold ikan berdasarkan baseGold dan perbandingan berat aktual terhadap rata-rata spesies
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

    /**
     * Menyisipkan ikan hasil tangkapan baru ke inventaris sambil menjaga urutan
     * berdasarkan nilai gold secara Descending menggunakan Insertion Sort (duplikat dipertahankan).
     */
    public void insertFishSorted(List<Fish> inventory, Fish newFish) {
        if (inventory == null || newFish == null) {
            return;
        }

        inventory.add(newFish);
        sortInventoryByGoldDescending(inventory);
    }

    /**
     * Pengurutan manual Insertion Sort secara Descending berdasarkan goldValue.
     * Menggunakan perbandingan ketat ('<') sehingga bersifat stabil (stable sort)
     * dan mempertahankan ikan dengan nilai gold yang sama sesuai urutan sebelumnya.
     */
    public void sortInventoryByGoldDescending(List<Fish> inventory) {
        if (inventory == null || inventory.size() <= 1) {
            return;
        }

        for (int i = 1; i < inventory.size(); i++) {
            Fish currentFish = inventory.get(i);
            int j = i - 1;

            // Geser ikan bernilai gold lebih kecil satu posisi ke kanan
            while (j >= 0 && inventory.get(j).getGoldValue() < currentFish.getGoldValue()) {
                inventory.set(j + 1, inventory.get(j));
                j = j - 1;
            }

            inventory.set(j + 1, currentFish);
        }
    }
}
