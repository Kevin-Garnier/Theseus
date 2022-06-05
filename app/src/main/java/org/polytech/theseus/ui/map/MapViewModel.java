package org.polytech.theseus.ui.map;

import android.arch.lifecycle.LiveData;
import android.arch.lifecycle.MutableLiveData;
import android.arch.lifecycle.ViewModel;
import org.polytech.theseus.Model;

public class MapViewModel extends ViewModel {

    private MutableLiveData<String> mText;
    private MutableLiveData<Model> mModel;

    public MapViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is dashboard fragment");
        mModel = new MutableLiveData<>();
        mModel.setValue(Model.getInstance());
    }

    public LiveData<String> getText() {
        return mText;
    }

    public LiveData<Model> getModel() {
        return mModel;
    }
}