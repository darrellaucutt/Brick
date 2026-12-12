package net.aucutt.brick.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import net.aucutt.brick.utils.getInstalledApps

class BrickerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BrickRepository = BrickRepositoryImpl(
        BrickDatabase.getDatabase(application).brickDao()
    )

    val brickDetailsList: StateFlow<List<BrickDetails>> = repository.getBrickDetails()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveBrickDetails(details: BrickDetails) {
        viewModelScope.launch {
            repository.saveBrickDetails(details)
        }
    }

    fun updateEnabled(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateEnabled(packageName, enabled)
        }
    }

    fun deleteBrickDetails(packageName: String) {
        viewModelScope.launch {
            repository.deleteBrickDetails(packageName)
        }
    }

    fun purgeAndRebuildDatabase() {
        viewModelScope.launch {
            repository.purgeDatabase()
            //TODO Insert all should keep the flag if it exists. 
            repository.insertAll( getInstalledApps( application))
        }
    }
}
