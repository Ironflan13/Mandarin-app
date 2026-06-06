package com.mandarin.app.data.repository

import com.mandarin.app.data.entity.CharacterEntity
import com.mandarin.app.data.entity.ComponentEntity
import com.mandarin.app.data.entity.GrammarPointEntity
import com.mandarin.app.data.entity.ReviewStateEntity
import com.mandarin.app.data.entity.SentenceEntity
import com.mandarin.app.data.entity.WordEntity

/**
 * One item surfaced in the review queue: the scheduling state plus the content
 * to display. The UI pattern-matches on the subtype to render the right card.
 */
sealed class ReviewableItem {
    abstract val reviewState: ReviewStateEntity

    data class Component(
        override val reviewState: ReviewStateEntity,
        val content: ComponentEntity,
    ) : ReviewableItem()

    data class Character(
        override val reviewState: ReviewStateEntity,
        val content: CharacterEntity,
    ) : ReviewableItem()

    data class Word(
        override val reviewState: ReviewStateEntity,
        val content: WordEntity,
    ) : ReviewableItem()

    data class Sentence(
        override val reviewState: ReviewStateEntity,
        val content: SentenceEntity,
    ) : ReviewableItem()

    data class Grammar(
        override val reviewState: ReviewStateEntity,
        val content: GrammarPointEntity,
    ) : ReviewableItem()
}
