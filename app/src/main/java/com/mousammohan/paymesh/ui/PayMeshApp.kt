package com.mousammohan.paymesh.ui

import androidx.compose.animation.togetherWith
import android.Manifest
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowOutward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Error
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mousammohan.paymesh.BuildConfig
import com.mousammohan.paymesh.contacts.ContactEntry
import com.mousammohan.paymesh.contacts.ContactsRepository
import com.mousammohan.paymesh.data.Accent
import com.mousammohan.paymesh.data.AppSettings
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.data.ThemeMode
import com.mousammohan.paymesh.domain.HandoffChannel
import com.mousammohan.paymesh.domain.IvrCallString
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentSource
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.domain.QrParseResult
import com.mousammohan.paymesh.domain.Rails
import com.mousammohan.paymesh.domain.UpiQrParser
import com.mousammohan.paymesh.domain.UpiQrPayment
import com.mousammohan.paymesh.services.GuideOverlayService
import com.mousammohan.paymesh.sms.SmsIngestion
import com.mousammohan.paymesh.telephony.CallPhase
import com.mousammohan.paymesh.telephony.CallStateWatcher
import com.mousammohan.paymesh.telephony.Dialer
import com.mousammohan.paymesh.telephony.SimInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

internal enum class Screen {
    INSIGHTS, ALERTS, BANK, HELP,
    ONBOARDING, SETUP, TEST_ROUTES, HOME, SCAN, PAY_QR, PAY_CONTACT,
    QUEUE, HISTORY, SETTINGS, PRIVACY, DETAIL, WAITING,
}

private val BANKS = listOf(
    "State Bank of India", "HDFC Bank", "ICICI Bank", "Axis Bank", "Punjab National Bank",
    "Bank of Baroda", "Canara Bank", "Union Bank of India", "Kotak Mahindra Bank",
    "IndusInd Bank", "Yes Bank", "IDFC First Bank", "Federal Bank", "Indian Bank",
    "Bank of India", "Central Bank of India", "UCO Bank", "Bank of Maharashtra",
    "Punjab & Sind Bank", "Indian Overseas Bank", "Other",
)

