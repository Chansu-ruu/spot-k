package com.spotk.di

import com.barabara.core.application.Clock
import com.barabara.core.application.CommitReviewUseCase
import com.barabara.core.application.IdentifierGenerator
import com.barabara.core.application.LearningRepository
import com.barabara.core.application.RandomSource
import com.barabara.core.application.QuizRunPort
import com.spotk.platform.RoomQuizRunRepository
import com.barabara.core.application.QuizEngine
import com.barabara.core.application.ReviewSchedulePolicy
import com.barabara.core.application.SessionPlanner
import com.barabara.core.application.SignContentPort
import com.barabara.core.application.SignCatalogPort
import com.barabara.core.application.StartSessionUseCase
import com.barabara.core.application.LoadActiveSessionUseCase
import com.barabara.core.application.CaptureSignUseCase
import com.barabara.core.application.CapturedSignPort
import com.barabara.core.application.CapturedSignCollectionPort
import com.barabara.core.application.MutableCapturedSignCollectionPort
import com.barabara.core.application.LoadCapturedSignCollectionUseCase
import com.barabara.core.application.UpdateCapturedSignUseCase
import com.barabara.core.application.DeleteCapturedSignUseCase
import com.barabara.core.application.LearningStatsUseCase
import com.barabara.core.application.KoreanTextRecognitionPort
import com.barabara.core.application.ConfirmedCapturePort
import com.barabara.core.application.ConfirmCapturedSignUseCase
import com.barabara.core.application.RecognizeSignUseCase
import com.barabara.core.application.AcknowledgeMeaningUseCase
import com.barabara.core.application.SignCategoryClassifier
import com.barabara.core.application.TierCalculator
import com.barabara.core.application.LearnerProfilePort
import com.barabara.core.application.LoadLearnerProfileUseCase
import com.barabara.core.application.UpdateLearnerProfileUseCase
import com.barabara.core.application.SavedPocketPort
import com.barabara.core.application.ToggleSavedPocketUseCase
import com.barabara.core.application.LoadSavedPocketUseCase
import com.spotk.platform.AndroidClock
import com.spotk.platform.BundledSignContentAdapter
import android.content.Context
import androidx.room.Room
import com.spotk.platform.LearningDatabase
import com.spotk.platform.RoomLearningRepository
import com.spotk.platform.RoomCapturedSignRepository
import com.spotk.platform.MlKitKoreanTextRecognizer
import com.spotk.platform.SharedPreferencesLearnerProfile
import com.spotk.platform.SharedPreferencesSavedPocket
import com.spotk.platform.StudyStreakStore
import dagger.hilt.android.qualifiers.ApplicationContext
import com.spotk.platform.KotlinRandomSource
import com.spotk.platform.UuidIdentifierGenerator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * The only Android-level dependency graph. Replacing a demo adapter with Room,
 * DataStore, TTS, or an API later changes this module, not use cases or UI.
 */
@Module
@InstallIn(SingletonComponent::class)
object LearningModule {
    @Provides
    fun provideQuizStore(db: LearningDatabase): QuizRunPort = RoomQuizRunRepository(db)

    @Provides
    fun provideQuizEngine(): QuizEngine = QuizEngine()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LearningDatabase =
        Room.databaseBuilder(context, LearningDatabase::class.java, "spotk-learning.db")
            .addMigrations(LearningDatabase.MIGRATION_1_2, LearningDatabase.MIGRATION_2_3, LearningDatabase.MIGRATION_3_4, LearningDatabase.MIGRATION_4_5, LearningDatabase.MIGRATION_5_6, LearningDatabase.MIGRATION_6_7, LearningDatabase.MIGRATION_7_8, LearningDatabase.MIGRATION_8_9, LearningDatabase.MIGRATION_9_10)
            .build()

    @Provides
    @Singleton
    fun provideLearningRepository(db: LearningDatabase): LearningRepository = RoomLearningRepository(db)

    @Provides
    @Singleton
    fun provideRoomCapturedSignRepository(db: LearningDatabase): RoomCapturedSignRepository = RoomCapturedSignRepository(db)

    @Provides
    fun provideCapturedSignPort(repository: RoomCapturedSignRepository): CapturedSignPort = repository

    @Provides
    fun provideConfirmedCapturePort(repository: RoomCapturedSignRepository): ConfirmedCapturePort = repository

    @Provides
    fun provideRecognizeSignUseCase(recognizer: KoreanTextRecognitionPort, classifier: SignCategoryClassifier) =
        RecognizeSignUseCase(recognizer, classifier)

    @Provides @Singleton
    fun provideCapturePhotos(@ApplicationContext context: Context, db: LearningDatabase): com.barabara.core.application.CapturePhotoPort = com.spotk.platform.CapturePhotoStore(context, db)

    @Provides
    fun provideConfirmCapturedSignUseCase(store: ConfirmedCapturePort, tiers: TierCalculator, clock: Clock, photos: com.barabara.core.application.CapturePhotoPort) =
        ConfirmCapturedSignUseCase(store, tiers, clock, photos)

    @Provides
    fun provideCapturedSignCollectionPort(repository: RoomCapturedSignRepository): CapturedSignCollectionPort = repository

    @Provides
    fun provideMutableCapturedSignCollectionPort(repository: RoomCapturedSignRepository): MutableCapturedSignCollectionPort = repository

