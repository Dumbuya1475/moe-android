package com.example.data

data class BuddyMessage(
    val id: String,
    val fromBuddy: Boolean,
    val text: String,
    val isSampleNotice: Boolean = false,
)

interface MiTichaBuddyRepository {
    suspend fun replyTo(question: String): String
}

class SampleMiTichaBuddyRepository : MiTichaBuddyRepository {
    override suspend fun replyTo(question: String): String {
        val normalized = question.lowercase()
        return when {
            "krio" in normalized || "riverbank" in normalized || "fen" in normalized ->
                "Sample response: In Krio, 'Luk watin ar fen!' means 'Look what I found!' And 'riverbank' means the grassy edge right next to the river."
            "anansi" in normalized || "pot" in normalized || "story" in normalized ->
                "Sample response: In 'Anansi & the magic pot', Anansi discovers that kind words and sharing make every treat twice as joyful!"
            "safe" in normalized || "online" in normalized || "media" in normalized ->
                "Sample response: Media Detective tip! Always ask a trusted parent or teacher before sharing your name, school, or photo online."
            "math" in normalized || "muffin" in normalized || "divide" in normalized ->
                "Sample response: If 4 friends share 8 muffins equally, each friend gets 2 muffins because 4 groups of 2 make 8!"
            else ->
                "Sample response: Hi explorer! Try asking me about Krio words like 'riverbank', 'Anansi & the magic pot', staying safe online, or sharing 8 muffins."
        }
    }
}
