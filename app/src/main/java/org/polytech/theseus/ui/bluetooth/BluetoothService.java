package org.polytech.theseus.ui.bluetooth;

import android.bluetooth.*;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import androidx.annotation.NonNull;
import org.polytech.theseus.Constants;
import org.polytech.theseus.R;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class BluetoothService {

    public final static int NONE = 0, LISTENING = 1, CONNECTING = 2, CONNECTED = 3;
    private final static String TAG = "BluetoothService";
    private static final String NAME = "BluetoothServiceSecure";
    private static final UUID MY_UUID = UUID.fromString("01c008c7-5591-4ecd-ba35-bde2fd8437f7");
    private static final UUID DEVICE_UUID = UUID.fromString("95ad0c94-dd16-4309-b920-ba188ed45aa7");
    private final BluetoothAdapter adapter;
    private final Handler handler;
    private final Context context;
    private ConnectThread connectThread;
    private ConnectedThread connectedThread;
    private int state;
    private int newState;

    public BluetoothService(@NonNull Context context, @NonNull Handler handler) {
        BluetoothManager manager = context.getSystemService(BluetoothManager.class);
        adapter = manager.getAdapter();
        state = NONE;
        newState = state;
        this.handler = handler;
        this.context = context;
    }

    private void startLink(BluetoothSocket socket, BluetoothDevice device) {
        Log.d(TAG, "startLink() begin \n state = " + state);
        if (connectThread != null) connectThread.cancel();
        if (connectedThread != null) connectedThread.cancel();
        connectedThread = null;
        connectThread = null;
        if (state == NONE) return;
        connectedThread = new ConnectedThread(socket);
        connectedThread.start();

        Message message = handler.obtainMessage(Constants.MESSAGE_DEVICE_NAME);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.DEVICE_NAME, "device.getName()");
        message.setData(bundle);
        handler.sendMessage(message);
        updateUI();
    }

    public synchronized void stop() {
        Log.d(TAG, "stop()");
        if (connectedThread != null) connectedThread.cancel();
        if (connectThread != null) connectThread.cancel();
        connectThread = null;
        connectedThread = null;
        state = NONE;
        updateUI();
    }

    public void write(byte[] out) {
        ConnectedThread t;
        synchronized (this) {
            if (state != CONNECTED) return;
            t = connectedThread;
        }
        t.write(out);
    }

    private void notifyConnectionFailed() {
        Log.d(TAG,"notify connection failed");
        Message msg = handler.obtainMessage(Constants.MESSAGE_TOAST);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.TOAST, context.getString(R.string.bt_connection_failed));
        msg.setData(bundle);
        handler.sendMessage(msg);

        state = NONE;
        updateUI();
        this.start();
    }

    private void notifyConnectionLost() {
        Log.d(TAG,"notify connection lost");
        Message msg = handler.obtainMessage(Constants.MESSAGE_TOAST);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.TOAST, context.getString(R.string.bt_connection_lost));
        state = NONE;
        msg.sendToTarget();
        updateUI();
        this.start();
    }

    public void connect(BluetoothDevice device) {
        Log.d(TAG, "Connect to : " + device.getName());

        if (state == CONNECTING) {
            if (connectThread != null) connectThread.cancel();
            connectThread = null;
        }

        if (connectedThread != null) {
            connectedThread.cancel();
            connectedThread = null;
        }
        connectThread = new ConnectThread(device);
        connectThread.start();
        updateUI();
    }

    private synchronized void updateUI() {
        state = getState();
        Log.d(TAG, "update state " + newState + " with " + state);
        newState = state;

        handler.obtainMessage(Constants.MESSAGE_STATE_CHANGE, newState, -1).sendToTarget();
    }

    public synchronized int getState() {
        return state;
    }

    public synchronized void start() {
        synchronized (this) {
            Log.d(TAG, "start()");
            adapter.enable();
            if (connectThread != null) {
                connectThread.cancel();
                connectThread = null;
            }

            if (connectedThread != null) {
                connectedThread.cancel();
                connectedThread = null;
            }

            updateUI();
        }
    }

    private class ConnectThread extends Thread {
        private final BluetoothSocket socket;
        private final BluetoothDevice device;

        public ConnectThread(BluetoothDevice device) {
            this.device = device;
            BluetoothSocket tmpSocket = null;
            try {
                Log.i(TAG,"Creation of insecure RFCOMM socket start...");
                tmpSocket = device.createInsecureRfcommSocketToServiceRecord(MY_UUID);
                Log.i(TAG,"Status : CONNECTED");
                state = CONNECTING;
            } catch (IOException e) {
                Log.e(TAG, "Unable to create socket", e);
                state = NONE;
            } finally {
                socket = tmpSocket;
            }
        }

        @Override
        public void run() {
            adapter.enable();
            if (state == NONE) {
                Log.e(TAG, "Connection failed");
                notifyConnectionFailed();
            }
            Log.i(TAG, "Connect thread beginning");
            setName("ConnectThread");

            adapter.cancelDiscovery();
            Log.d(TAG,"Device socket creation start...");
            try {
                Log.d(TAG,"Device socket connection start...");
                socket.connect();
                Log.d(TAG,"Device socket connection done");
            } catch (IOException e) {
                Log.e(TAG,"Device socket connection failed",e);
                notifyConnectionFailed();
            }

            startLink(socket, device);
        }

        private void cancel() {
            Log.d(TAG, "connectThread - cancel()");
            try {
                socket.close();
            } catch (IOException e) {
                Log.e(TAG, "connectThread - close() : Unable to close socket", e);
            }
        }
    }

    private class ConnectedThread extends Thread {
        private final BluetoothSocket socket;
        private final InputStream in;
        private final OutputStream out;

        public ConnectedThread(BluetoothSocket socket) {
            Log.d(TAG, "ConnectedThread constructor");
            this.socket = socket;
            InputStream tmpIn = null;
            OutputStream tmpOut = null;
            try {
                tmpIn = socket.getInputStream();
                tmpOut = socket.getOutputStream();
                state = CONNECTED;
            } catch (IOException e) {
                Log.e(TAG, "ConnectedThread - Constructor() inputStream getters failed", e);
            } finally {
                in = tmpIn;
            }
            try {
                tmpOut = socket.getOutputStream();
                state = CONNECTED;
            } catch (IOException e) {
                Log.e(TAG, "ConnectedThread - Constructor() outputStream getters failed", e);
            } finally {
                out = tmpOut;
            }
        }

        @Override
        public void run() {
            adapter.enable();
            Log.i(TAG, "ConnectedThread - run() begin");
            byte[] buffer = new byte[1024];
            int bufferLength;

            while (state == CONNECTED) {
                try {
                    bufferLength = in.read(buffer);
                    handler.obtainMessage(Constants.MESSAGE_READ, bufferLength, -1, buffer);
                } catch (IOException e) {
                    state = NONE;
                    Log.e(TAG, "ConnectedThread - connectionLost", e);
                    notifyConnectionLost();
                    break;
                }
            }
        }

        public void write(byte[] buffer) {
            try {
                out.write(buffer);
                handler.obtainMessage(Constants.MESSAGE_WRITE, -1, -1, buffer).sendToTarget();
            } catch (IOException e) {
                Log.e(TAG, "ConnectedThread - write() : An error occurred during write", e);
                Message msg = handler.obtainMessage(Constants.MESSAGE_TOAST);
                Bundle bundle = new Bundle();
                bundle.putString(Constants.TOAST, context.getString(R.string.data_not_send));
                state = NONE;
                msg.sendToTarget();
            }
        }

        public void cancel() {
            try {
                socket.close();
            } catch (IOException e) {
                Log.e(TAG, "ConnectedThread - cancel() : Unable to close the socket", e);
            }
        }
    }
}
