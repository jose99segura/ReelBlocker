package app.reelblocker

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/** Opens the stories from anywhere (Home card, notification) above the whole app. */
object WrappedNav {
    var data by androidx.compose.runtime.mutableStateOf<WrappedData?>(null)
}

/** Everything the year-in-review stories show, read once when they open. */
data class WrappedData(
    val year: Int,
    val lifetimeBlocks: Long,
    val streakRecord: Int,
    val collected: List<MascotSpecies>,
    val profileLevel: Int,
    val rank: Profile.Rank,
    val species: MascotSpecies,
    val mascotLevel: MascotLevel,
    val worn: Accessories.Worn,
    /** Hour of day with most blocks, or null without enough data. */
    val peakHour: Int?
) {
    val secondsSaved: Long get() = lifetimeBlocks * Stats.SECONDS_PER_BLOCK

    companion object {
        /** Minimum hourly samples before "your riskiest hour" means anything. */
        const val PEAK_HOUR_MIN_BLOCKS = 20

        /** Pure: the hour with most blocks, or null if there are too few. */
        fun peakHour(hourly: IntArray): Int? {
            if (hourly.sum() < PEAK_HOUR_MIN_BLOCKS) return null
            return hourly.indices.maxByOrNull { hourly[it] }
        }

        fun read(ctx: Context, year: Int): WrappedData {
            val streak = Streak.current(ctx)
            val profile = Profile.current(ctx)
            return WrappedData(
                year = year,
                lifetimeBlocks = Stats.lifetimeBlocks(ctx),
                streakRecord = streak.record,
                collected = Collection.read(ctx).map { it.species }.distinct(),
                profileLevel = profile.level,
                rank = Profile.rankForLevel(profile.level),
                species = Collection.currentSpecies(ctx),
                mascotLevel = streak.level,
                worn = Accessories.worn(ctx),
                peakHour = peakHour(Stats.hourlyBlocks(ctx))
            )
        }
    }
}

private enum class StoryPage { COVER, TIME, BLOCKS, PEAK_HOUR, STREAK, BESTIARY, LEVEL, SHARE }

private const val STORY_MS = 5200

/** Background gradient per page, so each story feels like its own scene. */
private fun pageGradient(page: StoryPage, accent: Color): List<Color> = when (page) {
    StoryPage.COVER -> listOf(accent.darken(0.55f), Color(0xFF0B0B12))
    StoryPage.TIME -> listOf(Color(0xFF0F766E), Color(0xFF042F2E))
    StoryPage.BLOCKS -> listOf(Color(0xFFDC2626), Color(0xFF3B0A0A))
    StoryPage.PEAK_HOUR -> listOf(Color(0xFF312E81), Color(0xFF0B0A1F))
    StoryPage.STREAK -> listOf(Color(0xFFF59E0B), Color(0xFF3A2003))
    StoryPage.BESTIARY -> listOf(Color(0xFF15803D), Color(0xFF052E16))
    StoryPage.LEVEL -> listOf(Color(0xFF7C3AED), Color(0xFF1E0B3D))
    StoryPage.SHARE -> listOf(accent.darken(0.45f), Color(0xFF0B0B12))
}

