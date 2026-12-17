package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.LocalMoeAudio
import com.example.audio.SoundEffectType
import com.example.data.BookOrderReceipt
import com.example.data.MoeStory
import com.example.data.MoeStoryCatalog
import com.example.data.MoeUserSession
import com.example.data.formatPriceSle
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeDividerBlue
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import java.util.Locale

private enum class PaymentOption(val label: String) {
    WALLET("Family / School Wallet"),
    ORANGE_MONEY("Orange Money SL"),
    AFRIMONEY("Afrimoney SL"),
    CARD("Diaspora Card •••• 4242"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCheckoutModalSheet(
    items: List<MoeStory>,
    isBundleCheckout: Boolean,
    isTermPassCheckout: Boolean,
    session: MoeUserSession,
    latestReceipt: BookOrderReceipt?,
    onDismiss: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onTopUpWallet: () -> Unit,
    onConfirmPurchase: (
        storyIds: List<String>,
        subtotalCents: Int,
        discountCents: Int,
        totalCents: Int,
        paymentMethod: String,
        promoCode: String?,
        deductWallet: Boolean,
    ) -> Unit,
    onStartReadingFirstBook: (MoeStory) -> Unit,
) {
    val audio = LocalMoeAudio.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var promoInput by rememberSaveable { mutableStateOf("") }
    var appliedPromo by rememberSaveable { mutableStateOf<String?>(null) }
    var promoInvalid by rememberSaveable { mutableStateOf(false) }
    var selectedPayment by rememberSaveable { mutableStateOf(PaymentOption.WALLET) }
    var momoPhoneInput by rememberSaveable { mutableStateOf("076 555 014") }
    var showMomoError by rememberSaveable { mutableStateOf(false) }

    val subtotalCents = if (isTermPassCheckout) {
        MoeStoryCatalog.TERM_PASS_PRICE_UNITS
    } else {
        items.sumOf { it.priceCents }
    }
    val bundleDiscountCents = if (!isTermPassCheckout && isBundleCheckout && items.size >= 2) {
        (subtotalCents * 25) / 100
    } else {
        0
    }
    val afterBundle = (subtotalCents - bundleDiscountCents).coerceAtLeast(0)
    val promoDiscountCents = when (appliedPromo?.uppercase(Locale.US)) {
        "READ20", "SALONE20" -> (afterBundle * 20) / 100
        "MOE10" -> (afterBundle * 10) / 100
        "MOEFREE" -> afterBundle
        else -> 0
    }
    val totalDiscountCents = bundleDiscountCents + promoDiscountCents
    val totalCents = (subtotalCents - totalDiscountCents).coerceAtLeast(0)
    val walletInsufficient = selectedPayment == PaymentOption.WALLET && session.walletCreditCents < totalCents
    val needsMomoPhone = selectedPayment == PaymentOption.ORANGE_MONEY || selectedPayment == PaymentOption.AFRIMONEY
    val momoDigits = momoPhoneInput.filter { it.isDigit() }
    val momoPhoneValid = !needsMomoPhone || momoDigits.length >= 8

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (latestReceipt != null) {
                // Celebration Purchase Confirmation State
                Surface(
                    color = MoeMatchMint.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkout_success_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MoeProgressGreen,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = stringResource(R.string.checkout_success_title),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MoeInkDark,
                        )
                        Text(
                            text = stringResource(R.string.checkout_success_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkMuted,
                        )
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.checkout_receipt_order_id,
                                    latestReceipt.orderId,
                                    latestReceipt.paymentMethod,
                                ),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MoeNavy,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                    }
                }

                val unlockedStories = items.ifEmpty {
                    latestReceipt.storyIds.mapNotNull { id ->
                        com.example.data.MoeStoryCatalog.stories.firstOrNull { it.id == id }
                    }
                }
                unlockedStories.forEach { unlocked ->
                    Surface(
                        color = MoeLavenderChip.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(
                                    id = unlocked.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                                ),
                                contentDescription = unlocked.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = unlocked.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MoeInkDark,
                                )
                                Text(
                                    text = stringResource(R.string.badge_owned),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MoeProgressGreen,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("checkout_done_button"),
                    ) {
                        Text(stringResource(R.string.checkout_back_to_store))
                    }
                    if (unlockedStories.isNotEmpty()) {
                        Button(
                            onClick = {
                                audio.playEffect(SoundEffectType.BOOK_OPEN)
                                onStartReadingFirstBook(unlockedStories.first())
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("checkout_start_reading_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.checkout_start_reading),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            } else {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = MoeNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.checkout_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                    }
                    IconButton(
                        onClick = {
                            audio.playEffect(SoundEffectType.TAP_POP)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("checkout_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close_reader))
                    }
                }

                if (items.isEmpty() && !isTermPassCheckout) {
                    Surface(
                        color = MoeLavenderChip.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MoeNavy,
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.checkout_empty_bag),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoeInkDark,
                            )
                        }
                    }
                } else {
                    if (isTermPassCheckout) {
                        Surface(
                            color = MoeNavy,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_term_pass_card"),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = MoeAmberAccent,
                                    modifier = Modifier.size(32.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.checkout_term_pass_item_title),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White,
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.checkout_term_pass_item_sub,
                                            MoeStoryCatalog.stories.size,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                    )
                                }
                                Text(
                                    text = formatPriceSle(MoeStoryCatalog.TERM_PASS_PRICE_UNITS),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MoeAmberAccent,
                                )
                            }
                        }
                    } else {
                        items.forEach { book ->
                            Surface(
                                color = MoeLavenderChip.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = book.coverResId ?: R.drawable.img_ola_ball_1797478454164,
                                        ),
                                        contentDescription = book.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = book.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MoeInkDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${book.author} · ${formatPriceSle(book.priceCents)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MoeInkMuted,
                                        )
                                    }
                                    if (items.size > 1 && !isBundleCheckout) {
                                        IconButton(
                                            onClick = {
                                                audio.playEffect(SoundEffectType.TAP_POP)
                                                onRemoveItem(book.id)
                                            },
                                            modifier = Modifier.testTag("checkout_remove_${book.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.cd_remove_item),
                                                tint = MoeInkMuted,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Promo Code Box
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.checkout_promo_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextField(
                                value = promoInput,
                                onValueChange = {
                                    promoInput = it
                                    promoInvalid = false
                                },
                                placeholder = { Text(stringResource(R.string.checkout_promo_hint), fontSize = 13.sp) },
                                singleLine = true,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = MoeLavenderChip,
                                    unfocusedContainerColor = MoeLavenderChip,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("checkout_promo_input"),
                            )
                            Button(
                                onClick = {
                                    val code = promoInput.trim().uppercase(Locale.US)
                                    if (code in setOf("READ20", "SALONE20", "MOE10", "MOEFREE")) {
                                        appliedPromo = code
                                        promoInvalid = false
                                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                    } else {
                                        promoInvalid = true
                                        audio.playEffect(SoundEffectType.GENTLE_BOOP)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("checkout_promo_apply_button"),
                            ) {
                                Text(stringResource(R.string.checkout_apply_btn), color = Color.White)
                            }
                        }

                        if (appliedPromo == null) {
                            Surface(
                                onClick = {
                                    promoInput = "READ20"
                                    appliedPromo = "READ20"
                                    promoInvalid = false
                                    audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                },
                                color = MoeMatchMint.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("checkout_promo_chip_read20"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.checkout_apply_promo_chip),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MoeProgressGreen,
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = stringResource(
                                    R.string.checkout_promo_applied,
                                    appliedPromo!!,
                                    formatPriceSle(promoDiscountCents),
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MoeProgressGreen,
                            )
                        }

                        if (promoInvalid) {
                            Text(
                                text = stringResource(R.string.checkout_promo_invalid),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    // Payment Methods
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.checkout_payment_method),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MoeInkDark,
                        )
                        PaymentMethodRow(
                            icon = Icons.Rounded.PhoneAndroid,
                            title = stringResource(R.string.payment_orange_title),
                            subtitle = stringResource(R.string.payment_orange_sub),
                            selected = selectedPayment == PaymentOption.ORANGE_MONEY,
                            onSelect = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                selectedPayment = PaymentOption.ORANGE_MONEY
                                if (momoPhoneInput.startsWith("088") || momoPhoneInput.isBlank()) {
                                    momoPhoneInput = "076 555 014"
                                }
                                showMomoError = false
                            },
                            testTag = "payment_method_orange",
                        )
                        PaymentMethodRow(
                            icon = Icons.Rounded.PhoneAndroid,
                            title = stringResource(R.string.payment_afrimoney_title),
                            subtitle = stringResource(R.string.payment_afrimoney_sub),
                            selected = selectedPayment == PaymentOption.AFRIMONEY,
                            onSelect = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                selectedPayment = PaymentOption.AFRIMONEY
                                if (momoPhoneInput.startsWith("076") || momoPhoneInput.isBlank()) {
                                    momoPhoneInput = "088 555 019"
                                }
                                showMomoError = false
                            },
                            testTag = "payment_method_afrimoney",
                        )
                        if (needsMomoPhone) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.checkout_momo_phone_label),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MoeNavy,
                                )
                                TextField(
                                    value = momoPhoneInput,
                                    onValueChange = {
                                        momoPhoneInput = it
                                        showMomoError = false
                                    },
                                    placeholder = { Text(stringResource(R.string.checkout_momo_phone_hint)) },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = MoeLavenderChip,
                                        unfocusedContainerColor = MoeLavenderChip,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("checkout_momo_phone_input"),
                                )
                                if (showMomoError) {
                                    Text(
                                        text = stringResource(R.string.checkout_momo_phone_invalid),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                        PaymentMethodRow(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = stringResource(R.string.payment_wallet_title),
                            subtitle = stringResource(
                                R.string.payment_wallet_balance,
                                formatPriceSle(session.walletCreditCents),
                            ),
                            selected = selectedPayment == PaymentOption.WALLET,
                            onSelect = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                selectedPayment = PaymentOption.WALLET
                                showMomoError = false
                            },
                            trailingAction = {
                                OutlinedButton(
                                    onClick = {
                                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                                        onTopUpWallet()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("checkout_wallet_topup_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.payment_wallet_topup),
                                        fontSize = 11.sp,
                                    )
                                }
                            },
                            testTag = "payment_method_wallet",
                        )
                        PaymentMethodRow(
                            icon = Icons.Rounded.CreditCard,
                            title = stringResource(R.string.payment_card_title),
                            subtitle = stringResource(R.string.payment_card_sub),
                            selected = selectedPayment == PaymentOption.CARD,
                            onSelect = {
                                audio.playEffect(SoundEffectType.TAP_POP)
                                selectedPayment = PaymentOption.CARD
                                showMomoError = false
                            },
                            testTag = "payment_method_card",
                        )
                    }

                    HorizontalDivider(color = MoeDividerBlue)

                    // Order Totals
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SummaryLine(
                            label = stringResource(R.string.checkout_subtotal),
                            value = formatPriceSle(subtotalCents),
                        )
                        if (totalDiscountCents > 0) {
                            SummaryLine(
                                label = stringResource(R.string.checkout_discount),
                                value = "-${formatPriceSle(totalDiscountCents)}",
                                valueColor = MoeProgressGreen,
                            )
                        }
                        SummaryLine(
                            label = stringResource(R.string.checkout_total),
                            value = if (totalCents == 0) "Free" else formatPriceSle(totalCents),
                            bold = true,
                        )
                    }

                    if (walletInsufficient) {
                        Text(
                            text = stringResource(R.string.checkout_wallet_insufficient),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }

                    Button(
                        onClick = {
                            if (walletInsufficient) {
                                audio.playEffect(SoundEffectType.GENTLE_BOOP)
                            } else if (!momoPhoneValid) {
                                showMomoError = true
                                audio.playEffect(SoundEffectType.GENTLE_BOOP)
                            } else {
                                audio.playCelebration("Hooray! Unlocked for reading offline!")
                                val paymentDetail = if (needsMomoPhone && momoDigits.length >= 4) {
                                    "${selectedPayment.label} (•••${momoDigits.takeLast(4)})"
                                } else {
                                    selectedPayment.label
                                }
                                onConfirmPurchase(
                                    items.map { it.id },
                                    subtotalCents,
                                    totalDiscountCents,
                                    totalCents,
                                    paymentDetail,
                                    appliedPromo,
                                    selectedPayment == PaymentOption.WALLET,
                                )
                            }
                        },
                        enabled = !walletInsufficient,
                        colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("checkout_confirm_button"),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.checkout_complete_btn,
                                if (totalCents == 0) "Free" else formatPriceSle(totalCents),
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PaymentMethodRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onSelect: () -> Unit,
    testTag: String,
    trailingAction: @Composable (() -> Unit)? = null,
) {
    Surface(
        onClick = onSelect,
        color = if (selected) MoeLavenderChip else Color(0xFFF7F8FA),
        shape = RoundedCornerShape(14.dp),
        border = if (selected) BorderStroke(1.5.dp, MoeNavy) else BorderStroke(1.dp, MoeBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onSelect)
            Icon(icon, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MoeInkDark,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MoeInkMuted,
                )
            }
            trailingAction?.invoke()
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color = MoeInkDark,
    bold: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (bold) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = MoeInkDark,
        )
        Text(
            text = value,
            style = if (bold) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            },
            color = valueColor,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersHistoryModalSheet(
    receipts: List<BookOrderReceipt>,
    allStories: List<MoeStory>,
    onDismiss: () -> Unit,
    onOpenBook: (MoeStory) -> Unit,
) {
    val audio = LocalMoeAudio.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val storyMap = remember(allStories) { allStories.associateBy { it.id } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MoeNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.orders_history_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                }
                IconButton(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("orders_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close_reader))
                }
            }

            if (receipts.isEmpty()) {
                Surface(
                    color = MoeLavenderChip.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            color = Color.White,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = MoeNavy)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.orders_history_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkDark,
                        )
                    }
                }
            } else {
                receipts.forEach { receipt ->
                    Surface(
                        color = MoeLavenderChip.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MoeBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("receipt_card_${receipt.orderId}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "#${receipt.orderId} · ${receipt.paymentMethod}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MoeNavy,
                                )
                                Text(
                                    text = formatPriceSle(receipt.totalCents),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MoeProgressGreen,
                                )
                            }
                            if (receipt.discountCents > 0) {
                                Text(
                                    text = "Saved ${formatPriceSle(receipt.discountCents)}" +
                                        (receipt.promoCode?.let { " with $it" } ?: ""),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MoeProgressGreen,
                                )
                            }
                            receipt.storyIds.mapNotNull { storyMap[it] }.forEach { book ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = book.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MoeInkDark,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            audio.playEffect(SoundEffectType.BOOK_OPEN)
                                            onOpenBook(book)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text(stringResource(R.string.btn_read_now))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoucherRedeemModalSheet(
    invalidError: Boolean,
    latestVoucherReceipt: BookOrderReceipt?,
    onDismiss: () -> Unit,
    onRedeemCode: (String) -> Unit,
) {
    val audio = LocalMoeAudio.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var codeInput by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = MoeNavy)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.voucher_sheet_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                }
                IconButton(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onDismiss()
                    },
                    modifier = Modifier.testTag("voucher_close_button"),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close_reader))
                }
            }

            if (latestVoucherReceipt != null) {
                Surface(
                    color = MoeMatchMint.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voucher_success_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MoeProgressGreen,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = stringResource(R.string.voucher_success_title),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = MoeInkDark,
                        )
                        Text(
                            text = stringResource(R.string.voucher_success_sub),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoeInkMuted,
                        )
                    }
                }
                Button(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("voucher_done_button"),
                ) {
                    Text(
                        text = stringResource(R.string.checkout_back_to_store),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.voucher_sheet_sub),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoeInkMuted,
                )

                TextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase(Locale.US) },
                    placeholder = { Text(stringResource(R.string.voucher_input_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MoeLavenderChip,
                        unfocusedContainerColor = MoeLavenderChip,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voucher_code_input"),
                )

                Surface(
                    onClick = {
                        audio.playEffect(SoundEffectType.TAP_POP)
                        codeInput = "MOE-SL-2026"
                    },
                    color = MoeLavenderChip,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("voucher_sample_chip"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.voucher_sample_chip),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MoeNavy,
                        )
                    }
                }

                if (invalidError) {
                    Text(
                        text = stringResource(R.string.voucher_invalid_msg),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Button(
                    onClick = {
                        audio.playEffect(SoundEffectType.SPARKLE_SUCCESS)
                        onRedeemCode(codeInput)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("voucher_redeem_button"),
                ) {
                    Text(
                        text = stringResource(R.string.voucher_redeem_btn),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
