package com.mousammohan.paymesh.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mousammohan.paymesh.data.model.BankAccountEntity
import com.mousammohan.paymesh.data.model.ContactEntity
import com.mousammohan.paymesh.data.model.PaySource
import com.mousammohan.paymesh.data.model.PendingPaymentDraft
import com.mousammohan.paymesh.ui.components.DarkBorderedCard
import com.mousammohan.paymesh.ui.components.MonogramAvatar
import com.mousammohan.paymesh.ui.components.PayMeshBackButton
import com.mousammohan.paymesh.ui.components.PayMeshCapsuleButton
import com.mousammohan.paymesh.ui.theme.AmberPeach
import com.mousammohan.paymesh.ui.theme.BronzeBadgeBg
import com.mousammohan.paymesh.ui.theme.CardSurface
import com.mousammohan.paymesh.ui.theme.CardSurfaceInset
import com.mousammohan.paymesh.ui.theme.ErrorBg
import com.mousammohan.paymesh.ui.theme.ErrorCoral
import com.mousammohan.paymesh.ui.theme.HairlineBorder
import com.mousammohan.paymesh.ui.theme.HairlineBorderStrong
import com.mousammohan.paymesh.ui.theme.JetBrainsMono
import com.mousammohan.paymesh.ui.theme.ObsidianBg
import com.mousammohan.paymesh.ui.theme.PlusJakartaSans
import com.mousammohan.paymesh.ui.theme.TextMuted
import com.mousammohan.paymesh.ui.theme.TextOnAmber
import com.mousammohan.paymesh.ui.theme.TextPrimary
import com.mousammohan.paymesh.ui.theme.TextSecondary

