package org.polytech.theseus.ui.home;

import android.arch.lifecycle.LiveData;
import android.arch.lifecycle.MutableLiveData;
import android.arch.lifecycle.ViewModel;
import org.polytech.theseus.ui.bluetooth.BluetoothService;

public class HomeViewModel extends ViewModel {

    private MutableLiveData<String> mText;
    private MutableLiveData<BluetoothService> bluetoothService;

    public HomeViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is home fragment");
        bluetoothService = new MutableLiveData<>();
    }

    public LiveData<String> getText() {
        return mText;
    }
}