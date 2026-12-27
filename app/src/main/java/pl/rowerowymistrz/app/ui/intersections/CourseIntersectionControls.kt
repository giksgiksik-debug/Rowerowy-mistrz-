package pl.rowerowymistrz.app.ui.intersections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.rowerowymistrz.app.domain.education.DiagramParticipant
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
internal fun OrderStepTracker(
    requiresStop: Boolean,
    stoppedAtLine: Boolean,
    totalPhases: Int,
    clearedPhaseCount: Int,
    onReplayStep: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (requiresStop) {
            StepPill(
                label = if (stoppedAtLine) "STOP ✓" else "STOP",
                done = stoppedAtLine,
                active = !stoppedAtLine,
                modifier = Modifier.weight(1f)
            )
        }
        for (idx in 0 until totalPhases) {
            val done = idx < clearedPhaseCount
            val active = (!requiresStop || stoppedAtLine) && idx == clearedPhaseCount
            StepPill(
                label = if (done) "${idx + 1}. ✓" else "${idx + 1}.",
                done = done,
                active = active,
                onClick = if (done) ({ onReplayStep(idx) }) else null,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StepPill(
    label: String,
    done: Boolean,
    active: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val bg = when {
        done -> BrandColors.Forest
        active -> BrandColors.Sunflower
        else -> BrandColors.SoftCardBg
    }
    val fg = when {
        done -> Color.White
        active -> BrandColors.Ink
        else -> BrandColors.MutedInk
    }
    val clickMod = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClickLabel = "Odtwórz krok $label", onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (active) BrandColors.AmberAccent else Color.Transparent),
        modifier = modifier.clip(RoundedCornerShape(50)).then(clickMod)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
internal fun ParticipantOrderButton(
    participant: DiagramParticipant,
    clearedOrder: Int?,
    onClick: () -> Unit
) {
    val isCleared = clearedOrder != null
    val dotColor = participantAccentColor(participant)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = 52.dp)
            .clickable(
                enabled = !isCleared,
                role = Role.Button,
                onClickLabel = "Wybierz ${participant.labelPl}",
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isCleared) BrandColors.GreenTint else BrandColors.White
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isCleared) BrandColors.Forest.copy(alpha = 0.55f) else BrandColors.CardBorder
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isCleared) BrandColors.Forest else dotColor)
                    .border(1.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isCleared) {
                    Text(
                        text = "$clearedOrder",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = participant.labelPl,
                    color = BrandColors.Ink,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isCleared) "Przejeżdża jako $clearedOrder." else participant.turn.labelPl,
                    color = if (isCleared) BrandColors.Forest else BrandColors.MutedInk,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                text = if (isCleared) "✓" else "→",
                color = if (isCleared) BrandColors.Forest else BrandColors.BlueAccent,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
    }
}
