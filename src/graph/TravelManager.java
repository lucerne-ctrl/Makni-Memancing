package src.graph;

import src.model.Location;
import src.model.Player;

// Mengelola perjalanan pemain antarpulau (BFS untuk cek rute, Dijkstra untuk tarif gold)
public class TravelManager {
    // Tarif: 1 gold per 10 meter
    private static final int METERS_PER_GOLD = 10;

    private WorldMap worldMap;

    public TravelManager(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    // Ubah jarak (meter) menjadi biaya gold (dibulatkan ke atas)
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

    // Hitung tarif gold termurah antara dua pulau berdasarkan Dijkstra (-1 jika tak terjangkau)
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

    // Pindahkan pemain ke pulau tujuan setelah cek BFS, level joran, jarak Dijkstra, dan saldo gold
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
