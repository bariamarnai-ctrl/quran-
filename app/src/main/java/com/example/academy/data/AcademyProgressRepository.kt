package com.example.academy.data

import com.example.data.local.dao.AcademyDao
import com.example.data.local.entity.AcademyStatsEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.data.local.entity.QuizAttemptEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AcademyProgressRepository(private val academyDao: AcademyDao) {

    val allProgress: Flow<List<LessonProgressEntity>> = academyDao.observeAllLessonProgress()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = academyDao.observeQuizAttempts()
    val stats: Flow<AcademyStatsEntity?> = academyDao.observeStats()

    suspend fun markLessonVisited(lessonId: String, levelNumber: Int, moduleId: String) =
        withContext(Dispatchers.IO) {
            val existing = academyDao.getLessonProgress(lessonId)
            if (existing == null) {
                academyDao.upsertLessonProgress(
                    LessonProgressEntity(
                        lessonId = lessonId,
                        levelNumber = levelNumber,
                        moduleId = moduleId,
                        lastStudiedAt = System.currentTimeMillis()
                    )
                )
            } else {
                academyDao.upsertLessonProgress(
                    existing.copy(lastStudiedAt = System.currentTimeMillis())
                )
            }
            updateStreakAndLastLesson(lessonId, levelNumber, incrementAudio = false)
        }

    suspend fun setLessonCompleted(
        lessonId: String,
        levelNumber: Int,
        moduleId: String,
        completed: Boolean
    ) = withContext(Dispatchers.IO) {
        val existing = academyDao.getLessonProgress(lessonId)
        academyDao.upsertLessonProgress(
            (existing ?: LessonProgressEntity(lessonId, levelNumber, moduleId)).copy(
                isCompleted = completed,
                lastStudiedAt = System.currentTimeMillis(),
                needsRevision = if (completed) false else existing?.needsRevision ?: false
            )
        )
        updateStreakAndLastLesson(lessonId, levelNumber, incrementAudio = false)
    }

    suspend fun recordAudioReviewed(lessonId: String, levelNumber: Int, moduleId: String) =
        withContext(Dispatchers.IO) {
            val existing = academyDao.getLessonProgress(lessonId)
            val alreadyDone = existing?.audioCompleted == true
            academyDao.upsertLessonProgress(
                (existing ?: LessonProgressEntity(lessonId, levelNumber, moduleId)).copy(
                    audioCompleted = true,
                    lastStudiedAt = System.currentTimeMillis()
                )
            )
            updateStreakAndLastLesson(lessonId, levelNumber, incrementAudio = !alreadyDone)
        }

    suspend fun recordQuizResult(
        moduleId: String,
        lessonId: String,
        score: Int,
        totalQuestions: Int
    ) = withContext(Dispatchers.IO) {
        val percent = if (totalQuestions > 0) (score * 100) / totalQuestions else 0
        academyDao.insertQuizAttempt(
            QuizAttemptEntity(
                moduleId = moduleId,
                lessonId = lessonId,
                score = score,
                totalQuestions = totalQuestions,
                scorePercent = percent,
                attemptedAt = System.currentTimeMillis()
            )
        )
        val existing = academyDao.getLessonProgress(lessonId)
        val best = maxOf(existing?.bestScorePercent ?: 0, percent)
        val needsRevision = percent < 70
        academyDao.upsertLessonProgress(
            (existing ?: LessonProgressEntity(lessonId, 1, moduleId)).copy(
                bestScorePercent = best,
                isCompleted = (existing?.isCompleted == true) || percent >= 70,
                needsRevision = needsRevision,
                lastStudiedAt = System.currentTimeMillis()
            )
        )
        updateStreakAndLastLesson(lessonId, existing?.levelNumber ?: 1, incrementAudio = false)
    }

    private suspend fun updateStreakAndLastLesson(
        lessonId: String,
        levelNumber: Int,
        incrementAudio: Boolean
    ) {
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        val current = academyDao.getStats() ?: AcademyStatsEntity()
        val nextStreak = when {
            current.lastStudyEpochDay == todayEpochDay -> current.streakDays.coerceAtLeast(1)
            current.lastStudyEpochDay == todayEpochDay - 1 -> current.streakDays + 1
            else -> 1
        }
        academyDao.upsertStats(
            current.copy(
                id = 1,
                currentLevelNumber = maxOf(current.currentLevelNumber, levelNumber),
                lastLessonId = lessonId,
                streakDays = nextStreak,
                lastStudyEpochDay = todayEpochDay,
                totalAudioLessonsCompleted = if (incrementAudio) current.totalAudioLessonsCompleted + 1 else current.totalAudioLessonsCompleted
            )
        )
    }
}
