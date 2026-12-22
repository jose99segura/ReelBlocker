package app.reelblocker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Angle
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.Spread
import nl.dionsegijn.konfetti.core.emitter.Emitter

/** Renders [SocialNav.route] over the tabs. Placed in AppRoot, below the paywall. */
@Composable
internal fun SocialHost(onOpenPaywall: () -> Unit) {
    LaunchedEffect(Premium.isProLive) { if (Premium.isProLive) SocialNav.resume() }
    when (val route = SocialNav.route) {
        null -> Unit
        SocialNav.Route.Locked -> BastaSheet(onDismiss = SocialNav::close) {
            RoomsPitch {
                SocialNav.leaveForPaywall()
                onOpenPaywall()
            }
        }
        SocialNav.Route.SignIn -> SignInSheet()
        SocialNav.Route.Profile -> ProfileSheet()
        is SocialNav.Route.Join -> JoinSheet(route.code)
        SocialNav.Route.Create, is SocialNav.Route.Room -> Unit
    }
    val screen = SocialNav.route?.takeIf { it is SocialNav.Route.Create || it is SocialNav.Route.Room }
    Overlay(screen, onBack = SocialNav::close) {
        if (it is SocialNav.Route.Room) RoomScreen(it.id, onOpenPaywall) else CreateRoomScreen()
    }
}

// ===== New room =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateRoomScreen() {
    val action = rememberSocialAction()
    var name by rememberSaveable { mutableStateOf("") }
    var species by rememberSaveable { mutableStateOf(MascotSpecies.DRAGON) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.social_create_title)) },
                navigationIcon = { BackButton(SocialNav::close) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40) },
                label = { Text(stringResource(R.string.social_create_name_label)) },
                placeholder = { Text(stringResource(R.string.social_create_name_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
            Text(stringResource(R.string.social_create_egg), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            // Only Pro users create rooms and Pro has every egg, so none is locked here.
            EggPicker(species, allowed = { true }, onSelect = { species = it }, onLocked = {})
            Spacer(Modifier.height(20.dp))
            ErrorText(action.errorRes)
            BusyButton(stringResource(R.string.social_create_button), action.busy, name.isNotBlank()) {
                action.run { SocialNav.open(SocialNav.Route.Room(Social.createRoom(name, species))) }
            }
            TextButton(onClick = { SocialNav.open(SocialNav.Route.Join("")) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.social_have_code))
            }
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.social_back))
    }
}

