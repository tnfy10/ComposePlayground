package xyz.myeoru.composeplayground.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. Entity: DB에 저장될 데이터 (간단하게 '강도' 값 하나만 저장)
@Entity(tableName = "stress_test")
data class StressEntity(
    @PrimaryKey val id: Int = 0, // 항상 0번 ID만 사용 (단일 행 업데이트)
    val intensity: Float // 슬라이더 값 (0.0 ~ 100.0)
)

// 2. DAO: 데이터 접근 객체
@Dao
interface StressDao {
    @Query("SELECT * FROM stress_test WHERE id = 0")
    fun getIntensityFlow(): Flow<StressEntity?>

    // 값이 없으면 넣고, 있으면 수정 (Upsert)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateIntensity(entity: StressEntity)

    // 초기화용
    @Query("DELETE FROM stress_test")
    suspend fun clear()
}

// 3. Database: 데이터베이스 홀더
@Database(entities = [StressEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stressDao(): StressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "playground_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}