@Composable
fun PayMeshApp(openIntentId: String?, shared: String?, consumeNotification: () -> Unit, dismissShare: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { PayMeshRepository(context.applicationContext) }
    var initial by remember { mutableStateOf<AppSettings?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var storageFailed by remember { mutableStateOf(false) }

    // Read the store before starting either collector. A failed read must not
    // launch a second failing coroutine or overwrite encrypted payment data.
    LaunchedEffect(retry) {
        storageFailed = false
        try {
            repo.reconcileStalePending()
            val current = repo.currentSettings()
            if (current.installCountOptIn) repo.updateSettings { it.copy(launchCount = it.launchCount + 1) }
            initial = current
        } catch (e: IOException) {
            android.util.Log.e("PayMesh", "Local storage unavailable during startup")
            storageFailed = true
        }
    }

    val loaded = initial
    if (loaded == null) {
        PayMeshTheme(AppSettings()) {
            androidx.compose.material3.Surface(Modifier.fillMaxSize()) {
                Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center) {
                    Text("PayMesh", style = MaterialTheme.typography.headlineMedium)
                    if (storageFailed) {
                        Text("Cannot open local payment data. Check free space and try again. " +
                            "Do not clear app data or repeat a payment without checking your bank.")
                        Button(onClick = { retry++ }) { Text("Try again") }
                    }
                }
            }
        }
    } else {
        PayMeshContent(repo, loaded, openIntentId, shared, consumeNotification, dismissShare)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PayMeshContent(repo: PayMeshRepository, initial: AppSettings, openIntentId: String?, shared: String?, consumeNotification: () -> Unit, dismissShare: () -> Unit) {
    val context = LocalContext.current
    val scope = storageScope()
    var readError by remember { mutableStateOf(false) }
    val settings by remember { repo.settings.catch { readError = true } }.collectAsStateWithLifecycle(initialValue = initial)
    val intents by remember { repo.intents.catch { readError = true } }.collectAsStateWithLifecycle(initialValue = emptyList())
    if (readError) {
        Surface(Modifier.fillMaxSize()) { Text("Cannot read local data. Restart PayMesh. Your records have been preserved.", Modifier.padding(32.dp)) }
        return
    }
    LaunchedEffect(intents) {
        if (intents.none { it.isPending }) {
            GuideOverlayService.stop(context)
            return@LaunchedEffect
        }
        while (true) {
            delay(15000)
            try { repo.reconcileStalePending() } catch (_: IOException) { readError = true; break }
        }
    }
    var screen by remember {
        mutableStateOf(when {
            openIntentId != null -> Screen.DETAIL
            !initial.onboardingDone -> Screen.ONBOARDING
            !initial.disclaimerAccepted && !initial.setupSkipped -> Screen.SETUP
            else -> Screen.HOME
        })
    }
    var selectedId by remember { mutableStateOf<String?>(openIntentId) }
    var qrPayment by remember { mutableStateOf<UpiQrPayment?>(null) }
    var qrSource by remember { mutableStateOf(PaymentSource.QR_CAMERA) }
    var message by remember { mutableStateOf<String?>(null) }

    var paste by remember { mutableStateOf<String?>(null) }
    var starting by remember { mutableStateOf(false) }

    var proposal by remember { mutableStateOf<Pair<PaymentIntent, String?>?>(null) }
    fun startPayment(intent: PaymentIntent, shortcut: String? = null) {
        if (!starting && proposal == null) proposal = intent to shortcut
    }

    fun submit(offer: Pair<PaymentIntent, String?>) {
        if (starting) return
        starting = true
        proposal = null
        scope.launch {
            try {
                repo.reconcileStalePending()
                val row = repo.begin(offer.first)
                if (row == null) {
                    message = "Check the payment details or resolve the existing payment in Queue."
                    return@launch
                }
                val ussd = row.channel == HandoffChannel.USSD_99
                val steps = if (ussd) Rails.ussdGuideSteps(row.payee, row.amount)
                    else Rails.ivrGuideSteps(row.payee, row.amount)
                if (settings.overlayGuideEnabled) {
                    GuideOverlayService.start(context, listOf(settings.bankName, if (settings.primarySimSlot>=0) "SIM ${settings.primarySimSlot+1}" else "", "Auto-fill on").filter{it.isNotBlank()}.joinToString("  ·  "),
                        steps.joinToString("\n") { "• $it" }, row.id, settings.lowerCallVolume,
                        row.amount.display(), row.payeeName.ifBlank { row.payee })
                }
                val opened = if (ussd) Dialer.dialUssd(context, offer.second ?: settings.ussdCode)
                    else Dialer.dialIvr(context, offer.second ?: settings.ivrNumber)
                repo.handoff(row.id, opened, BuildConfig.AUTO_SMS)
                if (!opened) {
                    GuideOverlayService.stop(context)
                    message = "Dialler unavailable. Review the record before trying again."
                }
                selectedId = row.id
                screen = Screen.WAITING
            } catch (_: IOException) {
                GuideOverlayService.stop(context)
                message = "Could not save the payment state. Check your bank before trying again."
            } finally {
                starting = false
            }
        }
    }


    LaunchedEffect(openIntentId) {
        if (openIntentId != null) {
            selectedId = openIntentId
            screen = Screen.DETAIL
            consumeNotification()
        }
    }
    PayMeshTheme(settings) {
        val current = screen
        proposal?.let { offer ->
            PaymentReview(offer.first, settings, { proposal = null }, { submit(offer) })
        }
        if (starting) androidx.compose.ui.window.Dialog(onDismissRequest = {},
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(Modifier.size(44.dp))
                    Spacer(Modifier.height(20.dp))
                    Text("Dialing bank service…", style = MaterialTheme.typography.headlineMedium)
                    Text("PayMesh is filling the details for you.\nCheck the name your bank shows, then enter PIN only in the bank prompt.",
                        textAlign = TextAlign.Center)
                }
            }
        }
        androidx.activity.compose.BackHandler(current !in listOf(Screen.HOME, Screen.ONBOARDING)) {
            GuideOverlayService.stop(context)
            screen = Screen.HOME
        }
        LaunchedEffect(shared) {
            if (shared != null) {
                GuideOverlayService.stop(context)
                paste = null
            }
        }
        (shared ?: paste)?.let { text ->
            ReviewDialog(text, intents, repo, if (shared == null) selectedId else null,
                close = { paste = null; dismissShare() },
                matched = { id ->
                    selectedId = id
                    screen = Screen.DETAIL
                    paste = null
                    dismissShare()
                })
        }
        val showNav = current in listOf(Screen.HOME, Screen.INSIGHTS, Screen.HISTORY, Screen.SETTINGS)
        Scaffold(
            modifier = Modifier.ambient(),
            contentColor = MaterialTheme.colorScheme.onBackground,
            containerColor = Color.Transparent,
            topBar = {
                if (current !in listOf(Screen.ONBOARDING, Screen.SCAN, Screen.HOME)) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent),
                        title = { Text(titleFor(current), fontWeight = FontWeight.SemiBold) },
                        navigationIcon = {
                            if (!showNav) {
                                IconButton(onClick = { screen = Screen.HOME }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                    )
                }
            },
            bottomBar = {
                if (showNav) AmberNavigation(current) { screen = it }
            },
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (current) {
                    Screen.ONBOARDING -> OnboardingScreen {
                        scope.launch { repo.updateSettings { it.copy(onboardingDone = true) } }
                        screen = if (settings.disclaimerAccepted) Screen.HOME else Screen.SETUP
                    }
                    Screen.SETUP -> SetupScreen(settings, repo,
                        onDone = { screen = Screen.TEST_ROUTES },
                        onSkip = {
                            scope.launch { repo.updateSettings { it.copy(setupSkipped = true, onboardingDone = true) } }
                            screen = Screen.HOME
                        })
                    Screen.TEST_ROUTES -> TestRoutesScreen(settings, repo) { screen = Screen.HOME }
                    Screen.HOME -> Dashboard(settings, intents,
                        navigate = { screen = it },
                        open = { selectedId = it; screen = Screen.DETAIL },
                        enterId = {
                            qrPayment = UpiQrPayment(it)
                            qrSource = PaymentSource.MANUAL
                            screen = Screen.PAY_QR
                        })
                    Screen.INSIGHTS -> Insights(intents)
                    Screen.HELP -> Help()
                    Screen.BANK -> BankGuide(settings)
                    Screen.ALERTS -> Updates(intents) {
                        selectedId = it.id
                        screen = if (it.isPending) Screen.WAITING else Screen.DETAIL
                    }
                    Screen.SCAN -> ScannerScreen(
                        onScanned = { raw, source ->
                            when (val result = UpiQrParser.parse(raw)) {
                                is QrParseResult.Ok -> {
                                    qrPayment = result.payment
                                    qrSource = source
                                    screen = Screen.PAY_QR
                                }
                                is QrParseResult.Error ->
                                    message = "That QR code is not a usable UPI payment code (${result.reason.name.lowercase().replace('_', ' ')})."
                            }
                        },
                        onBack = { screen = Screen.HOME },
                    )
                    Screen.PAY_QR -> qrPayment?.let { payment ->
                        PayQrScreen(payment, settings,
                            onVoice = { screen = Screen.PAY_CONTACT },
                            onPay = { amount, note ->
                                startPayment(PaymentIntent(
                                    payee = payment.vpa, payeeName = payment.payeeName,
                                    amount = amount, note = note,
                                    channel = HandoffChannel.USSD_99, source = qrSource,
                                    qrReference = payment.transactionRef, merchantCode = payment.merchantCode,
                                ), Rails.prefilledUpiShortcut(payment.vpa, amount))
                            },
                            onBack = { screen = Screen.HOME })
                    } ?: run { screen = Screen.HOME }
                    Screen.PAY_CONTACT -> PayContactScreen(settings,
                        onPay = { mobile, name, amount, note, channel, shortcut ->
                            startPayment(PaymentIntent(
                                payee = mobile, payeeName = name, amount = amount, note = note,
                                channel = channel, source = PaymentSource.CONTACT,
                            ), shortcut)
                        },
                        onBack = { screen = Screen.HOME })
                    Screen.QUEUE -> QueueScreen(intents.filter { it.isPending || it.status == PaymentStatus.NEEDS_REVIEW },
                        onOpen = { selectedId = it; screen = Screen.WAITING },
                        onDetail = { selectedId = it; screen = Screen.DETAIL })
                    Screen.HISTORY -> HistoryScreen(intents,
                        onDetail = { selectedId = it; screen = Screen.DETAIL })
                    Screen.SETTINGS -> SettingsScreen(settings = settings, repo = repo, onHelp = { screen = Screen.HELP },
                        onTutorial = { screen = Screen.ONBOARDING },
                        onPrivacy = { screen = Screen.PRIVACY },
                        onSetup = { screen = Screen.SETUP },
                        onTest = { screen = Screen.TEST_ROUTES },
                        onReset = { screen = Screen.ONBOARDING })
                    Screen.PRIVACY -> PrivacyScreen()
                    Screen.DETAIL -> intents.firstOrNull { it.id == selectedId }?.let { intent ->
                        DetailScreen(intent, repo, onDeleted = { screen = Screen.HISTORY })
                    } ?: Text("Record not found", Modifier.padding(20.dp))
                    Screen.WAITING -> intents.firstOrNull { it.id == selectedId }?.let { intent ->
                        WaitingScreen(intent, settings, repo, onPaste = { paste = it },
                            onDone = { screen = Screen.HOME },
                            onDetail = { screen = Screen.DETAIL })
                    } ?: Text("Payment not found", Modifier.padding(20.dp))
                }
            }
        }
        message?.let { text ->
            AlertDialog(
                onDismissRequest = { message = null },
                title = { Text("PayMesh") }, text = { Text(text) },
                confirmButton = { TextButton(onClick = { message = null }) { Text("OK") } },
            )
        }
    }
}

