package net.aucutt.brick.utils
import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import net.aucutt.brick.MainActivity
import net.aucutt.brick.data.BrickDatabase
import net.aucutt.brick.data.BrickDetails
import net.aucutt.brick.data.BrickRepository
import net.aucutt.brick.data.BrickRepositoryImpl

class AppBlockerAccessibilityService : AccessibilityService() {

    private lateinit var repository: BrickRepository
    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var blockedPackages = setOf<BrickDetails>()

    override fun onCreate() {
        super.onCreate()

        // Access the shared Repository
        repository = BrickRepositoryImpl(
            BrickDatabase.getDatabase(applicationContext).brickDao()
        )

        serviceScope.launch {
            repository.getBrickDetails().collect { brickList ->
                blockedPackages = brickList
                    .filter { it.enabled }
                    .toSet()
            }
        }
    }


    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        Log.d(LOG_TAG, "Got the call to wakeup ${event?.packageName?.toString()} ")
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            val blockedPackage = blockedPackages.filter{it.thePackage == packageName}
            if (blockedPackage.isNotEmpty())  {
             // performGlobalAction(GLOBAL_ACTION_HOME)  //vestige of original implementation
                val myIntent = Intent( this, MainActivity::class.java).apply {
                    putExtra( INTENT_TAG, true)
                    putExtra( BLOCKED_APP, blockedPackage.first().name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK  or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                Log.d( LOG_TAG, " Accessibility service wants to launch the app ")
                startActivity(myIntent)
            }
        }
    }


    override fun onInterrupt() {
        // Required by AccessibilityService; called if the system interrupts your service
    }
}