package src.storage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import src.model.Fish;
import src.model.FishingRod;
import src.model.Player;
import src.model.Rarity;

/**
 * Mengelola persistensi (penyimpanan dan pemuatan) data pemain pada 3 slot simpanan
 * serta pemuatan katalog spesies ikan dari berkas teks biasa (CSV) menggunakan
 * {@link FileWriter} dan {@link Scanner} tanpa mekanisme Serializable.
 */
public class SaveManager {

    // Mengembalikan jalur berkas simpanan untuk slot tertentu (Slot 1 hingga 3)
    public String getSlotFilePath(int slot) {
        return "data/save_slot_" + slot + ".txt";
    }

    // Memeriksa apakah berkas simpanan untuk slot tertentu tersedia dan tidak kosong
    public boolean slotExists(int slot) {
        File file = new File(getSlotFilePath(slot));
        return file.exists() && file.length() > 0;
    }

    // Membaca Baris 1 berkas slot untuk menampilkan ringkasan singkat, atau "[Empty]" jika kosong
    public String getSlotSummary(int slot) {
        if (!slotExists(slot)) {
            return "Slot " + slot + ": [Empty]";
        }

        File file = new File(getSlotFilePath(slot));
        Scanner scanner = null;
        try {
            scanner = new Scanner(file);
            if (!scanner.hasNextLine()) {
                return "Slot " + slot + ": [Empty]";
            }

            String line = scanner.nextLine().trim();
            String[] parts = line.split(",");
            if (parts.length < 4) {
                return "Slot " + slot + ": [Corrupted Save]";
            }

            String playerName = parts[0].trim();
            String currentGold = parts[1].trim();
            String locationName = parts[3].trim();

            return "Slot " + slot + ": " + playerName + " | " + currentGold + " Gold | " + locationName;
        } catch (Exception e) {
            return "Slot " + slot + ": [Corrupted Save]";
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
    }

    // Menghapus berkas simpanan untuk slot tertentu menggunakan File.delete()
    public boolean deleteSlot(int slot) {
        File file = new File(getSlotFilePath(slot));
        if (!file.exists()) {
            return false;
        }
        return file.delete();
    }

    /**
     * Menyimpan seluruh status Player (profil, joran, jumlah ikan, dan daftar inventaris
     * beserta ID urutan tangkap) ke berkas teks CSV menggunakan FileWriter.
     */
    public boolean savePlayer(Player player, String filePath) {
        if (player == null || filePath == null) {
            return false;
        }

        FileWriter writer = null;
        try {
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }

            writer = new FileWriter(file);

            // Baris 1: Informasi dasar pemain (name,currentGold,totalGoldEarned,currentLocationName)
            writer.write(player.getName() + ","
                    + player.getCurrentGold() + ","
                    + player.getTotalGoldEarned() + ","
                    + player.getCurrentLocationName() + "\n");

            // Baris 2: Informasi joran terpasang (name,level,luckBonus,weightMultiplier,upgradeCost)
            FishingRod rod = player.getEquippedRod();
            writer.write(rod.getName() + ","
                    + rod.getLevel() + ","
                    + rod.getLuckBonus() + ","
                    + rod.getWeightMultiplier() + ","
                    + rod.getUpgradeCost() + "\n");

            // Baris 3: Jumlah ikan di inventaris (mengikuti pola jumlah-di-awal seperti location.txt)
            List<Fish> inventory = player.getInventory();
            writer.write(inventory.size() + "\n");

            // N baris berikutnya: Setiap ikan (name,rarity,weight,goldValue,locationName,id)
            for (int i = 0; i < inventory.size(); i++) {
                Fish fish = inventory.get(i);
                writer.write(fish.getName() + ","
                        + fish.getRarity().name() + ","
                        + fish.getWeight() + ","
                        + fish.getGoldValue() + ","
                        + fish.getLocationName() + ","
                        + fish.getId() + "\n");
            }

            return true;
        } catch (IOException e) {
            System.out.println("Error saving game data: " + e.getMessage());
            return false;
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException e) {
                    System.out.println("Error closing save file: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Memuat kembali objek Player dari berkas simpanan teks CSV menggunakan Scanner.
     * Mendukung kompatibilitas mundur terhadap berkas simpanan lama berformat 5 kolom
     * (tanpa kolom ID urutan tangkap) dengan menetapkan ID cadangan berdasarkan nomor baris.
     */
    public Player loadPlayer(String filePath) {
        if (filePath == null) {
            return null;
        }

        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            return null;
        }

        Scanner scanner = null;
        try {
            scanner = new Scanner(file);

            // Baris 1: Informasi dasar pemain
            if (!scanner.hasNextLine()) {
                return null;
            }
            String[] playerParts = scanner.nextLine().trim().split(",");
            String playerName = playerParts[0].trim();
            int currentGold = Integer.parseInt(playerParts[1].trim());
            int totalGoldEarned = Integer.parseInt(playerParts[2].trim());
            String currentLocationName = playerParts[3].trim();

            // Baris 2: Informasi joran terpasang
            if (!scanner.hasNextLine()) {
                return null;
            }
            String[] rodParts = scanner.nextLine().trim().split(",");
            String rodName = rodParts[0].trim();
            int rodLevel = Integer.parseInt(rodParts[1].trim());
            double luckBonus = Double.parseDouble(rodParts[2].trim());
            double weightMultiplier = Double.parseDouble(rodParts[3].trim());
            int upgradeCost = Integer.parseInt(rodParts[4].trim());
            FishingRod equippedRod = new FishingRod(rodName, rodLevel, luckBonus, weightMultiplier, upgradeCost);

            // Baris 3: Jumlah ikan dalam inventaris
            List<Fish> inventory = new ArrayList<Fish>();
            if (scanner.hasNextLine()) {
                int fishCount = Integer.parseInt(scanner.nextLine().trim());

                // N baris berikutnya: Data setiap ikan hasil tangkapan
                for (int i = 0; i < fishCount && scanner.hasNextLine(); i++) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) {
                        continue;
                    }
                    String[] fishParts = line.split(",");
                    String fishName = fishParts[0].trim();
                    Rarity rarity = Rarity.valueOf(fishParts[1].trim().toUpperCase());
                    double weight = Double.parseDouble(fishParts[2].trim());
                    int goldValue = Integer.parseInt(fishParts[3].trim());
                    String locationName = fishParts[4].trim();

                    Fish fish = new Fish(fishName, rarity, weight, goldValue, locationName);
                    if (fishParts.length >= 6) {
                        int fishId = Integer.parseInt(fishParts[5].trim());
                        fish.setId(fishId);
                    } else {
                        // Kompatibilitas mundur untuk berkas simpanan lama berformat 5 kolom
                        fish.setId(i + 1);
                    }
                    inventory.add(fish);
                }
            }

            return new Player(playerName, currentGold, totalGoldEarned, currentLocationName, equippedRod, inventory);
        } catch (Exception e) {
            System.out.println("Error loading save file: " + e.getMessage());
            return null;
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
    }

    /**
     * Memuat seluruh daftar spesies ikan dari berkas resources/fish.txt menggunakan Scanner.
     * Format berkas (mengikuti pola jumlah-di-awal seperti location.txt):
     * Baris 1: N (jumlah total spesies ikan)
     * N baris berikutnya: NamaLokasi,NamaIkan,Rarity,BeratMin,BeratMaks,BaseGold
     */
    public List<Fish> loadFishSpecies(String filePath) {
        List<Fish> speciesList = new ArrayList<Fish>();
        if (filePath == null) {
            return speciesList;
        }

        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Fish data file not found: " + filePath);
            return speciesList;
        }

        Scanner scanner = null;
        try {
            scanner = new Scanner(file);

            if (!scanner.hasNextLine()) {
                return speciesList;
            }

            // Baca jumlah total spesies pada baris pertama (gaya seragam dengan resources/location.txt)
            int count = Integer.parseInt(scanner.nextLine().trim());

            for (int i = 0; i < count && scanner.hasNextLine(); i++) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    i--;
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length < 6) {
                    continue;
                }

                String locationName = parts[0].trim();
                String fishName = parts[1].trim();
                Rarity rarity = Rarity.valueOf(parts[2].trim().toUpperCase());
                double minWeight = Double.parseDouble(parts[3].trim());
                double maxWeight = Double.parseDouble(parts[4].trim());
                int baseGold = Integer.parseInt(parts[5].trim());

                Fish species = new Fish(locationName, fishName, rarity, minWeight, maxWeight, baseGold);
                speciesList.add(species);
            }
        } catch (Exception e) {
            System.out.println("Error reading fish data: " + e.getMessage());
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }

        return speciesList;
    }
}
