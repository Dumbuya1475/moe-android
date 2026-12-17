package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.ChildProfile
import com.example.ui.components.ChildAvatarThumbnail
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeTextMutedOnNavy

@Composable
fun AddChildScreen(
    isSaving: Boolean,
    @StringRes errorRes: Int?,
    onBack: () -> Unit,
    onOpenMenu: () -> Unit,
    onSaveProfile: (name: String, age: Int, classLevel: Int, pickedPhotoUri: Uri?) -> Unit,
    modifier: Modifier = Modifier,
    initialChild: ChildProfile? = null,
) {
    BackHandler(onBack = onBack)
    val audio = LocalMoeAudio.current

    var childName by rememberSaveable(initialChild?.id) { mutableStateOf(initialChild?.name.orEmpty()) }
    var selectedAge by rememberSaveable(initialChild?.id) { mutableIntStateOf(initialChild?.age ?: 6) }
    var selectedClass by rememberSaveable(initialChild?.id) { mutableIntStateOf(initialChild?.classLevel ?: 2) }
    var pickedPhotoUri by rememberSaveable(initialChild?.id) { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
        }
    }

    val launchPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                onBack()
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("add_child_top_back_button"),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = stringResource(R.string.action_back),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MoeInkDark,
                        )
                    }
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("add_child_menu_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = stringResource(R.string.cd_menu),
                            tint = MoeInkDark,
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = MoeDividerBlue)
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                onBack()
                            },
                            enabled = !isSaving,
                            color = MoeLavenderChip,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_child_bottom_back_button"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.action_back),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MoeInkDark,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (childName.trim().isNotBlank()) {
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                } else {
                                    audio.playEffect(SoundEffectType.GENTLE_BOOP)
                                }
                                onSaveProfile(childName, selectedAge, selectedClass, pickedPhotoUri)
                            },
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_child_save_profile_button"),
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White,
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.btn_save_profile),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                Text(
                    text = stringResource(R.string.add_child_heading),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MoeInkDark,
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Live Child Profile Preview Card
                Surface(
                    color = MoeNavy,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = launchPhotoPicker,
                            color = Color.White,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(64.dp)
                                .testTag("add_child_preview_avatar"),
                        ) {
                            if (pickedPhotoUri != null || initialChild?.avatarFilePath != null) {
                                ChildAvatarThumbnail(
                                    name = childName,
                                    avatarFilePath = initialChild?.avatarFilePath,
                                    pickedPhotoUri = pickedPhotoUri,
                                    cornerRadius = 14.dp,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.cd_add_child_photo),
                                        tint = MoeInkDark,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = childName.trim().ifBlank {
                                    stringResource(R.string.add_child_preview_placeholder)
                                },
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(
                                    R.string.add_child_preview_meta,
                                    selectedAge,
                                    selectedClass,
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = MoeTextMutedOnNavy,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.label_child_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = childName,
                    onValueChange = { childName = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.hint_child_name),
                            color = MoeInkMuted,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MoeLavenderChip,
                        unfocusedContainerColor = MoeLavenderChip,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_child_name_input"),
                )

                if (errorRes != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(errorRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("add_child_error_text"),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.label_child_age),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OptionGrid(
                    values = listOf(5, 6, 7, 8, 9, 10),
                    selectedValue = selectedAge,
                    labelFor = { age -> stringResource(R.string.chip_age_format, age) },
                    testTagPrefix = "age_chip",
                    onSelect = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        selectedAge = it
                    },
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.label_child_class),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OptionGrid(
                    values = listOf(1, 2, 3, 4, 5, 6),
                    selectedValue = selectedClass,
                    labelFor = { level -> stringResource(R.string.chip_class_format, level) },
                    testTagPrefix = "class_chip",
                    onSelect = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        selectedClass = it
                    },
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = stringResource(R.string.label_profile_picture),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = launchPhotoPicker,
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .size(58.dp)
                        .testTag("add_child_photo_picker_button"),
                ) {
                    if (pickedPhotoUri != null || initialChild?.avatarFilePath != null) {
                        ChildAvatarThumbnail(
                            name = childName,
                            avatarFilePath = initialChild?.avatarFilePath,
                            pickedPhotoUri = pickedPhotoUri,
                            cornerRadius = 14.dp,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add_child_photo),
                                tint = MoeInkDark,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun OptionGrid(
    values: List<Int>,
    selectedValue: Int,
    labelFor: @Composable (Int) -> String,
    testTagPrefix: String,
    onSelect: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        values.chunked(3).forEach { rowValues ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowValues.forEach { value ->
                    val isSelected = value == selectedValue
                    Surface(
                        onClick = { onSelect(value) },
                        color = if (isSelected) MoeAmberAccent else MoeLavenderChip,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_$value"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        ) {
                            Text(
                                text = labelFor(value),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) Color.White else MoeInkDark,
                            )
                        }
                    }
                }
            }
        }
    }
}
