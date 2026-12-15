package com.spotk.platform

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Entity(tableName = "learning_progress")
data class ProgressRow(
    @PrimaryKey val signId: String,
    val state: String,
    val knowStreak: Int,
    val dueAt: String?,
    val lastReviewedAt: String?,
)

@Entity(tableName = "learning_sessions")
data class SessionRow(
    @PrimaryKey val id: String,
    val category: String?,
    val baseSignIds: String,
    val queue: String,
    val cursor: Int,
    val status: String,
    val startedAt: String,
    val completedAt: String?,
    val pendingMeaning: String? = null,
    @ColumnInfo(defaultValue = "'NORMAL'") val mode: String = "NORMAL",
)

@Entity(tableName = "review_events")
data class ReviewEventRow(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exposureId: String,
    val signId: String,
    val choice: String,
    val createdAt: String,
    @ColumnInfo(defaultValue = "0") val voided: Boolean = false,
)

@Entity(tableName = "captured_signs", indices = [androidx.room.Index(value = ["contentHash"])])
data class CapturedSignRow(
    @PrimaryKey val id: String,
    val imageUri: String,
    val koreanText: String,
    val category: String,
    val capturedAt: String,
    val targetLeft: Double?,
    val targetTop: Double?,
    val targetRight: Double?,
    val targetBottom: Double?,
    val rawOcrText: String? = null,
    val contentHash: String? = null,
)

@Dao
interface LearningDao {
    @Query("SELECT value FROM learning_settings WHERE name = 'study-reset'")
    fun studyResetKey(): String?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveLearningSetting(row: LearningSettingRow)
    @Query("DELETE FROM learning_progress")
    fun clearProgress()
    @Query("DELETE FROM learning_sessions")
    fun clearSessions()
    @Query("DELETE FROM review_events")
    fun clearReviewEvents()
    @Query("DELETE FROM quiz_runs")
    fun clearQuizzes()

    @Query("SELECT COUNT(*) FROM captured_signs WHERE imageUri = :uri")
    fun photoReferenceCount(uri: String): Int

    @Query("SELECT * FROM captured_signs WHERE contentHash = :hash AND koreanText = :text LIMIT 1")
    fun matchingCapture(hash: String, text: String): CapturedSignRow?

    @Query("SELECT * FROM quiz_runs WHERE id = :id")
    fun quizRun(id: String): QuizRunRow?

    @Query("SELECT * FROM quiz_runs WHERE id <> 'active' ORDER BY savedAt DESC LIMIT 50")
    fun quizHistory(): List<QuizRunRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveQuizRun(row: QuizRunRow)
    @Query("SELECT * FROM learning_progress WHERE signId = :signId")
    fun progress(signId: String): ProgressRow?

    @Query("SELECT * FROM learning_progress")
    fun allProgress(): List<ProgressRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveProgress(row: ProgressRow)

    @Query("SELECT * FROM learning_sessions WHERE status = 'ACTIVE' OR pendingMeaning IS NOT NULL ORDER BY startedAt DESC LIMIT 1")
    fun activeSession(): SessionRow?

    @Query("SELECT * FROM learning_sessions WHERE id = :id")
    fun session(id: String): SessionRow?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveSession(row: SessionRow)

    @Query("SELECT * FROM review_events WHERE id = :id")
    fun event(id: String): ReviewEventRow?

    @Query("UPDATE review_events SET voided = 1 WHERE id = :id AND voided = 0")
    fun voidEvent(id: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun appendEvent(row: ReviewEventRow)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun saveCapturedSign(row: CapturedSignRow)

    @Query("SELECT COUNT(*) FROM captured_signs")
    fun capturedSignCount(): Int

    @Query("SELECT * FROM captured_signs ORDER BY capturedAt DESC")
    fun capturedSigns(): List<CapturedSignRow>

    @Query("SELECT * FROM captured_signs WHERE id = :id")
    fun capturedSign(id: String): CapturedSignRow?

    @Query("UPDATE captured_signs SET targetLeft = CASE WHEN koreanText = :text THEN targetLeft ELSE NULL END, targetTop = CASE WHEN koreanText = :text THEN targetTop ELSE NULL END, targetRight = CASE WHEN koreanText = :text THEN targetRight ELSE NULL END, targetBottom = CASE WHEN koreanText = :text THEN targetBottom ELSE NULL END, koreanText = :text, category = :category WHERE id = :id")
    fun updateCapturedSign(id: String, text: String, category: String): Int

    @Query("DELETE FROM captured_signs WHERE id = :id")
    fun deleteCapturedSign(id: String): Int
}

@Database(
    entities = [ProgressRow::class, SessionRow::class, ReviewEventRow::class, CapturedSignRow::class, QuizRunRow::class, LearningSettingRow::class],
    version = 10,
    exportSchema = false,
)
abstract class LearningDatabase : RoomDatabase() {
    abstract fun learningDao(): LearningDao

    companion object {
        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS learning_settings (name TEXT NOT NULL PRIMARY KEY, value TEXT NOT NULL)")
            }
        }
        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE captured_signs ADD COLUMN contentHash TEXT")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_captured_signs_contentHash ON captured_signs (contentHash)")
            }
        }
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE review_events ADD COLUMN voided INTEGER NOT NULL DEFAULT 0")
            }
        }
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE learning_sessions ADD COLUMN mode TEXT NOT NULL DEFAULT 'NORMAL'")
            }
        }
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS quiz_runs (id TEXT NOT NULL PRIMARY KEY, payload TEXT NOT NULL, savedAt INTEGER NOT NULL)")
            }
        }
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE learning_sessions ADD COLUMN pendingMeaning TEXT")
            }
        }
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE captured_signs ADD COLUMN rawOcrText TEXT")
            }
        }
        /** Preserves all Phase 1 learning records when the collection launches. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS captured_signs (" +
                        "id TEXT NOT NULL, imageUri TEXT NOT NULL, koreanText TEXT NOT NULL, " +
                        "category TEXT NOT NULL, capturedAt TEXT NOT NULL, PRIMARY KEY(id))",
                )
            }
        }
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE captured_signs ADD COLUMN targetLeft REAL")
                db.execSQL("ALTER TABLE captured_signs ADD COLUMN targetTop REAL")
                db.execSQL("ALTER TABLE captured_signs ADD COLUMN targetRight REAL")
                db.execSQL("ALTER TABLE captured_signs ADD COLUMN targetBottom REAL")
            }
        }
    }
}

@Entity(tableName = "quiz_runs")
data class QuizRunRow(@PrimaryKey val id: String, val payload: String, val savedAt: Long)

@Entity(tableName = "learning_settings")
data class LearningSettingRow(@PrimaryKey val name: String, val value: String)
