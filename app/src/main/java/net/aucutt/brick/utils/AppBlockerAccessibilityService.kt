package net.aucutt.brick.utils
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import net.aucutt.brick.data.BrickDatabase
import net.aucutt.brick.data.BrickRepository
import net.aucutt.brick.data.BrickRepositoryImpl

class AppBlockerAccessibilityService : AccessibilityService() {

    private lateinit var repository: BrickRepository
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private var blockedPackages = setOf<String>()

    override fun onCreate() {
        super.onCreate()

        // Access the shared Repository
        repository = BrickRepositoryImpl(
            BrickDatabase.getDatabase(applicationContext).brickDao()
        )

        // Reactively observe changes in Room DB
        serviceScope.launch {
            repository.getBrickDetails().collect { brickList ->
                // Filter and update list of active blocked packages
                blockedPackages = brickList
                    .filter { it.enabled }
                    .map { it.thePackage }
                    .toSet()
            }
        }
    }


    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Check if the event is an app launch or window change
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return

            // If the launched package is in our blocked list
            if (blockedPackages.contains(packageName)) {
                // Instantly send the user back to the Home screen
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
        }
    }

    override fun onInterrupt() {
        // Required by AccessibilityService; called if the system interrupts your service
    }
}