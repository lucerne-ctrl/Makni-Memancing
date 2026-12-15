package src.graph;

import src.model.Location;

/**
 * Merepresentasikan sisi (Edge) berbobot pada struktur data Graph peta dunia.
 * Setiap objek Route menyimpan simpul tujuan (destination) beserta bobot (weight)
 * berupa jarak tempuh dalam satuan meter yang nantinya dikonversi menjadi biaya gold.
 */
public class Route {
    // Simpul pulau tujuan yang terhubung langsung oleh rute ini
    private Location destination;
    // Bobot (weight) sisi graf berupa jarak pelayaran dalam satuan meter
    private int distance;

    /**
     * Membuat rute baru menuju lokasi tujuan dengan bobot jarak tertentu.
     *
     * @param destination simpul (Vertex) pulau tujuan
     * @param distance    bobot (weight) jarak dalam satuan meter
     */
    public Route(Location destination, int distance) {
        this.destination = destination;
        this.distance = distance;
    }

    /**
     * Mengembalikan simpul pulau tujuan dari sisi graf ini.
     */
    public Location getDestination() {
        return destination;
    }

    /**
     * Mengembalikan bobot jarak rute dalam satuan meter.
     */
    public int getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        if (destination == null) {
            return "Unknown (" + distance + "m)";
        }
        return destination.getName() + " (" + distance + "m)";
    }
}
