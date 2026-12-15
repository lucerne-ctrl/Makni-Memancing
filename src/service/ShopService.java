package src.service;

import java.util.List;

import src.model.Fish;
import src.model.FishingRod;
import src.model.Player;

/**
 * Layanan ekonomi toko untuk menjual ikan hasil tangkapan dan meningkatkan (upgrade)
 * tingkatan joran pancing pemain.
 */
public class ShopService {
    private FishingRod[] rodTiers;

    public ShopService() {
        // 4 tingkatan joran pancing (Level 1 sesuai dengan Wooden Rod bawaan pemain baru)
        // Parameter: nama, level, luckBonus, weightMultiplier, upgradeCost (biaya naik ke level berikutnya)
        this.rodTiers = new FishingRod[4];
        this.rodTiers[0] = new FishingRod("Wooden Rod", 1, 0.0, 1.0, 100);
        this.rodTiers[1] = new FishingRod("Bamboo Rod", 2, 5.0, 1.25, 300);
        this.rodTiers[2] = new FishingRod("Carbon Rod", 3, 12.0, 1.6, 750);
        this.rodTiers[3] = new FishingRod("Golden Rod", 4, 20.0, 2.0, 0);
    }

    /**
     * Menjual satu ekor ikan pada indeks tertentu di inventaris pemain.
     * Menambahkan hasil gold ke currentGold sekaligus totalGoldEarned.
     * Mengembalikan jumlah gold yang diperoleh (0 jika indeks tidak valid atau inventaris kosong).
     */
    public int sellFish(Player player, int index) {
        if (player == null) {
            System.out.println("Error: Player cannot be null.");
            return 0;
        }

        List<Fish> inventory = player.getInventory();
        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty. Nothing to sell.");
            return 0;
        }

        if (index < 0 || index >= inventory.size()) {
            System.out.println("Invalid fish index.");
            return 0;
        }

        Fish soldFish = player.removeFish(index);
        if (soldFish == null) {
            return 0;
        }

        int earnedGold = soldFish.getGoldValue();
        player.addGold(earnedGold);

        System.out.println("Sold " + soldFish.getName() + " for " + earnedGold + " Gold!");
        return earnedGold;
    }

    /**
     * Menjual seluruh ikan di inventaris pemain sekaligus dan mengosongkan inventaris.
     * Menambahkan total gold ke currentGold sekaligus totalGoldEarned.
     */
    public int sellAllFish(Player player) {
        if (player == null) {
            System.out.println("Error: Player cannot be null.");
            return 0;
        }

        List<Fish> inventory = player.getInventory();
        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty. Nothing to sell.");
            return 0;
        }

        int totalEarned = 0;
        int fishCount = inventory.size();

        for (int i = 0; i < fishCount; i++) {
            Fish fish = inventory.get(i);
            totalEarned = totalEarned + fish.getGoldValue();
        }

        player.addGold(totalEarned);
        player.clearInventory();

        System.out.println("Sold all " + fishCount + " fish for " + totalEarned + " Gold!");
        return totalEarned;
    }

    /**
     * Meningkatkan (upgrade) joran pemain ke tingkatan berikutnya apabila gold mencukupi.
     * Memotong currentGold dan memasang joran baru pada objek Player.
     */
    public boolean upgradeRod(Player player) {
        if (player == null || player.getEquippedRod() == null) {
            System.out.println("Error: Player or equipped rod is missing.");
            return false;
        }

        FishingRod currentRod = player.getEquippedRod();
        FishingRod nextRod = getNextRod(currentRod);

        if (nextRod == null) {
            System.out.println("Your fishing rod is already at the maximum level!");
            return false;
        }

        int cost = getNextUpgradeCost(player);
        if (player.getCurrentGold() < cost) {
            System.out.println("Not enough gold! Upgrading to " + nextRod.getName()
                    + " costs " + cost + " Gold, but you only have "
                    + player.getCurrentGold() + " Gold.");
            return false;
        }

        boolean deducted = player.deductGold(cost);
        if (!deducted) {
            System.out.println("Error: Could not deduct gold for rod upgrade.");
            return false;
        }

        player.setEquippedRod(nextRod);
        System.out.println("Upgraded rod to " + nextRod.getName() + " (Lv." + nextRod.getLevel()
                + ") for " + cost + " Gold!");
        return true;
    }

    // Mengembalikan tingkatan FishingRod berikutnya setelah currentRod, atau null jika sudah maksimum
    public FishingRod getNextRod(FishingRod currentRod) {
        if (currentRod == null) {
            return null;
        }

        int nextLevel = currentRod.getLevel() + 1;
        for (int i = 0; i < rodTiers.length; i++) {
            if (rodTiers[i].getLevel() == nextLevel) {
                return rodTiers[i];
            }
        }

        return null;
    }

    // Mengembalikan biaya gold untuk upgrade joran pemain saat ini (0 jika sudah level maksimum)
    public int getNextUpgradeCost(Player player) {
        if (player == null || player.getEquippedRod() == null) {
            return 0;
        }

        FishingRod currentRod = player.getEquippedRod();
        if (getNextRod(currentRod) == null) {
            return 0;
        }

        int cost = currentRod.getUpgradeCost();
        if (cost > 0) {
            return cost;
        }

        // Cadangan dari tabel tingkatan joran jika joran tersimpan memiliki biaya 0
        for (int i = 0; i < rodTiers.length; i++) {
            if (rodTiers[i].getLevel() == currentRod.getLevel()) {
                return rodTiers[i].getUpgradeCost();
            }
        }

        return 0;
    }

    // Mengembalikan seluruh daftar tingkatan upgrade joran yang tersedia
    public FishingRod[] getRodTiers() {
        return rodTiers;
    }
}
