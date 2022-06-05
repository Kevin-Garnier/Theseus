package org.polytech.theseus;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.support.annotation.NonNull;
import org.polytech.theseus.board.Board;
import org.polytech.theseus.board.Tile;

import java.util.UUID;

public class Model {
    private static Model instance;
    private final Board board;
    private BluetoothDevice mRobot;
    private BluetoothAdapter mBtAdapter;
    private State state;
    private BluetoothServerSocket server;
    private BluetoothSocket socket;
    public static  final String BT_NAME = "theseus_connection";
    public static final UUID BT_UUID = UUID.randomUUID();

    public Model() {
        this.board = new Board(20,20);
    }
    public static Model getInstance() {
        return instance;
    }

    public void moveBoat (@NonNull Tile next) {
        board.moveBoat(next);
    }

    public void movePoseidon (@NonNull Tile next) {
        board.movePoseidon(next);
    }

    public void moveRobot (Tile next) {
        board.moveRobot(next);
    }

    public void setRobot(BluetoothDevice mRobot) {
        this.mRobot = mRobot;
    }

    public BluetoothDevice getRobot() {
        return mRobot;
    }

    public void setBtAdapter(BluetoothAdapter mBtAdapter) {
        this.mBtAdapter = mBtAdapter;
    }

    public BluetoothAdapter getBtAdapter() {
        return mBtAdapter;
    }

    public static void changeState(State state) {
        instance.state = state;
    }

    public static State getState() {
        return instance.state;
    }

    public BluetoothSocket getSocket() {
        return socket;
    }

    public void setSocket(BluetoothSocket socket) {
        this.socket = socket;
    }

    public enum State {
        BLUETOOTH_UNAVAILABLE, NO_DEVICES_FOUND
    }
}