private fun titleFor(screen: Screen): String = when (screen) {
    Screen.INSIGHTS -> "Insights"
    Screen.HELP -> "Help & support"
    Screen.BANK -> "Bank services"
    Screen.ALERTS -> "Notifications"
    Screen.HOME -> "PayMesh"
    Screen.SETUP -> "Set up PayMesh"
    Screen.TEST_ROUTES -> "Set up payments"
    Screen.PAY_QR -> "Pay by QR"
    Screen.PAY_CONTACT -> "Pay a phone number"
    Screen.QUEUE -> "Offline queue"
    Screen.HISTORY -> "Activity"
    Screen.SETTINGS -> "Profile"
    Screen.PRIVACY -> "Privacy"
    Screen.DETAIL -> "Payment detail"
    Screen.WAITING -> "Payment status"
    else -> "PayMesh"
}

@Composable
internal fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) { content() }
}

@Composable
internal fun InfoCard(title: String, body: String, icon: ImageVector = Icons.Outlined.Info) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SetupScreen(
    settings: AppSettings, repo: PayMeshRepository, onDone: () -> Unit, onSkip: () -> Unit,
) {
    val context = LocalContext.current
    val scope = storageScope()
    var bank by remember(settings.bankName) { mutableStateOf(if (settings.bankName.isBlank() || settings.bankName in BANKS) settings.bankName else "Other") }
    var customBank by remember { mutableStateOf(if (bank == "Other") settings.bankName else "") }
    var accepted by remember { mutableStateOf(settings.disclaimerAccepted) }
    var showDisclaimer by remember { mutableStateOf(false) }
    var sims by remember { mutableStateOf(SimInfo.activeSims(context)) }
    var primarySlot by remember(settings.primarySimSlot) { mutableIntStateOf(settings.primarySimSlot) }
    var secondarySlot by remember(settings.secondarySimSlot) { mutableIntStateOf(settings.secondarySimSlot) }
    var dualSim by remember { mutableStateOf(settings.dualSimEnabled) }

    val phonePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { sims = SimInfo.activeSims(context) }

    ScreenColumn {
        Text("Set up", style = MaterialTheme.typography.headlineMedium)
        Text("Choose the bank and SIM you use for UPI.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("PayMesh needs this only to warn you before dialling, for example when *99# " +
            "cannot work on Jio or a call would leave on the wrong SIM.")
        var search by remember { mutableStateOf("") }
        OutlinedTextField(search, { search = it }, label = { Text("Find your bank") }, singleLine = true)
        Text("Android chooses the calling SIM. Check the registered SIM in the dialler. Saved slots are reminders only.")
        if (sims.none { it.slot == primarySlot }) Text("No active primary SIM selected. Check before calling.")
        LazyColumn(Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(BANKS.filter { it == "Other" || it.contains(search, true) }) { name ->
                FilterChip(selected = bank == name, onClick = { bank = name }, label = { Text(name) })
            }
        }
        if (bank == "Other") {
            OutlinedTextField(customBank, { customBank = it }, label = { Text("Bank name") },
                modifier = Modifier.fillMaxWidth())
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.SimCard, contentDescription = null)
            Text("  Primary SIM (bank-registered)", style = MaterialTheme.typography.titleMedium)
        }
        if (sims.isEmpty()) {
            OutlinedButton(onClick = { phonePermission.launch(Manifest.permission.READ_PHONE_STATE) }) {
                Text("Allow phone permission to list SIMs")
            }
            Text("Without it, PayMesh cannot check your carrier or default voice SIM.")
        } else {
            sims.forEach { sim ->
                FilterChip(
                    selected = primarySlot == sim.slot,
                    onClick = { primarySlot = sim.slot },
                    label = { Text(sim.label + if (sim.isDefaultVoice) " · default voice" else "") },
                )
                if (sim.isJio) Text("Jio SIM: PayMesh will use the phone-number route automatically.",
                    color = MaterialTheme.colorScheme.error)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(dualSim, { dualSim = it })
                Text("  I use two SIMs")
            }
            if (dualSim) {
                Text("Secondary SIM", style = MaterialTheme.typography.titleMedium)
                sims.forEach { sim ->
                    FilterChip(selected = secondarySlot == sim.slot,
                        onClick = { secondarySlot = sim.slot }, label = { Text(sim.label) })
                }
            }
        }
        OutlinedButton(onClick = { showDisclaimer = !showDisclaimer }, modifier = Modifier.fillMaxWidth()) {
            Text(if (showDisclaimer) "Hide disclaimer" else "Read disclaimer")
        }
        if (showDisclaimer) {
            Text("PayMesh is a guide into existing bank payment routes (*99# USSD and UPI 123PAY). " +
                "It does not hold money, process payments, or read your UPI PIN. Payments are made " +
                "between you, your telecom operator, your bank and NPCI. Availability, limits and " +
                "charges depend on your bank and operator. " + Rails.CHARGES_NOTE +
                " History on this phone is your personal record, not a bank receipt. If an outcome " +
                "is unclear, check with your bank before paying again. PayMesh is not affiliated " +
                "with NPCI, UPI, RBI, any bank or any telecom operator.")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(accepted, { accepted = it })
            Text("I understand and accept")
        }
        Button(
            onClick = {
                scope.launch {
                    repo.updateSettings {
                        it.copy(
                            bankName = if (bank == "Other") customBank.trim() else bank,
                            primarySimSlot = primarySlot, secondarySimSlot = secondarySlot,
                            dualSimEnabled = dualSim, disclaimerAccepted = true,
                            onboardingDone = true, setupSkipped = false,
                        )
                    }
                    onDone()
                }
            },
            enabled = accepted && bank.isNotBlank() && (bank != "Other" || customBank.isNotBlank()),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Continue") }
        TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) { Text("Skip for now") }
    }
}

