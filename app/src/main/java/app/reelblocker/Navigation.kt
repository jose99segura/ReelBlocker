package app.reelblocker

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Destinos top-level navegados vía bottom navigation bar. La
 * transición entre tabs es un cross-fade simple — no hay dirección
 * espacial porque las pestañas no son una jerarquía lineal.
 */
sealed class Screen {
    data object Home : Screen()
    data object Stats : Screen()
    /** Shared nests. Only in the bar when the build has a social server. */
    data object Rooms : Screen()
    data object Inventory : Screen()
    data object Settings : Screen()

    companion object {
        /**
         * Orden en la barra inferior. Construido on-demand para evitar el
         * bug de inicialización estática de Kotlin con `data object`s dentro
         * de sealed class — si se evalúa eagerly desde el companion init,
         * los singletons pueden no estar todavía cargados y la lista acaba
         * con nulls, lo que rompe el `when` exhaustivo del BottomNavBar.
         * Home goes in the middle: it is the raised creature button.
         */
        val bottomTabs: List<Screen>
            get() = listOfNotNull(Stats, Rooms.takeIf { Social.available }, Home, Inventory, Settings)

        val Saver: Saver<Screen, String> = Saver(
            save = { it.toString() },
            restore = { name -> bottomTabs.find { it.toString() == name } ?: Home }
        )
    }
}

@Composable
fun ScreenContainer(
    current: Screen,
    modifier: Modifier = Modifier,
    content: @Composable (Screen) -> Unit
) {
    // Each tab keeps its scroll position while the user visits the others.
    val saved = rememberSaveableStateHolder()
    AnimatedContent(
        targetState = current,
        modifier = modifier,
        transitionSpec = {
            fadeIn(tween(180)).togetherWith(fadeOut(tween(140)))
        },
        label = "screen-nav"
    ) { screen ->
        saved.SaveableStateProvider(screen.toString()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.widthIn(max = MaxContentWidth)) { content(screen) }
            }
        }
    }
}