/**
 * Full-screen year-in-review, Instagram-stories style: segmented progress at
 * the top, auto-advance, tap right/left to move, swipe too. The last story
 * shares the static card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WrappedStories(data: WrappedData, onClose: () -> Unit) {
    androidx.activity.compose.BackHandler { onClose() }
    val shareCtx = LocalContext.current
    val shareScope = rememberCoroutineScope()
    val onShare: () -> Unit = {
        shareScope.launch {
            shareWrappedImage(
                ctx = shareCtx,
                species = data.species,
                level = data.mascotLevel,
                year = data.year,
                lifetimeBlocks = data.lifetimeBlocks,
                streakRecord = data.streakRecord,
                profileLevel = data.profileLevel,
                speciesCollected = data.collected.size
            )
        }
    }
    val pages = remember(data) {
        StoryPage.entries.filter { it != StoryPage.PEAK_HOUR || data.peakHour != null }
    }
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    val lightPhase by rememberInfiniteTransition(label = "lights").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "light-phase"
    )

    // Each story fills its segment, then moves on; the last one waits.
    // Driven by the frame clock, not an animation spec: with system animations
    // turned off a tween finishes instantly and every story flashed past.
    LaunchedEffect(pager.currentPage) {
        progress.snapTo(0f)
        val start = androidx.compose.runtime.withFrameNanos { it }
        while (true) {
            val now = androidx.compose.runtime.withFrameNanos { it }
            val f = ((now - start) / 1_000_000f / STORY_MS).coerceAtMost(1f)
            progress.snapTo(f)
            if (f >= 1f) break
        }
        if (pager.currentPage < pages.lastIndex) pager.animateScrollToPage(pager.currentPage + 1)
    }

    // A full-screen layer inside the app (not a Dialog window): fully opaque,
    // and it swallows every tap so nothing reaches the screen underneath.
    run {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) {}
        ) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { index ->
                val page = pages[index]
                val colors = pageGradient(page, data.species.accentTint)
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(colors))
                        .drawBehind { drawDriftingLights(colors.first(), lightPhase) }
                        .pointerInput(index) {
                            detectTapGestures { offset ->
                                scope.launch {
                                    if (offset.x < size.width / 3f) {
                                        if (index > 0) pager.animateScrollToPage(index - 1)
                                    } else if (index < pages.lastIndex) {
                                        pager.animateScrollToPage(index + 1)
                                    }
                                }
                            }
                        }
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 28.dp, vertical = 72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    StoryContent(page, data, onShare, isCurrent = pager.currentPage == index)
                }
            }
            // Segmented progress + close, above the pages.
            Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    pages.indices.forEach { i ->
                        val fill = when {
                            i < pager.currentPage -> 1f
                            i == pager.currentPage -> progress.value
                            else -> 0f
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.3f))
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth(fill)
                                    .height(3.dp)
                                    .background(Color.White)
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                    )
                    IconButton(onClick = onClose) {
                        Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_dismiss), tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryContent(page: StoryPage, data: WrappedData, onShare: () -> Unit, isCurrent: Boolean) {
    val ctx = LocalContext.current
    // Entrance: each story rises and fades in when it becomes the current one.
    val enter = remember { Animatable(0f) }
    LaunchedEffect(isCurrent) {
        if (isCurrent) { enter.snapTo(0f); enter.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
    }
    // Numbers count up during the entrance.
    fun count(target: Long): Long = (target * enter.value).toLong()
    Box(Modifier.graphicsLayer {
        alpha = enter.value
        translationY = (1f - enter.value) * 60.dp.toPx()
    }) {
    when (page) {
        StoryPage.COVER -> StoryLayout(
            eyebrow = stringResource(R.string.wrapped_story_cover_eyebrow),
            headline = data.year.toString(),
            body = stringResource(R.string.wrapped_story_cover_body),
            art = { StoryArt(R.drawable.story_cover, enter.value, heightDp = 240, confetti = true) }
        )
        StoryPage.TIME -> {
            val movies = (data.secondsSaved / 7200).toInt()
            StoryLayout(
                eyebrow = stringResource(R.string.wrapped_story_time_eyebrow),
                headline = formatTimeSaved(count(data.secondsSaved)),
                body = if (movies >= 1) pluralStringResource(R.plurals.wrapped_story_time_movies, movies, movies)
                       else stringResource(R.string.wrapped_story_time_body),
                art = { StoryArt(R.drawable.story_time, enter.value, heightDp = 250) }
            )
        }
        StoryPage.BLOCKS -> StoryLayout(
            eyebrow = stringResource(R.string.wrapped_story_blocks_eyebrow),
            headline = count(data.lifetimeBlocks).toString(),
            body = stringResource(R.string.wrapped_story_blocks_body),
            art = { StoryArt(R.drawable.story_blocks, enter.value, heightDp = 250) }
        )
        StoryPage.PEAK_HOUR -> StoryLayout(
            eyebrow = stringResource(R.string.wrapped_story_hour_eyebrow),
            headline = "%02d:00".format(data.peakHour ?: 0),
            body = stringResource(R.string.wrapped_story_hour_body),
            art = { StoryArt(R.drawable.story_hour, enter.value, heightDp = 260) }
        )
        StoryPage.STREAK -> StoryLayout(
            eyebrow = stringResource(R.string.wrapped_story_streak_eyebrow),
            headline = pluralStringResource(R.plurals.wrapped_story_days, data.streakRecord, count(data.streakRecord.toLong()).toInt()),
            body = stringResource(
                if (data.streakRecord >= MascotLevel.ADULT.minDays) R.string.wrapped_story_streak_body_habit
                else R.string.wrapped_story_streak_body_next
            ),
            art = { StoryArt(R.drawable.story_streak, enter.value, heightDp = 260) }
        )
        StoryPage.BESTIARY -> StoryLayout(
            eyebrow = stringResource(R.string.wrapped_story_bestiary_eyebrow),
            headline = "${data.collected.size} / ${MascotSpecies.available().size}",
            body = stringResource(
                if (data.collected.isEmpty()) R.string.wrapped_story_bestiary_body_empty
                else R.string.wrapped_story_bestiary_body
            ),
            art = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MascotSpecies.available().forEach { sp ->
                        val have = sp in data.collected
                        MascotCanvas(
                            level = if (have) MascotLevel.ADULT else MascotLevel.EGG,
                            species = sp,
                            animate = have,
                            silhouetteColor = if (have) null else Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(62.dp)
                        )
                    }
                }
            }
        )
        StoryPage.LEVEL -> StoryLayout(
            eyebrow = stringResource(data.rank.titleRes),
            headline = stringResource(R.string.profile_level_dialog_title, data.profileLevel),
            body = stringResource(R.string.wrapped_story_level_body),
            art = { Mascot(data, 200) }
        )
        StoryPage.SHARE -> StoryLayout(
            eyebrow = stringResource(R.string.wrapped_story_share_eyebrow),
            headline = stringResource(R.string.wrapped_story_share_headline),
            body = stringResource(R.string.wrapped_story_share_body),
            art = { StoryArt(R.drawable.story_share, enter.value, heightDp = 200, confetti = true) },
            action = {
                Button(
                    onClick = onShare,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.wrapped_card_cta_share), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { Invite.shareLink(ctx) },
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.wrapped_story_invite_cta), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
    }
}

/** Two large soft lights drifting slowly behind each story. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDriftingLights(color: Color, phase: Float) {
    val a = (phase * 2 * Math.PI).toFloat()
    val r = size.maxDimension * 0.55f
    listOf(
        androidx.compose.ui.geometry.Offset(size.width * (0.25f + 0.15f * kotlin.math.cos(a)), size.height * (0.25f + 0.08f * kotlin.math.sin(a))),
        androidx.compose.ui.geometry.Offset(size.width * (0.8f - 0.15f * kotlin.math.sin(a)), size.height * (0.75f + 0.08f * kotlin.math.cos(a)))
    ).forEach { c ->
        drawCircle(
            brush = Brush.radialGradient(listOf(color.lighten(0.25f).copy(alpha = 0.35f), Color.Transparent), center = c, radius = r),
            radius = r, center = c
        )
    }
}

@Composable
private fun Mascot(data: WrappedData, sizeDp: Int) {
    Box(contentAlignment = Alignment.Center) {
        data.worn.aura?.let {
            AuraBackdrop(
                it, Modifier.requiredSize((sizeDp * 1.65f).dp),
                spriteRes = data.species.spriteRes(data.mascotLevel), mascotFraction = 1f / 1.65f
            )
        }
        MascotCanvas(
            level = data.mascotLevel,
            species = data.species,
            hat = data.worn.hat,
            companion = data.worn.companion,
            modifier = Modifier.size(sizeDp.dp)
        )
    }
}

@Composable
private fun StoryLayout(
    eyebrow: String,
    headline: String,
    body: String,
    art: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        art?.let { it(); Spacer(Modifier.height(28.dp)) }
        Text(
            text = eyebrow.uppercase(),
            color = Color.White.copy(alpha = 0.75f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = headline,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 64.sp,
            lineHeight = 68.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = body,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 18.sp,
            lineHeight = 25.sp,
            textAlign = TextAlign.Center
        )
        action?.let { Spacer(Modifier.height(32.dp)); it() }
    }
}

/**
 * A story illustration: pops in with a small overshoot when the story opens,
 * then floats; [confetti] adds falling confetti around it.
 */