@Composable
private fun TestRoutesScreen(settings: AppSettings, repo: PayMeshRepository, onDone: () -> Unit) {
    val context = LocalContext.current
    val scope = storageScope()
    var ussd by remember(settings.ussdTested) { mutableStateOf(settings.ussdTested) }
    var ivr by remember(settings.ivrTested) { mutableStateOf(settings.ivrTested) }
    var popup by remember { mutableStateOf<String?>(null) } // "ussd" | "ivr"
    var dialing by remember { mutableStateOf(false) }
    var unavailable by remember { mutableStateOf(false) }

    ScreenColumn {
        Text("Set up payments", style = MaterialTheme.typography.headlineMedium)
        Text("Choose a method to set up on your bank-linked SIM.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (unavailable) Text("Could not open the bank service. Check your phone app and SIM.",
            color = MaterialTheme.colorScheme.error)
        SetupMethodRow("Scan and pay", if (ussd) "Ready ✓" else "For QR payments") {
            popup = "ussd"; dialing = false
        }
        SetupMethodRow("Pay a contact", if (ivr) "Ready ✓" else "For phone numbers") {
            popup = "ivr"; dialing = false
        }
        Text("You can set up one or both. Nothing is paid during setup.",
            style = MaterialTheme.typography.bodySmall)
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)) {
            Text("Continue")
        }
    }

    popup?.let { kind ->
        val isUssd = kind == "ussd"
        AlertDialog(
            onDismissRequest = { popup = null },
            title = { Text(if (isUssd) "Set up scan and pay" else "Set up contact payments") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!dialing) {
                        Text(if (isUssd)
                            "PayMesh will connect to your bank using your phone's default calling SIM. Make sure it is the SIM linked to your bank."
                        else
                            "PayMesh will connect to your bank using your phone's default calling SIM. Make sure it is the SIM linked to your bank.")
                        Text("Enter your UPI PIN only in your bank's own prompt. PayMesh never sees it.",
                            style = MaterialTheme.typography.bodySmall)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(Modifier.size(22.dp))
                            Text("Connecting to your bank…")
                        }
                        Text("Your bank's menu may take a few seconds to appear. " +
                            "Follow the bank setup instructions, then return here. " +
                            "If you see system error, tap It isn't working — PayMesh will guide you to the other route.")
                    }
                }
            },
            confirmButton = {
                if (!dialing) {
                    Button(onClick = {
                        val opened = if (isUssd) Dialer.dialUssd(context, settings.ussdCode)
                            else Dialer.dialIvr(context, settings.ivrNumber)
                        unavailable = !opened
                        dialing = opened
                    }) { Text("Start setup call") }
                } else {
                    Button(onClick = {
                        if (isUssd) { ussd = true; scope.launch { repo.updateSettings { it.copy(ussdTested = true) } } }
                        else { ivr = true; scope.launch { repo.updateSettings { it.copy(ivrTested = true) } } }
                        popup = null
                    }) { Text("It's already set up") }
                }
            },
            dismissButton = {
                if (!dialing) TextButton(onClick = { popup = null }) { Text("Cancel") }
                else TextButton(onClick = {
                    if (isUssd) { ussd = false; scope.launch { repo.updateSettings { it.copy(ussdTested = false) } } }
                    else { ivr = false; scope.launch { repo.updateSettings { it.copy(ivrTested = false) } } }
                    popup = null
                }) { Text("It isn't working") }
            },
        )
    }
}

