package src.model;

import java.util.Objects;

/**
 * Merepresentasikan satu lokasi/pulau sebagai simpul (Vertex) pada struktur data Graph
 * peta dunia ({@link src.graph.WorldMap}).
 * Method {@code equals()} dan {@code hashCode()} di-override berdasarkan nama pulau
 * (tidak peka huruf besar/kecil) agar objek Location dapat digunakan secara aman sebagai
 * kunci (key) pada HashMap Adjacency List, HashSet 'visited' BFS, dan peta jarak Dijkstra.
 */
public class Location {
    // Nama unik pulau/lokasi yang menjadi identitas simpul (Vertex)
    private String name;
    // Level joran minimum yang dibutuhkan pemain untuk mengunjungi lokasi ini
    private int requiredRodLevel;

    /**
     * Membuat simpul lokasi baru dengan syarat joran default level 1.
     */
    public Location(String name) {
        this(name, 1);
    }

    /**
     * Membuat simpul lokasi baru dengan nama dan syarat level joran tertentu.
     */
    public Location(String name, int requiredRodLevel) {
        this.name = name;
        this.requiredRodLevel = requiredRodLevel;
    }

    public String getName() {
        return name;
    }

    public int getRequiredRodLevel() {
        return requiredRodLevel;
    }

    public void setRequiredRodLevel(int requiredRodLevel) {
        this.requiredRodLevel = requiredRodLevel;
    }

    // Kesetaraan simpul ditentukan oleh nama lokasi agar tidak terjadi duplikasi Vertex di Graph
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Location)) {
            return false;
        }
        Location other = (Location) o;
        if (this.name == null && other.name == null) {
            return true;
        }
        if (this.name == null || other.name == null) {
            return false;
        }
        return this.name.equalsIgnoreCase(other.name);
    }

    // Nilai hash konsisten dengan equals() untuk pencarian cepat O(1) di HashMap & HashSet
    @Override
    public int hashCode() {
        if (name == null) {
            return 0;
        }
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return name + " (Min. Rod Lv." + requiredRodLevel + ")";
    }
}
