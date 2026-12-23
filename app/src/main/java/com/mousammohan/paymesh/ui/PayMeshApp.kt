package com.mousammohan.paymesh.ui

import android.Manifest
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
import androidx.compose.material.icons.outlined.Dialpad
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mousammohan.paymesh.contacts.ContactEntry
import com.mousammohan.paymesh.contacts.ContactsRepository
import com.mousammohan.paymesh.data.Accent
import com.mousammohan.paymesh.data.AppSettings
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.data.ThemeMode
import com.mousammohan.paymesh.domain.HandoffChannel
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class Screen {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayMeshApp(openIntentId: String? = null) {
    val context = LocalContext.current
    val repo = remember { PayMeshRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()
    val settings by repo.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val intents by repo.intents.collectAsStateWithLifecycle(initialValue = emptyList())
    var screen by remember { mutableStateOf<Screen?>(null) }
    var selectedId by remember { mutableStateOf<String?>(openIntentId) }
    var qrPayment by remember { mutableStateOf<UpiQrPayment?>(null) }
    var qrSource by remember { mutableStateOf(PaymentSource.QR_CAMERA) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        repo.reconcileStalePending()
        val current = repo.currentSettings()
        repo.updateSettings { it.copy(launchCount = it.launchCount + 1) }
        screen = when {
            openIntentId != null -> Screen.DETAIL
            !current.onboardingDone -> Screen.ONBOARDING
            !current.disclaimerAccepted && !current.setupSkipped -> Screen.SETUP
            else -> Screen.HOME
        }
    }

    fun startPayment(intent: PaymentIntent) {
        scope.launch {
            val queued = intent.queued()
            // Record exists before anything is dialled.
            repo.saveIntent(queued)
            repo.openSmsWindow(queued.id)
            val waiting = queued.withStatus(PaymentStatus.WAITING_CONFIRMATION)
            repo.saveIntent(waiting)
            selectedId = waiting.id
            val steps = if (waiting.channel == HandoffChannel.USSD_99) {
                Rails.ussdGuideSteps(waiting.payee, waiting.amount)
            } else {
                Rails.ivrGuideSteps(waiting.payee, waiting.amount)
            }
            if (settings.overlayGuideEnabled) {
                GuideOverlayService.start(
                    context,
                    "PayMesh guide · ${waiting.amount.display()}",
                    steps.joinToString("\n") { "• $it" } +
                        "\nPIN only in the bank session. Wait for the bank SMS.",
                    waiting.id, settings.lowerCallVolume,
                )
            }
            val dialled = if (waiting.channel == HandoffChannel.USSD_99) {
                Dialer.dialUssd(context, settings.ussdCode)
            } else {
                Dialer.dialIvr(context, settings.ivrNumber)
            }
            if (!dialled) message = "Could not open the dialler. Dial manually and keep this screen open."
            screen = Screen.WAITING
        }
    }

    PayMeshTheme(settings) {
        val current = screen
        if (current == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("PayMesh") }
            return@PayMeshTheme
        }
        val showNav = current in listOf(Screen.HOME, Screen.QUEUE, Screen.HISTORY, Screen.SETTINGS)
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                if (current !in listOf(Screen.ONBOARDING, Screen.SCAN, Screen.HOME)) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background),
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
                if (showNav) {
                    Box(Modifier.fillMaxWidth().navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PillNavItem(Icons.Outlined.Home, "Home", current == Screen.HOME) { screen = Screen.HOME }
                            PillNavItem(Icons.Outlined.ListAlt, "Queue", current == Screen.QUEUE) { screen = Screen.QUEUE }
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier.size(56.dp).clip(CircleShape)
                                        .background(Color(0xFF0A0A0A))
                                        .clickable { screen = Screen.SCAN }
                                        .semantics { contentDescription = "Scan QR code" },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Outlined.QrCodeScanner, contentDescription = null,
                                        tint = Color.White, modifier = Modifier.size(27.dp))
                                }
                            }
                            PillNavItem(Icons.Outlined.History, "History", current == Screen.HISTORY) { screen = Screen.HISTORY }
                            PillNavItem(Icons.Outlined.Settings, "Settings", current == Screen.SETTINGS) { screen = Screen.SETTINGS }
                        }
                    }
                }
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
                    Screen.HOME -> HomeScreen(settings, intents,
                        onScan = { screen = Screen.SCAN },
                        onPayContact = { screen = Screen.PAY_CONTACT },
                        onSetup = { screen = Screen.SETUP },
                        onDetail = { selectedId = it; screen = Screen.DETAIL },
                        onQueue = { screen = Screen.QUEUE })
                    Screen.SCAN -> ScannerScreen(
                        onScanned = { raw ->
                            when (val result = UpiQrParser.parse(raw)) {
                                is QrParseResult.Ok -> {
                                    qrPayment = result.payment
                                    qrSource = PaymentSource.QR_CAMERA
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
                            onPay = { amount, note ->
                                startPayment(PaymentIntent(
                                    payee = payment.vpa, payeeName = payment.payeeName,
                                    amount = amount, note = note,
                                    channel = HandoffChannel.USSD_99, source = qrSource,
                                ))
                            },
                            onBack = { screen = Screen.HOME })
                    } ?: run { screen = Screen.HOME }
                    Screen.PAY_CONTACT -> PayContactScreen(settings,
                        onPay = { mobile, name, amount, note ->
                            startPayment(PaymentIntent(
                                payee = mobile, payeeName = name, amount = amount, note = note,
                                channel = HandoffChannel.IVR_123PAY, source = PaymentSource.CONTACT,
                            ))
                        },
                        onBack = { screen = Screen.HOME })
                    Screen.QUEUE -> QueueScreen(intents.filter { it.isPending },
                        onOpen = { selectedId = it; screen = Screen.WAITING },
                        onDetail = { selectedId = it; screen = Screen.DETAIL })
                    Screen.HISTORY -> HistoryScreen(intents,
                        onDetail = { selectedId = it; screen = Screen.DETAIL })
                    Screen.SETTINGS -> SettingsScreen(settings, repo,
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
                        WaitingScreen(intent, settings, repo,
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
    Screen.HOME -> "PayMesh"
    Screen.SETUP -> "Set up PayMesh"
    Screen.TEST_ROUTES -> "Test payment routes"
    Screen.PAY_QR -> "Pay by QR"
    Screen.PAY_CONTACT -> "Pay a phone number"
    Screen.QUEUE -> "Offline queue"
    Screen.HISTORY -> "History"
    Screen.SETTINGS -> "Settings"
    Screen.PRIVACY -> "Privacy"
    Screen.DETAIL -> "Payment detail"
    Screen.WAITING -> "Waiting for bank"
    else -> "PayMesh"
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.PillNavItem(
    icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit,
) {
    Column(
        Modifier.weight(1f).clip(CircleShape)
            .background(if (selected) Color(0xFF0A0A0A) else Color.Transparent)
            .clickable { onClick() }
            .semantics { contentDescription = label }
            .padding(vertical = 8.dp).heightIn(min = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp),
            tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
        Text(label, style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) { content() }
}

@Composable
private fun InfoCard(title: String, body: String, icon: ImageVector = Icons.Outlined.Info) {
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

// Quiet status on the ink hero: hairline ring, small dot, no filled cartoon pill.
@Composable
private fun RoutePill(label: String, ready: Boolean) {
    Row(
        Modifier.clip(CircleShape)
            .border(1.dp, PayMeshInk.hairlineOnInk, CircleShape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .heightIn(min = 34.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape)
            .background(if (ready) Color(0xFF5FBF8F) else PayMeshInk.champagne))
        Text(label, color = PayMeshInk.ivory,
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    }
}

// Fine mesh lines: the one brand motif, drawn not decorated.
@Composable
private fun MeshLines(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val step = size.width / 9f
        var x = step
        while (x < size.width) {
            drawLine(PayMeshInk.hairlineOnInk, Offset(x, 0f), Offset(x - size.height * 0.12f, size.height),
                strokeWidth = 1f, cap = StrokeCap.Round)
            x += step
        }
    }
}

@Composable
private fun OnboardingScreen(onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val pages = listOf(
        Triple("Pay without\nmobile data",
            "PayMesh guides you into your bank's own *99# menu or the UPI 123PAY voice call. " +
                "No internet, no account, no wallet to top up. One bar of signal is enough.",
            Icons.Outlined.SignalCellularAlt),
        Triple("Scan a\nshop QR",
            "Point at the shop's UPI QR and check the full UPI ID. The name inside a QR is not " +
                "bank-verified, so confirm the name your bank shows before you enter your PIN.",
            Icons.Outlined.QrCodeScanner),
        Triple("Or pay a\nphone number",
            "Pick a contact or type the number, whole rupees up to ₹4,999. 123PAY pays mobile " +
                "numbers. It cannot pay a letter-based UPI ID from a QR.",
            Icons.Outlined.Contacts),
        Triple("Finish in *99#\nor 123PAY",
            "PayMesh dials and shows each step. *99# does not work on Jio, use 123PAY there. " +
                "Your PIN goes only into the bank menu or call, never into PayMesh.",
            Icons.Outlined.Dialpad),
        Triple("Wait for\nthe bank SMS",
            "Confirmed means your bank's SMS matched the exact amount. No matching SMS means " +
                "unverified, never success. Check your bank before paying again.",
            Icons.Outlined.VerifiedUser),
        Triple("Receiving money\nneeds no PIN",
            "A scan, PIN or OTP to receive money is a scam. PIN means money out. Verify in your " +
                "bank app before releasing goods, and install PayMesh only from a source you trust.",
            Icons.Outlined.Lock),
    )
    val (title, body, icon) = pages[page]
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("PayMesh", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (page < pages.lastIndex) {
                TextButton(onClick = onDone, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Skip", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        // Thin progress track, not chip dots.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            pages.indices.forEach { index ->
                Box(Modifier.weight(1f).height(3.dp).clip(CircleShape)
                    .background(if (index <= page) MaterialTheme.colorScheme.onBackground
                        else MaterialTheme.colorScheme.outlineVariant))
            }
        }
        // Visual stage: ink panel, mesh lines, one large glyph. No card twin.
        Box(
            Modifier.fillMaxWidth().height(264.dp).clip(RoundedCornerShape(32.dp))
                .background(Brush.verticalGradient(listOf(
                    Color(0xFFB50909), Color(0xFFF0370A), Color(0xFFFF7A1A)))),
        ) {
            MeshLines(Modifier.fillMaxSize())
            Column(Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Offline UPI", color = PayMeshInk.mutedOnInk,
                        style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.weight(1f))
                    Text("${page + 1} / ${pages.size}", color = PayMeshInk.mutedOnInk,
                        style = MaterialTheme.typography.labelMedium)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Box(Modifier.size(96.dp).clip(RoundedCornerShape(24.dp))
                        .border(1.dp, PayMeshInk.hairlineOnInk, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = Color.White,
                            modifier = Modifier.size(46.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Text("${page + 1}", color = PayMeshInk.hairlineOnInk,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.SemiBold)
                }
                Text(
                    when (page) {
                        0 -> "*99#   ·   123PAY"
                        1 -> "Check the full UPI ID"
                        2 -> "Whole rupees, up to ₹4,999"
                        3 -> "PIN only in the bank session"
                        4 -> "Exact amount, bank sender"
                        else -> "PIN means money out"
                    },
                    color = PayMeshInk.ivory, style = MaterialTheme.typography.titleMedium)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(body, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = { if (page < pages.lastIndex) page++ else onDone() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp)) {
            Text(if (page < pages.lastIndex) "Continue" else "Get started",
                fontWeight = FontWeight.SemiBold)
        }
        if (page > 0) {
            TextButton(onClick = { page-- },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Back", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SetupScreen(
    settings: AppSettings, repo: PayMeshRepository, onDone: () -> Unit, onSkip: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var bank by remember(settings.bankName) { mutableStateOf(settings.bankName) }
    var customBank by remember { mutableStateOf("") }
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
        Text("Choose your bank and SIM", style = MaterialTheme.typography.titleLarge)
        Text("PayMesh needs this only to warn you before dialling, for example when *99# " +
            "cannot work on Jio or a call would leave on the wrong SIM.")
        Text("Bank", style = MaterialTheme.typography.titleMedium)
        LazyColumn(Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(BANKS) { name ->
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
                if (sim.isJio) Text("Jio: *99# USSD will not work on this SIM. Use 123PAY calls.",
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
            enabled = accepted && bank.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Save and test routes") }
        TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) { Text("Skip for now") }
    }
}

@Composable
private fun TestRoutesScreen(settings: AppSettings, repo: PayMeshRepository, onDone: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var ussd by remember(settings.ussdTested) { mutableStateOf(settings.ussdTested) }
    var ivr by remember(settings.ivrTested) { mutableStateOf(settings.ivrTested) }
    ScreenColumn {
        Text("Check each route once", style = MaterialTheme.typography.titleLarge)
        Text("Dial each service and stop before paying anything. If the bank menu or voice " +
            "service answers, mark it working. Scan QR unlocks after the *99# check; " +
            "Pay Contact unlocks after the 123PAY check.")
        InfoCard("*99# USSD (QR payments)",
            if (ussd) "Marked working on this phone." else "Not checked yet. Does not work on Jio.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { Dialer.dialUssd(context, settings.ussdCode) }) { Text("Dial *99#") }
            OutlinedButton(onClick = {
                ussd = true
                scope.launch { repo.updateSettings { it.copy(ussdTested = true) } }
            }) { Text("It worked") }
            OutlinedButton(onClick = {
                ussd = false
                scope.launch { repo.updateSettings { it.copy(ussdTested = false) } }
            }) { Text("No") }
        }
        InfoCard("UPI 123PAY call (phone-number payments)",
            (if (ivr) "Marked working. " else "Not checked yet. ") + Rails.IVR_VERIFY_NOTE)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { Dialer.dialIvr(context, settings.ivrNumber) }) {
                Icon(Icons.Outlined.Phone, contentDescription = null); Text(" Call ${settings.ivrNumber}")
            }
            OutlinedButton(onClick = {
                ivr = true
                scope.launch { repo.updateSettings { it.copy(ivrTested = true) } }
            }) { Text("It worked") }
            OutlinedButton(onClick = {
                ivr = false
                scope.launch { repo.updateSettings { it.copy(ivrTested = false) } }
            }) { Text("No") }
        }
        Text(Rails.CHARGES_NOTE)
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Done") }
    }
}

@Composable
private fun HomeScreen(
    settings: AppSettings, intents: List<PaymentIntent>,
    onScan: () -> Unit, onPayContact: () -> Unit, onSetup: () -> Unit,
    onDetail: (String) -> Unit, onQueue: () -> Unit,
) {
    val pending = intents.filter { it.isPending }
    val recent = intents.filter { it.isTerminal }.take(5)
    val confirmed = intents.filter { it.status == PaymentStatus.CONFIRMED && !it.manuallyConfirmed }
    val confirmedTotal = confirmed.sumOf { it.amount.paise }
    val scanEnabled = settings.ussdTested || settings.setupSkipped
    val contactEnabled = settings.ivrTested || settings.setupSkipped
    var qrMode by remember { mutableStateOf(true) }
    // Real chart data: bank-confirmed total per month, last six months.
    val monthTotals = remember(intents) {
        val cal = Calendar.getInstance()
        (5 downTo 0).map { back ->
            val c = cal.clone() as Calendar
            c.add(Calendar.MONTH, -back)
            val y = c.get(Calendar.YEAR); val m = c.get(Calendar.MONTH)
            val total = confirmed.filter {
                val d = Calendar.getInstance().apply { timeInMillis = it.createdAtMillis }
                d.get(Calendar.YEAR) == y && d.get(Calendar.MONTH) == m
            }.sumOf { it.amount.paise }
            SimpleDateFormat("MMM", Locale.ENGLISH).format(c.time) to total
        }
    }
    val payees = intents.map { it.payeeName.ifBlank { it.payee } }
        .filter { it.isNotBlank() }.distinct().take(3)
    val qrCount = intents.count { it.channel == HandoffChannel.USSD_99 }
    val phoneCount = intents.count { it.channel == HandoffChannel.IVR_123PAY }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Hero: black into ember, segmented route switch, giant centred amount,
        // avatar row, real monthly chart with black tooltip. Orange undercard below.
        Column {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(36.dp))
                    .background(Brush.verticalGradient(listOf(
                        Color(0xFFB50909), Color(0xFFE5220A), Color(0xFFF0370A),
                        Color(0xFFFF5A0A), Color(0xFFFF7A1A)))),
            ) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)).padding(5.dp),
                    ) {
                        listOf(true to "*99#  QR", false to "123PAY  Phone").forEach { (mode, label) ->
                            Box(
                                Modifier.weight(1f).clip(CircleShape)
                                    .background(if (qrMode == mode) Color.White.copy(alpha = 0.22f)
                                        else Color.Transparent)
                                    .clickable { qrMode = mode }
                                    .semantics { contentDescription = label }
                                    .padding(vertical = 11.dp).heightIn(min = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(label, color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (qrMode == mode) FontWeight.SemiBold
                                        else FontWeight.Medium)
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Bank-confirmed so far", color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodySmall)
                        Text(Money(confirmedTotal).display(), color = Color.White,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = MaterialTheme.typography.displaySmall.fontSize * 1.25f),
                            fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(
                            settings.bankName.ifBlank { "Bank not set yet" } +
                                if (settings.primarySimSlot >= 0)
                                    "  ·  SIM ${settings.primarySimSlot + 1}" else "",
                            color = Color.White.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(54.dp).clip(CircleShape).background(Color.White)
                                .clickable(enabled = contactEnabled) { onPayContact() }
                                .semantics { contentDescription = "Pay a phone number" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null,
                                tint = Color(0xFF0A0A0A), modifier = Modifier.size(27.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Row {
                            val tints = listOf(Color(0xFFFFB45C), Color(0xFFFF7A1A), Color(0xFFFFB45C))
                            payees.forEachIndexed { i, name ->
                                Box(
                                    Modifier.offset(x = (-12 * i).dp).size(54.dp)
                                        .clip(CircleShape).background(tints[i % tints.size])
                                        .border(2.dp, Color(0xFFB50909), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(name.trim().firstOrNull()?.uppercase() ?: "?",
                                        color = Color(0xFF0A0A0A),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold)
                                }
                            }
                            if (payees.isEmpty()) {
                                Box(Modifier.size(54.dp).clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center) {
                                    Text("You", color = Color.White,
                                        style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier.size(54.dp).clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable(enabled = scanEnabled) { onScan() }
                                .semantics { contentDescription = "Scan a UPI QR code" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.QrCodeScanner, contentDescription = null,
                                tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                    }
                    // Chart with black tooltip on the latest month.
                    Box(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End) {
                                Column(
                                    Modifier.clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFF0A0A0A))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Text(Money(monthTotals.last().second).display(),
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold)
                                    Text("confirmed in ${monthTotals.last().first}",
                                        color = Color.White.copy(alpha = 0.65f),
                                        style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            val chartProgress by animateFloatAsState(
                                targetValue = 1f, animationSpec = tween(700),
                                label = "chart")
                            Canvas(Modifier.fillMaxWidth().height(84.dp)) {
                                val max = monthTotals.maxOf { it.second }.coerceAtLeast(1L).toFloat()
                                val stepX = size.width / (monthTotals.size - 1).coerceAtLeast(1)
                                val path = Path()
                                monthTotals.forEachIndexed { i, (_, v) ->
                                    val x = stepX * i * chartProgress
                                    val y = size.height - 10f -
                                        (v / max) * (size.height - 24f)
                                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(path, Color.White, style = Stroke(width = 3f,
                                    cap = StrokeCap.Round))
                                val lastY = size.height - 10f -
                                    (monthTotals.last().second / max) * (size.height - 24f)
                                drawCircle(Color.White, 7f, Offset(size.width, lastY))
                                drawCircle(Color(0xFF0A0A0A), 3.5f, Offset(size.width, lastY))
                            }
                            Row(Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween) {
                                monthTotals.forEach { (label, _) ->
                                    Text(label, color = Color.White.copy(alpha = 0.8f),
                                        style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RoutePill(if (settings.ussdTested) "*99# ready" else "*99# untested",
                            settings.ussdTested)
                        RoutePill(if (settings.ivrTested) "123PAY ready" else "123PAY untested",
                            settings.ivrTested)
                    }
                }
            }
            // Orange undercard: the one primary action, peeking under the hero.
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Color(0xFFFF5A0A))
                    .clickable(enabled = if (qrMode) scanEnabled else contactEnabled) {
                        if (qrMode) onScan() else onPayContact()
                    }
                    .semantics { contentDescription =
                        if (qrMode) "Scan and pay" else "Pay a phone number" }
                    .padding(horizontal = 22.dp, vertical = 20.dp).heightIn(min = 64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(if (qrMode) Icons.Outlined.QrCodeScanner else Icons.Outlined.Dialpad,
                    contentDescription = null, tint = Color.White,
                    modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    when {
                        qrMode && scanEnabled -> "Scan and pay"
                        qrMode -> "Scan unlocks after *99# test"
                        contactEnabled -> "Pay a phone number"
                        else -> "Phone pay unlocks after 123PAY test"
                    },
                    color = Color.White, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
            }
        }

        // Black card visual: identity only, honestly not a bank card or wallet.
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF0A0A0A)).padding(22.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("PayMesh", color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Box(Modifier.size(width = 44.dp, height = 8.dp).clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(
                            Color(0xFFF0370A), Color(0xFFFFB45C)))))
                }
                Text("Offline guide · no wallet, no balance",
                    color = Color.White.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodyMedium)
                Text("Not a bank card. Your money stays in your bank; " +
                    "PIN only in the bank session.",
                    color = Color.White.copy(alpha = 0.55f),
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        // Quick actions
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            QuickAction(Icons.Outlined.QrCodeScanner, "Scan", scanEnabled) { onScan() }
            QuickAction(Icons.Outlined.Contacts, "Pay contact", contactEnabled) { onPayContact() }
            QuickAction(Icons.Outlined.History, "History", true) { onQueue() }
        }

        if (!settings.ussdTested && !settings.ivrTested && !settings.setupSkipped) {
            InfoCard("One setup check first",
                "Test *99# and 123PAY once, so a payment never fails halfway on your SIM.",
                Icons.Outlined.Warning)
            Button(onClick = onSetup, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text("Set up bank and SIM", fontWeight = FontWeight.SemiBold)
            }
        }

        if (pending.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0A0A0A)).clickable { onQueue() }
                    .semantics { contentDescription = "${pending.size} payments waiting, open queue" }
                    .padding(18.dp).heightIn(min = 64.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Outlined.Schedule, contentDescription = null,
                    tint = Color(0xFFFFB45C), modifier = Modifier.size(22.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${pending.size} waiting on your bank",
                        style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("Check the queue before paying again.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f))
                }
                Icon(Icons.Outlined.ArrowOutward, contentDescription = null,
                    tint = Color(0xFFFFB45C), modifier = Modifier.size(19.dp))
            }
        }

        // Categories grid: real counts, each tile goes somewhere useful.
        Row(verticalAlignment = Alignment.Bottom) {
            Text("Your payments", Modifier.weight(1f),
                style = MaterialTheme.typography.titleLarge)
            Text("On this phone only", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryTile(Modifier.weight(1f), Icons.Outlined.QrCode2, "QR payments",
                    "$qrCount", "via *99#") { if (scanEnabled) onScan() }
                CategoryTile(Modifier.weight(1f), Icons.Outlined.Dialpad, "Phone payments",
                    "$phoneCount", "via 123PAY") { if (contactEnabled) onPayContact() }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryTile(Modifier.weight(1f), Icons.Outlined.CheckCircle, "Confirmed",
                    "${confirmed.size}", Money(confirmedTotal).display()) { onQueue() }
                CategoryTile(Modifier.weight(1f), Icons.Outlined.Schedule, "Waiting",
                    "${pending.size}", "check before retry") { onQueue() }
            }
        }

        Text("Recent", style = MaterialTheme.typography.titleLarge)
        if (recent.isEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(vertical = 8.dp)) {
                Text("Nothing here yet", style = MaterialTheme.typography.titleMedium)
                Text("Your first bank-confirmed payment will appear here. " +
                    "Records never leave this phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recent.forEach { intent -> PaymentRow(intent) { onDetail(intent.id) } }
            }
        }
        Text("PIN only inside your bank menu or call. Receiving money never needs a scan or PIN.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.size(62.dp).clip(CircleShape)
                .background(if (enabled) Color(0xFF0A0A0A)
                    else MaterialTheme.colorScheme.surfaceVariant)
                .clickable(enabled = enabled) { onClick() }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null,
                tint = if (enabled) Color.White
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(27.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CategoryTile(
    modifier: Modifier, icon: ImageVector, label: String,
    value: String, caption: String, onClick: () -> Unit,
) {
    Column(
        modifier.clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .semantics { contentDescription = "$label, $value, $caption" }
            .padding(18.dp).heightIn(min = 118.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(icon, contentDescription = null,
                tint = Color(0xFFFF5A0A), modifier = Modifier.size(19.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(caption, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun PaymentRow(intent: PaymentIntent, onClick: () -> Unit) {
    val name = intent.payeeName.ifBlank { intent.payee }
    val confirmedRow = intent.status == PaymentStatus.CONFIRMED
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(26.dp))
            .clickable { onClick() }
            .semantics { contentDescription = "$name, ${intent.amount.display()}, ${statusLabel(intent.status)}" }
            .padding(horizontal = 16.dp, vertical = 14.dp).heightIn(min = 68.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(46.dp).clip(CircleShape)
            .background(if (confirmedRow) Color(0xFF14532D) else Color(0xFFB50909)),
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
                    when (intent.status) {
                        PaymentStatus.CONFIRMED -> Icons.Outlined.CheckCircle
                        PaymentStatus.FAILED, PaymentStatus.CANCELLED -> Icons.Outlined.Error
                        else -> Icons.Outlined.Schedule
                    },
                    contentDescription = null, tint = statusColour(intent.status),
                    modifier = Modifier.size(16.dp),
                )
                Text("${statusLabel(intent.status)} · ${formatDate(intent.createdAtMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Text(intent.amount.display(), style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (confirmedRow) Color(0xFF15803D)
                else MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun PayQrScreen(
    payment: UpiQrPayment, settings: AppSettings,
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
        Text(payment.payeeName.ifBlank { "QR payee" }, style = MaterialTheme.typography.titleLarge)
        Text("Name in QR, not bank-verified. Check the full UPI ID below and the name " +
            "the bank shows before entering your PIN. A tampered sticker QR can point to a fraudster.",
            style = MaterialTheme.typography.bodySmall)
        if (payment.isDynamic) {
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
            enabled = !payment.isDynamic,
            modifier = Modifier.fillMaxWidth())
        if (check is Rails.AmountCheck.Error && amountText.isNotBlank()) {
            Text(check.message, color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth())
        warnings.forEach { InfoCard("Before you dial", it, Icons.Outlined.Warning) }
        if (amount != null) {
            InfoCard("In the *99# menu",
                Rails.ussdGuideSteps(payment.vpa, amount).joinToString("\n") { "• $it" })
        }
        Text(Rails.CHARGES_NOTE, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { if (amount != null) onPay(amount, note.trim()) },
            enabled = check is Rails.AmountCheck.Ok, modifier = Modifier.fillMaxWidth()) {
            Text("Dial *99# and pay")
        }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
    }
}

@Composable
private fun PayContactScreen(
    settings: AppSettings,
    onPay: (String, String, Money, String) -> Unit, onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
    val check = Rails.checkAmount(amount, HandoffChannel.IVR_123PAY)
    val sims = remember { SimInfo.activeSims(context) }
    val warnings = SimInfo.warnings(sims, settings.primarySimSlot, ussd = false)

    ScreenColumn {
        Text("Pay by phone number", style = MaterialTheme.typography.titleLarge)
        Text("123PAY voice call. Whole rupees, up to ₹4,999 in PayMesh " +
            "(official 123PAY limit ₹10,000; the lower cap is a PayMesh safety choice).")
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        if (normalised != null && amount != null) {
            InfoCard("On the 123PAY call",
                Rails.ivrGuideSteps(normalised, amount).joinToString("\n") { "• $it" })
        }
        Text(Rails.IVR_VERIFY_NOTE + " " + Rails.CHARGES_NOTE,
            style = MaterialTheme.typography.bodySmall)
        Button(
            onClick = { if (normalised != null && amount != null) onPay(normalised, name.trim(), amount, note.trim()) },
            enabled = normalised != null && check is Rails.AmountCheck.Ok,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Outlined.Phone, contentDescription = null); Text("  Call 123PAY and pay")
        }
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
    onDone: () -> Unit, onDetail: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pasteText by remember { mutableStateOf("") }
    var pasteResult by remember { mutableStateOf<String?>(null) }
    var secondsLeft by remember(intent.id) { mutableIntStateOf(600) }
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

    LaunchedEffect(intent.id) {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        while (secondsLeft > 0 && intent.isPending) {
            delay(1000); secondsLeft--
        }
    }

    // A very short IVR call that ends immediately is treated as cancelled,
    // never as success. USSD sessions are not auto-cancelled this way.
    DisposableEffect(intent.id) {
        var offhookAt = 0L
        val watcher = CallStateWatcher(context) { phase ->
            if (intent.channel == HandoffChannel.IVR_123PAY && intent.isPending) {
                when (phase) {
                    CallPhase.OFFHOOK -> offhookAt = System.currentTimeMillis()
                    CallPhase.IDLE -> {
                        if (offhookAt > 0 && System.currentTimeMillis() - offhookAt < 5_000) {
                            scope.launch { SmsIngestion.cancelPending(context, intent.id) }
                        }
                        offhookAt = 0
                    }
                    CallPhase.RINGING -> Unit
                }
            }
        }
        watcher.start()
        onDispose { watcher.stop() }
    }

    ScreenColumn {
        when (intent.status) {
            PaymentStatus.CONFIRMED -> {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null,
                    tint = statusColour(intent.status))
                Text("Bank SMS matches", style = MaterialTheme.typography.headlineMedium)
                Text("${intent.amount.display()} to ${intent.payeeName.ifBlank { intent.payee }}")
                intent.confirmationExcerpt?.let { Text(it) }
                Text("Verify in your bank app/statement before releasing goods. " +
                    "A fake SMS can copy bank wording.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = { GuideOverlayService.stop(context); Dialer.clearClipboard(context); onDone() },
                    modifier = Modifier.fillMaxWidth()) { Text("Done") }
            }
            PaymentStatus.FAILED, PaymentStatus.CANCELLED -> {
                Icon(Icons.Outlined.Error, contentDescription = null, tint = statusColour(intent.status))
                Text(statusLabel(intent.status), style = MaterialTheme.typography.headlineMedium)
                Text(intent.failureReason ?: "Check with your bank before trying again.")
                Button(onClick = { GuideOverlayService.stop(context); onDone() },
                    modifier = Modifier.fillMaxWidth()) { Text("Done") }
            }
            PaymentStatus.NEEDS_REVIEW, PaymentStatus.UNVERIFIED -> {
                Icon(Icons.Outlined.Warning, contentDescription = null, tint = statusColour(intent.status))
                Text(statusLabel(intent.status), style = MaterialTheme.typography.headlineMedium)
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
                Text("Finish the bank ${if (intent.channel == HandoffChannel.USSD_99) "*99# menu" else "123PAY call"}, " +
                    "then wait for the bank SMS. A call ending is not a confirmation.")
                Text("Confirmation window: ${secondsLeft / 60}:${(secondsLeft % 60).toString().padStart(2, '0')}")
                if (!smsGranted) {
                    InfoCard("SMS permission is off",
                        "PayMesh cannot hear the bank confirmation automatically. Allow SMS access, " +
                            "or paste the bank message below when it arrives.", Icons.Outlined.Warning)
                    Button(onClick = { smsPermission.launch(Manifest.permission.RECEIVE_SMS) },
                        modifier = Modifier.fillMaxWidth()) { Text("Allow SMS access") }
                }
                OutlinedButton(onClick = {
                    if (intent.channel == HandoffChannel.USSD_99) Dialer.dialUssd(context, settings.ussdCode)
                    else Dialer.dialIvr(context, settings.ivrNumber)
                }, modifier = Modifier.fillMaxWidth()) { Text("Open dialler again") }
                OutlinedTextField(pasteText, { pasteText = it },
                    label = { Text("Paste bank confirmation SMS") },
                    modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = {
                    scope.launch {
                        pasteResult = SmsIngestion.ingestPasted(context, intent.id, pasteText)
                    }
                }, enabled = pasteText.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                    Text("Check pasted message")
                }
                pasteResult?.let { Text(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        scope.launch {
                            repo.saveIntent(intent.copy(
                                status = PaymentStatus.UNVERIFIED, manuallyConfirmed = true,
                                failureReason = "You marked this paid. It is not bank-confirmed.",
                            ))
                            repo.closeSmsWindow()
                        }
                    }, modifier = Modifier.weight(1f)) { Text("I paid (unverified)") }
                    OutlinedButton(onClick = {
                        scope.launch { SmsIngestion.cancelPending(context, intent.id) }
                    }, modifier = Modifier.weight(1f)) { Text("Cancel payment") }
                }
                TextButton(onClick = onDetail, modifier = Modifier.fillMaxWidth()) { Text("View detail") }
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
    val filtered = intents.filter {
        query.isBlank() || it.payee.contains(query, true) ||
            it.payeeName.contains(query, true) || it.reference.contains(query, true) ||
            (it.bankReference?.contains(query, true) == true)
    }
    ScreenColumn {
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
        if (filtered.isEmpty()) Text("No payments found.")
        groupByDay(filtered).forEach { (label, group) ->
            Text(label, style = MaterialTheme.typography.titleMedium)
            group.forEach { intent -> PaymentRow(intent) { onDetail(intent.id) } }
        }
    }
}

private fun groupByDay(intents: List<PaymentIntent>): List<Pair<String, List<PaymentIntent>>> {
    val now = Calendar.getInstance()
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
    val scope = rememberCoroutineScope()
    var confirmDelete by remember { mutableStateOf(false) }
    ScreenColumn {
        Text(intent.amount.display(), style = MaterialTheme.typography.headlineMedium)
        Text(statusLabel(intent.status) +
            if (intent.manuallyConfirmed) " · marked by you, not bank-confirmed" else "",
            color = statusColour(intent.status), style = MaterialTheme.typography.titleMedium)
        DetailRow("To", intent.payeeName.ifBlank { intent.payee })
        if (intent.payeeName.isNotBlank()) DetailRow("Payee ID / number", intent.payee)
        DetailRow("Route", when (intent.channel) {
            HandoffChannel.USSD_99 -> "*99# USSD"
            HandoffChannel.IVR_123PAY -> "UPI 123PAY call"
            else -> "Legacy record"
        })
        DetailRow("Date", formatDate(intent.createdAtMillis))
        DetailRow("PayMesh reference", intent.reference)
        intent.bankReference?.let { DetailRow("Bank reference", it) }
        intent.confirmationExcerpt?.let { DetailRow("Bank confirmation", it) }
        intent.failureReason?.let { DetailRow("Note", it) }
        if (intent.note.isNotBlank()) DetailRow("Your note", intent.note)
        Text("This record is a personal note on your phone, not a bank receipt.",
            style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth()) {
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
    settings: AppSettings, repo: PayMeshRepository,
    onTutorial: () -> Unit,
    onPrivacy: () -> Unit, onSetup: () -> Unit, onTest: () -> Unit, onReset: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Rails.USSD_LANGUAGES.entries.take(6).forEach { (label, code) ->
                FilterChip(selected = settings.ussdCode == code,
                    onClick = { scope.launch { repo.updateSettings { it.copy(ussdCode = code) } } },
                    label = { Text(label) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
        ToggleRow("Vibrate on result", settings.vibrateOnResult) { value ->
            scope.launch { repo.updateSettings { it.copy(vibrateOnResult = value) } }
        }

        Text("Appearance", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(selected = settings.themeMode == mode,
                    onClick = { scope.launch { repo.updateSettings { it.copy(themeMode = mode) } } },
                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accent.entries.forEach { accent ->
                FilterChip(selected = settings.accent == accent,
                    onClick = { scope.launch { repo.updateSettings { it.copy(accent = accent) } } },
                    label = { Text(accent.name.lowercase().replaceFirstChar { it.uppercase() }) })
            }
        }
        ToggleRow("Use system colours (Android 12+)", settings.dynamicColour) { value ->
            scope.launch { repo.updateSettings { it.copy(dynamicColour = value) } }
        }

        Text("Permissions", style = MaterialTheme.typography.titleLarge)
        listOf(
            Manifest.permission.CAMERA to "Camera · scan QR codes",
            Manifest.permission.READ_CONTACTS to "Contacts · choose a recipient",
            Manifest.permission.RECEIVE_SMS to "SMS · hear bank confirmations",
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

        Text("Help", style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onTutorial, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text("Replay tutorial")
        }
        Text("About", style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onPrivacy, modifier = Modifier.fillMaxWidth()) { Text("Privacy") }
        Text("PayMesh 1.0.0 by Mousam Mohan. A guide into *99# USSD and UPI 123PAY. " +
            "Not affiliated with NPCI, UPI, RBI, any bank or telecom operator. " +
            "Build from source; no payment is processed by this app.")
    }

    if (confirmClear) {
        AlertDialog(onDismissRequest = { confirmClear = false },
            title = { Text("Clear payment history?") },
            text = { Text("All PayMesh records on this phone will be deleted.") },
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
            "no analytics and no telemetry, so it cannot send your data anywhere.")
        Text("What stays on this phone", style = MaterialTheme.typography.titleMedium)
        Text("• Payment records you start, encrypted at rest with an Android Keystore key\n" +
            "• Your bank name, SIM choice and route-test results\n" +
            "• A short excerpt built from bank-confirmation fields, never the raw SMS body")
        Text("Permissions", style = MaterialTheme.typography.titleMedium)
        Text("Camera reads QR codes. Contacts lets you pick a recipient. SMS access sees a " +
            "bank confirmation as it arrives during a payment window; your inbox is never read. " +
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
