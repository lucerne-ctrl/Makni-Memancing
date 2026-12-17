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

// Peta dunia berupa Graf Berbobot Tidak Berarah menggunakan Adjacency List
public class WorldMap {
    // Adjacency List: setiap pulau (Vertex) dipetakan ke daftar rute tetangganya (Edge)
    private Map<Location, List<Route>> adjList;
    private List<Location> locationList;

    public WorldMap() {
        this.adjList = new HashMap<Location, List<Route>>();
        this.locationList = new ArrayList<Location>();
    }

    // Tambah vertex pulau baru jika belum ada
    public void addLocation(Location location) {
        if (location == null) {
            return;
        }
        if (!adjList.containsKey(location)) {
            adjList.put(location, new ArrayList<Route>());
            locationList.add(location);
        }
    }

    // Mengembalikan objek Location berdasarkan indeks berbasis 0 dari location.txt
    // (null jika di luar batas)
    public Location getLocationByIndex(int index) {
        if (index < 0 || index >= locationList.size()) {
            return null;
        }
        return locationList.get(index);
    }

    // Mencari simpul Location yang sudah terdaftar berdasarkan nama (tidak peka
    // huruf besar/kecil)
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

    // Mengembalikan Location yang sudah ada di graf, atau membuat serta
    // menambahkannya jika belum ada
    public Location getOrCreateLocation(String name) {
        Location existing = getLocationByName(name);
        if (existing != null) {
            return existing;
        }
        Location newLocation = new Location(name.trim());
        addLocation(newLocation);
        return newLocation;
    }

    // Tambah rute dua arah (Undirected Edge) antara pulau a dan b dengan jarak (meter)
    public void addRoute(Location a, Location b, int distance) {
        if (a == null || b == null || distance < 0) {
            return;
        }

        addLocation(a);
        addLocation(b);

        adjList.get(a).add(new Route(b, distance));
        adjList.get(b).add(new Route(a, distance));
    }

    // Baca baris valid berikutnya (lewati baris kosong dan komentar '#')
    private String readNextValidLine(Scanner scanner) {
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                return line;
            }
        }
        return null;
    }

    // Muat daftar pulau dan rute dari location.txt ke dalam Adjacency List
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
                // Format 2: Dipisahkan koma (PulauA,PulauB,JarakMeter)
                parseCommaRouteLine(firstLine);
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    parseCommaRouteLine(line);
                }
            } else {
                // Format 1: Jumlah simpul N diikuti daftar nama, lalu jumlah sisi M diikuti
                // daftar rute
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

    // Method bantu untuk mem-parsing satu baris rute berformat CSV:
    // PulauA,PulauB,JarakMeter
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

    // Mengembalikan salinan daftar seluruh simpul pulau yang ada di peta
    public List<Location> getAllLocations() {
        return new ArrayList<Location>(locationList);
    }

    // Mengembalikan daftar sisi (Route) tetangga yang terhubung langsung dari suatu
    // pulau
    public List<Route> getRoutesFrom(Location location) {
        if (location == null || !adjList.containsKey(location)) {
            return new ArrayList<Route>();
        }
        return adjList.get(location);
    }

    // Cek keterjangkauan pulau tujuan dari pulau asal menggunakan BFS (Queue + visited)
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

    // Ambil semua pulau yang dapat dijangkau dari 'start' menggunakan BFS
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

    // Kelas bantu untuk PriorityQueue (Min-Heap) pada Algoritma Dijkstra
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

    // Cari jarak terpendek (meter) dari 'start' ke 'target' menggunakan Dijkstra (-1 jika tak terjangkau)
    public int findShortestDistance(Location start, Location target) {
        if (start == null || target == null) {
            return -1;
        }
        if (!adjList.containsKey(start) || !adjList.containsKey(target)) {
            return -1;
        }

        // Tabel jarak terpendek sementara dari 'start' ke setiap simpul pulau
        Map<Location, Integer> distances = new HashMap<Location, Integer>();
        // Antrean prioritas (Min-Heap) untuk selalu memilih simpul dengan jarak minimum
        PriorityQueue<NodeDistance> pq = new PriorityQueue<NodeDistance>();

        // Tahap 1: Inisialisasi seluruh jarak simpul ke nilai tak hingga (infinity)
        for (int i = 0; i < locationList.size(); i++) {
            distances.put(locationList.get(i), Integer.MAX_VALUE);
        }

        // Jarak dari simpul asal ke dirinya sendiri adalah 0
        distances.put(start, 0);
        pq.add(new NodeDistance(start, 0));

        while (!pq.isEmpty()) {
            // Tahap 2: Ambil simpul dengan jarak akumulatif paling minimum
            NodeDistance currentEntry = pq.poll();
            Location current = currentEntry.location;
            int currentDist = currentEntry.distance;

            if (current.equals(target)) {
                return currentDist;
            }

            // Abaikan entri lama (stale) apabila sudah ditemukan jalur yang lebih pendek
            if (currentDist > distances.get(current)) {
                continue;
            }

            // Tahap 3: Relaksasi sisi (Edge Relaxation) pada seluruh tetangga di Adjacency
            // List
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
