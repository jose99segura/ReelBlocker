package app.reelblocker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Opens the shop from anywhere (Bestiary, level sheet) without threading callbacks. */
object ShopNav {
    /**
     * Off in 3.0: the shop, coins, auras and companions ship in 3.1. Coins
     * still accrue silently so 3.1 users start with what they earned.
     */
    const val ENABLED = false
    var open by mutableStateOf(false)
}

private val CoinGold = Color(0xFFF5B301)

/** Coin balance pill; tapping it opens the shop. */
@Composable
fun CoinChip(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val version = Accessories.version.intValue
    val coins = remember(version) { Accessories.coins(ctx) }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .clickable { ShopNav.open = true }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoinIcon(16)
        Spacer(Modifier.width(5.dp))
        Text(coins.toString(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

/**
 * Full-screen shop: the mascot up top tries on whatever is selected, the grid
 * below sells auras and accessories for coins, and the bottom button buys,
 * equips or takes off the selected item.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(onClose: () -> Unit) {
    BackHandler { onClose() }
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val version = Accessories.version.intValue
    val coins = remember(version) { Accessories.coins(ctx) }
    val worn = remember(version) { Accessories.worn(ctx) }
    val species = remember { Collection.currentSpecies(ctx) }
    val level = remember { Streak.current(ctx).level }
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<ShopItem?>(null) }
    val items = if (tab == 0) ShopItem.auras else ShopItem.accessories

    // Try-on: the selected item replaces the worn one in its slot.
    val previewAura = (selected as? ShopItem.AuraItem)?.aura ?: worn.aura
    val selAcc = (selected as? ShopItem.AccessoryItem)?.accessory
    val previewHat = selAcc?.takeIf { it.slot == Accessory.Slot.HEAD } ?: worn.hat
    val previewCompanion = selAcc?.takeIf { it.slot == Accessory.Slot.COMPANION } ?: worn.companion

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_dismiss))
                }
                Text(
                    stringResource(R.string.shop_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoinIcon(18)
                    Spacer(Modifier.width(6.dp))
                    Text(coins.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            // Stage: the mascot wearing the preview.
            Box(Modifier.fillMaxWidth().height(230.dp), contentAlignment = Alignment.Center) {
                previewAura?.let {
                    AuraBackdrop(it, Modifier.requiredSize(280.dp), spriteRes = species.spriteRes(level), mascotFraction = 160f / 280f)
                }
                MascotCanvas(level = level, species = species, hat = previewHat, companion = previewCompanion, modifier = Modifier.size(160.dp))
            }
            Text(
                stringResource(
                    R.string.shop_how_to_earn, Accessories.COINS_PER_DAY, Accessories.COINS_PER_LEVEL,
                    Accessories.MILESTONE_7, Accessories.MILESTONE_14, Accessories.MILESTONE_21
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
            )
            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                listOf(R.string.auras_title, R.string.accessories_title).forEachIndexed { i, label ->
                    SegmentedButton(
                        selected = tab == i,
                        onClick = { tab = i; selected = null },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = 2)
                    ) { Text(stringResource(label)) }
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(items, key = { it.key }) { item ->
                    val owned = remember(version, item) { Accessories.isOwned(ctx, item) }
                    val isWorn = remember(version, item) { Accessories.isWorn(ctx, item) }
                    ShopTile(
                        item = item,
                        owned = owned,
                        worn = isWorn,
                        affordable = coins >= item.price,
                        selected = selected == item,
                        onClick = { selected = if (selected == item) null else item }
                    )
                }
            }

            // Action for the selected item.
            selected?.let { item ->
                val owned = remember(version, item) { Accessories.isOwned(ctx, item) }
                val isWorn = remember(version, item) { Accessories.isWorn(ctx, item) }
                Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
                    when {
                        isWorn -> OutlinedButton(
                            onClick = { Accessories.unequip(ctx, item) },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) { Text(stringResource(R.string.shop_action_unequip)) }
                        owned -> Button(
                            onClick = { Accessories.equip(ctx, item) },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) { Text(stringResource(R.string.shop_action_equip)) }
                        coins >= item.price -> Button(
                            onClick = {
                                if (Accessories.buy(ctx, item)) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) {
                            Text(stringResource(R.string.shop_action_buy, stringResource(item.nameRes)), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(10.dp))
                            CoinIcon(18)
                            Spacer(Modifier.width(4.dp))
                            Text(item.price.toString(), fontWeight = FontWeight.Bold)
                        }
                        else -> OutlinedButton(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.fillMaxWidth().height(52.dp)
                        ) { Text(stringResource(R.string.shop_action_missing, item.price - coins)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTile(
    item: ShopItem,
    owned: Boolean,
    worn: Boolean,
    affordable: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val border = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (worn) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
            .border(2.dp, border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
    ) {
        Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            when (item) {
                is ShopItem.AuraItem -> AuraBackdrop(item.aura, Modifier.size(64.dp))
                is ShopItem.AccessoryItem -> Image(
                    painter = painterResource(item.accessory.drawableRes),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(item.nameRes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(2.dp))
        when {
            worn -> Text(stringResource(R.string.shop_status_worn), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary)
            owned -> Text(stringResource(R.string.shop_status_owned), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.alpha(if (affordable) 1f else 0.5f)) {
                if (affordable) CoinIcon(14) else Icon(
                    Icons.Outlined.Lock, contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(item.price.toString(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** The app's own gold coin (rendered in the sprites' style). */
@Composable
fun CoinIcon(sizeDp: Int) {
    Image(
        painter = painterResource(R.drawable.ic_coin),
        contentDescription = null,
        modifier = Modifier.size(sizeDp.dp)
    )
}
