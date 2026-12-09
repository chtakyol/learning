package com.cihatakyol.learning.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun BackButton(onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.onSurface

    IconButton(
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = "Back" },
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val stroke = 2.dp.toPx()
            drawLine(
                color = color,
                start = Offset(size.width * 0.62f, size.height * 0.2f),
                end = Offset(size.width * 0.30f, size.height * 0.5f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(size.width * 0.30f, size.height * 0.5f),
                end = Offset(size.width * 0.62f, size.height * 0.8f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}
