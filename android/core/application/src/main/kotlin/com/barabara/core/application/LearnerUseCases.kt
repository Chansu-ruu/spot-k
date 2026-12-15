package com.barabara.core.application

import com.barabara.core.model.LearnerProfile
import com.barabara.core.model.SavedPocketEntry
import com.barabara.core.model.SignId
import java.time.Instant

interface LearnerProfilePort {
    fun load(): LearnerProfile
    fun save(profile: LearnerProfile)
}

class LoadLearnerProfileUseCase(private val profilePort: LearnerProfilePort) {
    fun execute(): LearnerProfile = profilePort.load()
}

interface SavedPocketPort {
    fun contains(signId: SignId): Boolean
    fun save(entry: SavedPocketEntry)
    fun remove(signId: SignId)
    fun entries(): List<SavedPocketEntry>
}

class LoadSavedPocketUseCase(private val pocket: SavedPocketPort) {
    fun execute(): List<SavedPocketEntry> = pocket.entries().sortedByDescending { it.savedAt }
}

class ToggleSavedPocketUseCase(
    private val pocket: SavedPocketPort,
    private val clock: Clock,
) {
    /** Returns true when the sign is saved after the operation, false when it is removed. */
    fun execute(signId: SignId): Boolean = if (pocket.contains(signId)) {
        pocket.remove(signId)
        false
    } else {
        pocket.save(SavedPocketEntry(signId, clock.now()))
        true
    }
}

interface ProfilePhotoPort {
    fun importPhoto(sourceUri: String): String
    /** Only app-owned imported photos may be removed; external originals are untouched. */
    fun discardImportedPhoto(uri: String)
}

class UpdateLearnerProfileUseCase(private val profilePort: LearnerProfilePort, private val photos: ProfilePhotoPort? = null) {
    fun execute(nickname: String, avatarUri: String?, interfaceLocale: String): LearnerProfile {
        val old = profilePort.load()
        val draft = LearnerProfile(nickname.trim().ifEmpty { "Explorer" }, avatarUri?.takeIf { it.isNotBlank() },
            com.barabara.core.model.LocaleTag.parse(interfaceLocale).resolvedForContent())
        val oldAvatar = old.avatarUri
        val newAvatar = draft.avatarUri
        val imported = if (newAvatar != null && newAvatar != oldAvatar && photos != null)
            photos.importPhoto(newAvatar) else null
        val profile = if (imported != null) draft.copy(avatarUri = imported) else draft
        try { profilePort.save(profile) }
        catch (failure: Exception) {
            if (imported != null) runCatching { photos?.discardImportedPhoto(imported) }
            throw failure
        }
        if (oldAvatar != null && oldAvatar != profile.avatarUri) runCatching { photos?.discardImportedPhoto(oldAvatar) }
        return profile
    }
}

/** Clears study records atomically, preserving profile, favorites and captured photos. */
interface StudyResetPort { fun resetLearning() }
