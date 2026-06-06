package com.mandarin.app.data.seed

import com.mandarin.app.data.entity.CharacterEntity
import com.mandarin.app.data.entity.ComponentEntity
import com.mandarin.app.data.entity.ComponentType
import com.mandarin.app.data.entity.GrammarPointEntity
import com.mandarin.app.data.entity.PartOfSpeech
import com.mandarin.app.data.entity.SentenceEntity
import com.mandarin.app.data.entity.WordEntity

/**
 * Starter content pack: 5 components → 10 characters → 10 words → 5 sentences.
 *
 * Prerequisite chain: components are introduced first, then characters that use them,
 * then words composed of those characters, then sentences that use those words.
 * This enforces i+1 sequencing from the data layer up.
 *
 * Tone sandhi is explicitly modelled on words and sentences where the spoken
 * tones differ from citation tones (e.g. 你好 nǐ hǎo → ní hǎo, 不大 bù dà → bú dà).
 *
 * stroke_order and audio_uri are left empty/null for the starter pack;
 * they are populated when full content packs are downloaded.
 */
object SeedData {

    // -------------------------------------------------------------------------
    // Components (radicals / semantic primitives)
    // -------------------------------------------------------------------------

    val components = listOf(
        ComponentEntity(
            glyph = "氵",
            meaning = "water",
            pinyin = null,
            type = ComponentType.RADICAL,
            mnemonic = "Three water-drops on the left side of a character — any character with 氵 relates to liquid or flow.",
        ),
        ComponentEntity(
            glyph = "木",
            meaning = "tree / wood",
            pinyin = "mù",
            type = ComponentType.RADICAL,
            mnemonic = "A tree: vertical trunk, horizontal branches, and roots below.",
        ),
        ComponentEntity(
            glyph = "亻",
            meaning = "person (side form)",
            pinyin = null,
            type = ComponentType.RADICAL,
            mnemonic = "A walking person seen from the side — the left-side form of 人.",
        ),
        ComponentEntity(
            glyph = "口",
            meaning = "mouth",
            pinyin = "kǒu",
            type = ComponentType.RADICAL,
            mnemonic = "A simple square representing an open mouth.",
        ),
        ComponentEntity(
            glyph = "日",
            meaning = "sun / day",
            pinyin = "rì",
            type = ComponentType.RADICAL,
            mnemonic = "The sun with a horizontal stroke through its center.",
        ),
    )

    // -------------------------------------------------------------------------
    // Characters (single hanzi, HSK 1)
    // -------------------------------------------------------------------------

    val characters = listOf(
        CharacterEntity(
            glyph = "水",
            pinyin = "shuǐ",
            meaning = "water",
            strokeCount = 4,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 100,
            mnemonic = "The full-form of the 氵 radical: four strokes depicting water flowing.",
        ),
        CharacterEntity(
            glyph = "木",
            pinyin = "mù",
            meaning = "tree / wood",
            strokeCount = 4,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 150,
            mnemonic = "A tree with a trunk, spreading branches above and roots below.",
        ),
        CharacterEntity(
            glyph = "人",
            pinyin = "rén",
            meaning = "person",
            strokeCount = 2,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 8,
            mnemonic = "Two strokes: the two legs of a walking person.",
        ),
        CharacterEntity(
            glyph = "口",
            pinyin = "kǒu",
            meaning = "mouth / opening",
            strokeCount = 3,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 200,
            mnemonic = "A square — an open mouth ready to speak.",
        ),
        CharacterEntity(
            glyph = "日",
            pinyin = "rì",
            meaning = "sun / day",
            strokeCount = 4,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 120,
            mnemonic = "A rectangle (the sun's disc) with a line through the center.",
        ),
        CharacterEntity(
            glyph = "大",
            pinyin = "dà",
            meaning = "big / large / great",
            strokeCount = 3,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 30,
            mnemonic = "A person (人) with arms spread wide — showing how big something is.",
        ),
        CharacterEntity(
            glyph = "小",
            pinyin = "xiǎo",
            meaning = "small / little / young",
            strokeCount = 3,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 50,
            mnemonic = "A vertical stroke with two small dots on each side — tiny things beside a line.",
        ),
        CharacterEntity(
            glyph = "好",
            pinyin = "hǎo",
            meaning = "good / well / fine",
            strokeCount = 6,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 20,
            mnemonic = "Woman (女) + child (子): a mother with her child — 'good'.",
        ),
        CharacterEntity(
            glyph = "中",
            pinyin = "zhōng",
            meaning = "middle / center / China",
            strokeCount = 4,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 15,
            mnemonic = "A vertical arrow through the center of a rectangle — hitting the bullseye.",
        ),
        CharacterEntity(
            glyph = "国",
            pinyin = "guó",
            meaning = "country / nation / state",
            strokeCount = 8,
            strokeOrder = emptyList(),
            hskLevel = 1,
            frequencyRank = 35,
            mnemonic = "A jewel (玉) enclosed within a border (囗) — a nation protecting its treasure.",
        ),
    )

