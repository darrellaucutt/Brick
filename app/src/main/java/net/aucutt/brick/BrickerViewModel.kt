package net.aucutt.brick

import android.app.Application
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import androidx.lifecycle.AndroidViewModel

class BrickerViewModel(application: Application) : AndroidViewModel(application) {

    private val dpm = application.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val adminComponent = ComponentName(application, BrickReceiver::class.java)

    fun processBrickInfo(brickInfo: BrickInfo) {
        val appList = mutableListOf<String>()

        if (brickInfo.reddit) {
            appList.add("com.reddit.frontpage")
        }
        brickThese(appList)
    }

    fun brickThese(brickList: List<String>) {
        if (brickList.isNotEmpty()) {
            dpm.setPackagesSuspended(adminComponent, brickList.toTypedArray(), true)
        }
    }
}
