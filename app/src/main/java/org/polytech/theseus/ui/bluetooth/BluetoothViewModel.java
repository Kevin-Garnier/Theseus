package org.polytech.theseus.ui.bluetooth;

import android.arch.lifecycle.LiveData;
import android.arch.lifecycle.MutableLiveData;
import android.arch.lifecycle.ViewModel;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import org.polytech.theseus.Model;

public class BluetoothViewModel extends ViewModel {

    private MutableLiveData<String> mText;
    private MutableLiveData<String> deviceName;

    public BluetoothViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("val");
    }

    public LiveData<String> getText() {
        return mText;
    }
}