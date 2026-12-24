package com.mousammohan.paymesh.ui

import android.Manifest.permission.*
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
    if (loaded == null) {
        PayMeshTheme {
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
        LiveScreens(repo, loaded, openIntentId, shared, consumeNotification, dismissShare)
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
    val callUi by InAppCallController.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { InAppCallController.loadPreferences(context) }
    val autoAnswer by InAppCallController.autoAnswer.collectAsStateWithLifecycle()
    val autoFill by InAppCallController.autoFill.collectAsStateWithLifecycle()
    val disclosureAccepted by InAppCallController.disclosureAccepted.collectAsStateWithLifecycle()
    var showDisclosure by remember { mutableStateOf(false) }
    val assist by PaymentCallAssist.state.collectAsStateWithLifecycle()
    val cadence by InAppCallController.cadence.collectAsStateWithLifecycle()
    val controls = callUi.takeIf { inApp && it.live }
    val roleAvailable = remember(context) { DialerRoleHelper.buildRoleRequestIntent(context) != null }
    // Activity-scoped choice survives rotation without persisting an opt-out across launches.
    var choiceMade by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(inApp) }
    val alerts = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (!allowed) error = "Incoming call alerts may be hidden. Allow PayMesh notifications in Android Settings."
    }
    var roleHelp by remember { mutableStateOf(false) }
    var systemPhone by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val roleRequest = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        inApp = DialerRoleHelper.isInAppDialerReady(context)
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
            error = "Android could not open the phone app chooser. Your current phone app is unchanged."
        }
    }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME)
                inApp = DialerRoleHelper.isInAppDialerReady(context)
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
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
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf("") }
    var contacts by remember { mutableStateOf(emptyList<ContactEntity>()) }
    var watcher by remember { mutableStateOf<CallStateWatcher?>(null) }
    fun stopWatch() { watcher?.stop(); watcher = null }
    DisposableEffect(Unit) { onDispose { stopWatch() } }
    fun go(next: Int) {
        if (next != route) { stack.add(route); route = next }
    }
    fun root(next: Int = 9) {
        stopWatch()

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
        // Inbuilt dialpad is mandatory for payments (new and old users):
        // Android still requires the user to grant ROLE_DIALER in the
        // system dialog; PayMesh cannot force it. Explore stays open.
        if (!disclosureAccepted) {
            showDisclosure = true
            return
        }
        if (!DialerRoleHelper.isInAppDialerReady(context)) {
            inApp = false
            error = "Payment cannot continue: PayMesh must be your default phone app. Tap Enable In-App Call Mode, or unlock it in App Info / Default Apps. Android will ask you to confirm the role."
            requestPhoneRole()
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
        val matchSms = voice && optIn && granted(RECEIVE_SMS)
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
                    key(route) {
                        when (route) {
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
                            9 -> HomeScreen(state, { go(6) }, toBank, scanQr, toPhone, toBank, { go(10) },
                                toHistory, { go(if (state.waitingTransactions.isEmpty()) 12 else 27) },
                                toHistory, ::details, { go(28) })
                            10 -> MiniStatementScreen(bank, state.transactions, state.weeklySummary.totalPaise,
                                state.weeklySummary, ::details, toHistory, ::back)
                            11 -> NotificationsScreen(state.notifications,
                                { update { it.copy(readUntil = System.currentTimeMillis().toString()) } }, ::back)
                            12 -> QuickActionsScreen(state.waitingTransactions.size, scanQr, toPhone,
                                { start(19) }, toBank, { go(10) }, { manual = true; go(13) }, { go(27) },
                                { modal = "paste" }, ::back)
                            13 -> ScanQrScreen(manual, { qr, origin ->
                                draft = PendingPaymentDraft(payeeName = qr.payeeName.ifBlank { qr.vpa },
                                    payeeUpi = qr.vpa, amountRupees = qr.amount?.rupees ?: 0,
                                    note = qr.note, source = PaySource.QR, fixedPaise = qr.amount?.paise,
                                    qr = qr, origin = origin)
                                go(14)
                            }, ::back)
                            14 -> AfterScanScreen(draft, bank, limit, ::review, ::back)
                            15, 20 -> ConfirmPaymentScreen(draft, bank, state.settings.confirmationMode, { go(6) },
                                "Bank call · " + prefs.ivrNumber, {
                                    if (voice) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(checked = optIn && granted(RECEIVE_SMS), onCheckedChange = { enabled ->
                                                if (!enabled) optIn = false
                                                else request(RECEIVE_SMS) { if (route == 15 || route == 20) optIn = true }
                                            })
                                            Text("Match incoming bank SMS for this payment")
                                        }
                                        Text("Optional · Android can deliver all incoming texts. PayMesh checks new bank texts locally for up to 10½ minutes. No inbox access or raw SMS storage. A match is unverified.",
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (draft.qr?.isDynamic == true) Text("Check with the merchant before making a separate mobile transfer.")
                                    if (inApp && autoAnswer) Text("Auto-answer is ON. After a short call, any caller on the same line could hear you within 90 seconds. Caller ID is unverified.")
                                    if (inApp && autoFill) Text("Continue calls the service and sends 1, mobile and amount on a timer. Verify the prompts and stop if they differ. Call charges may apply.")
                                    else Text("Continue calls the bank. Enter the number and amount on the call keypad when asked. Call charges may apply.",
                                        style = MaterialTheme.typography.bodySmall)
                                }, ::send, ::back)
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
                                waitingForCall = assist.waiting, cancelAnswer = { PaymentCallAssist.reset() })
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
                                stopMatching = { activeId?.let { id -> runTask { repo.stopMatching(id); matchingId = null } } })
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
                                onOpenAppInfo = { roleHelp = true })
                            30 -> LanguageAlertsScreen(state, { modal = "share" }, ::back)
                            31 -> SecurityPrivacyScreen(state, { value -> update { it.copy(maskAmount = value) } },
                                { value -> update { it.copy(paymentLimit = value.toInt()) } },
                                { modal = "clear" }, ::back)
                            32 -> HelpAboutScreen(::back)
                        }
                    }
                    if (route == 9 || route == 25 || route == 28) {
                        val tab = when (route) { 25 -> "history"; 28 -> "settings"; else -> "home" }
                        FloatingBottomNavBar(tab, {
                            root(when (it) { "settings" -> 28; "history" -> 25; else -> 9 })
                        }, scanQr, Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
            val body = shared ?: text
            if (roleHelp && !inApp) {
                AlertDialog(onDismissRequest = { roleHelp = false },
                    title = { Text("Unlock Default Phone Access") },
                    text = { Text("Android restricts Default Phone access for sideloaded APKs.\n\n1. Tap Open App Info\n2. Tap ⋮ top right → Allow restricted settings\n3. Confirm PIN/fingerprint\n4. Return and tap Enable In-App Call Mode (or Default Apps → Phone app → PayMesh)") },
                    confirmButton = {
                        Button(onClick = {
                            roleHelp = false
                            runCatching { context.startActivity(DialerRoleHelper.buildAppInfoIntent(context)) }
                        }) { Text("Open App Info") }
                    },
                    dismissButton = {
                        Row {
                            TextButton(onClick = {
                                roleHelp = false
                                runCatching { context.startActivity(DialerRoleHelper.buildDefaultAppsIntent(context)) }
                            }) { Text("Default Apps") }
                            TextButton(onClick = {
                                roleHelp = false
                                systemPhone = true
                                error = "Using the system phone app: payment cannot continue in PayMesh until PayMesh is set as your default phone app. You can still explore the app."
                            }) { Text("Use System Phone") }
                        }
                    })
            } else if (error != null) {
                AlertDialog(onDismissRequest = { error = null }, text = { Text(error.orEmpty()) },
                    confirmButton = { TextButton(onClick = { error = null }) { Text("OK") } })
            } else if ((!disclosureAccepted && !choiceMade && !callUi.live) || showDisclosure) {
                AlertDialog(
                    onDismissRequest = {},
                    properties = androidx.compose.ui.window.DialogProperties(
                        dismissOnBackPress = false, dismissOnClickOutside = false
                    ),
                    modifier = Modifier.testTag("dialer_disclosure"),
                    title = { Text("Before you pay with PayMesh") },
                    text = {
                        Text("PayMesh must be your default Phone app to pay. Android will ask you to confirm; without this permission, payment cannot continue (you can still explore the app).\n\n" +
                            "Auto-answer is ON: during a 90-second payment session after Continue, PayMesh answers one incoming call automatically. Any caller in that window could be answered, and caller ID is unverified. It disarms after one answer, timeout or cancel, and never answers outside a payment session.\n\n" +
                            "Auto-fill is ON: on the bank call PayMesh sends only the menu digit, the recipient mobile number and the amount you confirmed. You can stop it any time.\n\n" +
                            "When the bank voice asks for a PIN, you press it yourself on the generic inbuilt dialpad. PayMesh never stores, logs or sends your PIN.\n\n" +
                            if (voice) "SMS matching stays opt-in per payment." else "This build has no SMS permission; bank messages can be shared manually.")
                    },
                    confirmButton = {
                        Button(onClick = {
                            InAppCallController.acceptDisclosure(context)
                            showDisclosure = false
                            choiceMade = true
                            if (!DialerRoleHelper.isInAppDialerReady(context)) requestPhoneRole()
                        }) { Text("Accept and continue") }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showDisclosure = false
                            choiceMade = true
                            error = "Payment cannot continue without this permission. You can still explore PayMesh, and accept later from the payment screen."
                        }) { Text("Not now") }
                    }
                )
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
                    else -> "Review bank SMS"
                }) }, text = {
                    when (modal) {
                        "phone" -> Text("Use Android’s call screen to continue. Never give a PIN to a caller. Only respond to prompts in a trusted bank session you started.")
                        "locked" -> Text("Finish the call first. If it never connected, cancel setup and check your network.")
                        "ready" -> Text("Continue only if the bank confirmed setup. You can set a PIN later in the bank session.")
                        "clear" -> Text("This permanently removes local payment records. Check your bank first.")
                        "share" -> Text("Select the original bank debit message, tap Share and choose PayMesh. Shared or pasted messages stay unverified. Never share a PIN or OTP.")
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