    // -------------------------------------------------------------------------
    // Words (HSK 1–2 vocabulary)
    // -------------------------------------------------------------------------

    val words = listOf(
        WordEntity(
            hanzi = "水",
            pinyin = "shuǐ",
            spokenPinyin = null,
            meaning = "water",
            partOfSpeech = PartOfSpeech.NOUN,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "人",
            pinyin = "rén",
            spokenPinyin = null,
            meaning = "person; people",
            partOfSpeech = PartOfSpeech.NOUN,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "大",
            pinyin = "dà",
            spokenPinyin = null,
            meaning = "big; large; great",
            partOfSpeech = PartOfSpeech.ADJECTIVE,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "小",
            pinyin = "xiǎo",
            spokenPinyin = null,
            meaning = "small; little; young",
            partOfSpeech = PartOfSpeech.ADJECTIVE,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "好",
            pinyin = "hǎo",
            spokenPinyin = null,
            meaning = "good; well; fine",
            partOfSpeech = PartOfSpeech.ADJECTIVE,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "中国",
            pinyin = "Zhōngguó",
            spokenPinyin = null,
            meaning = "China",
            partOfSpeech = PartOfSpeech.NOUN,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "日本",
            pinyin = "Rìběn",
            spokenPinyin = null,
            meaning = "Japan",
            partOfSpeech = PartOfSpeech.NOUN,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "人口",
            pinyin = "rénkǒu",
            spokenPinyin = null,
            meaning = "population",
            partOfSpeech = PartOfSpeech.NOUN,
            audioUri = null,
            hskLevel = 2,
        ),
        // 你好: third-tone sandhi — nǐ(3) + hǎo(3) → ní hǎo in speech
        WordEntity(
            hanzi = "你好",
            pinyin = "nǐ hǎo",
            spokenPinyin = "ní hǎo",
            meaning = "hello; how are you",
            partOfSpeech = PartOfSpeech.OTHER,
            audioUri = null,
            hskLevel = 1,
        ),
        WordEntity(
            hanzi = "大小",
            pinyin = "dàxiǎo",
            spokenPinyin = null,
            meaning = "size",
            partOfSpeech = PartOfSpeech.NOUN,
            audioUri = null,
            hskLevel = 2,
        ),
    )

    // -------------------------------------------------------------------------
    // Sentences (HSK 1, difficulty 1–5)
    // -------------------------------------------------------------------------

    val sentences = listOf(
        SentenceEntity(
            hanzi = "你好！",
            pinyin = "Nǐ hǎo!",
            // Third-tone sandhi: nǐ(3) + hǎo(3) → ní hǎo
            spokenPinyin = "Ní hǎo!",
            translation = "Hello!",
            audioUri = null,
            hskLevel = 1,
            difficulty = 1,
        ),
        SentenceEntity(
            hanzi = "我是中国人。",
            pinyin = "Wǒ shì Zhōngguó rén.",
            spokenPinyin = null,
            translation = "I am Chinese.",
            audioUri = null,
            hskLevel = 1,
            difficulty = 2,
        ),
        SentenceEntity(
            hanzi = "水很好喝。",
            pinyin = "Shuǐ hěn hǎo hē.",
            spokenPinyin = null,
            translation = "The water tastes good.",
            audioUri = null,
            hskLevel = 1,
            difficulty = 3,
        ),
        // 不 sandhi: bù(4) + dà(4) → bú dà
        SentenceEntity(
            hanzi = "中国很大，日本不大。",
            pinyin = "Zhōngguó hěn dà, Rìběn bù dà.",
            spokenPinyin = "Zhōngguó hěn dà, Rìběn bú dà.",
            translation = "China is very large; Japan is not large.",
            audioUri = null,
            hskLevel = 1,
            difficulty = 4,
        ),
        SentenceEntity(
            hanzi = "他是好人。",
            pinyin = "Tā shì hǎo rén.",
            spokenPinyin = null,
            translation = "He is a good person.",
            audioUri = null,
            hskLevel = 1,
            difficulty = 2,
        ),
    )

    // -------------------------------------------------------------------------
    // Grammar points
    // -------------------------------------------------------------------------

    val grammarPoints = listOf(
        GrammarPointEntity(
            name = "很 + Adjective",
            pattern = "Subject + 很 + Adjective",
            explanation = "In Mandarin, adjectives used as predicates are typically preceded by 很 (hěn, 'very'). " +
                "Unlike English, you cannot say 'water good' — you need 水很好. " +
                "When 很 is unstressed, it carries little meaning ('quite') rather than 'very'.",
            hskLevel = 1,
        ),
        GrammarPointEntity(
            name = "是 (shì) — to be",
            pattern = "Subject + 是 + Noun",
            explanation = "是 is used to link a subject to a noun or noun phrase. " +
                "It is NOT used before adjectives (use 很 + Adj instead). " +
                "Negation: 不是 (bú shì) due to 不 tone sandhi before 4th-tone syllable.",
            hskLevel = 1,
        ),
    )
}
