package com.example.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.HafalanTargetEntity
import com.example.data.local.RecitationEvaluationEntity
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer

data class HafalanStatusStyle(
    val label: String,
    val containerColor: Color,
    val contentColor: Color
)

@Composable
fun rememberHafalanStatusStyle(
    target: HafalanTargetEntity,
    latestEvaluation: RecitationEvaluationEntity?
): HafalanStatusStyle {
    val neutralBg = MaterialTheme.colorScheme.surfaceContainerHigh
    val neutralFg = MaterialTheme.colorScheme.onSurfaceVariant
    return when {
        target.completed || latestEvaluation?.status == "LULUS" -> HafalanStatusStyle(
            label = "Lulus",
            containerColor = EmeraldContainer,
            contentColor = EmeraldPrimary
        )
        latestEvaluation?.status == "MUROJAAH" -> HafalanStatusStyle(
            label = "Murojaah",
            containerColor = StatusWarningContainer,
            contentColor = StatusWarning
        )
        latestEvaluation?.status == "ULANGI" -> HafalanStatusStyle(
            label = "Ulangi",
            containerColor = StatusErrorContainer,
            contentColor = StatusError
        )
        else -> HafalanStatusStyle(
            label = "Belum Dicek",
            containerColor = neutralBg,
            contentColor = neutralFg
        )
    }
}

@Composable
fun HafalanStatusBadge(
    target: HafalanTargetEntity,
    latestEvaluation: RecitationEvaluationEntity?,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val style = rememberHafalanStatusStyle(target, latestEvaluation)
    Surface(
        shape = RoundedCornerShape(50),
        color = style.containerColor,
        modifier = if (testTag != null) modifier.testTag(testTag) else modifier
    ) {
        Text(
            text = style.label,
            style = MaterialTheme.typography.labelMedium,
            color = style.contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