/** Every species as an egg; the ones nobody here can use yet open the paywall. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EggPicker(
    selected: MascotSpecies,
    allowed: (MascotSpecies) -> Boolean,
    onSelect: (MascotSpecies) -> Unit,
    onLocked: () -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MascotSpecies.available().forEach { sp ->
            val ok = allowed(sp)
            val isSelected = sp == selected && ok
            val name = stringResource(sp.displayNameRes)
            val proLabel = stringResource(R.string.badge_pro)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSelected) sp.accentTint.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    .border(2.dp, if (isSelected) sp.accentTint else Color.Transparent, RoundedCornerShape(16.dp))
                    .selectable(selected = isSelected, role = Role.RadioButton) { if (ok) onSelect(sp) else onLocked() }
                    .padding(horizontal = 6.dp, vertical = 10.dp)
            ) {
                MascotCanvas(MascotLevel.EGG, Modifier.size(56.dp), animate = false, species = sp)
                Spacer(Modifier.height(4.dp))
                Text(name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 18.dp)) {
                    if (sp.isPro) {
                        if (!ok) Icon(
                            Icons.Outlined.Lock, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp).padding(end = 2.dp)
                        )
                        Text(proLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// ===== Room =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoomScreen(id: String, onOpenPaywall: () -> Unit) {
    val ctx = LocalContext.current
    val room = Social.rooms[id]
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showInvite by remember { mutableStateOf(false) }
    var showEgg by remember { mutableStateOf(false) }
    var showLeave by remember { mutableStateOf(false) }
    val action = rememberSocialAction()

    // Again after buying Pro: it unlocks eggs for the whole room.
    LaunchedEffect(id, Premium.isProLive) { action.run { Social.refreshRoom(id) } }

    // The session ended or the user left from elsewhere: nothing to show.
    LaunchedEffect(Social.signedIn) { if (!Social.signedIn) SocialNav.close() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(room?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(SocialNav::close) },
                actions = {
                    if (room != null) {
                        IconButton(onClick = { showInvite = true }) {
                            Icon(Icons.Outlined.PersonAdd, contentDescription = stringResource(R.string.social_invite_title))
                        }
                        IconButton(onClick = { showLeave = true }) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = stringResource(R.string.social_leave_button))
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (room == null) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    val error = action.errorRes
                    if (error == null) CircularProgressIndicator()
                    else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ErrorText(error)
                        OutlinedButton(onClick = { action.run { Social.refreshRoom(id) } }) {
                            Text(stringResource(R.string.social_retry))
                        }
                    }
                }
                return@Column
            }
            TabRow(selectedTabIndex = tab) {
                listOf(R.string.social_tab_nest, R.string.social_tab_week).forEachIndexed { i, res ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(res)) })
                }
            }
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(Modifier.padding(horizontal = 24.dp)) { ErrorText(action.errorRes) }
                if (tab == 0) NestTab(
                    room = room,
                    busy = action.busy,
                    onCheer = { userId -> action.run { Social.cheer(id, userId) } },
                    onPickEgg = { showEgg = true },
                    onInvite = { showInvite = true }
                ) else WeekTab(id)
            }
        }
    }

    if (room == null) return
    if (showInvite) RoomInviteSheet(room) { showInvite = false }
    if (showEgg) NextEggSheet(
        room = room,
        // The sheet is a window of its own and would cover the paywall.
        onOpenPaywall = {
            showEgg = false
            onOpenPaywall()
        },
        onDismiss = { showEgg = false }
    )
    if (showLeave) SocialConfirmDialog(
        title = stringResource(R.string.social_leave_title, room.name),
        body = stringResource(R.string.social_leave_body),
        confirm = stringResource(R.string.social_leave_button),
        onDismiss = { showLeave = false },
        onConfirm = {
            Social.leaveRoom(id)
            SocialNav.close()
        }
    )

    var celebrating by remember(room.bestiary.size) { mutableStateOf(Social.pendingGraduation(ctx, room)) }
    celebrating?.let { graduation ->
        NestGraduationScreen(
            room = room,
            graduation = graduation,
            onDone = {
                Social.markGraduationSeen(ctx, room)
                celebrating = null
                if (room.needsNextEgg) showEgg = true
            }
        )
    }
}

@Composable
private fun NestTab(
    room: RoomDetail,
    busy: Boolean,
    onCheer: (String) -> Unit,
    onPickEgg: () -> Unit,
    onInvite: () -> Unit
) {
    Text(
        text = stringResource(R.string.social_nest_day, room.nest.nestDays, room.nest.graduationDays),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    NestCircle(room)

    if (room.needsNextEgg) {
        Button(
            onClick = onPickEgg,
            modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin).heightIn(min = 52.dp)
        ) { Text(stringResource(R.string.social_next_egg_title)) }
    } else {
        SettingsCard {
            Column(Modifier.padding(16.dp)) {
                Text(
                    stringResource(R.string.social_today, room.todayProtected, room.todayMembers),
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (room.todayProtected >= room.todayNeeded) stringResource(R.string.social_today_enough)
                           else stringResource(R.string.social_today_needed, room.todayNeeded),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { room.todayProtected.toFloat() / room.todayMembers.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (room.nest.sad) {
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.social_nest_sad), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (room.members.size == 1) {
        FilledTonalButton(onClick = onInvite, modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin)) {
            Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.social_invite_title))
        }
    }

    if (room.feed.isNotEmpty()) SettingsCard {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            room.feed.forEach { FeedRow(it, room.me?.userId, busy, onCheer) }
        }
    }
}

/** The creature in its progress ring with the members seated around it. */
@Composable
private fun NestCircle(room: RoomDetail) {
    val accent = room.nest.species.accentTint
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    BoxWithConstraints(Modifier.fillMaxWidth().height(380.dp), contentAlignment = Alignment.Center) {
        // Seats stay on screen on a 320 dp phone and do not drift apart on a tablet.
        val rx = minOf(maxWidth / 2 - 42.dp, 160.dp)
        val ry = 146.dp
        Canvas(Modifier.size(184.dp)) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            val inset = stroke.width / 2
            val arc = Size(size.width - stroke.width, size.height - stroke.width)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), arc, style = stroke)
            if (room.nest.progress > 0f) {
                drawArc(accent, -90f, 360f * room.nest.progress, false, Offset(inset, inset), arc, style = stroke)
            }
        }
        MascotCanvas(room.nest.level, Modifier.size(140.dp), sad = room.nest.sad, species = room.nest.species)
        room.members.forEachIndexed { i, member ->
            val angle = -Math.PI / 2 + 2 * Math.PI * i / room.members.size
            Seat(member, Modifier.offset(x = rx * cos(angle).toFloat(), y = ry * sin(angle).toFloat()))
        }
    }
}

