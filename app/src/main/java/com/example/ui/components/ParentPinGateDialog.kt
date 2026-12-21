package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeNavy

enum class PinGateMode {
    VERIFY,
    SET_NEW,
}

@Composable
fun ParentPinGateDialog(
    mode: PinGateMode,
    expectedPin: String? = null,
    onSuccess: (String) -> Unit,
    onRemovePin: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val audio = LocalMoeAudio.current
    var entered by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    fun pressDigit(digit: String) {
        if (entered.length >= 4) return
        audio.playEffect(SoundEffectType.TAP_POP)
        showError = false
        val next = entered + digit
        entered = next
        if (next.length == 4) {
            if (mode == PinGateMode.SET_NEW) {
                audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                onSuccess(next)
            } else {
                if (expectedPin == null || next == expectedPin) {
                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                    onSuccess(next)
                } else {
                    audio.playEffect(SoundEffectType.GENTLE_BOOP)
                    showError = true
                    entered = ""
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("parent_pin_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    color = MoeLavenderChip,
                    shape = CircleShape,
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MoeNavy,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(
                        if (mode == PinGateMode.SET_NEW) R.string.pin_gate_set_title else R.string.pin_gate_verify_title,
                    ),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        if (mode == PinGateMode.SET_NEW) R.string.pin_gate_set_sub else R.string.pin_gate_verify_sub,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MoeInkMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(16.dp))

                // 4 PIN dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(4) { idx ->
                        val filled = idx < entered.length
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        showError -> MoeMatchCoral
                                        filled -> MoeAmberAccent
                                        else -> MoeLavenderChip
                                    },
                                ),
                        )
                    }
                }

                if (showError) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.pin_gate_wrong),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MoeMatchCoral,
                        modifier = Modifier.testTag("parent_pin_error_text"),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("", "0", "BACK"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { row ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            row.forEach { key ->
                                when (key) {
                                    "" -> Spacer(modifier = Modifier.size(64.dp))
                                    "BACK" -> Surface(
                                        onClick = {
                                            if (entered.isNotEmpty()) {
                                                audio.playEffect(SoundEffectType.TAP_POP)
                                                entered = entered.dropLast(1)
                                            }
                                        },
                                        color = MoeLavenderChip,
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .testTag("pin_key_back"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                contentDescription = "Backspace",
                                                tint = MoeNavy,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                    else -> Surface(
                                        onClick = { pressDigit(key) },
                                        color = MoeLavenderChip.copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, MoeNavy.copy(alpha = 0.10f)),
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .testTag("pin_key_$key"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 22.sp,
                                                ),
                                                color = MoeInkDark,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (onRemovePin != null) {
                        Arrangement.SpaceBetween
                    } else {
                        Arrangement.Center
                    },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onRemovePin != null) {
                        TextButton(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                onRemovePin()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("pin_remove_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.pin_gate_remove),
                                color = MoeMatchCoral,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pin_cancel_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.pin_gate_cancel),
                            color = MoeInkMuted,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}
