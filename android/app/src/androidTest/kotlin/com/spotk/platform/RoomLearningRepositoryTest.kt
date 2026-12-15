package com.spotk.platform

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.barabara.core.model.CardProgress
import com.barabara.core.model.Exposure
import com.barabara.core.model.ExposureId
import com.barabara.core.model.LearningSession
import com.barabara.core.model.LearningState
import com.barabara.core.model.SessionId
import com.barabara.core.model.SignId
import com.barabara.core.model.CapturedSignCategory
import com.barabara.core.model.TargetRegion
import java.time.Instant
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomLearningRepositoryTest {
    @Test fun confirmedCaptureIsIdempotentAndPreservesRawOcr() {
        val store = RoomCapturedSignRepository(database)
        val capture = com.barabara.core.application.ConfirmedCapture("request-once", "content://photo",
            "우리 약국 OPEN", "약국", CapturedSignCategory.PHARMACY,
            Instant.parse("2026-10-31T00:00:00Z"), TargetRegion(.1, .2, .8, .6))
        val first = store.saveConfirmed(capture)
        val repeated = store.saveConfirmed(capture.copy(capturedAt = capture.capturedAt.plusSeconds(1)))
        assertEquals(true, first.isNew)
        assertEquals(false, repeated.isNew)
        assertEquals(1, repeated.totalCount)
        assertEquals(first.sign, repeated.sign)
        assertEquals("우리 약국 OPEN", database.learningDao().capturedSign("request-once")?.rawOcrText)
    }

    @Test fun migrationPreservesExistingCollectionRecords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "spotk-capture-migration-test.db"
        context.deleteDatabase(name)
        try {
            val helper = androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory().create(
                androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context).name(name)
                    .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(3) {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            db.execSQL("CREATE TABLE captured_signs (id TEXT NOT NULL PRIMARY KEY, imageUri TEXT NOT NULL, koreanText TEXT NOT NULL, category TEXT NOT NULL, capturedAt TEXT NOT NULL, targetLeft REAL, targetTop REAL, targetRight REAL, targetBottom REAL)")
                            db.execSQL("INSERT INTO captured_signs (id,imageUri,koreanText,category,capturedAt) VALUES ('old','content://old','약국','PHARMACY','2026-10-31T00:00:00Z')")
                        }
                        override fun onUpgrade(db: androidx.sqlite.db.SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    }).build())
            try {
                val old = helper.writableDatabase
                LearningDatabase.MIGRATION_3_4.migrate(old)
                old.query("SELECT koreanText,rawOcrText FROM captured_signs WHERE id='old'").use { rows ->
                    assertEquals(true, rows.moveToFirst())
                    assertEquals("약국", rows.getString(0))
                    assertEquals(true, rows.isNull(1))
                }
            } finally { helper.close() }
        } finally { context.deleteDatabase(name) }
    }
    @Test fun identicalPhotoAndWordDoesNotRaiseCollectionCount() {
        val captures = RoomCapturedSignRepository(database)
        val first = com.barabara.core.application.ConfirmedCapture("one", "content://photo/one", "약국", "약국",
            CapturedSignCategory.PHARMACY, Instant.EPOCH, null, "same-photo")
        val saved = captures.saveConfirmed(first)
        val duplicate = captures.saveConfirmed(first.copy(requestId = "two", imageUri = "content://photo/two"))
        assertEquals(saved.sign.id, duplicate.sign.id)
        assertEquals(1, duplicate.totalCount)
        assertEquals(false, duplicate.isNew)
    }

    @Test fun editingRecognizedTextClearsOldTargetBox() {
        val captures = RoomCapturedSignRepository(database)
        val saved = captures.save("content://photo", "약국", CapturedSignCategory.PHARMACY, Instant.EPOCH,
            TargetRegion(.1, .1, .8, .4))
        val corrected = captures.update(saved.sign.id, "카페", CapturedSignCategory.CAFE)
        assertEquals(null, corrected.targetRegion)
    }

    @Test fun resettingStudyPreservesCapturedSignsAndRotatesTheStreakScope() {
        val captures = RoomCapturedSignRepository(database)
        captures.save("content://keep", "약국", CapturedSignCategory.PHARMACY, Instant.EPOCH, null)
        repository.inTransaction { saveProgress(SignId("gimbap"), CardProgress(LearningState.LEARNING)) }
        val reset = RoomStudyResetStore(database)
        reset.resetLearning()
        assertEquals(true, repository.inTransaction { allProgress().isEmpty() })
        assertEquals(1, captures.capturedSigns().size)
        val firstKey = database.learningDao().studyResetKey()
        assertEquals(true, !firstKey.isNullOrBlank())
        reset.resetLearning()
        assertEquals(true, firstKey != database.learningDao().studyResetKey())
    }

    private lateinit var database: LearningDatabase
    private lateinit var repository: RoomLearningRepository

    @Before fun setUp() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LearningDatabase::class.java)
            .allowMainThreadQueries().build()
        repository = RoomLearningRepository(database)
    }

    @After fun tearDown() { database.close() }

    @Test fun sessionAndProgressSurviveRepositoryRecreation() {
        val sign = SignId("gimbap")
        val session = LearningSession(SessionId("session"), null, listOf(sign),
            listOf(Exposure(ExposureId("exposure"), sign)), startedAt = Instant.parse("2026-10-27T00:00:00Z"))
        repository.inTransaction {
            saveSession(session)
            saveProgress(sign, CardProgress(LearningState.REVIEW, 1, Instant.parse("2026-10-28T00:00:00Z")))
        }

        val reopened = RoomLearningRepository(database)
        reopened.inTransaction {
            assertEquals(session, activeSession())
            assertEquals(LearningState.REVIEW, progressFor(sign).state)
        }
    }

    @Test fun exceptionRollsBackAllWrites() {
        val sign = SignId("gimbap")
        runCatching {
            repository.inTransaction {
                saveProgress(sign, CardProgress(LearningState.LEARNING))
                error("simulate failure")
            }
        }
        assertEquals(CardProgress(), repository.inTransaction { progressFor(sign) })
    }

    @Test fun savedProgressRemainsAfterDatabaseIsClosedAndReopened() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "spotk-persistence-test.db"
        context.deleteDatabase(name)
        try {
            val first = Room.databaseBuilder(context, LearningDatabase::class.java, name).allowMainThreadQueries().build()
            RoomLearningRepository(first).inTransaction { saveProgress(SignId("gimbap"), CardProgress(LearningState.REVIEW, 2)) }
            first.close()

            val second = Room.databaseBuilder(context, LearningDatabase::class.java, name).allowMainThreadQueries().build()
            try {
                assertEquals(2, RoomLearningRepository(second).inTransaction { progressFor(SignId("gimbap")).knowStreak })
            } finally {
                second.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test fun capturedSignsPersistWithTheirRecognizedCategoryAndCount() {
        val captures = RoomCapturedSignRepository(database)

        val first = captures.save(
            imageUri = "content://sign/one",
            koreanText = "동네 약국",
            category = CapturedSignCategory.PHARMACY,
            capturedAt = Instant.parse("2026-10-27T00:00:00Z"),
            targetRegion = TargetRegion(.1, .1, .8, .4),
        )
        val second = captures.save(
            imageUri = "content://sign/two",
            koreanText = "카페",
            category = CapturedSignCategory.CAFE,
            capturedAt = Instant.parse("2026-10-27T00:01:00Z"),
            targetRegion = null,
        )

        assertEquals(1, first.totalCount)
        assertEquals(2, second.totalCount)
        assertEquals(CapturedSignCategory.CAFE, second.sign.category)
        assertEquals("카페", second.sign.koreanText)
        assertEquals(TargetRegion(.1, .1, .8, .4), captures.capturedSigns().last().targetRegion)
        assertEquals(listOf("카페", "동네 약국"), captures.capturedSigns().map { it.koreanText })
    }
}
