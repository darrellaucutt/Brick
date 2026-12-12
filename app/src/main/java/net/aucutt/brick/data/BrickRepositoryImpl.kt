package net.aucutt.brick.data

import kotlinx.coroutines.flow.Flow

class BrickRepositoryImpl(
    private val brickDao: BrickDao
) : BrickRepository {

    override fun getBrickDetails(): Flow<List<BrickDetails>> =
        brickDao.getAllBrickDetails()

    override suspend fun saveBrickDetails(details: BrickDetails) {
        brickDao.insertOrUpdate(details)
    }

    override suspend fun updateEnabled(packageName: String, enabled: Boolean) {
        brickDao.updateEnabledStatus(packageName, enabled)
    }

    override suspend fun deleteBrickDetails(packageName: String) {
        brickDao.deleteByPackage(packageName)
    }

    override suspend fun purgeDatabase() {
       brickDao.purgeDatabase()
    }

    override suspend fun insertAll(apps: List<BrickDetails>) {
        brickDao.insertAll(apps)
    }
}