@Composable
private fun StoryArt(res: Int, enter: Float, heightDp: Int, confetti: Boolean = false) {
    val t = rememberInfiniteTransition(label = "story-art")
    val time by t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing)),
        label = "story-art-time"
    )
    val bob = kotlin.math.sin(time * 2 * Math.PI).toFloat()
    // Overshoot: 0 -> ~1.08 -> 1 over the entrance.
    val pop = if (enter < 0.7f) enter / 0.7f * 1.08f else 1.08f - (enter - 0.7f) / 0.3f * 0.08f
    Box(Modifier.fillMaxWidth().height(heightDp.dp + 30.dp), contentAlignment = Alignment.Center) {
        if (confetti) {
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) { drawConfetti(time) }
        }
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(res),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .graphicsLayer {
                    scaleX = pop; scaleY = pop
                    translationY = bob * 6.dp.toPx()
                    rotationZ = bob * 1.5f
                }
        )
    }
}

private val CONFETTI_COLORS = listOf(
    Color(0xFFFFD166), Color(0xFFFF6B6B), Color(0xFF4ADE80), Color(0xFF60A5FA), Color(0xFFF472B6), Color.White
)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawConfetti(time: Float) {
    for (i in 0 until 26) {
        val seed = i * 37.17
        val speed = 0.5f + (kotlin.math.sin(seed) * 0.5 + 0.5).toFloat() * 0.6f
        val progress = (time * speed + (kotlin.math.cos(seed * 1.3) * 0.5 + 0.5).toFloat()) % 1f
        val x = size.width * (kotlin.math.sin(seed * 2.1) * 0.5 + 0.5).toFloat() +
            kotlin.math.sin((progress * 6 + i).toDouble()).toFloat() * 12f
        val y = -20f + progress * (size.height + 40f)
        val angle = progress * 720f + i * 40f
        rotate(angle, androidx.compose.ui.geometry.Offset(x, y)) {
            drawRect(
                color = CONFETTI_COLORS[i % CONFETTI_COLORS.size].copy(alpha = 0.9f),
                topLeft = androidx.compose.ui.geometry.Offset(x - 6f, y - 3f),
                size = androidx.compose.ui.geometry.Size(12f, 6f)
            )
        }
    }
}
