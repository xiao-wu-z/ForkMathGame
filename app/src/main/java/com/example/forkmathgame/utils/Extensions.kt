package com.example.forkmathgame.utils



fun Int.getHundred(): Int {
    return this % 1000 / 100
}

fun Int.getTens(): Int {
    return this % 100 / 10
}

fun Int.getUnit(): Int {
    return this % 10
}

fun String.getCharCount(char: Char): Int {
    var count = 0
    for (i in this.indices) {
        if (this[i] == char) {
            count++
        }
    }
    return count
}