/**
 * Screen 18: Pay a phone number
 * Exact required copy, FlowRow rupee chips (₹50 ₹100 ₹200 ₹500 ₹1000), zero overflow, sticky Continue with imePadding.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PayPhoneNumberScreen(
    draft: PendingPaymentDraft,
    activeAccount: BankAccountEntity?,
    offlineLimitRupees: Long,
    onEnterUpi: () -> Unit,
    onChooseFromContacts: () -> Unit,
    onContinue: (PendingPaymentDraft) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val amountFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    var preview by remember { mutableStateOf(false) }
    var phone by remember(draft.payeePhone) {
        mutableStateOf(com.mousammohan.paymesh.domain.Rails.normaliseIndianMobile(draft.payeePhone) ?: draft.payeePhone)
    }
    var name by remember(draft.payeeName) { mutableStateOf(draft.payeeName) }
    var amountText by remember(draft.amountRupees) {
        mutableStateOf(if (draft.amountRupees > 0L) draft.amountRupees.toString() else "")
    }
    var note by remember(draft.note) { mutableStateOf(draft.note) }
    var warning by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Scrollable form body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Title bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PayMeshBackButton(onClick = onBackClick, testTag = "pay_phone_back")
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Pay a phone number",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp
                    )
                )
            }

            // Required Heading & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(horizontal = 4.dp)) {
                androidx.compose.material3.TextButton(onClick = onEnterUpi) {
                    Text("Enter UPI ID instead", color = AmberPeach)
                }
                Text(
                    text = "Use the mobile number registered for UPI. Check the name with your bank.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        lineHeight = 20.sp
                    )
                )
            }

            // Choose from contacts button
            Surface(
                onClick = onChooseFromContacts,
                shape = RoundedCornerShape(18.dp),
                color = BronzeBadgeBg,
                border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("choose_from_contacts_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Contacts, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Choose from contacts",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = AmberPeach,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.5.sp
                        )
                    )
                }
            }

            // Recipient mobile number (+91)
            OutlinedTextField(
                value = phone,
                onValueChange = { raw ->
                    val normalized = com.mousammohan.paymesh.domain.Rails.normaliseIndianMobile(raw)
                    val next = normalized ?: raw.take(32)
                    if (phone == draft.payeePhone && next != phone) name = ""
                    val complete = normalized != null && phone.length < 10 && raw.length == 10 && raw.all { it.isDigit() }
                    phone = next
                    if (complete) amountFocus.requestFocus()
                    warning = null
                },
                label = { Text("Recipient mobile number") },
                prefix = {
                    Text(
                        "+91 ",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            color = AmberPeach
                        )
                    )
                },
                placeholder = { Text("10 digits", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("phone_number_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = AmberPeach,
                    unfocusedBorderColor = HairlineBorderStrong,
                    focusedLabelColor = AmberPeach,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = AmberPeach
                )
            )

            // Recipient name (optional)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Recipient name (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("recipient_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = AmberPeach,
                    unfocusedBorderColor = HairlineBorder,
                    focusedLabelColor = AmberPeach,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = AmberPeach
                )
            )

            // Amount card with FlowRow chips (zero overflow)
            DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { raw ->
                            if (raw.length > 6 || raw.any { it !in '0'..'9' }) {
                                amountText = ""
                                warning = "Enter whole rupees using digits only."
                                return@OutlinedTextField
                            }
                            amountText = raw
                            warning = null
                        },
                        label = { Text("Amount in whole rupees") },
                        prefix = {
                            Text(
                                "₹ ",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = PlusJakartaSans,
                                    color = AmberPeach
                                )
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().focusRequester(amountFocus).testTag("phone_amount_input"),
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardSurfaceInset,
                            unfocusedContainerColor = CardSurfaceInset,
                            focusedBorderColor = AmberPeach,
                            unfocusedBorderColor = HairlineBorder,
                            focusedLabelColor = AmberPeach,
                            unfocusedLabelColor = TextMuted,
                            cursorColor = AmberPeach
                        )
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(50L, 100L, 200L, 500L, 1000L).forEach { chip ->
                            val selected = amountText == chip.toString()
                            Surface(
                                onClick = {
                                    amountText = chip.toString()
                                    warning = null
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) AmberPeach else CardSurfaceInset,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) AmberPeach else HairlineBorderStrong
                                ),
                                modifier = Modifier.testTag("phone_chip_$chip")
                            ) {
                                Text(
                                    text = "₹$chip",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (selected) TextOnAmber else TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Note (optional)
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("phone_note_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = AmberPeach,
                    unfocusedBorderColor = HairlineBorder,
                    focusedLabelColor = AmberPeach,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = AmberPeach
                )
            )

            // Warning ONLY if needed
            if (warning != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ErrorBg,
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(19.dp))
                        Text(warning!!, style = MaterialTheme.typography.bodySmall.copy(color = ErrorCoral))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        val demoAmount = amountText.toLongOrNull() ?: 0L
        val demoPhone = com.mousammohan.paymesh.domain.Rails.normaliseIndianMobile(phone)
        if (demoPhone != null && demoAmount in 1L..offlineLimitRupees) {
            if (preview) CallPreviewDialog(demoPhone, demoAmount) { preview = false }
            androidx.compose.material3.TextButton(onClick = { preview = true }) {
                Text("Preview call flow · No payment", color = AmberPeach)
            }
        }
        // Sticky Continue button above keyboard / nav bar
        Surface(
            color = ObsidianBg.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                PayMeshCapsuleButton(
                    label = "Continue",
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        when {
                            com.mousammohan.paymesh.domain.Rails.normaliseIndianMobile(phone) == null -> warning = "Enter a valid 10-digit +91 mobile number."
                            amt <= 0L -> warning = "Enter an amount in whole rupees."
                            amt > offlineLimitRupees -> warning = "Amount exceeds your ₹$offlineLimitRupees offline limit."

                            else -> onContinue(
                                PendingPaymentDraft(
                                    payeeName = name.trim().ifEmpty { "+91 $phone" },
                                    payeePhone = phone,
                                    payeeUpi = "",
                                    amountRupees = amt,
                                    note = note.trim(),
                                    source = if (phone == draft.payeePhone) draft.source else PaySource.PHONE,
                                    origin = if (phone == draft.payeePhone) draft.origin else com.mousammohan.paymesh.domain.PaymentSource.MANUAL
                                )
                            )
                        }
                    },
                    modifier = Modifier.widthIn(max = 560.dp),
                    testTag = "phone_continue_button"
                )
            }
        }
    }
}

/** Screen 19: Contact Selection */
@Composable
fun ContactSelectionScreen(
    contacts: List<ContactEntity>,
    onContactSelected: (ContactEntity) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(contacts, query) {
        if (query.isBlank()) contacts
        else contacts.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.phone.contains(query, ignoreCase = true) ||
                it.upiId.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PayMeshBackButton(onClick = onBackClick, testTag = "contact_picker_back")
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Choose contact",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp
                        )
                    )
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search name or phone", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AmberPeach) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("contact_picker_search"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedBorderColor = AmberPeach,
                        unfocusedBorderColor = HairlineBorder,
                        cursorColor = AmberPeach
                    )
                )

                Text(if (filtered.size > 60) "First 60 · Search for more" else "Contacts", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(contacts.filter { it.isFavorite }) { c ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onContactSelected(c) }
                                .padding(vertical = 6.dp)
                        ) {
                            MonogramAvatar(initials = c.initials, size = 48.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(c.name.substringBefore(" "), style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filtered.take(60).forEach { contact ->
                            Surface(
                                onClick = { onContactSelected(contact) },
                                shape = RoundedCornerShape(16.dp),
                                color = CardSurfaceInset,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth().testTag("pick_contact_${contact.initials}")
                            ) {
                                Row(modifier = Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                    MonogramAvatar(initials = contact.initials, size = 42.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(contact.name, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "${contact.phone}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, fontSize = 11.sp),
                                            color = TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
