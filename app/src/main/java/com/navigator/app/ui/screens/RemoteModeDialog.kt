package com.navigator.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.navigator.app.ble.BccuProtocol.HandlebarButton
import com.navigator.app.controller.RemoteMode
import com.navigator.app.controller.RemoteModePicker
import com.navigator.app.ui.theme.Barlow
import com.navigator.app.ui.theme.BarlowCondensed
import com.navigator.app.ui.theme.Ktm

@Composable
internal fun RemoteModeDialog(
    session: RemoteModePicker.Session,
    current: RemoteMode,
    onSelect: (RemoteMode) -> Unit,
    onDismiss: () -> Unit,
) {
    var highlighted by remember(session, current) { mutableStateOf(current) }
    val select by rememberUpdatedState(onSelect)
    val dismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(session) {
        for (button in session.buttons) {
            when (button) {
                HandlebarButton.UP -> {
                    highlighted = RemoteMode.entries[(highlighted.ordinal - 1).coerceAtLeast(0)]
                }

                HandlebarButton.DOWN -> {
                    highlighted = RemoteMode.entries[(highlighted.ordinal + 1).coerceAtMost(RemoteMode.entries.lastIndex)]
                }

                HandlebarButton.SET -> {
                    select(highlighted)
                }

                HandlebarButton.BACK -> {
                    dismiss()
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Remote mode", fontFamily = BarlowCondensed, fontWeight = FontWeight.Bold) },
        titleContentColor = Ktm.White,
        containerColor = Ktm.Surface,
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                RemoteMode.entries.forEach { mode ->
                    val detail =
                        when (mode) {
                            RemoteMode.CONTROLLER -> "Phone controls with Navigator's accessibility service"
                            RemoteMode.MUSIC -> "Volume and tracks"
                            RemoteMode.OFF -> "Buttons control the bike"
                        }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = highlighted == mode,
                                    onClick = { onSelect(mode) },
                                    role = Role.RadioButton,
                                ).padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = highlighted == mode,
                            onClick = null,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                            colors = RadioButtonDefaults.colors(selectedColor = Ktm.Orange, unselectedColor = Ktm.Dim),
                        )
                        Column {
                            Text(mode.label, color = Ktm.TextPrimary, fontFamily = Barlow)
                            Text(detail, color = Ktm.Dim, fontFamily = Barlow)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = Ktm.Orange) } },
    )
}
