package com.antrianlive.app.ui.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.antrianlive.app.AntrianLiveApp

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { antrianApp().container.let { PlacesViewModel(it.placeRepository, it.crowdForecaster) } }
        initializer { ContributeViewModel(antrianApp().container) }
        initializer { AssistantViewModel(antrianApp().container) }
    }
}

private fun CreationExtras.antrianApp(): AntrianLiveApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AntrianLiveApp
