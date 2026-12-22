package app.reelblocker

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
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

@Composable
private fun CreateRoomScreen() {
    val action = rememberSocialAction()
    var name by rememberSaveable { mutableStateOf("") }
    var species by rememberSaveable { mutableStateOf(MascotSpecies.forRooms().first()) }

    RoomPage(stringResource(R.string.social_create_title)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Only Pro users create rooms and Pro has every egg, so none is locked here.
            EggPicker(species, allowed = { true }, onSelect = { species = it }, onLocked = {}, edge = CardMargin)
            Column(Modifier.padding(horizontal = CardMargin).padding(top = 22.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(stringResource(R.string.social_create_name_label)) },
                    placeholder = { Text(stringResource(R.string.social_create_name_hint)) },
                    singleLine = true,
                    shape = CardShape,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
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
}

/** Full page over the tabs, with the same header as the rest of the app. */
@Composable
private fun RoomPage(title: String, actions: @Composable RowScope.() -> Unit = {}, content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().wrapContentWidth().widthIn(max = MaxContentWidth).safeDrawingPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(horizontal = CardMargin, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundIconButton(
                    Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.social_back), onClick = SocialNav::close
                )
                Text(
                    title,
                    fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).semantics { heading() }
                )
                actions()
            }
            content()
        }
    }
}

/**
 * The chosen egg in big and every species in a row below it. The ones nobody
 * here can use yet open the paywall. [edge] is the inset of the row's ends.
 */
