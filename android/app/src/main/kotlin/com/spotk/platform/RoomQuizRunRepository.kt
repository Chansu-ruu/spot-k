package com.spotk.platform

import com.barabara.core.application.QuizRunPort
import com.barabara.core.model.*
import org.json.JSONObject
import org.json.JSONArray

class RoomQuizRunRepository(private val db: LearningDatabase) : QuizRunPort {
    override fun load(): QuizRun? = db.learningDao().quizRun("active")?.let { decode(it.payload) }
    override fun history(): List<QuizRun> = db.learningDao().quizHistory().map { decode(it.payload) }
    override fun save(run: QuizRun) {
        db.runInTransaction {
            val payload = encode(run)
            val now = System.currentTimeMillis()
            db.learningDao().saveQuizRun(QuizRunRow("active", payload, now))
            if (run.finished) db.learningDao().saveQuizRun(QuizRunRow(run.id, payload, now))
        }
    }

    private fun encode(run: QuizRun): String = JSONObject().apply {
        put("id", run.id); put("mode", run.mode.name); put("cursor", run.cursor); put("hint", run.hintLevel)
        put("originalId", run.originalRunId)
        run.originalResult?.let { put("original", JSONObject().put("total", it.total).put("correct", it.correct)
            .put("wrong", JSONArray(it.incorrectSignIds.map { id -> id.value }))) }
        put("questions", JSONArray().apply { run.questions.forEach { q -> put(JSONObject()
            .put("id", q.signId.value).put("prompt", q.prompt).put("answer", q.correctAnswer)
            .put("choices", JSONArray(q.choices)).put("hint", q.hint)) } })
        put("attempts", JSONArray().apply { run.attempts.forEach { (id, attempt) -> put(JSONObject()
            .put("id", id.value).put("answer", attempt.answer ?: JSONObject.NULL)
            .put("correct", attempt.correct).put("hint", attempt.hintLevel)) } })
    }.toString()

    private fun decode(payload: String): QuizRun {
        val json = JSONObject(payload)
        val qs = json.getJSONArray("questions")
        val attempts = json.getJSONArray("attempts")
        val original = json.optJSONObject("original")?.let { obj ->
            val wrong = obj.getJSONArray("wrong")
            QuizResult(obj.getInt("total"), obj.getInt("correct"), (0 until wrong.length()).map { SignId(wrong.getString(it)) })
        }
        return QuizRun(json.getString("id"), QuizMode.valueOf(json.getString("mode")),
            (0 until qs.length()).map { index ->
                val q = qs.getJSONObject(index); val choices = q.getJSONArray("choices")
                QuizQuestion(SignId(q.getString("id")), q.getString("prompt"), q.getString("answer"),
                    (0 until choices.length()).map { choices.getString(it) }, q.getString("hint"))
            }, json.getInt("cursor"), (0 until attempts.length()).associate { index ->
                val a = attempts.getJSONObject(index)
                SignId(a.getString("id")) to QuizAttempt(if (a.isNull("answer")) null else a.getString("answer"),
                    a.getBoolean("correct"), a.getInt("hint"))
            }, json.getInt("hint"), original, if (json.isNull("originalId")) null else json.getString("originalId"))
    }
}
