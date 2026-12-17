package src.graph;

import src.model.Location;

// Edge (sisi) berbobot pada Graph: menyimpan pulau tujuan dan jarak (meter)
public class Route {
    private Location destination;
    private int distance;

    public Route(Location destination, int distance) {
        this.destination = destination;
        this.distance = distance;
    }

    public Location getDestination() {
        return destination;
    }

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
