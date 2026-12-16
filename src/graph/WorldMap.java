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

/**
 * Merepresentasikan peta dunia "Makni Memancing" sebagai Graf Berbobot Tidak
 * Berarah
 * (Undirected Weighted Graph) menggunakan struktur data Adjacency List (Senarai
 * Ketetanggaan).
 *
 * Konsep Struktur Data & Algoritma yang diterapkan:
 * 1. Graph: Setiap pulau/lokasi adalah Vertex (simpul) dan setiap jalur
 * pelayaran adalah
 * Edge (sisi) yang memiliki bobot (weight) berupa jarak dalam meter.
 * 2. Adjacency List: Disimpan dalam Map<Location, List<Route>> sehingga setiap
 * simpul hanya
 * menyimpan daftar tetangga yang benar-benar terhubung. Pendekatan ini jauh
 * lebih hemat
 * memori — O(V + E) — dibandingkan Adjacency Matrix — O(V^2) — karena pada peta
 * pulau
 * tidak semua pulau terhubung langsung satu sama lain (sparse graph).
 * 3. Breadth-First Search (BFS): Digunakan untuk memeriksa keterjangkauan
 * (reachability)
 * dan menelusuri seluruh pulau yang dapat diakses dari lokasi pemain.
 * 4. Algoritma Dijkstra: Digunakan untuk mencari jarak rute terpendek (shortest
 * path)
 * sehingga biaya pelayaran (gold) yang dibayar pemain selalu optimal.
 */
public class WorldMap {
    // Adjacency List (Senarai Ketetanggaan) untuk Graf Berbobot Tidak Berarah:
    // Setiap simpul Location (Vertex) dipetakan ke daftar Route (Edge berbobot)
    // tetangganya.
    private Map<Location, List<Route>> adjList;

    // Menyimpan urutan simpul pulau sesuai indeks berbasis 0 pada berkas
    // location.txt
    private List<Location> locationList;

    /**
     * Menginisialisasi peta graf kosong dengan Adjacency List berbasis HashMap.
     */
    public WorldMap() {
        this.adjList = new HashMap<Location, List<Route>>();
        this.locationList = new ArrayList<Location>();
    }

    /**
     * Menambahkan vertex lokasi baru ke dalam graf jika belum terdaftar.
     * Setiap vertex baru dibuatkan daftar tetangga (List<Route>) kosong di dalam
     * Adjacency List.
     */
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

    /**
     * Menambahkan sisi (Edge) berbobot dua arah (Undirected) antara simpul a dan
     * simpul b.
     * Karena graf bersifat tidak berarah, rute ditambahkan ke daftar ketetanggaan
     * kedua simpul
     * (a -> b dan b -> a) dengan bobot jarak yang sama.
     *
     * @param a        simpul pulau pertama
     * @param b        simpul pulau kedua
     * @param distance bobot jarak tempuh dalam satuan meter (harus non-negatif
     *                 untuk Dijkstra)
     */
    public void addRoute(Location a, Location b, int distance) {
        if (a == null || b == null || distance < 0) {
            return;
        }

        addLocation(a);
        addLocation(b);

        // Sisipkan sisi dua arah pada Adjacency List masing-masing simpul
        adjList.get(a).add(new Route(b, distance));
        adjList.get(b).add(new Route(a, distance));
    }