@Composable
internal fun EggPicker(
    selected: MascotSpecies,
    allowed: (MascotSpecies) -> Boolean,
    onSelect: (MascotSpecies) -> Unit,
    onLocked: () -> Unit,
    edge: Dp = 0.dp
) {
    val scheme = MaterialTheme.colorScheme
    val haptics = rememberHaptics()
    val eggs = remember { MascotSpecies.forRooms() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedContent(
            targetState = selected,
            transitionSpec = {
                (scaleIn(spring(Spring.DampingRatioMediumBouncy), 0.7f) + fadeIn()).togetherWith(fadeOut(tween(120)))
            },
            contentAlignment = Alignment.Center,
            label = "egg"
        ) { sp ->
            Column(
                Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MascotCanvas(MascotLevel.EGG, Modifier.size(168.dp).creatureGlow(sp.accentTint, 112.dp), species = sp)
                Text(
                    stringResource(sp.displayNameRes),
                    fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
                // Keeps its height, so the row does not jump between eggs.
                Box(Modifier.heightIn(min = 22.dp)) {
                    if (sp.roomOnly) Text(
                        stringResource(R.string.bestiary_room_only),
                        style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = scheme.primary
                    )
                }
            }
        }
        LazyRow(
            state = rememberLazyListState(eggs.indexOf(selected).coerceAtLeast(0)),
            contentPadding = PaddingValues(horizontal = edge),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().selectableGroup()
        ) {
            items(eggs) { sp ->
                val ok = allowed(sp)
                val on = sp == selected && ok
                val name = stringResource(sp.displayNameRes)
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CardShape)
                        .background(if (on) sp.accentTint.copy(alpha = 0.20f) else scheme.surfaceContainerHigh)
                        .border(2.5.dp, if (on) sp.accentTint else Color.Transparent, CardShape)
                        .selectable(selected = on, role = Role.RadioButton) {
                            if (!ok) return@selectable onLocked()
                            if (!on) haptics.tick()
                            onSelect(sp)
                        }
                        .semantics { contentDescription = name },
                    contentAlignment = Alignment.Center
                ) {
                    MascotCanvas(
                        MascotLevel.EGG, Modifier.size(56.dp).alpha(if (ok) 1f else 0.4f), animate = false, species = sp
                    )
                    if (!ok) Icon(
                        Icons.Outlined.Lock, contentDescription = stringResource(R.string.badge_pro),
                        tint = scheme.primary, modifier = Modifier.align(Alignment.BottomEnd).padding(7.dp).size(16.dp)
                    )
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

    RoomPage(
        title = room?.name.orEmpty(),
        actions = {
            if (room != null) {
                RoundIconButton(Icons.Outlined.PersonAdd, stringResource(R.string.social_invite_title)) { showInvite = true }
                RoundIconButton(Icons.AutoMirrored.Outlined.Logout, stringResource(R.string.social_leave_button)) { showLeave = true }
            }
        }
    ) {
        if (room == null) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                val error = action.errorRes
                if (error == null) CircularProgressIndicator()
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    ErrorText(error)
                    FilledTonalButton(onClick = { action.run { Social.refreshRoom(id) } }, shape = ButtonShape) {
                        Text(stringResource(R.string.social_retry))
                    }
                }
            }
            return@RoomPage
        }
        Segmented(
            options = listOf(stringResource(R.string.social_tab_nest), stringResource(R.string.social_tab_week)),
            selected = tab,
            modifier = Modifier.padding(horizontal = CardMargin),
            onSelect = { tab = it }
        )
        // key: each tab keeps its own scroll.
        androidx.compose.runtime.key(tab) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (action.errorRes != null) Box(Modifier.padding(horizontal = 24.dp)) { ErrorText(action.errorRes) }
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
    val scheme = MaterialTheme.colorScheme
    val nest = room.nest
    NestCircle(room)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NestCount(nest.nestDays, nest.graduationDays, 64.sp)
        val left = (nest.graduationDays - nest.nestDays).coerceAtLeast(0)
        Text(
            text = when {
                room.needsNextEgg || left == 0 -> stringResource(R.string.social_home_pick_egg)
                nest.sad -> stringResource(R.string.social_nest_sad)
                else -> pluralStringResource(
                    R.plurals.home_days_to_graduate, left, left, stringResource(nest.species.displayNameRes)
                )
            },
            style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center
        )
    }

    if (room.needsNextEgg) {
        Box(Modifier.padding(horizontal = CardMargin)) {
            BusyButton(stringResource(R.string.social_next_egg_title), busy = false, onClick = onPickEgg)
        }
    } else SettingsCard {
        val enough = room.todayProtected >= room.todayNeeded
        Column(Modifier.padding(16.dp)) {
            Text(
                stringResource(R.string.social_today, room.todayProtected, room.todayMembers),
                fontSize = 20.sp, fontWeight = FontWeight.Black
            )
            Text(
                text = if (enough) stringResource(R.string.social_today_enough)
                       else pluralStringResource(R.plurals.social_today_needed, room.todayNeeded, room.todayNeeded),
                style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Segments(room.todayProtected, room.todayMembers, if (enough) palette.ok else StreakGold)
        }
    }

    if (room.members.size == 1) FilledTonalButton(
        onClick = onInvite,
        shape = ButtonShape,
        modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin).heightIn(min = 54.dp)
    ) {
        Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.social_invite_title), fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }

    if (room.feed.isNotEmpty()) SettingsCard {
        Column(Modifier.padding(vertical = 6.dp)) {
            room.feed.forEachIndexed { i, item ->
                if (i > 0) RowDivider(70.dp)
                FeedRow(item, room.members, busy, onCheer)
            }
        }
    }
}

/** "8 / 21" with the day in big: how far the room's creature has got. */
@Composable
internal fun NestCount(days: Int, goal: Int, size: TextUnit) {
    val description = stringResource(R.string.social_nest_day, days, goal)
    Text(
        text = buildAnnotatedString {
            append(days.toString())
            withStyle(
                SpanStyle(fontSize = size * 0.42f, letterSpacing = 0.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ) { append(" / $goal") }
        },
        fontSize = size, lineHeight = size * 1.05f, fontWeight = FontWeight.Black, letterSpacing = (-2).sp,
        modifier = Modifier.clearAndSetSemantics { contentDescription = description }
    )
}

/** The creature in its progress ring with the members seated around it. */
@Composable
private fun NestCircle(room: RoomDetail) {
    val accent = room.nest.species.accentTint
    val track = MaterialTheme.colorScheme.surfaceVariant
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // The ring takes what the seats leave: 152 dp on a 320 dp phone, 230 at most.
        val ring = (maxWidth - SeatWidth * 2 - 16.dp).coerceIn(140.dp, 230.dp)
        val rx = ring / 2 + 44.dp
        val ry = ring / 2 + 52.dp
        Box(Modifier.fillMaxWidth().height(ry * 2 + 84.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(ring).creatureGlow(accent, ring * 0.78f)) {
                val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                val inset = stroke.width / 2
                val arc = Size(size.width - stroke.width, size.height - stroke.width)
                drawArc(track, 0f, 360f, false, Offset(inset, inset), arc, style = stroke)
                if (room.nest.progress > 0f) {
                    drawArc(accent, -90f, 360f * room.nest.progress, false, Offset(inset, inset), arc, style = stroke)
                }
            }
            MascotCanvas(room.nest.level, Modifier.size(ring * 0.78f), sad = room.nest.sad, species = room.nest.species)
            room.members.forEachIndexed { i, member ->
                val angle = -Math.PI / 2 + 2 * Math.PI * i / room.members.size
                Seat(member, Modifier.offset(x = rx * cos(angle).toFloat(), y = ry * sin(angle).toFloat()))
            }
        }
    }
}

