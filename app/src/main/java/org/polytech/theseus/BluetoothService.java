package org.polytech.theseus;

import android.bluetooth.*;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.annotation.NonNull;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class BluetoothService {

    private final static String TAG = "BluetoothService";
    private static final String NAME = "BluetoothServiceSecure";
    private static final UUID UUID = java.util.UUID.fromString("01c008c7-5591-4ecd-ba35-bde2fd8437f7");
    private final static int REQUEST_ENABLE_BLUETOOTH = 8;
    private final static int SELECT_DEVICE_FOR_CHOOSE = 0;
    private final static int NONE = 0, LISTENING = 1, CONNECTING = 2, CONNECTED = 3;
    private BluetoothAdapter adapter;
    private ConnectThread connectThread;
    private AcceptThread acceptThread;
    private ConnectedThread connectedThread;
    private int state;
    private int newState;
    private final Handler handler;
    private final Context context;

    public BluetoothService(@NonNull Context context, @NonNull
            Handler handler) {
        BluetoothManager manager = context.getSystemService(BluetoothManager.class);
        adapter = manager.getAdapter();
        state = NONE;
        newState = state;
        this.handler = handler;
        this.context = context;
    }

    private void startLink(BluetoothSocket socket, BluetoothDevice device) {
        Log.d(TAG,"startLink() begin");
        if (connectThread != null) connectThread.cancel();
        if (connectedThread!= null) connectedThread.cancel();
        if (acceptThread != null) acceptThread.cancel();
        connectedThread = null;
        connectThread = null;
        acceptThread = null;
        connectedThread = new ConnectedThread(socket);
        connectedThread.start();

        Message message = handler.obtainMessage(Constants.MESSAGE_DEVICE_NAME);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.DEVICE_NAME,device.getName());
        message.setData(bundle);
        handler.sendMessage(message);
        updateUI();
    }

    public synchronized void stop() {
        Log.d(TAG,"stop()");
        if (connectedThread != null) connectedThread.cancel();
        if (connectThread != null) connectThread.cancel();
        if (acceptThread != null) acceptThread.cancel();
        connectThread = null;
        acceptThread = null;
        connectedThread = null;
        state = NONE;
        updateUI();
    }

    public void write(byte[] out) {
        ConnectedThread t = null;
        synchronized (this) {
            if (state != CONNECTED) return;
            t = connectedThread;
        }
        t.write(out);
    }

    private void notifyConnectionFailed() {
        Message msg = handler.obtainMessage(Constants.MESSAGE_TOAST);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.TOAST,context.getString(R.string.bt_connection_failed));
        msg.setData(bundle);
        handler.sendMessage(msg);

        state = NONE;
        updateUI();
        this.start();
    }

    private void notifyConnectionLost() {
        Message msg = handler.obtainMessage(Constants.MESSAGE_TOAST);
        Bundle bundle = new Bundle();
        bundle.putString(Constants.TOAST,context.getString(R.string.bt_connection_lost));
        state = NONE;
        updateUI();
        this.start();
    }

    private void connect(BluetoothDevice device) {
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
        Log.d(TAG, "start()");

        if (connectThread != null) {
            connectThread.cancel();
            connectThread = null;
        }

        if (connectedThread != null) {
            connectedThread.cancel();
            connectedThread = null;
        }

        if (acceptThread == null) {
            acceptThread = new AcceptThread();
            acceptThread.start();
        }

        updateUI();
    }

    private class AcceptThread extends Thread {
        private final BluetoothServerSocket mServer;

        public AcceptThread() {
            BluetoothServerSocket tmp = null;
            try {
                tmp = adapter.listenUsingRfcommWithServiceRecord(NAME, UUID);
            } catch (IOException e) {
                Log.e(TAG, "Unable to create the server", e);

            } finally {
                mServer = tmp;
                state = LISTENING;
            }
        }

        @Override
        public void run() {
            Log.d(TAG, "Connection beginning");
            setName("AcceptThread");
            BluetoothSocket socket;
            while (state != CONNECTED) {
                try {
                    socket = mServer.accept();
                } catch (IOException e) {
                    Log.e(TAG, "Unable to accept socket", e);
                    break;
                }
                if (socket != null) {
                    switch (state) {
                        case LISTENING:
                        case CONNECTING:
                            startLink(socket, socket.getRemoteDevice());
                            break;
                        case NONE:
                        case CONNECTED:
                            try {
                                socket.close();
                            } catch (IOException e) {
                                Log.e(TAG, "Unable to close the socket", e);
                            }
                            break;
                    }
                }
            }
            Log.i(TAG, "Connection ending");
        }

        private void cancel() {
            Log.d(TAG, "Cancel beginning");
            try {
                mServer.close();
            } catch (IOException e) {
                Log.e(TAG, "Unable to close the server", e);
            }
        }
    }

    private class ConnectThread extends Thread {
        private final BluetoothSocket socket;
        private final BluetoothDevice device;

        public ConnectThread(BluetoothDevice device) {
            this.device = device;
            BluetoothSocket tmp = null;
            try {
                tmp = device.createRfcommSocketToServiceRecord(UUID);
            } catch (IOException e) {
                Log.e(TAG, "Unable to create socket", e);
            } finally {
                socket = tmp;
                state = CONNECTING;
            }
        }

        @Override
        public void run() {
            Log.i(TAG, "Connect thread beginning");
            setName("ConnectThread");

            adapter.cancelDiscovery();
            try {
                socket.connect();
            } catch (IOException e) {
                Log.e(TAG, "Unable to startLink the socket", e);
                try {
                    socket.close();
                } catch (IOException ex) {
                    Log.e(TAG, "Unable to close the socket");

                }
            }

            synchronized (BluetoothService.this) {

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
            this.socket = socket;
            InputStream tmpIn = null;
            OutputStream tmpOut = null;
            try {
                tmpIn = socket.getInputStream();
                tmpOut = socket.getOutputStream();
            } catch (IOException e) {
                Log.e(TAG,"ConnectedThread - Constructor() in/outputStream getters failed",e);
            } finally {
                in = tmpIn;
                out = tmpOut;
                state = CONNECTED;
            }
        }

        @Override
        public void run() {
            Log.i(TAG,"ConnectedThread - run() begin");
            byte[] buffer = new byte[1024];
            int bufferLength;

            while (state == CONNECTED) {
                try {
                    bufferLength = in.read(buffer);
                    handler.obtainMessage(Constants.MESSAGE_READ,bufferLength,-1,buffer);
                } catch (IOException e) {
                    Log.e(TAG,"ConnectedThread - connectionLost",e);
                    break;
                }
            }
        }

        public void write(byte[] buffer) {
            try {
            out.write(buffer);
            handler.obtainMessage(Constants.MESSAGE_WRITE, -1, -1,buffer);
        } catch (IOException e) {
                Log.e(TAG,"ConnectedThread - write() : An error occurred during write",e);
            }
        }

        public void cancel() {
        try {
            socket.close();
        } catch (IOException e) {
            Log.e(TAG,"ConnectedThread - cancel() : Unable to close the socket",e);
        }
        }
    }
}
