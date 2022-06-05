package org.polytech.theseus.board;

import android.support.annotation.NonNull;

public class Board {
    private final int mWidth;
    private final int mHeight;
    private final Tile[][] mTiles;
    private final Entity mBoat;
    private final Entity mPoseidon;
    private final Entity mRobot;

    public Board(int width, int height) {
        this.mWidth = width;
        this.mHeight = height;
        this.mTiles = new Tile[width][height];
        this.mBoat = new Entity(Entity.Type.BOAT);
        this.mPoseidon = new Entity(Entity.Type.POSEIDON);
        this.mRobot = new Entity(Entity.Type.ROBOT);
    }

    public void moveBoat (@NonNull Tile next) {
        moveEntity(mBoat,next);
    }

    public void movePoseidon (@NonNull Tile next) {
        moveEntity(mPoseidon,next);
    }

    public void moveRobot (Tile next) {
        moveEntity(mRobot,next);
    }

    private void moveEntity(@NonNull Entity entity, @NonNull Tile next) {
        if (entity.getPosition() != null) entity.getPosition().setBoatOn(false);
        entity.setPosition(next);
        next.setBoatOn(true);
    }
}
