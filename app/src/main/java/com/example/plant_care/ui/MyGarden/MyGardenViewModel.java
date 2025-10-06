package com.example.plant_care.ui.MyGarden;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class MyGardenViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public MyGardenViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is My Garden fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}