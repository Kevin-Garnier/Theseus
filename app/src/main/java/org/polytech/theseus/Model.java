package org.polytech.theseus;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;

public class Model extends ViewModel {
    private final MutableLiveData<BluetoothService> bluetoothService;
    private final MutableLiveData<ArrayList<String>> bluetoothDevices;

    public Model() {
        bluetoothDevices = new MutableLiveData<>(null);
        bluetoothService = new MutableLiveData<>(null);
    }

    public LiveData<BluetoothService> getBluetoothService() {
        return bluetoothService;
    }

    public void setBluetoothService(BluetoothService bluetoothService) {
        this.bluetoothService.setValue(bluetoothService);
    }

    public MutableLiveData<ArrayList<String>> getBluetoothDevices() {
        return bluetoothDevices;
    }

    public void setBluetoothDevices(ArrayList<String> arr) {
        this.bluetoothDevices.setValue(arr);
    }
}