private val DayState.color: Color
    get() = when (this) {
        DayState.PROTECTED -> Color(0xFF2E7D32)
        DayState.PENDING -> Color(0xFF9A6700)
        DayState.FELL -> Color(0xFFC62828)
    }

private val DayState.icon: ImageVector
    get() = when (this) {
        DayState.PROTECTED -> Icons.Outlined.Check
        DayState.PENDING -> Icons.Outlined.MoreHoriz
        DayState.FELL -> Icons.Outlined.PriorityHigh
    }

private val DayState.labelRes: Int
    get() = when (this) {
        DayState.PROTECTED -> R.string.social_state_protected
        DayState.PENDING -> R.string.social_state_pending
        DayState.FELL -> R.string.social_state_fell
    }

@Composable
private fun Seat(member: Member, modifier: Modifier) {
    val name = if (member.isMe) stringResource(R.string.social_you) else member.displayName
    val description = name + ", " + stringResource(member.today.labelRes)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(76.dp).clearAndSetSemantics { contentDescription = description }
    ) {
        Box {
            Avatar(member.mascot, member.today.color)
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).size(18.dp).clip(CircleShape).background(member.today.color),
                contentAlignment = Alignment.Center
            ) {
                Icon(member.today.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
            }
        }
        Text(name, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Avatar(species: MascotSpecies, ring: Color) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(2.dp, ring, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        MascotCanvas(MascotLevel.ADULT, Modifier.size(36.dp), animate = false, species = species)
    }
}

@Composable
private fun FeedRow(item: FeedItem, myId: String?, busy: Boolean, onCheer: (String) -> Unit) {
    val text = when (item) {
        is FeedItem.DayCounted -> stringResource(R.string.social_feed_counted, item.nestDays)
        FeedItem.DayMissed -> stringResource(R.string.social_feed_missed)
        is FeedItem.StreakLost ->
            if (item.userId == myId) pluralStringResource(R.plurals.social_feed_lost_me, item.lostStreak, item.lostStreak)
            else pluralStringResource(R.plurals.social_feed_lost, item.lostStreak, item.name, item.lostStreak)
        is FeedItem.Cheer -> when (myId) {
            item.toUserId -> stringResource(R.string.social_feed_cheer_me, item.from)
            item.fromUserId -> stringResource(R.string.social_feed_cheer_mine, item.to)
            else -> stringResource(R.string.social_feed_cheer, item.from, item.to)
        }
        is FeedItem.Joined -> stringResource(R.string.social_feed_joined, item.name)
        is FeedItem.Left -> stringResource(R.string.social_feed_left, item.name)
        is FeedItem.Graduated -> stringResource(R.string.social_feed_graduated, stringResource(item.species.displayNameRes))
    }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        if (item is FeedItem.StreakLost && item.userId != myId) {
            Spacer(Modifier.width(8.dp))
            if (item.cheeredByMe) Text(
                stringResource(R.string.social_cheered),
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
            ) else FilledTonalButton(onClick = { onCheer(item.userId) }, enabled = !busy) {
                Text(stringResource(R.string.social_cheer_button))
            }
        }
    }
}

