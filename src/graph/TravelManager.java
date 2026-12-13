package src.graph;

import src.model.Location;
import src.model.Player;

public class TravelManager {
    // Rate: 1 gold per 10 meters traveled
    private static final int METERS_PER_GOLD = 10;

    private WorldMap worldMap;

    public TravelManager(WorldMap worldMap) {
        this.worldMap = worldMap;
    }

    // Converts a distance in meters into a gold fare (rounds up partial segments)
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

    // Calculates the gold fare between two locations using the shortest path
    // Returns -1 if the destination is not reachable
    public int calculateFare(Location start, Location destination) {
        int shortestDistance = worldMap.findShortestDistance(start, destination);
        if (shortestDistance < 0) {
            return -1;
        }
        return calculateFare(shortestDistance);
    }

    // Convenience overload so callers can pass a destination name directly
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

    // Attempts to move the player to the target destination.
    // Returns true if travel succeeds, or false if any requirement is not met.
    public boolean travel(Player player, Location destination) {
        if (player == null || destination == null) {
            System.out.println("Error: Player or destination cannot be null.");
            return false;
        }

        // Member 2's Player stores the current location as a String name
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

        // Step 1: Check if the destination is reachable using BFS
        if (!worldMap.isReachable(currentLocation, destination)) {
            System.out.println("Cannot travel: " + destination.getName()
                    + " is not reachable from " + currentLocation.getName() + ".");
            return false;
        }

        // Step 2: Check if the player's fishing rod meets the destination's required level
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

        // Step 3: Find the shortest distance using Dijkstra's Algorithm and compute fare
        int shortestDistance = worldMap.findShortestDistance(currentLocation, destination);
        if (shortestDistance < 0) {
            System.out.println("Cannot travel: No valid route to " + destination.getName() + ".");
            return false;
        }

        int fare = calculateFare(shortestDistance);

        // Step 4: Check if the player has enough gold
        if (player.getCurrentGold() < fare) {
            System.out.println("Not enough gold! Travel to " + destination.getName()
                    + " costs " + fare + " gold, but you only have "
                    + player.getCurrentGold() + " gold.");
            return false;
        }

        // Step 5: Deduct gold and update the player's current location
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
