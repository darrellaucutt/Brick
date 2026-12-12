package net.aucutt.brick.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.aucutt.brick.utils.getInstalledApps

@Database(entities = [BrickDetails::class], version = 1, exportSchema = false)
abstract class BrickDatabase : RoomDatabase() {

    abstract fun brickDao(): BrickDao

    companion object {
        @Volatile
        private var INSTANCE: BrickDatabase? = null

        //not used, but if ever take this into prod, I will have to get away from
        //"android.permission.QUERY_ALL_PACKAGES" I would need a list of apps.
        val PREPOPULATED_APPS = listOf(
            BrickDetails(name = "Reddit", thePackage = "com.reddit.frontpage", enabled = false),
            BrickDetails(name = "Facebook", thePackage = "com.facebook.katana", enabled = false),
            BrickDetails(name = "LinkedIn", thePackage = "com.linkedin.android", enabled = false),
            BrickDetails(name = "Twitter (X)", thePackage = "com.twitter.android", enabled = false),
            BrickDetails(name = "Gmail", thePackage = "com.google.android.gm", enabled = false),
            BrickDetails(name = "Instagram", thePackage = "com.instagram.android", enabled = false),
            BrickDetails(name = "Discord", thePackage = "com.discord", enabled = false),
            BrickDetails(name = "Snapchat", thePackage = "com.snapchat.android", enabled = false)
        )


        fun getDatabase(context: Context): BrickDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BrickDatabase::class.java,
                    "brick_database"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            INSTANCE?.brickDao()?.insertAll(getInstalledApps(context))
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
