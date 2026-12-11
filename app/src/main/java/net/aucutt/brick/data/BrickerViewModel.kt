package net.aucutt.brick.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    fun brickThese(brickList: List<String>) {
        if (brickList.isNotEmpty()) {
            viewModelScope.launch {
                brickList.forEach { pkg ->
                    repository.saveBrickDetails(
                        BrickDetails(name = "Reddit", thePackage = pkg, enabled = true)
                    )
                }
            }
        }
    }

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
}