@Composable
private fun SetupMethodRow(title: String, sub: String, click: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
        .clickable { click() }.padding(18.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
        }
        Text("›", style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun PaymentRow(intent: PaymentIntent, onClick: () -> Unit) {
    val name = intent.payeeName.ifBlank { intent.payee }
    val confirmedRow = intent.displayStatus == PaymentStatus.CONFIRMED
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .semantics { contentDescription = "$name, ${intent.amount.display()}, ${statusLabel(intent.displayStatus)}" }
            .padding(horizontal = 16.dp, vertical = 14.dp).heightIn(min = 68.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(46.dp).clip(CircleShape)
            .background(if (confirmedRow) Color(0xFF55B889) else Color(0xFFF7944A)),
            contentAlignment = Alignment.Center) {
            Text(name.trim().firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = Color.White)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, style = MaterialTheme.typography.titleMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(
                    when (intent.displayStatus) {
                        PaymentStatus.CONFIRMED -> Icons.Outlined.CheckCircle
                        PaymentStatus.FAILED, PaymentStatus.CANCELLED -> Icons.Outlined.Error
                        else -> Icons.Outlined.Schedule
                    },
                    contentDescription = null, tint = statusColour(intent.displayStatus),
                    modifier = Modifier.size(16.dp),
                )
                Text("${statusLabel(intent.displayStatus)}\n${formatDate(intent.createdAtMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(intent.amount.display(), style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (confirmedRow) statusColour(intent.displayStatus)
                else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun PayQrScreen(
    payment: UpiQrPayment, settings: AppSettings, onVoice: () -> Unit,
    onPay: (Money, String) -> Unit, onBack: () -> Unit,
) {
    val context = LocalContext.current
    var amountText by remember(payment) {
        mutableStateOf(payment.amount?.let {
            if (it.isWholeRupees) it.rupees.toString()
            else "${it.rupees}.${it.remainderPaise.toString().padStart(2, '0')}"
        }.orEmpty())
    }
    var note by remember(payment) { mutableStateOf(payment.note) }
    val amount = Money.parse(amountText)
    val check = Rails.checkAmount(amount, HandoffChannel.USSD_99)
    val sims = remember { SimInfo.activeSims(context) }
    val warnings = SimInfo.warnings(sims, settings.primarySimSlot, ussd = true)
    ScreenColumn {
        Text(payment.payeeName.ifBlank { "Pay a UPI ID" }, style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onVoice) { Text("Not working? Pay a phone number instead") }
        if (payment.transactionRef.isNotBlank()) Text("Merchant reference · ${payment.transactionRef}")
        Text("Check the full UPI ID below and the name " +
            "the bank shows before entering your PIN. A tampered sticker QR can point to a fraudster.",
            style = MaterialTheme.typography.bodySmall)
        if (payment.fixedAmount) {
            InfoCard("Bill QR", "This is a per-bill QR with a fixed amount. It may expire; " +
                "if the bank rejects it, ask the merchant for a fresh code.", Icons.Outlined.Warning)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(payment.vpa, Modifier.weight(1f))
            IconButton(onClick = { Dialer.copyText(context, "UPI ID", payment.vpa) }) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy UPI ID")
            }
        }
        OutlinedTextField(amountText, { amountText = it }, label = { Text("Amount in rupees") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            enabled = !payment.fixedAmount,
            modifier = Modifier.fillMaxWidth())
        if (check is Rails.AmountCheck.Error && amountText.isNotBlank()) {
            Text(check.message, color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth())
        warnings.forEach { InfoCard("Before you dial", it, Icons.Outlined.Warning) }
        if (amount != null) {
            InfoCard("What happens next",
                Rails.ussdGuideSteps(payment.vpa, amount).joinToString("\n") { "• $it" })
        }
        Text(Rails.CHARGES_NOTE, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { if (amount != null) onPay(amount, note.trim()) },
            enabled = check is Rails.AmountCheck.Ok, modifier = Modifier.fillMaxWidth()) {
            Text("Continue")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}

@Composable
private fun PayContactScreen(
    settings: AppSettings,
    onPay: (String, String, Money, String, HandoffChannel, String?) -> Unit, onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = storageScope()
    var mobile by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showContacts by remember { mutableStateOf(false) }
    var contacts by remember { mutableStateOf<List<ContactEntry>>(emptyList()) }
    var contactsError by remember { mutableStateOf<String?>(null) }

    val contactsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scope.launch { contacts = ContactsRepository.load(context); showContacts = true }
        } else {
            contactsError = "Contacts permission denied. Type or paste the number instead."
        }
    }

    val normalised = Rails.normaliseIndianMobile(mobile)
    val amount = Money.parse(amountText)
    val sims = remember { SimInfo.activeSims(context) }
    val jio = sims.any { it.isJio && (it.slot == settings.primarySimSlot || it.isDefaultVoice) }
    var ussd by remember { mutableStateOf(false) }
    var useShortcut by remember { mutableStateOf(false) }
    var prefix by remember { mutableStateOf("") }
    val route = if (ussd) HandoffChannel.USSD_99 else HandoffChannel.IVR_123PAY
    val check = Rails.checkAmount(amount, route)
    val shortcut = if (normalised != null && amount != null) {
        if (ussd) (if (useShortcut) Rails.mobileShortcut(prefix, normalised, amount)
            else Rails.prefilledMobileShortcut(normalised, amount))
        else IvrCallString.build(settings.ivrNumber, normalised, amount)
    } else null
    val warnings = SimInfo.warnings(sims, settings.primarySimSlot, ussd)

    ScreenColumn {
        Text("Pay by phone number · +91", style = MaterialTheme.typography.titleLarge)
        Text("Enter the number and amount. PayMesh connects to your bank and fills the rest.")
        OutlinedButton(onClick = {
            if (ContactsRepository.hasPermission(context)) {
                scope.launch { contacts = ContactsRepository.load(context); showContacts = true }
            } else {
                contactsPermission.launch(Manifest.permission.READ_CONTACTS)
            }
        }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Contacts, contentDescription = null); Text("  Choose from contacts")
        }
        contactsError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(mobile, { mobile = it }, label = { Text("Recipient mobile number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth())
        if (mobile.isNotBlank() && normalised == null) {
            Text("Enter a valid 10-digit Indian mobile number", color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(name, { name = it }, label = { Text("Recipient name (optional)") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(amountText, { amountText = it }, label = { Text("Amount in whole rupees") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth())
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(50, 100, 200, 500, 1000).forEach { value ->
                AssistChip(onClick = { amountText = value.toString() }, label = { Text("₹$value") })
            }
        }
        if (check is Rails.AmountCheck.Error && amountText.isNotBlank()) {
            Text(check.message, color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth())
        warnings.forEach { InfoCard("Before you call", it, Icons.Outlined.Warning) }
        if (ussd) {
            ToggleRow("Bank supports phone and amount shortcut", useShortcut) { useShortcut = it }
            if (useShortcut) {
                Text("Enter only the Send Money prefix your bank gave you, starting with *99*1. " +
                    "It must accept mobile then whole rupees. Never enter a PIN. Turn off to use the menu.")
                OutlinedTextField(prefix, { prefix = it.take(12) }, label = { Text("Bank prefix without #") })
                Text(shortcut?.let { "Review before dialling: $it" } ?: "Check the prefix, mobile and amount.")
            }
        }
        if (normalised != null && amount != null) {
            val steps = if (ussd) Rails.ussdGuideSteps(normalised, amount) else Rails.ivrGuideSteps(normalised, amount)
            InfoCard("What happens next",
                steps.joinToString("\n") { "• $it" })
        }
        Text(if (ussd) Rails.CHARGES_NOTE else Rails.IVR_VERIFY_NOTE, style = MaterialTheme.typography.bodySmall)
        Button(
            onClick = { if (normalised != null && amount != null)
                onPay(normalised, name.trim(), amount, note.trim(), route, shortcut) },
            enabled = normalised != null && check is Rails.AmountCheck.Ok && (!ussd || !useShortcut || shortcut != null),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Continue") }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }

    if (showContacts) {
        ContactPickerDialog(contacts, onPick = { entry ->
            mobile = entry.mobile; name = entry.name; showContacts = false
        }, onClose = { showContacts = false })
    }
}

@Composable
private fun ContactPickerDialog(
    contacts: List<ContactEntry>, onPick: (ContactEntry) -> Unit, onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered = contacts.filter {
        query.isBlank() || it.name.contains(query, true) || it.mobile.contains(query)
    }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Choose contact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(query, { query = it }, label = { Text("Search") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth())
        if (filtered.isEmpty()) Text("No contacts with a valid Indian mobile number found.")
                LazyColumn(Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filtered) { entry ->
                        Column(Modifier.fillMaxWidth().clickable { onPick(entry) }.padding(8.dp)) {
                            Text(entry.name, style = MaterialTheme.typography.titleMedium)
                            Text(entry.mobile, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Close") } },
    )
}

@Composable
private fun WaitingScreen(
    intent: PaymentIntent, settings: AppSettings, repo: PayMeshRepository,
    onPaste: (String) -> Unit, onDone: () -> Unit, onDetail: () -> Unit,
) {
    val context = LocalContext.current
    val scope = storageScope()
    var pasteText by remember { mutableStateOf("") }
    var showPaste by remember { mutableStateOf(false) }
    var secondsLeft by remember(intent.id) { mutableIntStateOf(630) }
    var smsGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) ==
            PackageManager.PERMISSION_GRANTED)
    }
    val smsPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { smsGranted = it }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(intent.id, intent.displayStatus) {
        if (!intent.isPending) {
            GuideOverlayService.stop(context)
            return@LaunchedEffect
        }
        val until = intent.updatedAtMillis + Rails.CONFIRMATION_WINDOW_MILLIS + Rails.CONFIRMATION_GRACE_MILLIS
        while (true) {
            secondsLeft = ((until - System.currentTimeMillis()).coerceAtLeast(0) / 1000).toInt()
            if (System.currentTimeMillis() > until) break
            delay(1000)
        }
        try { repo.reconcileStalePending() } catch (_: IOException) { return@LaunchedEffect }
    }

    // General call state cannot identify which bank session ended.
    var retry by remember { mutableStateOf(false) }
    var retryError by remember { mutableStateOf(false) }
    if (retry && intent.isPending) AlertDialog(onDismissRequest = { retry = false },
        title = { Text("Reopen the dialler?") },
        text = { Text("Check your bank first. Repeating a payment may debit you twice. This will not extend the message window.") },
        confirmButton = { TextButton(onClick = {
            retry = false
            retryError = !(if (intent.channel == HandoffChannel.USSD_99) Dialer.dialUssd(context, settings.ussdCode)
                else Dialer.dialIvr(context, settings.ivrNumber))
        }) { Text("Open dialler") } },
        dismissButton = { TextButton(onClick = { retry = false }) { Text("Back") } })
    val motion = LocalMotion.current
    ScreenColumn {
        androidx.compose.animation.AnimatedContent(
            targetState = intent.displayStatus,
            transitionSpec = {
                val duration = if (motion) 180 else 0
                androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(duration)) togetherWith
                    androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(duration))
            },
            label = "Payment status",
        ) { state ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when (state) {
                    PaymentStatus.MESSAGE_MATCHED, PaymentStatus.CONFIRMED -> {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null,
                            tint = statusColour(state))
                        Text(statusLabel(state), style = MaterialTheme.typography.headlineMedium)
                        Text("${intent.amount.display()} to ${intent.payeeName.ifBlank { intent.payee }}")
                        intent.confirmationExcerpt?.let { Text(it) }
                        Text("Verify in your bank app/statement before releasing goods. " +
                            "A fake SMS can copy bank wording.", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { GuideOverlayService.stop(context); Dialer.clearClipboard(context); onDone() },
                            modifier = Modifier.fillMaxWidth()) { Text("Done") }
                    }
                    PaymentStatus.FAILED, PaymentStatus.CANCELLED -> {
                        Icon(Icons.Outlined.Error, contentDescription = null, tint = statusColour(state))
                        Text(statusLabel(state), style = MaterialTheme.typography.headlineMedium)
                        Text(intent.failureReason ?: "Check with your bank before trying again.")
                        Button(onClick = { GuideOverlayService.stop(context); onDone() },
                            modifier = Modifier.fillMaxWidth()) { Text("Done") }
                    }
                    PaymentStatus.NEEDS_REVIEW, PaymentStatus.UNVERIFIED -> {
                        Icon(Icons.Outlined.Warning, contentDescription = null, tint = statusColour(state))
                        Text(statusLabel(state), style = MaterialTheme.typography.headlineMedium)
                        Text("PayMesh does not know whether this payment went through. " +
                            "Check your bank statement or SMS inbox before paying again.")
                        Button(onClick = { GuideOverlayService.stop(context); onDone() },
                            modifier = Modifier.fillMaxWidth()) { Text("Done") }
                    }
                    else -> {
                        Icon(Icons.Outlined.Schedule, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary)
                        Text("Waiting for your bank", style = MaterialTheme.typography.headlineMedium)
                        Text("${intent.amount.display()} to ${intent.payeeName.ifBlank { intent.payee }}")
                        Text("Finish the bank session, " +
                            "then wait for the bank SMS. A call ending is not a confirmation.")
                        Text("Confirmation window: ${secondsLeft / 60}:${(secondsLeft % 60).toString().padStart(2, '0')}")
                        InfoCard("Share your debit SMS", "Open Messages, select the bank SMS, then Share → PayMesh. " +
                            "Check the sender, amount and reference before recording a match.")
                        Button(onClick = {
                            val app = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
                            if (runCatching { context.startActivity(app) }.isFailure) showPaste = true
                        }, modifier = Modifier.fillMaxWidth()) { Text("Open Messages to share") }
                        TextButton(onClick = { showPaste = !showPaste }) { Text("Paste SMS instead") }
                        if (showPaste) {
                            OutlinedTextField(pasteText, { pasteText = it.take(4096) },
                                label = { Text("Paste bank confirmation SMS") }, modifier = Modifier.fillMaxWidth())
                            OutlinedButton(onClick = { onPaste(pasteText); pasteText = "" },
                                enabled = pasteText.isNotBlank()) { Text("Review pasted message") }
                        }
                        if (BuildConfig.AUTO_SMS && android.os.Build.VERSION.SDK_INT >= 33) {
                            TextButton(onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                                Text("Allow result notifications")
                            }
                        }
                        if (BuildConfig.AUTO_SMS && !smsGranted) {
                            InfoCard("SMS permission is off",
                                "PayMesh cannot hear the bank confirmation automatically. Allow SMS access, " +
                                    "or paste the bank message below when it arrives.", Icons.Outlined.Warning)
                            Button(onClick = { smsPermission.launch(Manifest.permission.RECEIVE_SMS) },
                                modifier = Modifier.fillMaxWidth()) { Text("Allow SMS access") }
                        }
                        run {
                            var fallbackUsed by remember(intent.id) { mutableStateOf(false) }
                            InfoCard("Didn't work?",
                                "First check no debit SMS arrived. If nothing was paid, " +
                                "PayMesh can try another way automatically. " +
                                "If your UPI PIN was rejected, do not guess it again — reset it in your bank app first.",
                                Icons.Outlined.Warning)
                            Button(onClick = {
                                fallbackUsed = true
                                if (intent.channel == HandoffChannel.USSD_99) {
                                    val ivr = IvrCallString.build(settings.ivrNumber, intent.payee, intent.amount)
                                    Dialer.dialIvr(context, ivr ?: settings.ivrNumber)
                                } else {
                                    Dialer.dialUssd(context, Rails.prefilledMobileShortcut(intent.payee, intent.amount) ?: "*99#")
                                }
                            }, enabled = !fallbackUsed, modifier = Modifier.fillMaxWidth()) {
                                Text(if (fallbackUsed) "Connecting… finish the bank session" else "Try another way")
                            }
                        }
                        OutlinedButton(onClick = { retry = true }, modifier = Modifier.fillMaxWidth()) { Text("Open dialler again") }
                        if (retryError) Text("Dialler unavailable. No new session opened.")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                scope.launch {
                                    repo.finish(intent.id) { it.copy(
                                        status = PaymentStatus.UNVERIFIED, manuallyConfirmed = true,
                                        failureReason = "You marked this paid. It is not bank-confirmed.",
                                    ) }
                                }
                            }, modifier = Modifier.weight(1f)) { Text("I paid (unverified)") }
                            OutlinedButton(onClick = {
                                scope.launch { SmsIngestion.cancelPending(context, intent.id) }
                            }, modifier = Modifier.weight(1f)) { Text("Stop tracking") }
                        }
                        TextButton(onClick = onDetail, modifier = Modifier.fillMaxWidth()) { Text("View detail") }
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueScreen(
    pending: List<PaymentIntent>, onOpen: (String) -> Unit, onDetail: (String) -> Unit,
) {
    ScreenColumn {
        Text("Payments waiting for a bank confirmation or your decision.")
        if (pending.isEmpty()) Text("Queue is empty. Nothing is waiting.")
        pending.forEach { intent ->
            PaymentRow(intent) { onOpen(intent.id) }
            TextButton(onClick = { onDetail(intent.id) }) { Text("Detail · ${intent.reference}") }
        }
    }
}

@Composable
private fun HistoryScreen(intents: List<PaymentIntent>, onDetail: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var searching by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf("All") }
    val filtered = intents.filter {
        when (filter) {
            "Waiting" -> it.isPending
            "Matched" -> it.displayStatus == PaymentStatus.CONFIRMED || it.status == PaymentStatus.MESSAGE_MATCHED
            "Review" -> it.displayStatus in listOf(PaymentStatus.NEEDS_REVIEW, PaymentStatus.MESSAGE_MATCHED, PaymentStatus.UNVERIFIED)
            "Failed" -> it.status == PaymentStatus.FAILED
            else -> true
        }
    }.filter {
        query.isBlank() || it.payee.contains(query, true) ||
            it.payeeName.contains(query, true) || it.reference.contains(query, true) ||
            (it.bankReference?.contains(query, true) == true)
    }
    val groups = remember(filtered) { groupByDay(filtered) }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "controls") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("On this phone only", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = { searching = !searching; if (!searching) query = "" }) {
                    Icon(if (searching) Icons.Outlined.Close else Icons.Outlined.Search,
                        contentDescription = "Search history")
                }
            }
            if (searching) {
                OutlinedTextField(query, { query = it }, label = { Text("Search payee, reference") },
                    modifier = Modifier.fillMaxWidth())
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Waiting", "Matched", "Review", "Failed").forEach { label ->
                    FilterChip(filter == label, { filter = label }, label = { Text(label) })
                }
            }
            if (filtered.isEmpty()) Text("No payments found.")
        }
        groups.forEach { (label, group) ->
            item(key = "day-$label") { Text(label, style = MaterialTheme.typography.titleMedium) }
            items(group, key = { "row-" + it.id }) { intent ->
                PaymentRow(intent) { onDetail(intent.id) }
            }
        }
    }
}

private fun groupByDay(intents: List<PaymentIntent>): List<Pair<String, List<PaymentIntent>>> {
    fun dayStart(offset: Int): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, offset)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val today = dayStart(0); val yesterday = dayStart(-1); val week = dayStart(-7)
    val groups = linkedMapOf<String, MutableList<PaymentIntent>>()
    intents.forEach { intent ->
        val label = when {
            intent.createdAtMillis >= today -> "Today"
            intent.createdAtMillis >= yesterday -> "Yesterday"
            intent.createdAtMillis >= week -> "This week"
            else -> "Earlier"
        }
        groups.getOrPut(label) { mutableListOf() }.add(intent)
    }
    return groups.entries.map { it.key to it.value }
}

@Composable
private fun DetailScreen(intent: PaymentIntent, repo: PayMeshRepository, onDeleted: () -> Unit) {
    val context = LocalContext.current
    val scope = storageScope()
    var confirmDelete by remember { mutableStateOf(false) }
    ScreenColumn {
        Text(intent.amount.display(), style = MaterialTheme.typography.headlineMedium)
        Text(statusLabel(intent.displayStatus) +
            if (intent.manuallyConfirmed) " · marked by you, not bank-confirmed" else "",
            color = statusColour(intent.displayStatus), style = MaterialTheme.typography.titleMedium)
        DetailRow("To", intent.payeeName.ifBlank { intent.payee })
        if (intent.payeeName.isNotBlank()) DetailRow("Payee ID / number", intent.payee)
        DetailRow("Route", when (intent.channel) {
            HandoffChannel.USSD_99 -> "Scan and pay"
            HandoffChannel.IVR_123PAY -> "Pay a contact"
            else -> "Legacy record"
        })
        DetailRow("Source", intent.source.name.lowercase().replace('_', ' '))
        if (intent.qrReference.isNotEmpty()) DetailRow("Merchant reference", intent.qrReference)
        if (intent.merchantCode.isNotEmpty()) DetailRow("Merchant code", intent.merchantCode)
        DetailRow("Date", formatDate(intent.createdAtMillis))
        DetailRow("PayMesh reference", intent.reference)
        intent.bankReference?.let { DetailRow("Bank reference", it) }
        intent.confirmationExcerpt?.let { DetailRow("Message evidence", it) }
        intent.failureReason?.let { DetailRow("Note", it) }
        if (intent.note.isNotBlank()) DetailRow("Your note", intent.note)
        Text("This record is a personal note on your phone, not a bank receipt.",
            style = MaterialTheme.typography.bodySmall)
        OutlinedButton(enabled = !intent.isPending, onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Delete, contentDescription = null); Text("  Delete record")
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this record?") },
            text = { Text("Only the PayMesh record is deleted. It does not undo any bank payment.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repo.deleteIntent(intent.id); onDeleted() }
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Keep") } },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
        IconButton(onClick = { Dialer.copyText(context, label, value) }) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy $label")
        }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", Locale.ENGLISH).format(Date(millis))

@Composable
private fun SettingsScreen(
    onHelp: () -> Unit,
    settings: AppSettings, repo: PayMeshRepository,
    onTutorial: () -> Unit,
    onPrivacy: () -> Unit, onSetup: () -> Unit, onTest: () -> Unit, onReset: () -> Unit,
) {
    val context = LocalContext.current
    val scope = storageScope()
    var confirmClear by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var permissionTick by remember { mutableIntStateOf(0) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { permissionTick++ }

    fun granted(permission: String): Boolean {
        @Suppress("UNUSED_EXPRESSION") permissionTick
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    ScreenColumn {
        Text("Payments", style = MaterialTheme.typography.titleLarge)
        InfoCard(settings.bankName.ifBlank { "Bank not set" },
            "Primary SIM ${if (settings.primarySimSlot >= 0) (settings.primarySimSlot + 1).toString() else "not set"}" +
                " · *99# ${if (settings.ussdTested) "ready" else "not tested"}" +
                " · 123PAY ${if (settings.ivrTested) "ready" else "not tested"}",
            Icons.Outlined.AccountBalance)
        OutlinedButton(onClick = onSetup, modifier = Modifier.fillMaxWidth()) { Text("Bank and SIM setup") }
        OutlinedButton(onClick = onTest, modifier = Modifier.fillMaxWidth()) { Text("Test payment routes") }
        Text("123PAY IVR number", style = MaterialTheme.typography.titleMedium)
        Rails.IVR_NUMBERS.forEach { number ->
            FilterChip(selected = settings.ivrNumber == number,
                onClick = { scope.launch { repo.updateSettings { it.copy(ivrNumber = number) } } },
                label = { Text(number) })
        }
        Text(Rails.IVR_VERIFY_NOTE, style = MaterialTheme.typography.bodySmall)
        Text("*99# language", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Rails.USSD_LANGUAGES.entries.take(6).forEach { (label, code) ->
                FilterChip(selected = settings.ussdCode == code,
                    onClick = { scope.launch { repo.updateSettings { it.copy(ussdCode = code) } } },
                    label = { Text(label) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Rails.USSD_LANGUAGES.entries.drop(6).forEach { (label, code) ->
                FilterChip(selected = settings.ussdCode == code,
                    onClick = { scope.launch { repo.updateSettings { it.copy(ussdCode = code) } } },
                    label = { Text(label) })
            }
        }

        Text("During a payment", style = MaterialTheme.typography.titleLarge)
        ToggleRow("On-screen guide over the dialler", settings.overlayGuideEnabled) { value ->
            scope.launch { repo.updateSettings { it.copy(overlayGuideEnabled = value) } }
            if (value && !GuideOverlayService.canDraw(context)) {
                runCatching {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + context.packageName)))
                }
            }
        }
        if (settings.overlayGuideEnabled && !GuideOverlayService.canDraw(context)) {
            Text("Display-over-other-apps permission is off, so the guide cannot show.",
                color = MaterialTheme.colorScheme.error)
        }
        ToggleRow("Lower call volume during guide", settings.lowerCallVolume) { value ->
            scope.launch { repo.updateSettings { it.copy(lowerCallVolume = value) } }
        }
        if (BuildConfig.AUTO_SMS) ToggleRow("Vibrate on result", settings.vibrateOnResult) { value ->
            scope.launch { repo.updateSettings { it.copy(vibrateOnResult = value) } }
        }

        ToggleRow("Reduce motion", settings.reduceMotion) { value ->
            scope.launch { repo.updateSettings { it.copy(reduceMotion = value) } }
        }
        Text("Appearance", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(selected = settings.themeMode == mode,
                    onClick = { scope.launch { repo.updateSettings { it.copy(themeMode = mode) } } },
                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accent.entries.forEach { accent ->
                FilterChip(selected = settings.accent == accent,
                    onClick = { scope.launch { repo.updateSettings { it.copy(accent = accent) } } },
                    label = { Text(when (accent) {
                        Accent.TEAL -> "Amber"
                        Accent.BLUE -> "Apricot"
                        Accent.VIOLET -> "Bronze"
                        Accent.AMBER -> "Peach"
                        Accent.MONO -> "White"
                    }) })
            }
        }
        ToggleRow("Use system colours (Android 12+)", settings.dynamicColour) { value ->
            scope.launch { repo.updateSettings { it.copy(dynamicColour = value) } }
        }

        Text("Permissions", style = MaterialTheme.typography.titleLarge)
        listOfNotNull(
            Manifest.permission.CAMERA to "Camera · scan QR codes",
            Manifest.permission.READ_CONTACTS to "Contacts · choose a recipient",
            if (BuildConfig.AUTO_SMS) Manifest.permission.RECEIVE_SMS to "SMS · hear bank confirmations" else null,
            Manifest.permission.READ_PHONE_STATE to "Phone · SIM and call state",
            Manifest.permission.ANSWER_PHONE_CALLS to "Calls · end-call button in guide",
        ).forEach { (permission, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.weight(1f))
                if (granted(permission)) Text("Allowed", color = statusColour(PaymentStatus.CONFIRMED))
                else TextButton(onClick = { permissionLauncher.launch(permission) }) { Text("Allow") }
            }
        }
        Text("PayMesh has no internet permission and never reads your SMS inbox.",
            style = MaterialTheme.typography.bodySmall)

        Text("Data", style = MaterialTheme.typography.titleLarge)
        ToggleRow("Count this install (local only)", settings.installCountOptIn) { value ->
            scope.launch { repo.updateSettings { it.copy(installCountOptIn = value) } }
        }
        Text("PayMesh cannot report installs without internet access, so this only keeps a " +
            "launch count on this phone (${settings.launchCount}). Nothing is sent anywhere.",
            style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Clear payment history")
        }
        OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Reset app data")
        }

        OutlinedButton(onClick = onHelp) { Text("Help & support") }
        Text("Help", style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onTutorial, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("Replay tutorial")
        }
        Text("About", style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onPrivacy, modifier = Modifier.fillMaxWidth()) { Text("Privacy") }
        Text("PayMesh ${BuildConfig.VERSION_NAME} by Mousam Mohan. A guide into *99# USSD and UPI 123PAY. " +
            "Not affiliated with NPCI, UPI, RBI, any bank or telecom operator. " +
            "Build from source; no payment is processed by this app.")
    }

    if (confirmClear) {
        AlertDialog(onDismissRequest = { confirmClear = false },
            title = { Text("Clear payment history?") },
            text = { Text("Payment history will be deleted. Replay protection stays until app reset.") },
            confirmButton = { TextButton(onClick = {
                scope.launch { repo.clearHistory() }; confirmClear = false
            }) { Text("Clear") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Keep") } })
    }
    if (confirmReset) {
        AlertDialog(onDismissRequest = { confirmReset = false },
            title = { Text("Reset app data?") },
            text = { Text("History, settings and setup will be cleared. This cannot be undone.") },
            confirmButton = { TextButton(onClick = {
                scope.launch { repo.clearAllData(); onReset() }
            }) { Text("Reset") } },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Keep") } })
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onChange)
    }
}

@Composable
private fun PrivacyScreen() {
    ScreenColumn {
        Text("Privacy", style = MaterialTheme.typography.titleLarge)
        Text("PayMesh works fully offline. It has no internet permission, no account, " +
            "only local analytics and no telemetry, so it cannot send your data anywhere.")
        Text("What stays on this phone", style = MaterialTheme.typography.titleMedium)
        Text("• Payment records you start, encrypted at rest with an Android Keystore key\n" +
            "• Your bank name, SIM choice and route-test results\n" +
            "• A short excerpt built from bank-confirmation fields, never the raw SMS body")
        Text("Permissions", style = MaterialTheme.typography.titleMedium)
        Text("Camera reads QR codes. Contacts lets you pick a recipient. " +
            (if (BuildConfig.AUTO_SMS) "SMS access checks incoming messages during a payment window. Your inbox is never read. "
             else "This version only checks messages you share or paste. ") +
            "Phone access checks SIM/carrier and call state. The overlay guide only displays " +
            "steps; it cannot read the dialler or your PIN.")
        Text("Your PIN", style = MaterialTheme.typography.titleMedium)
        Text("Entered only in your bank's *99# menu or 123PAY call. PayMesh never asks for, " +
            "sees, or stores it, and uses no accessibility service.")
        Text("Backups", style = MaterialTheme.typography.titleMedium)
        Text("Payment history and settings are excluded from cloud backup and device transfer.")
        Text("Stay safe", style = MaterialTheme.typography.titleMedium)
        Text("• Receiving money never needs a QR scan, PIN or OTP. PIN means money out.\n" +
            "• A sticker QR can be tampered with; confirm the payee name with the merchant.\n" +
            "• Fake bank SMS and fake customer-care numbers exist. Use numbers on your card " +
            "or official bank app only.\n" +
            "• Sudden loss of network can mean SIM swap; contact your operator and bank.\n" +
            "• Install PayMesh only from a source you trust and keep Play Protect on.")
        Text("Deleting data", style = MaterialTheme.typography.titleMedium)
        Text("Clear history or reset app data any time in Settings. Uninstalling removes everything.")
    }
}
