package com.mandarin.fsrs

enum class Rating(val value: Int) {
    AGAIN(1),
    HARD(2),
    GOOD(3),
    EASY(4);

    companion object {
        fun fromValue(v: Int): Rating = entries.first { it.value == v }
    }
}
