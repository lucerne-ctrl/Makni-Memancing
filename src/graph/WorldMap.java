package src.graph;

import src.model.Location;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;

public class WorldMap {
    // Adjacency list representing an undirected weighted graph:
    // Each Location (vertex) maps to a list of outgoing Routes (edges with weights).
    private Map<Location, List<Route>> adjList;

    // Keeps locations in their 0-based index order from location.txt
    private List<Location> locationList;

    public WorldMap() {
        this.adjList = new HashMap<Location, List<Route>>();
        this.locationList = new ArrayList<Location>();
    }

    // Adds a location vertex to the graph if it does not already exist
    public void addLocation(Location location) {
        if (location == null) {
            return;
        }
        if (!adjList.containsKey(location)) {
            adjList.put(location, new ArrayList<Route>());
            locationList.add(location);
        }
    }

    // Returns a Location by its 0-based index from location.txt (or null if out of bounds)
    public Location getLocationByIndex(int index) {
        if (index < 0 || index >= locationList.size()) {
            return null;
        }
        return locationList.get(index);
    }

    // Finds an existing Location vertex by name (case-insensitive)
    public Location getLocationByName(String name) {
        if (name == null) {
            return null;
        }
        String targetName = name.trim();
        for (int i = 0; i < locationList.size(); i++) {
            Location loc = locationList.get(i);
            if (loc.getName().equalsIgnoreCase(targetName)) {
                return loc;
            }
        }
        return null;
    }

    // Returns the existing Location if already in the map, otherwise creates and adds it
    public Location getOrCreateLocation(String name) {
        Location existing = getLocationByName(name);
        if (existing != null) {
            return existing;
        }
        Location newLocation = new Location(name.trim());
        addLocation(newLocation);
        return newLocation;
    }

    // Adds an undirected (two-way) weighted route between Location a and Location b
    public void addRoute(Location a, Location b, int distance) {
        if (a == null || b == null || distance < 0) {
            return;
        }

        addLocation(a);
        addLocation(b);

        adjList.get(a).add(new Route(b, distance));
        adjList.get(b).add(new Route(a, distance));
    }

