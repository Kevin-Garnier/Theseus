package org.polytech.theseus;

import android.bluetooth.BluetoothDevice;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;

public class Model extends ViewModel {
    private final MutableLiveData<BluetoothService> bluetoothService;
    private final MutableLiveData<ArrayList<BluetoothDevice>> bluetoothDevices;
    private final MutableLiveData<BluetoothDevicesAdapter> bluetoothDevicesAdapter;

    public Model() {
        bluetoothDevices = new MutableLiveData<>(null);
        bluetoothDevices.setValue(new ArrayList<>());
        bluetoothService = new MutableLiveData<>(null);
        bluetoothDevicesAdapter = new MutableLiveData<>();
    }

    public LiveData<BluetoothService> getBluetoothService() {
        return bluetoothService;
    }

    public void setBluetoothService(BluetoothService bluetoothService) {
        this.bluetoothService.setValue(bluetoothService);
    }

    public LiveData<ArrayList<BluetoothDevice>> getBluetoothDevices() {
        return bluetoothDevices;
    }

    public void setBluetoothDevices(ArrayList<BluetoothDevice> arr) {
        this.bluetoothDevices.setValue(arr);
    }

    public LiveData<BluetoothDevicesAdapter> getBluetoothDevicesAdapter() {
        return bluetoothDevicesAdapter;
    }

    public void setBluetoothDevicesAdapter(BluetoothDevicesAdapter adapter) {
        bluetoothDevicesAdapter.setValue(adapter);
    }
}
