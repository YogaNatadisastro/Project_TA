package com.example.cat_apps_ta.utils

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.Observer

class CombinedLoadingLiveData(
    private val a: LiveData<Boolean>,
    private val b: LiveData<Boolean>
) : MediatorLiveData<Boolean>() {

    private val combinedObserver = Observer<Boolean> {
        value = (a.value == true) || (b.value == true)
    }

    init {
        addSource(a,combinedObserver)
        addSource(b, combinedObserver)
        value = (a.value == true) || (b.value == true)
    }

}