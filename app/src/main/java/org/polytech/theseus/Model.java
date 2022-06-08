package org.polytech.theseus;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import org.polytech.theseus.ui.bluetooth.BluetoothService;

import java.util.ArrayList;

public class Model extends ViewModel {
    private final MutableLiveData<BluetoothService> bluetoothService;
    private final MutableLiveData<ArrayList<String>> bluetoothDevices;
    public Model(){
        bluetoothDevices = new MutableLiveData<>(null);
        bluetoothService = new MutableLiveData<>(null);
    }

    public void setBluetoothService(BluetoothService bluetoothService) {
        this.bluetoothService.setValue(bluetoothService);
    }

    public LiveData<BluetoothService> getBluetoothService() {
        return bluetoothService;
    }

    public void setBluetoothDevices (ArrayList<String> arr) {
        this.bluetoothDevices.setValue(arr);
    }

    public MutableLiveData<ArrayList<String>> getBluetoothDevices() {
        return bluetoothDevices;
    }
}
