package app.reelblocker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Badge sutil del nivel de perfil ("Nv. X" + micro-barra de XP). Bajo perfil
 * visual a proposito: no compite con el numero gigante de la racha, solo deja
 * constancia de la progresion permanente ([Profile]). Tap → bottom sheet minimo con
 * el desglose de XP.
 */
@Composable
fun ProfileLevelChip(
    refreshKey: Int,
    modifier: Modifier = Modifier,
    showProgressBar: Boolean = true
) {
    val ctx = LocalContext.current
    val state = remember(refreshKey) { Profile.current(ctx) }
    var showSheet by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { showSheet = true }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = stringResource(R.string.profile_level_chip, state.level),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            letterSpacing = 0.5.sp
        )
        if (showProgressBar) {
            Spacer(Modifier.width(7.dp))
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier
                    .width(36.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            )
        }
    }

    if (showSheet) {
        ProfileLevelSheet(
            state = state,
            onDismiss = { showSheet = false }
        )
    }
}

@Composable
private fun ProfileLevelSheet(state: Profile.State, onDismiss: () -> Unit) = BastaSheet(onDismiss) { close ->
    val rank = Profile.rankForLevel(state.level)
    SheetIcon(Icons.Filled.EmojiEvents)
    SheetTitle(stringResource(R.string.profile_level_dialog_title, state.level), stringResource(rank.titleRes))
    SheetCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.profile_xp_progress, state.xpIntoLevel, state.xpForNextLevel),
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold
            )
            Track(state.progress)
            rank.next?.let { next ->
                Text(
                    stringResource(R.string.profile_next_rank, stringResource(next.titleRes), next.minLevel),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
    Text(
        stringResource(R.string.profile_level_dialog_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 16.dp)
    )
    if (ShopNav.ENABLED) SheetTextButton(stringResource(R.string.shop_open_cta)) {
        ShopNav.open = true
        onDismiss()
    }
    SheetButton(stringResource(R.string.action_dismiss), onClick = close)
}

/**
 * Celebración de subida de rango (cada [Profile.LEVELS_PER_RANK] niveles). Las
 * subidas normales solo muestran un snackbar; esta es la grande, con el título
 * nuevo como protagonista.
 */
@Composable
fun RankUpSheet(levelUp: Profile.LevelUp, onDismiss: () -> Unit) = BastaSheet(onDismiss) { close ->
    SheetIcon(Icons.Filled.EmojiEvents, container = StreakGold.copy(alpha = 0.18f), tint = StreakGold)
    Text(
        stringResource(R.string.profile_rank_up_label),
        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
    )
    SheetTitle(
        stringResource(levelUp.rank.titleRes),
        stringResource(R.string.profile_rank_up_body, levelUp.toLevel)
    )
    levelUp.rank.next?.let { next ->
        Text(
            stringResource(R.string.profile_next_rank, stringResource(next.titleRes), next.minLevel),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 20.dp)
        )
    }
    SheetButton(stringResource(R.string.profile_rank_up_action), onClick = close)
}
