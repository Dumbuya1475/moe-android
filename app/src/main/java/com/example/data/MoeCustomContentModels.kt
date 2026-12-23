package com.example.data

import com.example.R
import java.util.UUID

data class CustomStoryPage(
    val text: String,
    val krioText: String? = null,
    val highlightWord: String = "",
    val highlightDefinition: String = "",
)

data class CustomStory(
    val id: String = "custom_${UUID.randomUUID().toString().take(8)}",
    val title: String,
    val author: String = "Parent Story",
    val category: SkillCategory = SkillCategory.VALUES,
    val summary: String = "",
    val takeaway: String = "Reading together builds strong minds!",
    val pages: List<CustomStoryPage>,
    val coverFilePath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun toMoeStory(): MoeStory {
        val safePages = pages.filter { it.text.isNotBlank() }.ifEmpty {
            listOf(CustomStoryPage(text = title, highlightWord = title.split(" ").firstOrNull().orEmpty()))
        }
        val mappedPages = safePages.mapIndexed { idx, p ->
            val words = Regex("[A-Za-z]{3,}").findAll(p.text).map { it.value }.toList()
            val highlight = p.highlightWord.trim().ifBlank { words.lastOrNull() ?: "story" }
            val def = p.highlightDefinition.trim().ifBlank { "A special word from $title." }
            val choices = (listOf(highlight) + words.filterNot { it.equals(highlight, ignoreCase = true) }.take(2))
                .distinctBy { it.lowercase() }
                .let { list ->
                    if (list.size < 3) (list + listOf("happy", "bright", "kind")).distinctBy { it.lowercase() }.take(3)
                    else list
                }
            StoryPage(
                text = p.text.trim(),
                krioText = p.krioText?.trim()?.takeIf { it.isNotEmpty() },
                highlightWord = highlight,
                highlightDefinition = def,
                questionPromptPrefix = "Which word did we learn on page ${idx + 1}?",
                answerWord = highlight,
                choices = choices,
                sceneType = StorySceneType.ANANSI_FAMILY_FEAST,
                sceneCaption = "$title · Page ${idx + 1}",
            )
        }
        return MoeStory(
            id = id,
            title = title.trim(),
            category = category,
            storeSection = BookStoreSection.FUN_FAMILY,
            hasAudiobook = true,
            rating = 5.0,
            baseReviewCount = 1,
            priceCents = 0,
            author = author.trim().ifBlank { "Parent Story" },
            ageRange = "Family Book",
            classLevelTag = "Custom Story",
            badgeLabel = "Family Story",
            learningHighlights = listOf(
                "Created by your family",
                "Ready for Read Aloud & Solo Check",
            ),
            durationMinutes = mappedPages.size.coerceAtLeast(1),
            weekLabel = "Family",
            summary = summary.trim().ifBlank { mappedPages.first().text.take(96) },
            coverResId = R.drawable.img_ola_ball_1797478454164,
            coverFilePath = coverFilePath?.takeIf { it.isNotBlank() },
            pages = mappedPages,
            takeaway = takeaway.trim().ifBlank { "Reading together builds strong minds!" },
        )
    }
}

data class CustomWordList(
    val id: String = "wordlist_${UUID.randomUUID().toString().take(8)}",
    val title: String,
    val words: List<String>,
    val createdAt: Long = System.currentTimeMillis(),
)
