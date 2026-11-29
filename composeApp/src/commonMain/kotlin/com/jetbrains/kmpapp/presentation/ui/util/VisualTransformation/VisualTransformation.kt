package com.jetbrains.kmpapp.presentation.ui.util.VisualTransformation

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText


val creditCardLambda = { it: AnnotatedString ->
    val trimmed = if (it.text.length >= 16) it.text.substring(0..15) else it.text
    var out = ""
    for (i in trimmed.indices) {
        out += trimmed[i]
        if (i % 4 == 3 && i != 15) out += " "
    }


    val creditCardOffsetTranslator = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            if (offset <= 3) return offset
            if (offset <= 7) return offset + 1
            if (offset <= 11) return offset + 2
            if (offset <= 16) return offset + 3
            return 19
        }

        override fun transformedToOriginal(offset: Int): Int {
            if (offset <= 4) return offset
            if (offset <= 9) return offset - 1
            if (offset <= 14) return offset - 2
            if (offset <= 19) return offset - 3
            return 16
        }
    }

    TransformedText(AnnotatedString(out), creditCardOffsetTranslator)
}

val creditCardDateLambda = { it: AnnotatedString ->
    val trimmed = if (it.text.length >= 4) it.text.substring(0..3) else it.text
    var out = ""
    for (i in trimmed.indices) {
        out += trimmed[i]
        if (i == 1 && trimmed.length > 2) out += " / "
    }


    val offsetMapping = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            if (offset <= 0) return 0
            if (offset > trimmed.length) return out.length

            return when (offset) {
                1 -> offset
                2 -> offset
                else -> {
                    3 + offset
                }
            }
        }

        override fun transformedToOriginal(offset: Int): Int {
            if (offset <= 0) return 0
            if (offset > out.length) return trimmed.length

            return when {
                offset <= 2 -> offset
                offset <= 5 -> 2
                else -> offset - 3
            }
        }
    }

    TransformedText(AnnotatedString(out), offsetMapping)
}