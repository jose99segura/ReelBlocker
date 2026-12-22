package app.reelblocker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** One server action at a time, with its spinner and its error text. */
@Stable
internal class SocialAction(private val scope: CoroutineScope) {
    var busy by mutableStateOf(false)
        private set
    var errorRes by mutableStateOf<Int?>(null)

    fun run(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        errorRes = null
        scope.launch {
            try {
                block()
            } catch (e: SocialException) {
                errorRes = socialErrorRes(e.code)
            } finally {
                busy = false
            }
        }
    }
}

@Composable
internal fun rememberSocialAction(): SocialAction {
    val scope = rememberCoroutineScope()
    return remember { SocialAction(scope) }
}

/** The app never shows the server's own message, only its code translated. */
internal fun socialErrorRes(code: String): Int = when (code) {
    SocialException.OFFLINE -> R.string.social_error_offline
    SocialException.UNAUTHORIZED -> R.string.social_error_session
    "google_failed" -> R.string.social_error_google
    "room_not_found" -> R.string.social_error_room_not_found
    "not_a_member" -> R.string.social_error_not_member
    "room_full" -> R.string.social_error_room_full
    "room_limit" -> R.string.social_error_room_limit
    "pro_required" -> R.string.social_error_pro
    "species_not_allowed" -> R.string.social_error_species
    "rate_limited" -> R.string.social_error_rate
    else -> R.string.social_error_generic
}

