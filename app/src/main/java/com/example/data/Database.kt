package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "calculations")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val encryptedExpression: String,
    val encryptedResult: String,
    val timestamp: Long = System.currentTimeMillis()
) {
    // Plain properties decrypted on demand
    val expression: String get() = CryptoHelper.decrypt(encryptedExpression)
    val result: String get() = CryptoHelper.decrypt(encryptedResult)
}

@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val encryptedValue: String
) {
    val value: String get() = CryptoHelper.decrypt(encryptedValue)
}

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculations ORDER BY timestamp DESC")
    fun getAllCalculations(): Flow<List<CalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calculation: CalculationEntity)

    @Query("DELETE FROM calculations WHERE id = :id")
    suspend fun deleteCalculationById(id: Int)

    @Query("DELETE FROM calculations")
    suspend fun clearHistory()
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings WHERE `key` = :key LIMIT 1")
    suspend fun getSettingByKey(key: String): SettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: SettingEntity)

    @Query("SELECT * FROM settings")
    fun getAllSettings(): Flow<List<SettingEntity>>
}

@Database(entities = [CalculationEntity::class, SettingEntity::class], version = 1, exportSchema = false)
abstract class SCalDatabase : RoomDatabase() {
    abstract fun calculationDao(): CalculationDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile
        private var INSTANCE: SCalDatabase? = null

        fun getDatabase(context: Context): SCalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SCalDatabase::class.java,
                    "scal_encrypted_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
