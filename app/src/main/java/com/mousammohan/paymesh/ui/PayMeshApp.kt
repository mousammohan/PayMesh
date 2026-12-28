package com.mousammohan.paymesh.ui

import android.Manifest.permission.*
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.mousammohan.paymesh.contacts.ContactsRepository
import com.mousammohan.paymesh.data.*
import com.mousammohan.paymesh.data.model.*
import com.mousammohan.paymesh.domain.*
import com.mousammohan.paymesh.telephony.*
import com.mousammohan.paymesh.ui.components.*
import com.mousammohan.paymesh.ui.screens.*
import com.mousammohan.paymesh.ui.theme.PayMeshTheme
import com.mousammohan.paymesh.ui.viewmodel.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.catch
import java.io.IOException

import java.time.LocalDate

@Composable
fun PayMeshApp(openIntentId: String?, shared: String?, consumeNotification: () -> Unit, dismissShare: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { PayMeshRepository(context.applicationContext) }
    var initial by remember { mutableStateOf<AppSettings?>(null) }
    var retry by remember { mutableIntStateOf(0) }
    var storageFailed by remember { mutableStateOf(false) }

    // Step 1: Splash — choreographed PayMesh logo animation only on #050403
    // (no border, no box, no frame, no extra text).
    var splashHoldDone by remember { mutableStateOf(false) }

    // Read the store before starting either collector. A failed read must not
    // launch a second failing coroutine or overwrite encrypted payment data.
    LaunchedEffect(retry) {
        storageFailed = false
        try {
            repo.reconcileStalePending()
            val current = repo.currentSettings()
            if (current.installCountOptIn) repo.updateSettings { it.copy(launchCount = it.launchCount + 1) }
            initial = current
        } catch (e: Exception) {
            android.util.Log.e("PayMesh", "Local storage unavailable during startup")
            storageFailed = true
        }
    }

    val loaded = initial
    val showSplash = loaded == null || (!splashHoldDone && !storageFailed)
    PayMeshTheme {
        AnimatedContent(
            targetState = showSplash,
            transitionSpec = {
                fadeIn(tween(240, easing = PayMeshMotion.EaseOut)) togetherWith
                    fadeOut(tween(200, easing = PayMeshMotion.EaseOut))
            },
            label = "splashToApp"
        ) { onSplash ->
            if (onSplash) {
                androidx.compose.material3.Surface(
                    Modifier.fillMaxSize(),
                    color = com.mousammohan.paymesh.ui.theme.ObsidianBg
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (storageFailed) {
                            Column(
                                Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                            ) {
                                PayMeshLogoMark(size = 72.dp)
                                Text("Cannot open local payment data. Check free space and try again. " +
                                    "Do not clear app data or repeat a payment without checking your bank.")
                                Button(onClick = { retry++ }) { Text("TRY AGAIN") }
                            }
                        } else {
                            PayMeshAnimatedLogoMark(
                                size = 104.dp,
                                onAnimationComplete = { splashHoldDone = true }
                            )
                        }
                    }
                }
            } else if (loaded != null) {
                LiveScreens(repo, loaded, openIntentId, shared, consumeNotification, dismissShare)
            }
        }
    }
}
@Composable
private fun LiveScreens(repo: PayMeshRepository, initial: AppSettings, openIntentId: String?, shared: String?,
                        consumeNotification: () -> Unit, dismissShare: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var blocked by remember { mutableStateOf(false) }
    fun runTask(task: suspend () -> Unit) {
        scope.launch {
            try { task() }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { error = "Could not complete this step. Check your bank before trying another payment." }
        }
    }
    fun update(change: (AppSettings) -> AppSettings) = runTask { repo.updateSettings(change) }
    val prefs by remember { repo.settings.catch { blocked = true } }.collectAsStateWithLifecycle(initial)
    val data by remember { repo.intents.catch { blocked = true } }.collectAsStateWithLifecycle(null)
    var today by remember { mutableStateOf(LocalDate.now()) }
    var photo by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(Unit) {
        photo = runCatching { profileImage(context) }.getOrNull()
        while (true) {
            delay(15_000)
            today = LocalDate.now()
            try { repo.reconcileStalePending() } catch (_: IOException) { blocked = true }
        }
    }
    if (blocked) {
        PayMeshTheme { Surface(Modifier.fillMaxSize()) {
            Text("Cannot open local records. Check your bank before paying again.", Modifier.padding(32.dp))
        } }
        return
    }
    val rows = data ?: return
    var day by remember { mutableStateOf<Int?>(null) }
    val state = remember(prefs, rows, today) { activityState(prefs, rows, today) }.copy(selectedHistoryDayIndex = day)
    val bank = state.selectedAccount
    val ready = bank != null && prefs.carrier.isNotBlank()
    var route by remember { mutableIntStateOf(if (initial.onboardingDone) 9 else 1) }
    val stack = remember { mutableStateListOf<Int>() }
    var activeId by remember { mutableStateOf(rows.firstOrNull { it.isPending }?.id) }
    val active = rows.find { it.id == activeId }
    val txn = state.transactions.find { it.localId == activeId }
    var draft by remember { mutableStateOf(PendingPaymentDraft()) }
    var setupScan by remember { mutableStateOf(true) }
    var carrier by remember(prefs.carrier) { mutableStateOf(prefs.carrier) }
    var phase by remember { mutableIntStateOf(0) }
    var modal by remember { mutableStateOf("") }
    var text by remember { mutableStateOf<String?>(null) }
    var manual by remember { mutableStateOf(false) }
    val voice = com.mousammohan.paymesh.BuildConfig.FLAVOR == "voice"
    var optIn by remember { mutableStateOf(false) }
    var matchingId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(rows) {
        matchingId = try { if (voice) repo.smsWindowIntentId() else null } catch (_: IOException) { null }
    }
    var inApp by remember { mutableStateOf(DialerRoleHelper.isInAppDialerReady(context)) }
    var hasCallPhone by remember { mutableStateOf(context.checkSelfPermission(CALL_PHONE) == PackageManager.PERMISSION_GRANTED) }
    var hasPhoneState by remember { mutableStateOf(context.checkSelfPermission(READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) }
    fun recheckAllPermissions() {
        inApp = DialerRoleHelper.isInAppDialerReady(context)
        hasCallPhone = context.checkSelfPermission(CALL_PHONE) == PackageManager.PERMISSION_GRANTED
        hasPhoneState = context.checkSelfPermission(READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
    }
    val allRequiredReady = inApp && hasCallPhone && hasPhoneState
    val callUi by InAppCallController.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { InAppCallController.loadPreferences(context) }
    val autoAnswer by InAppCallController.autoAnswer.collectAsStateWithLifecycle()
    val autoFill by InAppCallController.autoFill.collectAsStateWithLifecycle()
    val disclosureAccepted by InAppCallController.disclosureAccepted.collectAsStateWithLifecycle()
    var showDisclosure by remember { mutableStateOf(false) }
    val assist by PaymentCallAssist.state.collectAsStateWithLifecycle()
    val cadence by InAppCallController.cadence.collectAsStateWithLifecycle()
    val ivrSpeed by InAppCallController.ivrSpeed.collectAsStateWithLifecycle()
    val controls = callUi.takeIf { inApp && it.live }
    val roleAvailable = remember(context) { DialerRoleHelper.buildRoleRequestIntent(context) != null }
    val alerts = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (!allowed) error = "Incoming call alerts may be hidden. Allow PayMesh notifications in Android Settings."
    }
    var roleHelp by remember { mutableStateOf(false) }
    val gateCallPerms = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        recheckAllPermissions()
    }
    val roleRequest = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        recheckAllPermissions()
        if (!inApp) roleHelp = true
        if (inApp && android.os.Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            alerts.launch(POST_NOTIFICATIONS)
        }
    }
    fun requestPhoneRole() {
        val intent = DialerRoleHelper.buildRoleRequestIntent(context)
        if (intent == null) error = "This device does not offer a default phone role."
        else try {
            roleRequest.launch(intent)
        } catch (_: android.content.ActivityNotFoundException) {
            roleHelp = true
        }
    }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) recheckAllPermissions()
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    // Keep screen awake + secure while on active payment call / Processing screen (route 16).
    DisposableEffect(route) {
        val window = (context as? android.app.Activity)?.window
        if (route == 16 && window != null) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (route == 16 && window != null) {
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }
    DisposableEffect(route, inApp) {
        PayMeshInCallService.embedded = inApp && (route == 8 || route == 16)
        PaymentCallAssist.paymentVisible = inApp && (route == 16 || route == 27)
        onDispose {
            PaymentCallAssist.paymentVisible = false
            PayMeshInCallService.embedded = false
        }
    }
    LaunchedEffect(route, controls?.phase) {
        if (route == 8 && controls?.phase == VoicePhase.ACTIVE) phase = 1
    }
    var checking by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(PaymentCallProgress.STARTING) }
    var sawLiveCallOnRoute16 by remember { mutableStateOf(false) }
    LaunchedEffect(route) {
        if (route != 16) sawLiveCallOnRoute16 = false
    }
    // Prevent stuck Processing: once our in-app call disconnects and no callback window
    // is armed, move honestly to WAITING so user can report/verify the bank outcome.
    LaunchedEffect(route, inApp, callUi.phase, assist.waiting) {
        if (route != 16 || !inApp) return@LaunchedEffect
        if (callUi.live) {
            sawLiveCallOnRoute16 = true
            if (progress == PaymentCallProgress.STARTING) progress = PaymentCallProgress.ON_CALL
        } else if (sawLiveCallOnRoute16 && !assist.waiting && callUi.phase == VoicePhase.DISCONNECTED) {
            progress = PaymentCallProgress.WAITING
        }
    }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf("") }
    var contacts by remember { mutableStateOf(emptyList<ContactEntity>()) }
    var watcher by remember { mutableStateOf<CallStateWatcher?>(null) }
    fun stopWatch() { watcher?.stop(); watcher = null }
    DisposableEffect(Unit) { onDispose { stopWatch() } }
    var navDirection by remember { mutableIntStateOf(0) } // 1 = forward, -1 = back, 0 = tab crossfade
    val reduceMotion = rememberReduceMotion()
    fun go(next: Int) {
        if (next != route) {
            navDirection = 1
            stack.add(route)
            route = next
        }
    }
    fun root(next: Int = 9) {
        stopWatch()
        val tabs = setOf(9, 25, 28)
        navDirection = if (route in tabs && next in tabs) 0 else -1
        stack.clear()
        if (next != 9) stack.add(9)
        route = next
        day = null
    }
    fun back() {
        if (busy) return
        if (route == 16) {
            PaymentCallAssist.reset()
            if (controls != null && !controls.incoming) InAppCallController.act(controls.id, "end")
        }
        if (route == 6) carrier = prefs.carrier
        if (route == 8 || route == 16) stopWatch()
        navDirection = -1
        if (route in listOf(16, 17, 21)) root()
        else if (stack.isNotEmpty()) route = stack.removeAt(stack.lastIndex)
        else if (route != 1) root()
    }
    BackHandler(enabled = stack.isNotEmpty() || busy || route !in listOf(1, 9)) { back() }
    fun details(t: TransactionEntity) { activeId = t.localId; go(26) }
    fun bankPicked(name: String, network: String) = runTask {
        repo.updateSettings { it.copy(bankName = name, carrier = network) }
        carrier = network
        if (route == 22) back()
        go(7)
    }
    fun finishSetup() = runTask {
        repo.updateSettings { it.copy(onboardingDone = true, disclaimerAccepted = true,
            setupSkipped = !it.ivrTested) }
        root()
    }
    fun loadContacts() = runTask {
        contacts = ContactsRepository.load(context).mapIndexed { i, entry ->
            ContactEntity(i.toLong(), entry.name, computeInitials(entry.name), entry.mobile, "")
        }
        if (contacts.isEmpty()) error = "No eligible contacts found. Enter a mobile number instead."
        else go(19)
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) runTask { photo = profileImage(context, uri) }
    }
    fun granted(permission: String) = context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val next = pending
        pending = null
        if (result.isNotEmpty() && result.values.all { it }) next?.invoke()
        else error = "Permission unavailable. Allow it in Android settings to use this option."
    }
    fun request(vararg names: String, action: () -> Unit) {
        val missing = names.filterNot(::granted)
        if (missing.isEmpty()) action()
        else if (pending == null) {
            pending = action
            permissions.launch(missing.toTypedArray())
        }
    }
    fun selectContact() = request(READ_CONTACTS) { loadContacts() }

    fun setup(scan: Boolean) {
        setupScan = scan
        request(READ_PHONE_STATE, CALL_PHONE) {
            if (route != 7 || !ready) return@request
            stopWatch()
            phase = 0
            val phone = context.getSystemService(android.telephony.TelephonyManager::class.java)
            @Suppress("DEPRECATION")
            if (runCatching { phone?.callState }.getOrNull() != android.telephony.TelephonyManager.CALL_STATE_IDLE) {
                error = "An idle mobile line is required for setup."
                return@request
            }
            watcher = CallStateWatcher(context) { event ->
                if (route == 8 && phase < 2) {
                    if (event == CallPhase.OFFHOOK) phase = 1
                    if (phase == 1 && event == CallPhase.IDLE) phase = 2
                }
            }.also { it.start() }
            go(8)
            if (!Dialer.service(context, prefs.ivrNumber, prefs.primarySimSlot)) {
                back()
                error = "Could not start the bank call. Check your mobile service."
            }
        }
    }
    fun start(next: Int) {
        optIn = false
        draft = PendingPaymentDraft()
        manual = false
        if (next == 19) selectContact() else go(next)
    }
    fun review(value: PendingPaymentDraft) {
        draft = value

        go(if (value.source == PaySource.QR) 15 else 20)
    }
    fun send() {
        if (busy) return
        // Step 2: Mandatory non-dismissible permission gate — no bypass allowed.
        recheckAllPermissions()
        if (!allRequiredReady || !disclosureAccepted) {
            showDisclosure = true
            return
        }
        if (!ready || !prefs.ivrTested) {
            error = "Finish setup for this payment method before starting a bank session."
            go(if (ready) 7 else 6)
            return
        }
        val amount = Money(draft.fixedPaise ?: draft.amountRupees * 100)
        val rail = HandoffChannel.IVR_123PAY
        val service = prefs.ivrNumber
        val row = PaymentIntent(bankName = prefs.bankName, payee = draft.payeePhone,
            payeeName = draft.payeeName, amount = amount, note = draft.note, channel = rail,
            source = draft.origin, qrReference = draft.qr?.transactionRef.orEmpty(),
            merchantCode = draft.qr?.merchantCode.orEmpty())
        if (amount.paise > prefs.paymentLimit * 100L || BankSession.destination(row, service) == null) {
            error = "Check the recipient and amount. Calls support mobile numbers and whole rupees up to ₹4,999."
            return
        }
        if (rows.any { it.payee == row.payee && it.amount == row.amount &&
                it.displayStatus in listOf(PaymentStatus.MESSAGE_MATCHED, PaymentStatus.UNVERIFIED, PaymentStatus.NEEDS_REVIEW) &&
                System.currentTimeMillis() - it.updatedAtMillis < Rails.CONFIRMATION_WINDOW_MILLIS }) {
            error = "A similar payment is unresolved. Check your bank statement before paying again."
            root(27)
            return
        }
        // Step 11: No auto SMS read — confirmation comes from bank call announcement or manual SMS paste/share.
        val matchSms = false
        request(READ_PHONE_STATE, CALL_PHONE) {
            if (shared != null || route !in listOf(15, 20) || busy) return@request
            busy = true
            runTask {
                try {
                    val phone = context.getSystemService(android.telephony.TelephonyManager::class.java)
                    @Suppress("DEPRECATION")
                    if (runCatching { phone?.callState }.getOrNull() != android.telephony.TelephonyManager.CALL_STATE_IDLE) {
                        error = "Finish your current call before starting a payment."
                        return@runTask
                    }
                    val queued = repo.begin(row)
                    if (queued == null) {
                        error = "Check the waiting payment first. Do not pay twice."
                        root(27)
                        return@runTask
                    }
                    optIn = false
                    failure = ""
                    activeId = queued.id
                    root(16)
                    stopWatch()
                    progress = PaymentCallProgress.STARTING
                    watcher = CallStateWatcher(context) { event ->
                        if (route == 16 && activeId == queued.id) progress = progress.next(event)
                    }.also { it.start() }
                    val session = if (inApp) PaymentCallAssist.arm(context, queued, service) else null
                    val opened = Dialer.payment(context, queued, service, prefs.primarySimSlot, session)
                    if (!opened) PaymentCallAssist.reset()
                    withContext(NonCancellable) { repo.handoff(queued.id, opened, matchSms && granted(RECEIVE_SMS)) }
                    if (!opened) {
                        failure = "Android could not open the bank service. Check your mobile connection."
                        root(21)
                    }
                } finally { busy = false }
            }
        }
    }
    LaunchedEffect(openIntentId) {
        if (openIntentId != null) {
            activeId = openIntentId
            root(26)
            consumeNotification()
        }
    }
    LaunchedEffect(active?.displayStatus, route, busy) {
        if (busy || active == null || route !in listOf(16, 27)) return@LaunchedEffect
        when (active.displayStatus) {
            PaymentStatus.CONFIRMED -> if (route != 26) root(17)
            PaymentStatus.FAILED -> if (route != 26) {
                failure = active.failureReason ?: "Your bank reported a failure."
                draft = PendingPaymentDraft(fixedPaise = active.amount.paise, payeeName = active.payeeName)
                root(21)
            }
            PaymentStatus.NEEDS_REVIEW, PaymentStatus.MESSAGE_MATCHED -> if (route == 16 && failure.isEmpty()) root(26)
            else -> Unit
        }
    }
    val limit = minOf(prefs.paymentLimit.toLong(), Rails.IVR_APP_CAP_RUPEES)
    fun paste(t: TransactionEntity) { activeId = t.localId; modal = "paste" }
    fun markBankCallOutcome(id: String, succeeded: Boolean, reason: String = "Bank reported failure on call") = runTask {
        val saved = repo.finish(id) { row ->
            if (succeeded) row.copy(
                status = PaymentStatus.CONFIRMED,
                manuallyConfirmed = true,
                confirmationExcerpt = "Reported paid on bank call",
                updatedAtMillis = System.currentTimeMillis()
            ) else row.failed(reason)
        }
        if (saved != null) {
            activeId = id
            root(26)
        }
    }
    val toBank = { go(23) }
    val toHistory = { root(25) }
    val scanQr = { start(13) }
    val toPhone = { start(18) }
    val home = { root() }
    val shareGuide = { _: TransactionEntity -> modal = "share" }


    PayMeshTheme {
        CompositionLocalProvider(LocalPhoto provides photo) {
            PayMeshBackground {
                Box(Modifier.fillMaxSize().testTag("screen_" + route.toString().padStart(2, '0'))) {
                    AnimatedContent(
                        targetState = route,
                        transitionSpec = {
                            if (reduceMotion || navDirection == 0) {
                                fadeIn(tween(180, easing = PayMeshMotion.EaseOut)) togetherWith
                                    fadeOut(tween(140, easing = PayMeshMotion.EaseOut))
                            } else if (navDirection > 0) {
                                (fadeIn(tween(240, easing = PayMeshMotion.EaseOut)) +
                                    slideInHorizontally(tween(280, easing = PayMeshMotion.EaseOut)) { (it * 0.06f).toInt() }) togetherWith
                                    (fadeOut(tween(180, easing = PayMeshMotion.EaseOut)) +
                                        slideOutHorizontally(tween(220, easing = PayMeshMotion.EaseOut)) { -(it * 0.03f).toInt() })
                            } else {
                                (fadeIn(tween(220, easing = PayMeshMotion.EaseOut)) +
                                    slideInHorizontally(tween(260, easing = PayMeshMotion.EaseOut)) { -(it * 0.05f).toInt() }) togetherWith
                                    (fadeOut(tween(180, easing = PayMeshMotion.EaseOut)) +
                                        slideOutHorizontally(tween(220, easing = PayMeshMotion.EaseOut)) { (it * 0.04f).toInt() })
                            }
                        },
                        label = "paymeshRouteTransition"
                    ) { targetRoute ->
                        when (targetRoute) {
                            1 -> OnboardingScreen(state, { _, _ -> go(6) })
                            6 -> SetupBankCarrierScreen(bank, carrier, { carrier = it },
                                { name, _, _, network -> bankPicked(name, network) }, { go(22) }, ::back)
                            7 -> SetupPaymentsScreen(bank, carrier, prefs.ivrTested, prefs.ivrTested,
                                { setup(true) }, { setup(false) },
                                { if (prefs.ivrTested) finishSetup() else setup(true) },
                                ::finishSetup, ::back)
                            8 -> SetupCallingFullScreenPopup(bank, carrier,
                                if (setupScan) "Scan and pay" else "Pay a contact", phase,
                                { modal = if (phase == 2) "ready" else "locked" }, ::back, callState = controls)
                            9 -> HomeScreen(
                                state = state,
                                onAccountSwitcherClick = { go(6) },
                                onRefreshClick = toBank,
                                onScanQrClick = scanQr,
                                onPayContactClick = toPhone,
                                onBalanceClick = toBank,
                                onMiniStatementClick = { go(10) },
                                onWeeklyAnalyticsClick = toHistory,
                                onWaitingCardClick = { go(if (state.waitingTransactions.isEmpty()) 12 else 27) },
                                onSeeAllHistoryClick = toHistory,
                                onTransactionClick = ::details,
                                onProfileClick = { go(28) },
                                onHelpClick = { go(32) },
                                onReceiveClick = { root(33) },
                                onComingSoonClick = { modal = it }
                            )
                            33 -> {
                                val pmIdentity = remember(prefs.payMeshReceiveId, prefs.payMeshName, prefs.payMeshReceiveMobile) {
                                    PayMeshIdentity.ensureIdentity(
                                        existingId = prefs.payMeshReceiveId,
                                        existingName = prefs.payMeshName.ifBlank { state.settings.userName },
                                        existingMobile = prefs.payMeshReceiveMobile
                                    )
                                }
                                LaunchedEffect(pmIdentity.receiveId) {
                                    if (prefs.payMeshReceiveId != pmIdentity.receiveId) {
                                        update { it.copy(payMeshReceiveId = pmIdentity.receiveId, payMeshName = pmIdentity.displayName) }
                                    }
                                }
                                PayMeshReceiveScreen(
                                    identity = pmIdentity,
                                    onUpdateProfile = { newName, newMobile ->
                                        update { it.copy(payMeshName = newName, payMeshReceiveMobile = newMobile, payMeshReceiveId = pmIdentity.receiveId) }
                                    }
                                )
                            }
                            10 -> MiniStatementScreen(bank, state.transactions, state.weeklySummary.totalPaise,
                                state.weeklySummary, ::details, toHistory, ::back)
                            11 -> NotificationsScreen(state.notifications,
                                { update { it.copy(readUntil = System.currentTimeMillis().toString()) } }, ::back)
                            12 -> QuickActionsScreen(state.waitingTransactions.size, scanQr, toPhone,
                                { start(19) }, toBank, { go(10) }, { manual = true; go(13) }, { go(27) },
                                { modal = "paste" }, ::back)
                            13 -> ScanQrScreen(
                                manual = manual,
                                onScanned = { qr, origin ->
                                    if (!FeatureFlags.ORDINARY_UPI_QR_ENABLED && qr.vpa.isNotBlank()) {
                                        modal = "coming_soon_upi_qr"
                                    } else {
                                        draft = PendingPaymentDraft(
                                            payeeName = qr.payeeName.ifBlank { qr.vpa },
                                            payeeUpi = qr.vpa,
                                            amountRupees = qr.amount?.rupees ?: 0,
                                            note = qr.note,
                                            source = PaySource.QR,
                                            fixedPaise = qr.amount?.paise,
                                            qr = qr,
                                            origin = origin
                                        )
                                        go(14)
                                    }
                                },
                                onBackClick = ::back,
                                onPayMeshQrScanned = { pm ->
                                    if (pm.mobileDigits.isNotBlank()) {
                                        draft = PendingPaymentDraft(
                                            payeeName = pm.displayName,
                                            payeePhone = pm.mobileDigits,
                                            payeeUpi = "",
                                            source = PaySource.PHONE,
                                            origin = PaymentSource.QR_CAMERA
                                        )
                                        go(18)
                                    } else {
                                        root(33)
                                    }
                                },
                                onOpenReceiveQr = { root(33) }
                            )
                            14 -> AfterScanScreen(draft, bank, limit, ::review, ::back, onCheckBalanceClick = toBank)
                            15, 20 -> ConfirmPaymentScreen(draft, bank, state.settings.confirmationMode, { go(6) },
                                "123PAY Bank call · " + prefs.ivrNumber, {
                                    val airplaneOn = runCatching {
                                        android.provider.Settings.Global.getInt(
                                            context.contentResolver,
                                            android.provider.Settings.Global.AIRPLANE_MODE_ON, 0
                                        ) != 0
                                    }.getOrDefault(false)
                                    val sims = remember(hasPhoneState) { SimInfo.activeSims(context) }
                                    if (airplaneOn || sims.isEmpty()) {
                                        Text(
                                            if (airplaneOn) "Airplane mode is ON. Turn it off — 123PAY needs mobile signal (no internet needed)."
                                            else "No active SIM detected. Insert/enable your bank-registered SIM before calling.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = com.mousammohan.paymesh.ui.theme.ErrorCoral
                                        )
                                    } else {
                                        SimInfo.warnings(sims, prefs.primarySimSlot).forEach { w ->
                                            Text(w, style = MaterialTheme.typography.bodySmall, color = com.mousammohan.paymesh.ui.theme.AmberPeach)
                                        }
                                    }
                                    Text(
                                        "Small amount warning: test with ₹1–₹10 first. Max cap: ₹4,999. No internet needed.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.mousammohan.paymesh.ui.theme.AmberPeachBright
                                    )
                                    if (draft.qr?.isDynamic == true) Text("Dynamic QR: check with the merchant before making a separate mobile transfer.", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "No auto SMS read. After the call, PayMesh keeps the record on Waiting until you confirm what the bank announced or paste/share your bank SMS manually.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.mousammohan.paymesh.ui.theme.TextSecondary
                                    )
                                    if (inApp && autoAnswer) Text(
                                        "Auto-answer ON: single-use 90s callback window (caller ID unverified).",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (inApp && autoFill) Text(
                                        "Auto-DTMF ON: sends menu (1), mobile & amount, then stops before confirmation/PIN. Speaker ON, vol ≥ 70%. Call charges may apply.",
                                        style = MaterialTheme.typography.bodySmall
                                    ) else Text(
                                        "Continue calls the bank. Enter number and amount on the call keypad when asked. Call charges may apply.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }, ::send, ::back, onCheckBalanceClick = toBank)
                            16 -> PayingPopupScreen(
                                when {
                                    checking -> "Verifying local record"
                                    busy -> "Connecting"
                                    else -> progress.title
                                },
                                when {
                                    checking -> "Checking the payment record on this device."
                                    busy -> "Opening the bank service through Android."
                                    else -> progress.guidance
                                },
                                active, !busy && !checking && progress in listOf(
                                    PaymentCallProgress.STARTING, PaymentCallProgress.WAITING, PaymentCallProgress.REVIEW),
                                matchingId != null && matchingId == activeId && granted(RECEIVE_SMS),
                                { activeId?.let { id -> runTask { repo.stopMatching(id); matchingId = null } } },
                                {
                                    if (!checking) {
                                        checking = true
                                        runTask {
                                            try {
                                                repo.reconcileStalePending()
                                                val latest = repo.currentIntents().find { it.id == activeId }
                                                if (route == 16) root(if (latest?.isTerminal == true) 26 else 27)
                                            } finally { checking = false }
                                        }
                                    }
                                }, { modal = "paste" },
                                if (!busy && !checking) progress else null,
                                {
                                    progress = when (progress) {
                                        PaymentCallProgress.ON_CALL -> PaymentCallProgress.PIN_HELP
                                        PaymentCallProgress.PIN_HELP -> PaymentCallProgress.ON_CALL
                                        else -> progress
                                    }
                                }, callState = controls, onContinueWaiting = { root(27) },
                                waitingForCall = assist.waiting, cancelAnswer = { PaymentCallAssist.reset() },
                                onBankSaidSuccess = { activeId?.let { id -> markBankCallOutcome(id, true) } },
                                onBankSaidFailed = { activeId?.let { id -> markBankCallOutcome(id, false) } },
                                onLowBalance = { activeId?.let { id -> markBankCallOutcome(id, false, "Insufficient balance (reported on bank call)") } },
                                onKeepWaiting = { root(27) })
                            17 -> if (txn?.status == TransactionStatus.PAID)
                                PaymentSuccessScreen(txn, home, { root(26) })
                            18 -> PayPhoneNumberScreen(draft, bank, limit, { manual = true; go(13) }, ::selectContact, ::review, ::back)
                            19 -> ContactSelectionScreen(contacts, {
                                draft = draft.copy(payeePhone = it.phone, payeeName = it.name,
                                    origin = PaymentSource.CONTACT, source = PaySource.CONTACT)
                                back()
                                if (route != 18) go(18)
                            }, ::back)
                            21 -> PaymentFailedScreen(draft, failure,
                                { if (draft.payeePhone.isBlank() && draft.payeeUpi.isBlank()) root(26)
                                  else root(if (draft.source == PaySource.QR) 15 else 20) },
                                toBank, home)
                            22 -> BankSelectionScreen(carrier, { b, name -> bankPicked(b.name, name) }, ::back)
                            23 -> BalanceCheckScreen(bank, {
                                request(CALL_PHONE) {
                                    if (route == 23 && Dialer.service(context, prefs.ivrNumber, prefs.primarySimSlot)) go(24)
                                    else error = "Bank service unavailable."
                                }
                            }, ::back)
                            24 -> BalanceResultScreen(bank, { go(10) }, home)
                            25 -> HistoryScreen(state, onSelectDay = { day = it },
                                onTransactionClick = ::details, onRetryWaitingClick = ::details)
                            26 -> TransactionDetailsScreen(txn, shareGuide, ::paste, toBank, ::back,
                                matching = matchingId != null && matchingId == activeId && granted(RECEIVE_SMS),
                                stopMatching = { activeId?.let { id -> runTask { repo.stopMatching(id); matchingId = null } } },
                                onBankSaidSuccess = { t -> markBankCallOutcome(t.localId, true) },
                                onBankSaidFailed = { t -> markBankCallOutcome(t.localId, false) },
                                onLowBalance = { t -> markBankCallOutcome(t.localId, false, "Insufficient balance (reported on bank call)") })
                            27 -> PaymentWaitingScreen(state.waitingTransactions, shareGuide, ::paste,
                                ::details, toBank, ::back)
                            28 -> SettingsScreen(state, { picker.launch("image/*") }, { go(29) }, { go(30) },
                                { go(31) }, { go(32) }, { go(11) }, { go(1) })
                            29 -> BankSimSettingsScreen(state, { go(if (ready) 7 else 6) }, { go(6) }, ::back,
                                inApp = inApp, cadence = cadence, onTone = { InAppCallController.select(context, it) },
                                autoAnswerEnabled = autoAnswer, autoFillEnabled = autoFill,
                                onAutoAnswerChanged = { InAppCallController.setAutoAnswer(context, it) },
                                onAutoFillChanged = { InAppCallController.setAutoFill(context, it) },
                                enable = ::requestPhoneRole,
                                onOpenAppInfo = { roleHelp = true },
                                ivrNumber = prefs.ivrNumber,
                                onIvrNumberChanged = { num -> update { it.copy(ivrNumber = num) } },
                                ivrSpeed = ivrSpeed,
                                onIvrSpeedChanged = { preset -> InAppCallController.setIvrSpeed(context, preset) })
                            30 -> LanguageAlertsScreen(state, { modal = "share" }, ::back)
                            31 -> SecurityPrivacyScreen(state, { value -> update { it.copy(maskAmount = value) } },
                                { value -> update { it.copy(paymentLimit = value.toInt()) } },
                                { modal = "clear" }, ::back)
                            32 -> HelpAboutScreen(::back)
                        }
                    }
                    if (route == 9 || route == 33 || route == 25 || route == 28) {
                        val tab = when (route) {
                            33 -> "receive"
                            25 -> "history"
                            28 -> "settings"
                            else -> "home"
                        }
                        FloatingBottomNavBar(tab, {
                            root(when (it) {
                                "receive" -> 33
                                "settings" -> 28
                                "history" -> 25
                                else -> 9
                            })
                        }, scanQr, Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
            val body = shared ?: text
            if (roleHelp && !inApp) {
                AlertDialog(
                    onDismissRequest = {},
                    properties = androidx.compose.ui.window.DialogProperties(
                        dismissOnBackPress = false, dismissOnClickOutside = false
                    ),
                    title = { Text("Unlock Default Phone Access") },
                    text = {
                        Text(
                            "Android restricts Default Phone access for sideloaded APKs.\n\n" +
                                "1. Tap Open App Info\n" +
                                "2. Tap ⋮ top right → Allow restricted settings\n" +
                                "3. Confirm PIN / fingerprint\n" +
                                "4. Open Default Apps → Phone app → PayMesh\n" +
                                "5. Return and tap Check again"
                        )
                    },
                    confirmButton = {
                        Button(onClick = {
                            runCatching { context.startActivity(DialerRoleHelper.buildAppInfoIntent(context)) }
                        }) { Text("Open App Info") }
                    },
                    dismissButton = {
                        Row {
                            TextButton(onClick = {
                                runCatching { context.startActivity(DialerRoleHelper.buildDefaultAppsIntent(context)) }
                            }) { Text("Default Apps") }
                            TextButton(onClick = {
                                recheckAllPermissions()
                                if (inApp) roleHelp = false
                            }) { Text("Check again") }
                        }
                    }
                )
            } else if (error != null) {
                AlertDialog(onDismissRequest = { error = null }, text = { Text(error.orEmpty()) },
                    confirmButton = { TextButton(onClick = { error = null }) { Text("OK") } })
            } else if (!allRequiredReady || !disclosureAccepted || showDisclosure) {
                // Step 2: Full-screen Bento Required Permissions Gate (Stitch 02 1:1).
                // Non-dismissible; Continue stays locked until ALL required items are granted.
                val callPermsOk = hasCallPhone && hasPhoneState
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(com.mousammohan.paymesh.ui.theme.ObsidianBg)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .testTag("dialer_disclosure")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                            color = com.mousammohan.paymesh.ui.theme.BronzeBadgeBg,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                com.mousammohan.paymesh.ui.theme.HairlineBorder
                            )
                        ) {
                            Text(
                                text = "STEP 0 OF 2 · ANDROID SETUP",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = com.mousammohan.paymesh.ui.theme.AmberPeach,
                                    letterSpacing = 0.8.sp
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Text(
                            text = "Required Permissions",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = com.mousammohan.paymesh.ui.theme.PlusJakartaSans,
                                fontSize = 28.sp,
                                color = com.mousammohan.paymesh.ui.theme.TextPrimary
                            )
                        )
                        Text(
                            text = "PayMesh places 123PAY bank calls inside the app without mobile data. Grant both items below to continue.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = com.mousammohan.paymesh.ui.theme.TextSecondary
                        )

                        // Card 1: Call & Phone State (Mint when granted, Amber when pending)
                        val callBg = if (callPermsOk) com.mousammohan.paymesh.ui.theme.BentoMint
                        else com.mousammohan.paymesh.ui.theme.AmberPeach
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                                .background(callBg)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Call & Phone State",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                                    )
                                )
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                    color = com.mousammohan.paymesh.ui.theme.BentoInk
                                ) {
                                    Text(
                                        text = if (callPermsOk) "GRANTED" else "PENDING",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            color = com.mousammohan.paymesh.ui.theme.BentoCream
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Lets PayMesh dial 123PAY and read SIM slot status.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.8f)
                                )
                            )
                            if (!callPermsOk) {
                                Surface(
                                    onClick = { gateCallPerms.launch(arrayOf(CALL_PHONE, READ_PHONE_STATE)) },
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                    color = com.mousammohan.paymesh.ui.theme.BentoInk
                                ) {
                                    Text(
                                        text = "Allow call permissions",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = com.mousammohan.paymesh.ui.theme.BentoCream,
                                            letterSpacing = 0.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        // Card 2: Default Phone App (Mint when granted, Amber when pending)
                        val roleBg = if (inApp) com.mousammohan.paymesh.ui.theme.BentoMint
                        else com.mousammohan.paymesh.ui.theme.AmberPeach
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                                .background(roleBg)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Default Phone App",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                                    )
                                )
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                    color = com.mousammohan.paymesh.ui.theme.BentoInk
                                ) {
                                    Text(
                                        text = if (inApp) "GRANTED" else "PENDING",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            color = com.mousammohan.paymesh.ui.theme.BentoCream
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Keeps payment calls inside PayMesh with zero system popups.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = com.mousammohan.paymesh.ui.theme.BentoInk.copy(alpha = 0.8f)
                                )
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!inApp) {
                                    Surface(
                                        onClick = { requestPhoneRole() },
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                        color = com.mousammohan.paymesh.ui.theme.BentoInk
                                    ) {
                                        Text(
                                            text = "Open Default Apps",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = com.mousammohan.paymesh.ui.theme.BentoCream,
                                                fontSize = 12.5.sp,
                                                letterSpacing = 0.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { recheckAllPermissions() },
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                    color = com.mousammohan.paymesh.ui.theme.BentoCream
                                ) {
                                    Text(
                                        text = "Check again",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = com.mousammohan.paymesh.ui.theme.BentoInk,
                                            fontSize = 12.5.sp,
                                            letterSpacing = 0.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }

                        // Card 3: Restricted Settings guide
                        com.mousammohan.paymesh.ui.components.DarkBorderedCard(
                            cornerRadius = 22.dp,
                            backgroundColor = com.mousammohan.paymesh.ui.theme.CardSurface
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Restricted Settings on Android 13+",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                            color = com.mousammohan.paymesh.ui.theme.TextPrimary
                                        )
                                    )
                                    Surface(
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                        color = com.mousammohan.paymesh.ui.theme.CardSurfaceElevated,
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            com.mousammohan.paymesh.ui.theme.HairlineBorder
                                        )
                                    ) {
                                        Text(
                                            text = "GUIDE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                color = com.mousammohan.paymesh.ui.theme.TextMuted
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "If a toggle is greyed out, open App Info, tap the top-right 3-dot menu, and tap Allow restricted settings. Auto-answer (90s single-use window), auto-DTMF (stops before PIN), speaker ON (≥70%, restored after). No auto SMS read.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = com.mousammohan.paymesh.ui.theme.TextSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        onClick = {
                                            runCatching { context.startActivity(DialerRoleHelper.buildAppInfoIntent(context)) }
                                        },
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                        color = com.mousammohan.paymesh.ui.theme.CardSurfaceElevated,
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            com.mousammohan.paymesh.ui.theme.HairlineBorder
                                        )
                                    ) {
                                        Text(
                                            text = "Open App Info",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = com.mousammohan.paymesh.ui.theme.TextPrimary,
                                                letterSpacing = 0.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            runCatching { context.startActivity(DialerRoleHelper.buildDefaultAppsIntent(context)) }
                                        },
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                                        color = com.mousammohan.paymesh.ui.theme.CardSurfaceElevated,
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            com.mousammohan.paymesh.ui.theme.HairlineBorder
                                        )
                                    ) {
                                        Text(
                                            text = "Open Default Apps",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = com.mousammohan.paymesh.ui.theme.TextPrimary,
                                                letterSpacing = 0.sp
                                            ),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        com.mousammohan.paymesh.ui.components.PayMeshCapsuleButton(
                            label = "Continue",
                            enabled = allRequiredReady,
                            onClick = {
                                InAppCallController.acceptDisclosure(context)
                                showDisclosure = false
                            },
                            modifier = Modifier.testTag("permission_gate_continue")
                        )
                    }
                }
            } else if (body != null) {
                ReviewDialog(body, rows, repo, activeId, { dismissShare(); text = null }) { id ->
                    dismissShare()
                    text = null
                    activeId = id
                    root(26)
                }
            } else if (modal != "") {
                var pasted by remember(modal) { mutableStateOf("") }
                AlertDialog(onDismissRequest = { modal = "" }, title = { Text(when (modal) {
                    "phone" -> "Continue in Phone"
                    "share" -> "Share from Messages"
                    "locked" -> "Continue is locked"
                    "ready" -> "Did the bank finish setup?"
                    "clear" -> "Clear local history?"
                    "coming_soon_ussd" -> "USSD Runner (*99#) — Coming Soon"
                    "coming_soon_upi_id" -> "Pay by UPI ID — Coming Soon"
                    "coming_soon_upi_qr" -> "Ordinary UPI QR — Coming Soon"
                    else -> "Review bank SMS"
                }) }, text = {
                    when (modal) {
                        "phone" -> Text("Use Android’s call screen to continue. Never give a PIN to a caller. Only respond to prompts in a trusted bank session you started.")
                        "locked" -> Text("Finish the call first. If it never connected, cancel setup and check your network.")
                        "ready" -> Text("Continue only if the bank confirmed setup. You can set a PIN later in the bank session.")
                        "clear" -> Text("This permanently removes local payment records. Check your bank first.")
                        "share" -> Text("Select the original bank debit message, tap Share and choose PayMesh. Shared or pasted messages stay unverified. Never share a PIN or OTP.")
                        "coming_soon_ussd" -> Text("Inbuilt *99# USSD Runner is pending research and carrier compatibility. Android's public sendUssdRequest() API is single-shot only (no multi-step interactive menus), and Jio does not support *99#.")
                        "coming_soon_upi_id" -> Text("Direct Pay by UPI ID requires authorised NPCI/PSP/bank integration and is safely disabled while pending feasibility review.")
                        "coming_soon_upi_qr" -> Text("Ordinary UPI merchant QR payments (upi://pay) are marked Coming Soon while pending feasibility review. Use PayMesh Receive QR for user-to-user identity and Call to Pay (123PAY) for supported voice payments.")
                        else -> Column {
                            Text("Share the bank debit message from Messages to PayMesh, or paste below. Never include a PIN or OTP.")
                            OutlinedTextField(pasted, { pasted = it.take(4096) }, maxLines = 5)
                        }
                    }
                }, confirmButton = {
                    TextButton(onClick = {
                        when (modal) {
                            "ready" -> if (phase == 2) {
                                stopWatch()
                                runTask {
                                    repo.updateSettings { it.copy(ivrTested = true, setupSkipped = false) }
                                    back()
                                }
                            }
                            "paste" -> text = pasted
                            "clear" -> runTask { repo.clearHistory() }
                        }
                        modal = ""
                    }) { Text(when (modal) { "ready" -> "Continue"; "clear" -> "Clear"; "paste" -> "Review"; else -> "OK" }) }
                }, dismissButton = {
                    if (modal in listOf("paste", "ready", "clear"))
                        TextButton(onClick = { modal = "" }) { Text("Cancel") }
                })
            }
        }
    }
}