    @Provides
    fun provideLoadCapturedSignCollectionUseCase(port: CapturedSignCollectionPort): LoadCapturedSignCollectionUseCase =
        LoadCapturedSignCollectionUseCase(port)

    @Provides fun provideUpdateCapturedSignUseCase(port: MutableCapturedSignCollectionPort): UpdateCapturedSignUseCase =
        UpdateCapturedSignUseCase(port)

    @Provides fun provideDeleteCapturedSignUseCase(port: MutableCapturedSignCollectionPort, photos: com.barabara.core.application.CapturePhotoPort): DeleteCapturedSignUseCase =
        DeleteCapturedSignUseCase(port, photos)

    @Provides
    @Singleton
    fun provideLearnerProfilePort(@ApplicationContext context: Context): LearnerProfilePort =
        SharedPreferencesLearnerProfile(context)

    @Provides
    @Singleton
    fun provideSavedPocketPort(@ApplicationContext context: Context): SavedPocketPort =
        SharedPreferencesSavedPocket(context)

    @Provides
    @Singleton
    fun provideStudyStreakStore(@ApplicationContext context: Context, db: LearningDatabase): StudyStreakStore = StudyStreakStore(context, db)

    @Provides fun provideToggleSavedPocketUseCase(port: SavedPocketPort, clock: Clock): ToggleSavedPocketUseCase =
        ToggleSavedPocketUseCase(port, clock)

    @Provides fun provideLoadSavedPocketUseCase(port: SavedPocketPort): LoadSavedPocketUseCase =
        LoadSavedPocketUseCase(port)

    @Provides fun provideLoadLearnerProfileUseCase(port: LearnerProfilePort): LoadLearnerProfileUseCase =
        LoadLearnerProfileUseCase(port)

    @Provides fun provideUpdateLearnerProfileUseCase(port: LearnerProfilePort, @ApplicationContext context: Context): UpdateLearnerProfileUseCase =
        UpdateLearnerProfileUseCase(port, com.spotk.platform.ProfilePhotoStore(context))

    @Provides
    @Singleton
    fun provideKoreanTextRecognizer(@ApplicationContext context: Context): KoreanTextRecognitionPort =
        MlKitKoreanTextRecognizer(context)

    @Provides fun provideSignCategoryClassifier(): SignCategoryClassifier = SignCategoryClassifier()

    @Provides fun provideTierCalculator(): TierCalculator = TierCalculator()

    @Provides
    fun provideCaptureSignUseCase(
        recognizer: KoreanTextRecognitionPort,
        captures: CapturedSignPort,
        classifier: SignCategoryClassifier,
        tierCalculator: TierCalculator,
        clock: Clock,
    ): CaptureSignUseCase = CaptureSignUseCase(recognizer, captures, classifier, tierCalculator, clock)

    @Provides
    @Singleton
    fun provideBundledSignCatalog(): BundledSignContentAdapter = BundledSignContentAdapter()

    @Provides
    @Singleton
    fun provideSignContent(catalog: BundledSignContentAdapter): SignContentPort = catalog

    @Provides
    @Singleton
    fun provideSignCatalog(catalog: BundledSignContentAdapter): SignCatalogPort = catalog

    @Provides
    @Singleton
    fun provideClock(): Clock = AndroidClock()

    @Provides
    @Singleton
    fun provideIdentifiers(): IdentifierGenerator = UuidIdentifierGenerator()

    @Provides
    @Singleton
    fun provideRandomSource(): RandomSource = KotlinRandomSource()

    @Provides
    fun provideStartSessionUseCase(
        repository: LearningRepository,
        content: SignContentPort,
        clock: Clock,
        identifiers: IdentifierGenerator,
        random: RandomSource,
    ): StartSessionUseCase = StartSessionUseCase(
        repository = repository,
        content = content,
        clock = clock,
        identifiers = identifiers,
        planner = SessionPlanner(random),
    )

    @Provides
    fun provideLoadActiveSessionUseCase(
        repository: LearningRepository,
    ): LoadActiveSessionUseCase = LoadActiveSessionUseCase(repository)

    @Provides
    fun provideStudyReset(db: LearningDatabase): com.barabara.core.application.StudyResetPort = com.spotk.platform.RoomStudyResetStore(db)

    @Provides
    fun provideStudyHistory(repository: LearningRepository) = com.barabara.core.application.LoadStudyHistoryUseCase(repository)

    @Provides
    fun provideUndoReview(repository: LearningRepository) = com.barabara.core.application.UndoLastReviewUseCase(repository)

    @Provides
    fun provideAcknowledgeMeaning(repository: LearningRepository) = AcknowledgeMeaningUseCase(repository)

    @Provides
    fun provideCommitReviewUseCase(
        repository: LearningRepository,
        clock: Clock,
        identifiers: IdentifierGenerator,
    ): CommitReviewUseCase = CommitReviewUseCase(
        repository = repository,
        clock = clock,
        identifiers = identifiers,
        schedulePolicy = ReviewSchedulePolicy(),
    )

    @Provides
    fun provideLearningStatsUseCase(repository: LearningRepository, clock: Clock): LearningStatsUseCase =
        LearningStatsUseCase(repository, clock)
}
