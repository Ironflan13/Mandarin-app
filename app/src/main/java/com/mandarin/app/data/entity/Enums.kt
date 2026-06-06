package com.mandarin.app.data.entity

enum class LearnableType { COMPONENT, CHARACTER, WORD, SENTENCE, GRAMMAR }

enum class ComponentType { RADICAL, PHONETIC, SEMANTIC }

enum class ComponentRole { SEMANTIC, PHONETIC, UNKNOWN }

enum class PartOfSpeech {
    NOUN, VERB, ADJECTIVE, ADVERB, CLASSIFIER,
    CONJUNCTION, PARTICLE, PRONOUN, PREPOSITION, INTERJECTION, OTHER
}

enum class PinyinFadeMode { ALWAYS, FADE_ON_MASTERY, OFF }