    // Helper method to read the next non-empty, non-comment line from Scanner
    private String readNextValidLine(Scanner scanner) {
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                return line;
            }
        }
        return null;
    }

    /**
     * Loads locations and routes from location.txt using Scanner.
     * Supports BOTH formats automatically:
     * 1) Indexed format (current resources/location.txt):
     *      N
     *      LocationName0 ... LocationName(N-1)
     *      M
     *      indexA indexB distance
     * 2) Comma-separated format:
     *      IslandA,IslandB,DistanceInMeters
     */
    public void loadFromFile(String filePath) {
        File file = new File(filePath);
        Scanner scanner = null;

        try {
            scanner = new Scanner(file);

            String firstLine = readNextValidLine(scanner);
            if (firstLine == null) {
                System.out.println("Error: Map file is empty.");
                return;
            }

            if (firstLine.contains(",")) {
                // Format 2: Comma-separated (IslandA,IslandB,DistanceInMeters)
                parseCommaRouteLine(firstLine);
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    parseCommaRouteLine(line);
                }
            } else {
                // Format 1: Count-and-index format (N locations, then M edges)
                int numLocations = Integer.parseInt(firstLine);
                Location[] loadedLocations = new Location[numLocations];

                for (int i = 0; i < numLocations; i++) {
                    String locName = readNextValidLine(scanner);
                    if (locName == null) {
                        System.out.println("Error: Missing location name at index " + i);
                        return;
                    }
                    loadedLocations[i] = getOrCreateLocation(locName);
                }

                String routeCountLine = readNextValidLine(scanner);
                if (routeCountLine == null) {
                    return;
                }

                int numRoutes = Integer.parseInt(routeCountLine);

                for (int i = 0; i < numRoutes; i++) {
                    String routeLine = readNextValidLine(scanner);
                    if (routeLine == null) {
                        break;
                    }

                    String[] parts = routeLine.split("\\s+");
                    if (parts.length < 3) {
                        System.out.println("Skipping invalid route line: " + routeLine);
                        continue;
                    }

                    int indexA = Integer.parseInt(parts[0]);
                    int indexB = Integer.parseInt(parts[1]);
                    int distance = Integer.parseInt(parts[2]);

                    if (indexA < 0 || indexA >= numLocations || indexB < 0 || indexB >= numLocations) {
                        System.out.println("Skipping route with invalid location index: " + routeLine);
                        continue;
                    }

                    addRoute(loadedLocations[indexA], loadedLocations[indexB], distance);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error: Map file not found at " + filePath);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in map file.");
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
    }

    // Helper method for comma-separated route lines: IslandA,IslandB,DistanceInMeters
    private void parseCommaRouteLine(String line) {
        String[] parts = line.split(",");
        if (parts.length < 3) {
            System.out.println("Skipping invalid route line: " + line);
            return;
        }
        Location locA = getOrCreateLocation(parts[0].trim());
        Location locB = getOrCreateLocation(parts[1].trim());
        int distance = Integer.parseInt(parts[2].trim());
        addRoute(locA, locB, distance);
    }

    public List<Location> getAllLocations() {
        return new ArrayList<Location>(locationList);
    }

    public List<Route> getRoutesFrom(Location location) {
        if (location == null || !adjList.containsKey(location)) {
            return new ArrayList<Route>();
        }
        return adjList.get(location);
    }

    /**
     * Checks whether 'target' can be reached from 'start' using Breadth-First Search (BFS).
     *
     * How BFS works:
     * 1. Put the starting location into a FIFO Queue and mark it as visited in a HashSet.
     * 2. Repeatedly remove the front location from the Queue. If it equals target, return true.
     * 3. Otherwise, inspect each neighbor route; any unvisited neighbor is marked visited
     *    and added to the back of the Queue so the graph is explored level-by-level.
     * 4. If the Queue empties without reaching target, return false.
     */
    public boolean isReachable(Location start, Location target) {
        if (start == null || target == null) {
            return false;
        }
        if (!adjList.containsKey(start) || !adjList.containsKey(target)) {
            return false;
        }

        Queue<Location> queue = new LinkedList<Location>();
        Set<Location> visited = new HashSet<Location>();

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Location current = queue.poll();

            if (current.equals(target)) {
                return true;
            }

            List<Route> routes = adjList.get(current);
            for (int i = 0; i < routes.size(); i++) {
                Location neighbor = routes.get(i).getDestination();
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        return false;
    }

    // Returns a list of all locations reachable from 'start' using BFS
    public List<Location> getReachableLocations(Location start) {
        List<Location> reachable = new ArrayList<Location>();
        if (start == null || !adjList.containsKey(start)) {
            return reachable;
        }

        Queue<Location> queue = new LinkedList<Location>();
        Set<Location> visited = new HashSet<Location>();

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Location current = queue.poll();
            reachable.add(current);

            List<Route> routes = adjList.get(current);
            for (int i = 0; i < routes.size(); i++) {
                Location neighbor = routes.get(i).getDestination();
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }

        return reachable;
    }

    /**
     * Helper class for Dijkstra's PriorityQueue so entries are automatically
     * ordered by smallest distance without using lambdas.
     */
    private static class NodeDistance implements Comparable<NodeDistance> {
        private Location location;
        private int distance;

        public NodeDistance(Location location, int distance) {
            this.location = location;
            this.distance = distance;
        }

        @Override
        public int compareTo(NodeDistance other) {
            if (this.distance < other.distance) {
                return -1;
            } else if (this.distance > other.distance) {
                return 1;
            } else {
                return 0;
            }
        }
    }

    /**
     * Finds the shortest total distance (in meters) from 'start' to 'target'
     * using Dijkstra's Algorithm. Returns -1 if target is not reachable.
     *
     * How Dijkstra's Algorithm works:
     * 1. Store the best-known distance to every location in a HashMap initialized to
     *    Integer.MAX_VALUE (infinity), except start which has distance 0.
     * 2. Insert (start, 0) into a PriorityQueue ordered by smallest distance first.
     * 3. Repeatedly poll the closest location from the PriorityQueue:
     *    - If it equals target, return its distance (guaranteed shortest).
     *    - If this entry is outdated (distance > recorded distance), skip it.
     *    - Otherwise, relax every neighbor edge: if currentDist + route.getDistance()
     *      is smaller than the neighbor's recorded distance, update the HashMap and
     *      push the new (neighbor, newDist) into the PriorityQueue.
     * 4. If the PriorityQueue empties without reaching target, return -1.
     */
    public int findShortestDistance(Location start, Location target) {
        if (start == null || target == null) {
            return -1;
        }
        if (!adjList.containsKey(start) || !adjList.containsKey(target)) {
            return -1;
        }

        Map<Location, Integer> distances = new HashMap<Location, Integer>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<NodeDistance>();

        // Initialize every location's shortest distance to infinity
        for (int i = 0; i < locationList.size(); i++) {
            distances.put(locationList.get(i), Integer.MAX_VALUE);
        }

        distances.put(start, 0);
        pq.add(new NodeDistance(start, 0));

        while (!pq.isEmpty()) {
            NodeDistance currentEntry = pq.poll();
            Location current = currentEntry.location;
            int currentDist = currentEntry.distance;

            if (current.equals(target)) {
                return currentDist;
            }

            // Skip stale entries that already have a shorter recorded distance
            if (currentDist > distances.get(current)) {
                continue;
            }

            List<Route> routes = adjList.get(current);
            for (int i = 0; i < routes.size(); i++) {
                Route route = routes.get(i);
                Location neighbor = route.getDestination();
                int newDist = currentDist + route.getDistance();

                Integer recordedDist = distances.get(neighbor);
                if (recordedDist == null || newDist < recordedDist) {
                    distances.put(neighbor, newDist);
                    pq.add(new NodeDistance(neighbor, newDist));
                }
            }
        }

        return -1;
    }
}
