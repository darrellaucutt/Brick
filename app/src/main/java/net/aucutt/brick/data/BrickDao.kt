package net.aucutt.brick.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrickDao {
    @Query("SELECT * FROM brick_details")
    fun getAllBrickDetails(): Flow<List<BrickDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(brickDetails: BrickDetails)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(brickDetailsList: List<BrickDetails>)

    @Query("UPDATE brick_details SET enabled = :enabled WHERE thePackage = :thePackage")
    suspend fun updateEnabledStatus(thePackage: String, enabled: Boolean)

    @Query("DELETE FROM brick_details WHERE thePackage = :thePackage")
    suspend fun deleteByPackage(thePackage: String)

    @Query("DELETE FROM brick_details")
    suspend fun purgeDatabase()
}

interface BrickRepository {
    fun getBrickDetails(): Flow<List<BrickDetails>>
    suspend fun saveBrickDetails(details: BrickDetails)
    suspend fun updateEnabled(packageName: String, enabled: Boolean)
    suspend fun deleteBrickDetails(packageName: String)
    suspend fun purgeDatabase()
    suspend fun insertAll(apps: List<BrickDetails>)
}

@Entity(tableName = "brick_details")
data class BrickDetails(
    val name: String,
    @PrimaryKey val thePackage: String,
    val enabled: Boolean
)