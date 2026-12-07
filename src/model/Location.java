package src.model;

import java.util.Objects;

public class Location {
    private final String name;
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

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Location))
            return false;
        Location location = (Location) o;
        return Objects.equals(name.toLowerCase(), location.name.toLowerCase());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return name + " (Min. Rod Lv." + requiredRodLevel + ")";
    }
}