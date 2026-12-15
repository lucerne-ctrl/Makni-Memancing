package src.graph;

import src.model.Location;
import src.model.Player;

/**
 * Mengelola logika navigasi dan pelayaran pemain antarpulau di dalam graf peta dunia.
 * Kelas ini menghubungkan algoritma graf pada {@link WorldMap} (BFS untuk keterjangkauan
 * dan Dijkstra untuk jarak terpendek) dengan ekonomi permainan (perhitungan tarif gold
 * serta validasi level joran pemain).
 */
public class TravelManager {
    // Tarif pelayaran: 1 gold untuk setiap 10 meter jarak tempuh
    private static final int METERS_PER_GOLD = 10;

    // Referensi ke graf peta dunia (Adjacency List)
    private WorldMap worldMap;

    /**
     * Membuat pengelola perjalanan yang terhubung dengan graf WorldMap.
     */
    public TravelManager(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    /**
     * Mengonversi bobot jarak (meter) menjadi biaya perjalanan (gold),
     * dengan pembulatan ke atas untuk sisa jarak kurang dari 10 meter.
     */
    public int calculateFare(int distanceInMeters) {
        if (distanceInMeters <= 0) {
            return 0;
        }
        int fare = distanceInMeters / METERS_PER_GOLD;
        if (distanceInMeters % METERS_PER_GOLD != 0) {
            fare = fare + 1;
        }
        return fare;
    }

    /**
     * Menghitung biaya pelayaran (gold) termurah antara dua simpul pulau
     * berdasarkan hasil jarak terpendek dari Algoritma Dijkstra.
     * Mengembalikan -1 jika pulau tujuan tidak dapat dijangkau.
     */
    public int calculateFare(Location start, Location destination) {
        int shortestDistance = worldMap.findShortestDistance(start, destination);
        if (shortestDistance < 0) {
            return -1;
        }
        return calculateFare(shortestDistance);
    }

    // Overload praktis agar pemanggil dapat langsung mengirimkan nama pulau tujuan (String)
    public boolean travel(Player player, String destinationName) {
        if (destinationName == null) {
            System.out.println("Error: Destination name cannot be null.");
            return false;
        }
        Location destination = worldMap.getLocationByName(destinationName);
        if (destination == null) {
            System.out.println("Error: Location '" + destinationName + "' not found on the map.");
            return false;
        }
        return travel(player, destination);
    }

    /**
     * Memproses perpindahan pemain ke pulau tujuan melalui 5 tahap validasi:
     * 1. Validasi keterjangkauan rute menggunakan BFS (WorldMap.isReachable).
     * 2. Validasi level joran minimum yang disyaratkan oleh pulau tujuan.
     * 3. Pencarian jarak terpendek menggunakan Algoritma Dijkstra (findShortestDistance)
     *    dan konversi jarak menjadi biaya gold.
     * 4. Pengecekan kecukupan gold milik pemain.
     * 5. Pemotongan gold dan pembaruan lokasi pemain saat ini.
     *
     * @return true jika perjalanan berhasil, atau false jika salah satu syarat tidak terpenuhi.
     */
    public boolean travel(Player player, Location destination) {
        if (player == null || destination == null) {
            System.out.println("Error: Player or destination cannot be null.");
            return false;
        }

        // Lokasi pemain saat ini disimpan sebagai nama String pada objek Player
        String currentLocationName = player.getCurrentLocation();
        if (currentLocationName == null || currentLocationName.trim().isEmpty()) {
            System.out.println("Error: Player does not have a current location.");
            return false;
        }

        Location currentLocation = worldMap.getLocationByName(currentLocationName);
        if (currentLocation == null) {
            System.out.println("Error: Player's current location '" + currentLocationName
                    + "' was not found on the map.");
            return false;
        }

        if (currentLocation.equals(destination)) {
            System.out.println("You are already at " + destination.getName() + ".");
            return false;
        }

        // Tahap 1: Periksa keterjangkauan (reachability) pulau tujuan menggunakan BFS
        if (!worldMap.isReachable(currentLocation, destination)) {
            System.out.println("Cannot travel: " + destination.getName()
                    + " is not reachable from " + currentLocation.getName() + ".");
            return false;
        }

        // Tahap 2: Periksa apakah level joran pemain memenuhi syarat pulau tujuan
        int playerRodLevel = 0;
        if (player.getEquippedRod() != null) {
            playerRodLevel = player.getEquippedRod().getLevel();
        }

        if (playerRodLevel < destination.getRequiredRodLevel()) {
            System.out.println("Cannot travel: " + destination.getName()
                    + " requires Rod Lv." + destination.getRequiredRodLevel()
                    + ", but your rod is Lv." + playerRodLevel + ".");
            return false;
        }

        // Tahap 3: Hitung jarak rute terpendek menggunakan Algoritma Dijkstra dan konversi ke tarif gold
        int shortestDistance = worldMap.findShortestDistance(currentLocation, destination);
        if (shortestDistance < 0) {
            System.out.println("Cannot travel: No valid route to " + destination.getName() + ".");
            return false;
        }

        int fare = calculateFare(shortestDistance);

        // Tahap 4: Pastikan gold pemain mencukupi untuk membayar tarif pelayaran
        if (player.getCurrentGold() < fare) {
            System.out.println("Not enough gold! Travel to " + destination.getName()
                    + " costs " + fare + " gold, but you only have "
                    + player.getCurrentGold() + " gold.");
            return false;
        }

        // Tahap 5: Potong gold dan perbarui simpul lokasi pemain saat ini
        if (fare > 0) {
            boolean deducted = player.deductGold(fare);
            if (!deducted) {
                System.out.println("Error: Could not deduct travel fare.");
                return false;
            }
        }
        player.setCurrentLocation(destination);

        System.out.println("Traveled from " + currentLocation.getName()
                + " to " + destination.getName()
                + " (" + shortestDistance + "m) for " + fare + " gold.");
        return true;
    }
}