@Composable
internal fun WeekTab(roomId: String) {
    val action = rememberSocialAction()
    var week by remember(roomId) { mutableStateOf<RoomWeek?>(null) }
    LaunchedEffect(roomId) { action.run { week = Social.week(roomId) } }

    val w = week
    if (w == null) {
        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            if (action.errorRes != null) ErrorText(action.errorRes) else CircularProgressIndicator()
        }
        return
    }
    val fmt = remember {
        val locale = Locale.getDefault()
        DateTimeFormatter.ofPattern(android.text.format.DateFormat.getBestDateTimePattern(locale, "dMMM"), locale)
    }
    val daysLeft = (ChronoUnit.DAYS.between(AppClock.today(), w.weekEnd).toInt() + 1).coerceAtLeast(1)
    Column(Modifier.padding(horizontal = 24.dp)) {
        Text(
            w.weekStart.format(fmt) + " – " + w.weekEnd.format(fmt),
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(R.string.social_week_subtitle) + " · " +
                pluralStringResource(R.plurals.social_week_reset, daysLeft, daysLeft),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    SettingsCard {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            w.ranking.forEach { row ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.position.toString(),
                        style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black,
                        modifier = Modifier.widthIn(min = 26.dp)
                    )
                    Avatar(row.mascot, row.mascot.accentTint)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (row.isMe) stringResource(R.string.social_you) else row.displayName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (row.isMe) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(progress = { row.daysProtected / 7f }, modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.social_week_days, row.daysProtected), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (w.lastWinners.isNotEmpty()) SettingsCard {
        SettingsRow(
            icon = Icons.Outlined.EmojiEvents,
            title = stringResource(R.string.social_week_last),
            subtitle = w.lastWinners.joinToString(", ") + " · " + stringResource(R.string.social_week_days, w.lastWinnersDays)
        )
    }
    Text(
        stringResource(R.string.social_week_note),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp)
    )
}

// ===== Graduation together =====

@Composable
private fun NestGraduationScreen(room: RoomDetail, graduation: RoomGraduation, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharing by remember { mutableStateOf(false) }
    val accent = graduation.species.accentTint
    val raisers = room.members.filter { it.userId in graduation.memberIds }.map { it.mascot }
    val parties = remember(accent) {
        listOf(
            Party(
                speed = 0f, maxSpeed = 30f, damping = 0.9f, angle = Angle.BOTTOM, spread = Spread.WIDE,
                colors = listOf(accent.toArgb(), accent.lighten(0.3f).toArgb(), 0xFFFCD34D.toInt()),
                position = Position.Relative(0.5, 0.0),
                emitter = Emitter(duration = 1500, TimeUnit.MILLISECONDS).perSecond(120)
            )
        )
    }
    BackHandler(onBack = onDone)
    Surface(Modifier.fillMaxSize()) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    stringResource(R.string.social_grad_title),
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    room.name, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                MascotCanvas(MascotLevel.ADULT, Modifier.size(210.dp), species = graduation.species)
                Spacer(Modifier.height(16.dp))
                GraduationAvatars(raisers)
                Spacer(Modifier.height(20.dp))
                Text(
                    stringResource(R.string.social_grad_body, stringResource(graduation.species.displayNameRes)),
                    style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                OutlinedButton(
                    onClick = {
                        sharing = true
                        scope.launch {
                            try {
                                shareNestImage(ctx, graduation.species, room.name, MascotLevel.ADULT.minDays, raisers)
                            } finally {
                                sharing = false
                            }
                        }
                    },
                    enabled = !sharing,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Text(stringResource(if (sharing) R.string.share_card_preparing else R.string.graduation_celebration_share))
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(
                        stringResource(
                            if (room.needsNextEgg) R.string.social_next_egg_title else R.string.social_grad_back
                        ),
                        fontSize = 16.sp
                    )
                }
            }
            KonfettiView(modifier = Modifier.fillMaxSize(), parties = parties)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GraduationAvatars(species: List<MascotSpecies>) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) { species.forEach { Avatar(it, it.accentTint) } }
}
