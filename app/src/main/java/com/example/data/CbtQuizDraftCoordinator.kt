package com.example.data

import com.example.data.local.ActiveQuizDraftEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Serializes, checkpoints, and restores an active CBT mock exam session to Room (`active_quiz_draft`)
 * so OS background process death, phone calls, or low-RAM kills never erase a live mock attempt.
 */
object CbtQuizDraftCoordinator {

    fun toDraftEntity(session: ActiveQuizSession, nowMillis: Long = System.currentTimeMillis()): ActiveQuizDraftEntity {
        val questionsArr = JSONArray()
        session.questions.forEach { q ->
            questionsArr.put(
                JSONObject().apply {
                    put("question", q.question)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("explanation", q.explanation)
                    put("referenceTag", q.referenceTag)
                    put("subTopic", q.subTopic)
                }
            )
        }

        val answersObj = JSONObject()
        session.selectedAnswers.forEach { (idx, opt) ->
            answersObj.put(idx.toString(), opt)
        }

        val markedArr = JSONArray()
        session.markedForReview.sorted().forEach { markedArr.put(it) }

        return ActiveQuizDraftEntity(
            id = "active_draft",
            title = session.title,
            examBlueprint = session.examBlueprint,
            domain = session.domain,
            negativeMarking = session.negativeMarking,
            durationSeconds = session.durationSeconds,
            aiProviderUsed = session.aiProviderUsed,
            questionsJson = questionsArr.toString(),
            selectedAnswersJson = answersObj.toString(),
            markedForReviewJson = markedArr.toString(),
            currentIndex = session.currentIndex.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0)),
            remainingSeconds = session.remainingSeconds.coerceAtLeast(1),
            updatedAtMillis = nowMillis
        )
    }

    fun fromDraftEntity(entity: ActiveQuizDraftEntity): ActiveQuizSession? {
        return try {
            val qArr = JSONArray(entity.questionsJson)
            if (qArr.length() == 0) return null
            val questions = (0 until qArr.length()).mapNotNull { i ->
                val o = qArr.optJSONObject(i) ?: return@mapNotNull null
                val optsArr = o.optJSONArray("options") ?: return@mapNotNull null
                val opts = (0 until optsArr.length()).map { optsArr.optString(it) }
                if (opts.size < 2) return@mapNotNull null
                QuizQuestion(
                    question = o.optString("question"),
                    options = opts,
                    correctIndex = o.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex),
                    explanation = o.optString("explanation"),
                    referenceTag = o.optString("referenceTag"),
                    subTopic = o.optString("subTopic")
                )
            }
            if (questions.isEmpty()) return null

            val answersObj = JSONObject(entity.selectedAnswersJson)
            val selectedAnswers = mutableMapOf<Int, Int>()
            val keys = answersObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val qIdx = k.toIntOrNull()
                if (qIdx != null && qIdx in questions.indices) {
                    selectedAnswers[qIdx] = answersObj.optInt(k, 0)
                }
            }

            val markedArr = JSONArray(entity.markedForReviewJson)
            val marked = mutableSetOf<Int>()
            for (i in 0 until markedArr.length()) {
                val idx = markedArr.optInt(i, -1)
                if (idx in questions.indices) marked.add(idx)
            }

            ActiveQuizSession(
                title = entity.title,
                examBlueprint = entity.examBlueprint,
                domain = entity.domain,
                negativeMarking = entity.negativeMarking,
                durationSeconds = entity.durationSeconds.coerceAtLeast(60),
                questions = questions,
                aiProviderUsed = entity.aiProviderUsed,
                selectedAnswers = selectedAnswers,
                markedForReview = marked,
                currentIndex = entity.currentIndex.coerceIn(0, questions.lastIndex),
                remainingSeconds = entity.remainingSeconds.coerceAtLeast(10),
                submitted = false
            )
        } catch (_: Exception) {
            null
        }
    }
}
