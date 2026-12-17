package src.model;

import java.util.Objects;

// Simpul (Vertex) pulau pada Graph peta dunia
public class Location {
    private String name;
    private int requiredRodLevel;

    public Location(String name) {
        this(name, 1);
    }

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

    // Kesetaraan pulau berdasarkan nama (dipakai sebagai key di HashMap dan HashSet)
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
