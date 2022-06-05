package org.polytech.theseus.board;

public class Tile {
    private boolean boatOn;

    public Tile() {
        boatOn = false;
    }

    public void setBoatOn(boolean boatOn) {
        this.boatOn = boatOn;
    }

    public boolean isBoatOn() {
        return boatOn;
    }
}