@Composable
internal fun ErrorText(res: Int?) {
    if (res == null) return
    Text(
        text = stringResource(res),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
internal fun BusyButton(text: String, busy: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled && !busy,
        shape = ButtonShape,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
    ) {
        if (busy) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Rooms are part of Pro: what they are, and the way to unlock them. */
@Composable
internal fun RoomsPitch(onOpenPaywall: () -> Unit) {
    CreatureTrio()
    SheetTitle(stringResource(R.string.social_card_title), stringResource(R.string.social_signin_body))
    SheetButton(stringResource(R.string.inventory_slot_pro_caption), onClick = onOpenPaywall)
    Text(
        stringResource(R.string.social_pro_room_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 12.dp)
    )
}

@Composable
private fun CreatureTrio() {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
        MascotCanvas(MascotLevel.HATCHLING, Modifier.size(80.dp), animate = false, species = MascotSpecies.DRAGON)
        MascotCanvas(MascotLevel.ADULT, Modifier.size(108.dp), species = MascotSpecies.CLASICA)
        MascotCanvas(MascotLevel.ADULT, Modifier.size(80.dp), animate = false, species = MascotSpecies.BUHO)
    }
    Spacer(Modifier.height(14.dp))
}

/** "Continue with Google", after saying exactly what is shared and what never is. */
@Composable
internal fun SignInSheet() {
    BastaSheet(onDismiss = SocialNav::close) {
        SignInContent()
        SheetTextButton(stringResource(R.string.social_not_now), onClick = SocialNav::close)
    }
}

/** Shared by the sheet (invite links, Settings) and the signed-out Rooms tab. */
@Composable
internal fun SignInContent() {
    val ctx = LocalContext.current
    val action = rememberSocialAction()
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        CreatureTrio()
        SheetTitle(stringResource(R.string.social_signin_title), stringResource(R.string.social_signin_body))
        listOf(
            R.string.social_signin_optional,
            R.string.social_signin_shared,
            R.string.social_signin_never,
            R.string.social_signin_delete
        ).forEach { res ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Icon(
                    Icons.Outlined.Check, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(stringResource(res), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(16.dp))
        ErrorText(action.errorRes)
        BusyButton(stringResource(R.string.social_google_button), action.busy) {
            action.run { if (Social.signIn(ctx)) SocialNav.proceed() }
        }
    }
}

/** The name friends see. Google's own name is only a suggestion. */
@Composable
internal fun ProfileSheet() {
    val ctx = LocalContext.current
    val action = rememberSocialAction()
    var name by rememberSaveable {
        mutableStateOf(Social.me?.displayName ?: Social.googleName?.substringBefore(' ')?.take(24) ?: "")
    }
    // Opened from Settings to rename: just close when done.
    val renaming = remember { Social.me?.displayName != null }
    val save = {
        if (name.isNotBlank()) action.run {
            Social.saveProfile(ctx, name)
            if (renaming) SocialNav.close() else SocialNav.proceed()
        }
    }
    BastaSheet(onDismiss = SocialNav::close) {
        MascotCanvas(MascotLevel.ADULT, Modifier.size(88.dp), species = Collection.currentSpecies(ctx))
        Spacer(Modifier.height(12.dp))
        SheetTitle(stringResource(R.string.social_profile_title), stringResource(R.string.social_profile_body))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(24) },
            label = { Text(stringResource(R.string.social_profile_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { save() }),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        ErrorText(action.errorRes)
        BusyButton(stringResource(R.string.social_continue), action.busy, name.isNotBlank()) { save() }
    }
}

@Composable
internal fun JoinSheet(initialCode: String) {
    val action = rememberSocialAction()
    var code by rememberSaveable { mutableStateOf(initialCode) }
    val join = {
        if (code.length == InviteCode.LENGTH) action.run {
            val id = Social.joinRoom(code)
            SocialNav.open(SocialNav.Route.Room(id))
        }
    }
    BastaSheet(onDismiss = SocialNav::close) {
        SheetTitle(stringResource(R.string.social_join_title), stringResource(R.string.social_join_body))
        OutlinedTextField(
            value = code,
            onValueChange = { typed ->
                // A pasted invite link works as well as the bare code.
                code = Regex("https://\\S+").find(typed)?.let { InviteCode.fromUrl(it.value) } ?: InviteCode.clean(typed)
            },
            label = { Text(stringResource(R.string.social_join_label)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Center, letterSpacing = 4.sp),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters, autoCorrect = false, imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { join() }),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        ErrorText(action.errorRes)
        BusyButton(stringResource(R.string.social_join_button), action.busy, code.length == InviteCode.LENGTH) { join() }
    }
}

@Composable
internal fun RoomInviteSheet(room: RoomDetail, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    BastaSheet(onDismiss) {
        SheetTitle(
            stringResource(R.string.social_invite_title),
            stringResource(R.string.social_invite_body, room.members.size, RoomDetail.MAX_MEMBERS)
        )
        Text(
            text = room.inviteCode,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            letterSpacing = 6.sp
        )
        Spacer(Modifier.height(20.dp))
        SheetButton(stringResource(R.string.social_invite_share), Icons.Outlined.Share) { shareRoomInvite(ctx, room) }
        SheetTextButton(stringResource(if (copied) R.string.social_invite_copied else R.string.social_invite_copy)) {
            clipboard.setText(AnnotatedString(room.inviteCode))
            copied = true
        }
    }
}

/** Picks the room's next egg after a graduation. */
@Composable
internal fun NextEggSheet(room: RoomDetail, onOpenPaywall: () -> Unit, onDismiss: () -> Unit) {
    val action = rememberSocialAction()
    var selected by remember { mutableStateOf(room.allowedSpecies.firstOrNull() ?: MascotSpecies.DEFAULT) }
    BastaSheet(onDismiss) {
        SheetTitle(stringResource(R.string.social_next_egg_title))
        EggPicker(selected, allowed = { it in room.allowedSpecies }, onSelect = { selected = it }, onLocked = onOpenPaywall)
        Spacer(Modifier.height(16.dp))
        ErrorText(action.errorRes)
        BusyButton(stringResource(R.string.social_next_egg_button), action.busy) {
            action.run {
                Social.nextEgg(room.id, selected)
                onDismiss()
            }
        }
    }
}

/** Destructive confirmation (leave room, delete account) that shows its own error. */
@Composable
internal fun SocialConfirmDialog(
    title: String,
    body: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: suspend () -> Unit
) {
    val action = rememberSocialAction()
    AlertDialog(
        onDismissRequest = { if (!action.busy) onDismiss() },
        title = { Text(title) },
        text = {
            Column {
                Text(body)
                ErrorText(action.errorRes)
            }
        },
        confirmButton = {
            TextButton(onClick = { action.run { onConfirm() } }, enabled = !action.busy) {
                Text(confirm, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !action.busy) { Text(stringResource(R.string.social_cancel)) }
        }
    )
}
