package org.polytech.theseus.board;

public class Entity {
    private Tile position;
    private final Type type;

    public Entity (Type type, Tile position) {
        this.type = type;
        this.position = position;
    }

    public Entity (Type type) {
        this(type,null);
    }

    public void setPosition(Tile position) {
        this.position = position;
    }

    public Tile getPosition() {
        return position;
    }

    enum Type {
        BOAT,POSEIDON,ROBOT
    }
}
