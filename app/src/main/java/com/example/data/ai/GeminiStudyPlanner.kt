package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.FunFactEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.StudyTaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiStudyPlanner {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val apiKey: String
        get() = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

    /**
     * Generates custom structured study tasks based on user goals, chosen subjects, and availability.
     */
    suspend fun generateStudyPlan(
        goal: String,
        selectedSubjects: List<String>,
        availableHoursPerDay: Float,
        preferredTime: String
    ): List<StudyTaskEntity> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateFallbackPlan(goal, selectedSubjects, availableHoursPerDay)
        }

        val prompt = """
            You are an expert AI study plan generator.
            Create a structured study plan for a student with these parameters:
            - Goal: $goal
            - Target Subjects: ${selectedSubjects.joinToString(", ")}
            - Daily Availability: $availableHoursPerDay hours ($preferredTime)
            
            Return ONLY a raw JSON array of 4-6 task objects. No markdown backticks, no markdown text.
            Each JSON object MUST have keys:
            - "title": short action-oriented task title (e.g. "Photosynthesis & Cell Energy")
            - "subject": exactly one of [Biology, Chemistry, Physics, History, Geography, Computer]
            - "description": 1 sentence specific learning outcome
            - "timeSlot": time string (e.g. "09:00 - 10:00", "11:30 - 12:15")
            - "durationMinutes": integer between 30 and 60
            - "xpValue": integer (50, 75, or 100)
        """.trimIndent()

        try {
            val responseText = callGeminiApi(prompt)
            parseStudyPlanResponse(responseText, selectedSubjects)
        } catch (e: Exception) {
            Log.e("GeminiStudyPlanner", "Error calling Gemini API for plan generation", e)
            generateFallbackPlan(goal, selectedSubjects, availableHoursPerDay)
        }
    }

    /**
     * Generates fresh AI facts or jokes for selected subjects.
     */
    suspend fun fetchFactOrJoke(subject: String): FunFactEntity = withContext(Dispatchers.IO) {
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackFact(subject)
        }

        val prompt = """
            Give a ultra-interesting 1-sentence fun educational fact or funny clean joke for the subject '$subject'.
            Return ONLY a raw JSON object with keys:
            - "category": "Fact" or "Joke"
            - "subject": "$subject"
            - "contentText": "The text content..."
        """.trimIndent()

        try {
            val responseText = callGeminiApi(prompt)
            val json = JSONObject(responseText.cleanJson())
            FunFactEntity(
                category = json.optString("category", "Fact"),
                subject = json.optString("subject", subject),
                contentText = json.optString("contentText", "Did you know learning $subject boosts problem solving skills by 40%?")
            )
        } catch (e: Exception) {
            getFallbackFact(subject)
        }
    }

    /**
     * Generates dynamic quiz questions for surprise tests or regular subject review.
     */
    suspend fun generateQuizQuestions(
        subject: String,
        count: Int = 4,
        isSurpriseTest: Boolean = false
    ): List<QuizQuestionEntity> = withContext(Dispatchers.IO) {
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getFallbackQuestions(subject, isSurpriseTest)
        }

        val prompt = """
            Generate $count high quality multiple choice quiz questions for high school/college $subject.
            Return ONLY a raw JSON array of objects with keys:
            - "questionText": string
            - "optionA": string
            - "optionB": string
            - "optionC": string
            - "optionD": string
            - "correctOptionIndex": integer (0 for A, 1 for B, 2 for C, 3 for D)
            - "explanation": 1 short sentence explanation
        """.trimIndent()

        try {
            val responseText = callGeminiApi(prompt)
            val array = JSONArray(responseText.cleanJson())
            val list = mutableListOf<QuizQuestionEntity>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    QuizQuestionEntity(
                        subject = subject,
                        questionText = obj.getString("questionText"),
                        optionA = obj.getString("optionA"),
                        optionB = obj.getString("optionB"),
                        optionC = obj.getString("optionC"),
                        optionD = obj.getString("optionD"),
                        correctOptionIndex = obj.getInt("correctOptionIndex"),
                        explanation = obj.getString("explanation"),
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
            }
            list.ifEmpty { getFallbackQuestions(subject, isSurpriseTest) }
        } catch (e: Exception) {
            getFallbackQuestions(subject, isSurpriseTest)
        }
    }

    private fun callGeminiApi(prompt: String): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
        val payload = JSONObject().apply {
            put("contents", JSONArray().put(JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            }))
        }

        val request = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("HTTP ${response.code}: ${response.message}")
            }
            val jsonString = response.body?.string() ?: ""
            val jsonObj = JSONObject(jsonString)
            val candidates = jsonObj.getJSONArray("candidates")
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            return parts.getJSONObject(0).getString("text")
        }
    }

    private fun String.cleanJson(): String {
        return this.replace("```json", "")
            .replace("```", "")
            .trim()
    }

    private fun parseStudyPlanResponse(jsonText: String, requestedSubjects: List<String>): List<StudyTaskEntity> {
        val list = mutableListOf<StudyTaskEntity>()
        val cleaned = jsonText.cleanJson()
        val array = JSONArray(cleaned)
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val subj = item.optString("subject", requestedSubjects.getOrElse(i % requestedSubjects.size) { "Biology" })
            list.add(
                StudyTaskEntity(
                    title = item.optString("title", "Study $subj"),
                    subject = subj,
                    description = item.optString("description", "Master core concepts and complete key exercises."),
                    timeSlot = item.optString("timeSlot", "${9 + i}:00 - ${9 + i}:45"),
                    durationMinutes = item.optInt("durationMinutes", 45),
                    xpValue = item.optInt("xpValue", 50)
                )
            )
        }
        return list
    }

    fun generateFallbackPlan(
        goal: String,
        selectedSubjects: List<String>,
        availableHoursPerDay: Float
    ): List<StudyTaskEntity> {
        val subjects = if (selectedSubjects.isNotEmpty()) selectedSubjects else listOf("Biology", "Physics", "Computer", "Chemistry", "History")
        val tasks = mutableListOf<StudyTaskEntity>()

        val sampleSlots = listOf("09:00 - 09:45", "10:15 - 11:00", "11:30 - 12:15", "14:00 - 14:50", "15:30 - 16:15", "17:00 - 17:45")

        val topicMap = mapOf(
            "Biology" to Pair("Photosynthesis & Plant Respiration", "Understand ATP conversion, Calvin cycle & leaf stomata mechanisms."),
            "Chemistry" to Pair("Chemical Bonding & Periodic Trends", "Master ionic vs covalent bonds and electronegativity trends."),
            "Physics" to Pair("Kinematics & Newton's Laws of Motion", "Solve velocity-time problems and force equation applications."),
            "History" to Pair("World War II Alliance Dynamics", "Analyze pivotal diplomatic decisions and timeline sequences."),
            "Geography" to Pair("Tectonic Plates & Seismic Activity", "Study continental drift, fault lines, and earthquake epicenters."),
            "Computer" to Pair("Data Structures: Arrays & Linked Lists", "Compare memory allocation, search time complexity, and Big O notation.")
        )

        val totalTasksCount = (availableHoursPerDay * 2).toInt().coerceIn(3, 6)
        for (i in 0 until totalTasksCount) {
            val subj = subjects[i % subjects.size]
            val topicPair = topicMap[subj] ?: Pair("Core Chapter Review", "Deep dive into exercise sets and key formulas.")
            tasks.add(
                StudyTaskEntity(
                    title = "$subj: ${topicPair.first}",
                    subject = subj,
                    description = topicPair.second,
                    timeSlot = sampleSlots.getOrElse(i) { "${18 + i}:00 - ${18 + i}:45" },
                    durationMinutes = 45,
                    xpValue = 50 + (i * 10)
                )
            )
        }
        return tasks
    }

    private fun getFallbackFact(subject: String): FunFactEntity {
        val facts = mapOf(
            "Biology" to "The human heart beats about 100,000 times a day! That's a lot of pumps for your Biology prep.",
            "Chemistry" to "Did you know that water expands when frozen, making ice less dense than liquid water?",
            "Physics" to "Light takes just 8 minutes and 20 seconds to travel from the Sun to Earth at 300,000 km/s!",
            "History" to "The Great Pyramid of Giza was the tallest man-made structure in the world for over 3,800 years.",
            "Geography" to "Russia spans across 11 different time zones and borders 14 different countries!",
            "Computer" to "The first computer bug was an actual real moth trapped inside a Harvard Mark II computer relay in 1947!"
        )
        return FunFactEntity(
            category = "Fact",
            subject = subject,
            contentText = facts[subject] ?: "Consistent 25-minute study intervals boost memory retention by up to 60%!"
        )
    }

    fun getFallbackQuestions(subject: String, isSurpriseTest: Boolean): List<QuizQuestionEntity> {
        val list = mutableListOf<QuizQuestionEntity>()
        when (subject) {
            "Biology" -> {
                list.add(
                    QuizQuestionEntity(
                        subject = "Biology",
                        questionText = "Which organelle is known as the powerhouse of the cell?",
                        optionA = "Nucleus", optionB = "Mitochondrion", optionC = "Ribosome", optionD = "Golgi Body",
                        correctOptionIndex = 1,
                        explanation = "Mitochondria convert glucose into cellular energy (ATP) via aerobic respiration.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
                list.add(
                    QuizQuestionEntity(
                        subject = "Biology",
                        questionText = "Which pigment absorbs sunlight during photosynthesis in plants?",
                        optionA = "Chlorophyll", optionB = "Hemoglobin", optionC = "Carotenoid", optionD = "Melanin",
                        correctOptionIndex = 0,
                        explanation = "Chlorophyll absorbs red and blue light while reflecting green light.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
            }
            "Chemistry" -> {
                list.add(
                    QuizQuestionEntity(
                        subject = "Chemistry",
                        questionText = "What is the pH level of pure distilled water at 25°C?",
                        optionA = "0", optionB = "5", optionC = "7", optionD = "14",
                        correctOptionIndex = 2,
                        explanation = "A pH of 7 represents a perfectly neutral liquid.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
                list.add(
                    QuizQuestionEntity(
                        subject = "Chemistry",
                        questionText = "Which chemical element has the symbol 'Au' on the periodic table?",
                        optionA = "Silver", optionB = "Gold", optionC = "Aluminum", optionD = "Copper",
                        correctOptionIndex = 1,
                        explanation = "Au comes from the Latin word for gold, 'Aurum'.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
            }
            "Physics" -> {
                list.add(
                    QuizQuestionEntity(
                        subject = "Physics",
                        questionText = "What is the standard value of acceleration due to gravity on Earth's surface?",
                        optionA = "9.81 m/s²", optionB = "3.00 × 10⁸ m/s", optionC = "6.67 m/s²", optionD = "100 m/s²",
                        correctOptionIndex = 0,
                        explanation = "Gravity accelerates objects downwards at approximately 9.81 m/s² on Earth.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
                list.add(
                    QuizQuestionEntity(
                        subject = "Physics",
                        questionText = "Which law states that for every action there is an equal and opposite reaction?",
                        optionA = "Newton's 1st Law", optionB = "Newton's 2nd Law", optionC = "Newton's 3rd Law", optionD = "Law of Gravity",
                        correctOptionIndex = 2,
                        explanation = "Newton's 3rd Law governs action-reaction force pairs.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
            }
            "Computer" -> {
                list.add(
                    QuizQuestionEntity(
                        subject = "Computer",
                        questionText = "What is the average time complexity of searching an item in a sorted array using Binary Search?",
                        optionA = "O(N)", optionB = "O(N log N)", optionC = "O(log N)", optionD = "O(1)",
                        correctOptionIndex = 2,
                        explanation = "Binary Search halves the search space at each step, yielding O(log N).",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
                list.add(
                    QuizQuestionEntity(
                        subject = "Computer",
                        questionText = "Which protocol is used to securely encrypt web communications between client and server?",
                        optionA = "HTTP", optionB = "HTTPS / TLS", optionC = "FTP", optionD = "SMTP",
                        correctOptionIndex = 1,
                        explanation = "HTTPS uses TLS encryption to protect transferred data.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
            }
            else -> {
                list.add(
                    QuizQuestionEntity(
                        subject = subject,
                        questionText = "Which concept is fundamental to mastering $subject?",
                        optionA = "Consistent daily practice", optionB = "Rote memorization only", optionC = "Skipping fundamentals", optionD = "Studying only before tests",
                        correctOptionIndex = 0,
                        explanation = "Active recall and spaced repetition drive long-term concept retention.",
                        isSurpriseTestQuestion = isSurpriseTest
                    )
                )
            }
        }
        return list
    }
}