    // Method bantu untuk membaca baris valid berikutnya (mengabaikan baris kosong
    // dan komentar '#')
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
     * Memuat seluruh simpul (Vertex) pulau dan sisi (Edge) rute dari berkas
     * location.txt
     * menggunakan Scanner ke dalam struktur Adjacency List.
     * Mendukung dua format secara otomatis:
     * 1) Format berindeks (digunakan pada resources/location.txt saat ini):
     * N (jumlah simpul)
     * NamaLokasi0 ... NamaLokasi(N-1)
     * M (jumlah sisi)
     * indeksA indeksB jarakMeter
     * 2) Format dipisahkan koma (CSV):
     * PulauA,PulauB,JarakMeter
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

    /**
     * Memeriksa apakah pulau tujuan ('target') dapat dijangkau dari pulau asal
     * ('start')
     * menggunakan algoritma Breadth-First Search (BFS / Pencarian Melebar).
     *
     * Langkah-langkah kerja BFS:
     * 1. Masukkan simpul asal ke dalam antrean FIFO (Queue) dan tandai pada
     * himpunan
     * 'visited' (HashSet) agar simpul tidak dikunjungi berulang kali (mencegah
     * siklus tak hingga).
     * 2. Selama Queue belum kosong, keluarkan simpul terdepan (poll). Jika simpul
     * tersebut
     * sama dengan target, berarti pulau tujuan dapat dijangkau (kembalikan true).
     * 3. Telusuri seluruh tetangga dari simpul saat ini melalui Adjacency List.
     * Setiap tetangga
     * yang belum dikunjungi ditandai di 'visited' lalu dimasukkan ke belakang Queue
     * sehingga
     * penelusuran bergerak lapis demi lapis (level-by-level / transit paling
     * sedikit terlebih dahulu).
     * 4. Jika Queue habis tanpa menemukan target, kembalikan false (pulau
     * terisolasi/tak terjangkau).
     *
     * Kompleksitas waktu: O(V + E), dengan V = jumlah pulau dan E = jumlah rute.
     */
    public boolean isReachable(Location start, Location target) {
        if (start == null || target == null) {
            return false;
        }
        if (!adjList.containsKey(start) || !adjList.containsKey(target)) {
            return false;
        }

        // Antrean FIFO untuk penelusuran melebar lapis demi lapis
        Queue<Location> queue = new LinkedList<Location>();
        // Penanda simpul yang sudah dikunjungi agar tidak terjadi perulangan siklus
        Set<Location> visited = new HashSet<Location>();

        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Location current = queue.poll();

            if (current.equals(target)) {
                return true;
            }

            // Periksa seluruh simpul tetangga dari Adjacency List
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

    /**
     * Mengembalikan daftar seluruh pulau yang dapat dijangkau dari simpul 'start'
     * menggunakan penelusuran Breadth-First Search (BFS).
     * Pulau diurutkan berdasarkan lapisan jumlah transit (hop) terdekat dari lokasi
     * asal.
     * Kompleksitas waktu: O(V + E).
     */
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
     * Kelas bantu untuk entri PriorityQueue (Min-Heap) pada Algoritma Dijkstra.
     * Mengimplementasikan Comparable agar simpul dengan jarak akumulatif paling
     * kecil
     * selalu berada di urutan teratas antrean prioritas tanpa menggunakan lambda.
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
     * Mencari jarak total terpendek (dalam meter) dari pulau 'start' ke pulau
     * 'target'
     * menggunakan Algoritma Dijkstra. Mengembalikan -1 jika target tidak dapat
     * dijangkau.
     *
     * Langkah-langkah kerja Algoritma Dijkstra:
     * 1. Inisialisasi jarak: Catat jarak terbaik sementara ke semua simpul di dalam
     * HashMap
     * dengan nilai tak hingga (Integer.MAX_VALUE), kecuali simpul asal 'start'
     * bernilai 0.
     * 2. Pemilihan simpul jarak minimum: Masukkan (start, 0) ke PriorityQueue
     * (Min-Heap).
     * Pada setiap iterasi, keluarkan (poll) simpul dengan jarak akumulatif
     * terkecil.
     * - Jika simpul tersebut adalah target, jaraknya sudah dijamin paling minimum
     * (optimal).
     * - Jika entri sudah usang (currentDist > jarak tercatat di Map), lewati entri
     * tersebut.
     * 3. Relaksasi sisi (Edge Relaxation): Untuk setiap tetangga dari simpul saat
     * ini, hitung
     * kandidat jarak baru = currentDist + route.getDistance(). Jika kandidat lebih
     * kecil
     * dari jarak tercatat tetangga, perbarui HashMap dan dorong pasangan baru ke
     * PriorityQueue.
     * 4. Jika PriorityQueue kosong sebelum target ditemukan, kembalikan -1.
     *
     * Kompleksitas waktu: O((V + E) log V) dengan PriorityQueue berbasis binary
     * heap.
     */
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
