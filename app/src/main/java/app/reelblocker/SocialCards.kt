package app.reelblocker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private const val MAX_ROOMS = 3

/** Home: a summary of the user's nests. Nothing without a room; the Rooms tab does the inviting. */
@Composable
internal fun SocialHomeCard() {
    val rooms = Social.me?.rooms.orEmpty()
    if (Premium.isProLive && rooms.isNotEmpty()) NestsCard(rooms)
}

@Composable
private fun NestsCard(rooms: List<RoomSummary>) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        rooms.forEach { room -> SettingsCard { NestRow(room, Social.rooms[room.id]) } }
    }
}

/** Rooms tab: the Pro pitch for Free users; what it is and sign-in, then the nests and, with a single one, its week. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoomsScreen(onOpenPaywall: () -> Unit) {
    val isPro = Premium.isProLive
    val rooms = Social.me?.rooms.orEmpty()
    Scaffold(
        topBar = {
            ScreenHeader(stringResource(R.string.nav_rooms)) {
                if (isPro && Social.signedIn && rooms.isNotEmpty() && rooms.size < MAX_ROOMS) {
                    RoundIconButton(Icons.Outlined.Key, stringResource(R.string.social_have_code)) {
                        SocialNav.open(SocialNav.Route.Join(""))
                    }
                    RoundIconButton(Icons.Outlined.Add, stringResource(R.string.social_create_title)) {
                        SocialNav.open(SocialNav.Route.Create)
                    }
                }
            }
        }
    ) { padding ->
        if (!isPro) return@Scaffold Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = CardMargin, end = CardMargin, top = 24.dp, bottom = NavBump + 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) { RoomsPitch(onOpenPaywall) }
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 4.dp, bottom = NavBump + 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                !Social.signedIn -> Box(Modifier.padding(horizontal = 24.dp)) { SignInContent() }
                rooms.isEmpty() -> EmptyRooms()
                else -> rooms.forEach { RoomCard(it, Social.rooms[it.id]) }
            }
            // With rooms, creating and joining live in the header.
            if (!Social.signedIn || rooms.isEmpty()) SettingsCard {
                SettingsRow(
                    icon = Icons.Outlined.Key,
                    title = stringResource(R.string.social_have_code),
                    onClick = { SocialNav.open(SocialNav.Route.Join("")) }
                )
            }
            rooms.singleOrNull()?.let { WeekTab(it.id) }
        }
    }
}

@Composable
private fun EmptyRooms() = Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally
) {
    val egg = MascotSpecies.forRooms().first()
    MascotCanvas(
        MascotLevel.EGG, Modifier.padding(vertical = 24.dp).size(170.dp).creatureGlow(egg.accentTint, 150.dp), species = egg
    )
    Text(
        stringResource(R.string.social_card_title),
        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
    )
    Text(
        stringResource(R.string.social_signin_body),
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
    )
    BusyButton(stringResource(R.string.social_create_title), busy = false) { SocialNav.open(SocialNav.Route.Create) }
}

@Composable
private fun NestRow(summary: RoomSummary, detail: RoomDetail?) {
    val nestDays = detail?.nest?.nestDays ?: summary.nestDays
    val species = detail?.nest?.species ?: summary.species
    val pending = detail?.members?.filter { it.today == DayState.PENDING && !it.isMe }?.map { it.displayName }.orEmpty()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { SocialNav.open(SocialNav.Route.Room(summary.id)) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MascotCanvas(
            MascotLevel.forDays(nestDays), Modifier.size(72.dp),
            animate = false, sad = detail?.nest?.sad == true, species = species
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            val goal = detail?.nest?.graduationDays ?: MascotLevel.ADULT.minDays
            Text(
                summary.name,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(stringResource(R.string.social_home_day, nestDays, goal), style = MaterialTheme.typography.bodySmall)
            Track(nestDays / goal.toFloat(), Modifier.padding(top = 8.dp, bottom = 6.dp), species.accentTint)
            if (detail != null) {
                val today = stringResource(R.string.social_home_today, detail.todayProtected, detail.todayMembers)
                Text(
                    text = when {
                        detail.needsNextEgg -> stringResource(R.string.social_home_pick_egg)
                        pending.isEmpty() -> today
                        else -> today + " · " + stringResource(R.string.social_home_waiting, pending.take(2).joinToString(", "))
                    },
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Rooms tab: one room as a big card in its creature's colour, with everyone's face. */
@Composable
private fun RoomCard(summary: RoomSummary, detail: RoomDetail?) {
    val scheme = MaterialTheme.colorScheme
    val nestDays = detail?.nest?.nestDays ?: summary.nestDays
    val species = detail?.nest?.species ?: summary.species
    val goal = detail?.nest?.graduationDays ?: MascotLevel.ADULT.minDays
    val accent = species.accentTint
    Surface(
        onClick = { SocialNav.open(SocialNav.Route.Room(summary.id)) },
        shape = CardShape,
        color = scheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin)
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(0f to accent.copy(alpha = 0.26f), 0.8f to Color.Transparent))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MascotCanvas(
                    MascotLevel.forDays(nestDays), Modifier.size(124.dp),
                    sad = detail?.nest?.sad == true, species = species
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        summary.name, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Black,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    NestCount(nestDays, goal, 44.sp)
                }
            }
            Track(nestDays / goal.toFloat(), color = accent)
            if (detail != null) Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Faces(detail.members.map { it.mascot to it.today.color })
                val pickEgg = detail.needsNextEgg
                Text(
                    text = if (pickEgg) stringResource(R.string.social_home_pick_egg)
                           else stringResource(R.string.social_home_today, detail.todayProtected, detail.todayMembers),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (pickEgg) scheme.primary else scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Settings → "Friends and rooms": only the account; rooms live in their tab. */
@Composable
internal fun SocialSettingsCard() {
    var confirmDelete by remember { mutableStateOf(false) }
    val action = rememberSocialAction()
    if (!Social.signedIn) {
        SettingsCard {
            SettingsRow(
                icon = Icons.Outlined.Groups,
                title = stringResource(R.string.social_google_button),
                subtitle = stringResource(R.string.social_settings_signin_subtitle),
                onClick = { SocialNav.open(SocialNav.Route.Create) }
            )
        }
        return
    }
    val me = Social.me
    SettingsCard {
        SettingsRow(
            icon = Icons.Outlined.AccountCircle,
            title = me?.displayName ?: stringResource(R.string.social_profile_title),
            subtitle = stringResource(R.string.social_settings_connected),
            onClick = { SocialNav.route = SocialNav.Route.Profile }
        )
        RowDivider()
        SettingsRow(
            icon = Icons.AutoMirrored.Outlined.Logout,
            title = stringResource(R.string.social_settings_signout),
            onClick = { action.run { Social.signOut() } }
        )
        RowDivider()
        SettingsRow(
            icon = Icons.Outlined.DeleteOutline,
            title = stringResource(R.string.social_delete_button),
            subtitle = stringResource(R.string.social_settings_delete_subtitle),
            onClick = { confirmDelete = true }
        )
    }
    if (confirmDelete) SocialConfirmDialog(
        title = stringResource(R.string.social_delete_title),
        body = stringResource(R.string.social_delete_body),
        confirm = stringResource(R.string.social_delete_button),
        onDismiss = { confirmDelete = false },
        onConfirm = {
            Social.deleteAccount()
            confirmDelete = false
        }
    )
}

/** Bestiary: creatures raised together, one stamp each. */
@Composable
internal fun StampsCard(stamps: List<Stamp>) {
    SettingsCard {
        Text(
            stringResource(R.string.social_stamps_title),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 4.dp)
        )
        stamps.asReversed().forEach { stamp ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MascotCanvas(MascotLevel.ADULT, Modifier.size(44.dp), animate = false, species = stamp.species)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(stamp.species.displayNameRes), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(R.string.social_stamp, stamp.roomName) + " · " + shortDate(stamp.date),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.padding(bottom = 6.dp))
    }
}

private fun shortDate(iso: String): String = try {
    LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.getDefault()))
} catch (_: Exception) {
    iso
}