private val SeatWidth = 76.dp

internal val DayState.color: Color
    @Composable get() = when (this) {
        DayState.PROTECTED -> palette.ok
        DayState.PENDING -> StreakGold
        DayState.FELL -> MaterialTheme.colorScheme.error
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
        modifier = modifier.width(SeatWidth).clearAndSetSemantics { contentDescription = description }
    ) {
        Box {
            Avatar(member.mascot, member.today.color, 54.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(20.dp)
                    .background(MaterialTheme.colorScheme.background, CircleShape)
                    .padding(1.5.dp)
                    .background(member.today.color, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    member.today.icon, contentDescription = null,
                    tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(13.dp)
                )
            }
        }
        Text(
            name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Avatar(species: MascotSpecies, ring: Color, size: Dp = 46.dp) {
    val card = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(species.accentTint.copy(alpha = 0.16f).compositeOver(card))
            .border(2.5.dp, ring, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        MascotCanvas(MascotLevel.ADULT, Modifier.size(size * 0.76f), animate = false, species = species)
    }
}

/** Overlapping faces, each with the colour of its ring; "+3" when there are more than fit. */
@Composable
internal fun Faces(faces: List<Pair<MascotSpecies, Color>>, size: Dp = 38.dp, max: Int = 4) {
    Row(horizontalArrangement = Arrangement.spacedBy(size * -0.24f), verticalAlignment = Alignment.CenterVertically) {
        val shown = if (faces.size > max) max - 1 else faces.size
        faces.take(shown).forEach { (species, ring) -> Avatar(species, ring, size) }
        if (faces.size > shown) Box(
            modifier = Modifier.size(size).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("+${faces.size - shown}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FeedRow(item: FeedItem, members: List<Member>, busy: Boolean, onCheer: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val myId = members.firstOrNull { it.isMe }?.userId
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
    // Whose face goes with it. By name only when nobody else has the same one.
    val face = when (item) {
        is FeedItem.StreakLost -> members.firstOrNull { it.userId == item.userId }?.mascot
        is FeedItem.Cheer -> members.firstOrNull { it.userId == item.fromUserId }?.mascot
        is FeedItem.Joined -> members.singleOrNull { it.displayName == item.name }?.mascot
        is FeedItem.Graduated -> item.species
        else -> null
    }
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (face != null) Avatar(face, face.accentTint, 42.dp)
        else {
            val counted = item is FeedItem.DayCounted
            Box(
                Modifier.size(42.dp).background(if (counted) palette.okContainer else scheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (item) {
                        is FeedItem.DayCounted -> Icons.Outlined.Check
                        FeedItem.DayMissed -> Icons.Outlined.Close
                        is FeedItem.Left -> Icons.AutoMirrored.Outlined.Logout
                        else -> Icons.Outlined.PersonAdd
                    },
                    contentDescription = null, tint = if (counted) palette.ok else scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        if (item is FeedItem.StreakLost && item.userId != myId) {
            if (item.cheeredByMe) BastaChip(
                stringResource(R.string.social_cheered), container = palette.okContainer, content = palette.ok
            ) else Button(
                onClick = { onCheer(item.userId) }, enabled = !busy, shape = ButtonShape,
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) { Text(stringResource(R.string.social_cheer_button), fontWeight = FontWeight.Bold) }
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
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin).padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                w.weekStart.format(fmt) + " – " + w.weekEnd.format(fmt),
                fontSize = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.semantics { heading() }
            )
            Text(
                stringResource(R.string.social_week_subtitle),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        BastaChip(pluralStringResource(R.plurals.social_week_reset, daysLeft, daysLeft))
    }
    val steps = podiumSteps(w.ranking)
    if (steps.isNotEmpty()) Podium(steps)
    // Everyone on a crowded step cannot be named there: then the list has them all.
    val listed = if (steps.any { it.size > MAX_ON_STEP }) w.ranking else w.ranking - steps.flatten().toSet()
    if (listed.isNotEmpty()) SettingsCard {
        Column(Modifier.padding(vertical = 6.dp)) { listed.forEach { RankLine(it) } }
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

private const val MAX_ON_STEP = 3

/**
 * Who stands on each step, best first; people tied share one, so nobody level
 * with a friend is left off. Empty when there is nothing to celebrate yet:
 * no protected day, or everybody level.
 */
internal fun podiumSteps(ranking: List<RankRow>): List<List<RankRow>> {
    val steps = ranking.filter { it.daysProtected > 0 }.groupBy { it.position }.toSortedMap().values.take(3)
    return if (ranking.map { it.position }.distinct().size < 2) emptyList() else steps
}

@Composable
private fun rankName(row: RankRow) = if (row.isMe) stringResource(R.string.social_you) else row.displayName

@Composable
private fun Podium(steps: List<List<RankRow>>) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = CardMargin).padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // Second on the left, winner in the middle, third on the right.
        listOf(1, 0, 2).forEach { place ->
            val rows = steps.getOrNull(place) ?: return@forEach
            val color = listOf(StreakGold, Color(0xFF8E97A8), Color(0xFFB4713D))[place]
            val names = rows.map { rankName(it) }.joinToString(", ")
            Column(
                modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Faces(rows.map { it.mascot to color }, size = if (place == 0) 68.dp else 54.dp, max = if (rows.size > 2) 2 else 3)
                Text(
                    names, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                    color = if (rows.any { it.isMe }) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = listOf(124.dp, 96.dp, 74.dp)[place])
                        .background(
                            Brush.verticalGradient(listOf(color.copy(alpha = 0.34f), color.copy(alpha = 0.10f))),
                            RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                        )
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        rows.first().position.toString(),
                        fontSize = if (place == 0) 40.sp else 28.sp, fontWeight = FontWeight.Black
                    )
                    Text(
                        stringResource(R.string.social_week_days, rows.first().daysProtected),
                        style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RankLine(row: RankRow) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(row.position.toString(), fontSize = 18.sp, fontWeight = FontWeight.Black, modifier = Modifier.widthIn(min = 28.dp))
        Avatar(row.mascot, row.mascot.accentTint)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                rankName(row),
                fontWeight = FontWeight.Bold,
                color = if (row.isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Segments(row.daysProtected, 7, palette.ok)
        }
        Spacer(Modifier.width(14.dp))
        Text(stringResource(R.string.social_week_days, row.daysProtected), fontWeight = FontWeight.Black)
    }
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
                    .wrapContentWidth()
                    .widthIn(max = MaxContentWidth)
                    .safeDrawingPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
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
                MascotCanvas(MascotLevel.ADULT, Modifier.size(230.dp).creatureGlow(accent, 190.dp), species = graduation.species)
                Spacer(Modifier.height(16.dp))
                GraduationAvatars(raisers)
                Spacer(Modifier.height(20.dp))
                Text(
                    stringResource(R.string.social_grad_body, stringResource(graduation.species.displayNameRes)),
                    style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                FilledTonalButton(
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
                    shape = ButtonShape,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                ) {
                    Text(
                        stringResource(if (sharing) R.string.share_card_preparing else R.string.graduation_celebration_share),
                        fontSize = 16.sp, fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                BusyButton(
                    stringResource(if (room.needsNextEgg) R.string.social_next_egg_title else R.string.social_grad_back),
                    busy = false, onClick = onDone
                )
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
