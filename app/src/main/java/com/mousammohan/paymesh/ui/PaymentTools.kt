package com.mousammohan.paymesh.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.mousammohan.paymesh.data.AppSettings
import com.mousammohan.paymesh.BuildConfig
import com.mousammohan.paymesh.domain.*
import com.mousammohan.paymesh.services.GuideOverlayService
import com.mousammohan.paymesh.telephony.Dialer
import com.mousammohan.paymesh.telephony.SimInfo
import kotlinx.coroutines.*
import java.io.IOException
import java.time.*
import java.time.format.DateTimeFormatter

@Composable
internal fun storageScope(): CoroutineScope {
    val context = LocalContext.current
    return rememberCoroutineScope {
        CoroutineExceptionHandler { _, e ->
            if (e !is IOException && e !is SecurityException) throw e
            android.os.Handler(context.mainLooper).post {
                Toast.makeText(context, "Action unavailable. Check pending payments, storage and permissions.", Toast.LENGTH_LONG).show()
            }
        }
    }
}

@Composable
internal fun Modifier.ambient(): Modifier {
    val bg = MaterialTheme.colorScheme.background
    return background(bg).drawWithCache {
        val glows = listOf(
            Brush.radialGradient(listOf(Peach.copy(.19f), Color.Transparent), Offset(0f,0f), size.width * .58f),
            Brush.radialGradient(listOf(Amber.copy(.09f), Color.Transparent), Offset(0f,size.height*.34f), size.width*.45f),
            Brush.radialGradient(listOf(Amber.copy(.18f), Color.Transparent), Offset(size.width,size.height), size.width*.72f))
        onDrawBehind { glows.forEach { drawRect(it) } }
    }
}

@Composable
private fun Mark() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Canvas(Modifier.size(30.dp)) {
            val points = listOf(.06f to .46f,.31f to .17f,.64f to .30f,.94f to .55f,.68f to .84f,.31f to .72f)
                .map { Offset(it.first*size.width,it.second*size.height) }
            points.forEachIndexed { i,p -> drawLine(Amber,p,points[(i+1)%6],1.5.dp.toPx()) }
            drawLine(Amber,points[1],points[5],1.5.dp.toPx())
            drawLine(Amber,points[2],points[4],1.5.dp.toPx())
            points.forEach { drawCircle(Peach,2.dp.toPx(),it) }
        }
        Text("PayMesh", fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = (-.7).sp)
    }
}

@Composable
private fun Reveal(delayMs: Int, content: @Composable () -> Unit) {
    val motion = LocalMotion.current
    var ready by remember { mutableStateOf(!motion) }
    LaunchedEffect(motion) { if (motion) delay(delayMs.toLong()); ready = true }
    val f by animateFloatAsState(if (ready) 1f else 0f, tween(if (motion) 290 else 0), label = "Reveal")
    Box(Modifier.fillMaxWidth().graphicsLayer { alpha = f; translationY = (1-f)*12.dp.toPx() }) { content() }
}

private data class Intro(val title: String, val highlight: String, val copy: String, val icon: ImageVector)

@Composable
internal fun OnboardingScreen(onDone: () -> Unit) {
    val pages = remember { listOf(
        Intro("Pay without", "mobile data.", "Scan a UPI QR or pay a phone number with your bank and a cellular signal.", Icons.Outlined.SignalCellularAlt),
        Intro("One bar", "is a start.", "Use your bank-registered SIM. Check service availability and charges with your operator.", Icons.Outlined.CellTower),
        Intro("Scan the QR.", "Check the name.", "Read the full UPI ID. A sticker can be replaced. Verify the name in the bank menu.", Icons.Outlined.QrCodeScanner),
        Intro("Pay using", "a phone number.", "Use 123PAY for a supported mobile number, including on Jio. Listen for the recipient name.", Icons.Outlined.Dialpad),
        Intro("Your PIN stays", "with your bank.", "Never enter a PIN to receive money. Hide the guide before using the bank prompt.", Icons.Outlined.Lock),
        Intro("Check your", "bank message.", "Share the debit SMS to PayMesh. Text can be forged. Always check your statement before paying again.", Icons.Outlined.Sms),
        Intro("Bank to bank.", "No wallet.", "PayMesh guides the handoff. Your bank moves the money. History stays encrypted on your phone.", Icons.Outlined.AccountBalance),
        Intro("Choose your", "bank and SIM.", "Test each route without sending money. No account or sign-in required.", Icons.Outlined.SimCard)
    ) }
    var index by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    val page = pages[index]
    val motion = LocalMotion.current
    androidx.activity.compose.BackHandler(index > 0) { index-- }
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Mark()
            Spacer(Modifier.weight(1f))
            if (index < 7) TextButton(onClick = onDone) { Text("Skip") }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            pages.indices.forEach { Box(Modifier.weight(1f).height(3.dp).background(if (it <= index) Amber else Edge, CircleShape)) }
        }
        AnimatedContent(page, modifier = Modifier.weight(1f).fillMaxWidth(), transitionSpec = {
            fadeIn(tween(if (motion) 250 else 0)) togetherWith fadeOut(tween(if (motion) 120 else 0))
        }, label = "Tutorial") { item ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
                Spacer(Modifier.height(22.dp))
                Box(Modifier.fillMaxWidth().heightIn(max = 325.dp).aspectRatio(1.19f)
                    .clip(RoundedCornerShape(34.dp)).background(Brush.radialGradient(listOf(Color(0xFF392417),Tile)))
                    .border(1.dp,Edge,RoundedCornerShape(34.dp)), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        for (x in 1..31) for (y in 1..25) drawCircle(Peach.copy(.12f),1.dp.toPx(),Offset(size.width*x/32,size.height*y/26))
                    }
                    if (item == pages.first()) DotZero() else Icon(item.icon,null,Modifier.size(106.dp),tint=Peach)
                    Row(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(22.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Offline UPI",color=Paper,style=MaterialTheme.typography.labelLarge)
                        Text("0${pages.indexOf(item)+1}  /  08",color=Peach,style=MaterialTheme.typography.labelMedium)
                    }
                    Text(if (item == pages.first()) "MOBILE DATA" else "PAYMESH   /   UPI", Modifier.align(Alignment.BottomCenter).padding(22.dp),
                        color = Quiet, letterSpacing = 2.sp, fontSize = 11.sp)
                }
                Spacer(Modifier.height(30.dp))
                Text(item.title,style=MaterialTheme.typography.displaySmall)
                Text(item.highlight,style=MaterialTheme.typography.displaySmall,color=MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(14.dp))
                Text(item.copy,style=MaterialTheme.typography.bodyLarge,color=MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(18.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (index > 0) TextButton(onClick = { index-- }) { Text("Back") }
            Button(onClick = { if (index == 7) onDone() else index++ },modifier = Modifier.weight(1f).heightIn(min=58.dp)) {
                Text(if (index == 7) "Set up PayMesh" else "Continue")
                Spacer(Modifier.width(10.dp)); Icon(Icons.Outlined.ArrowForward,null)
            }
        }
    }
}

@Composable
private fun DotZero() {
    Canvas(Modifier.fillMaxWidth(.71f).aspectRatio(2.15f)) {
        val step = size.width/17
        fun point(x: Int,y: Int,c:Color) = drawCircle(c,step*.39f, Offset((x+.5f)*step, size.height/2+(y-4)*step))
        for (x in 0..6) for (y in 0..8) if (((x==0||x==6)&&y in 1..7)||((y==0||y==8)&&x in 1..5)) point(x,y,Paper)
        for (i in 0..7) point(9+i,8-i,Amber)
        for (i in 0..1) for (j in 0..1) { point(9+i,j,Amber); point(15+i,7+j,Amber) }
    }
}

@Composable
internal fun AmberNavigation(current:Screen, go:(Screen)->Unit) {
    Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal=14.dp,vertical=10.dp)
        .background(Color(0xFF0D0D0B),CircleShape).border(1.dp,Edge,CircleShape).padding(6.dp),
        verticalAlignment=Alignment.CenterVertically) {
        listOf(Triple(Screen.HOME, Icons.Outlined.Home, "Home"),Triple(Screen.HISTORY,Icons.Outlined.History,"Activity"),
            Triple(Screen.SCAN, Icons.Outlined.QrCodeScanner,"Scan"),Triple(Screen.INSIGHTS, Icons.Outlined.BarChart,"Insights"),
            Triple(Screen.SETTINGS, Icons.Outlined.PersonOutline,"Profile")).forEach { (target,icon,name) ->
            val selected = current == target
            val scan = target == Screen.SCAN
            val tint by animateColorAsState(if (selected) Peach else Quiet, tween(if(LocalMotion.current) 200 else 0), label="Selected destination")
            val width by animateDpAsState(if(selected) 16.dp else 0.dp, tween(if(LocalMotion.current) 200 else 0),label="Indicator")
            Column(Modifier.weight(1f).clip(CircleShape).clickable { go(target) }
                .semantics { this.selected = selected }.heightIn(min=54.dp), horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.Center) {
                if (scan) Box(Modifier.size(52.dp).background(Amber,CircleShape),contentAlignment=Alignment.Center) {
                    Icon(icon,name,Modifier.size(26.dp),Ink)
                } else {
                    Icon(icon,null,tint=tint)
                    Text(name,fontSize=10.sp,lineHeight=15.sp,color=tint)
                    Box(Modifier.width(width).height(2.dp).background(Amber))
                }
            }
        }
    }
}

@Composable
private fun Action(icon:ImageVector, name:String, active:Boolean=false, click:()->Unit) {
    val touch = remember { MutableInteractionSource() }
    val down by touch.collectIsPressedAsState()
    val scale by animateFloatAsState(if (down && LocalMotion.current) .93f else 1f,label="Press")
    Column(Modifier.scale(scale).clip(RoundedCornerShape(18.dp)).clickable(touch, null, onClick=click).padding(vertical=6.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(54.dp).background(if(active) Amber else MaterialTheme.colorScheme.surfaceVariant,CircleShape),contentAlignment=Alignment.Center) {
            Icon(icon,null,tint=if(active) Ink else MaterialTheme.colorScheme.onSurface)
        }
        Text(name,style=MaterialTheme.typography.labelMedium)
    }
}

private fun PaymentIntent.month() = YearMonth.from(Instant.ofEpochMilli(createdAtMillis).atZone(ZoneId.systemDefault()))
private val summaryLabel get() = if (BuildConfig.AUTO_SMS) "Bank SMS matched" else "Message matches · unverified"
private fun PaymentIntent.inSummary() = if (BuildConfig.AUTO_SMS)
    displayStatus == PaymentStatus.CONFIRMED else status == PaymentStatus.MESSAGE_MATCHED

private fun List<PaymentIntent>.sumText() = PaymentRules.total(this)?.display() ?: "Total unavailable"

@Composable
internal fun Dashboard(settings: AppSettings, rows: List<PaymentIntent>, navigate:(Screen)->Unit,
                       open:(String)->Unit, enterId:(String)->Unit) {
    var phone by remember { mutableStateOf(false) }
    var typeId by remember { mutableStateOf(false) }
    var vpa by remember { mutableStateOf("") }
    val confirmed = remember(rows) { rows.filter { it.inSummary() } }
    val month = YearMonth.now()
    val pending = rows.count { it.isPending || it.status == PaymentStatus.NEEDS_REVIEW }
    val greeting = when(LocalTime.now().hour) { in 0..11 -> "Good morning"; in 12..17 -> "Good afternoon"; else -> "Good evening" }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal=20.dp,vertical=16.dp),
        verticalArrangement=Arrangement.spacedBy(18.dp)) {
        Reveal(0) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Mark()
                    Text(greeting, color = MaterialTheme.colorScheme.onSurfaceVariant, style=MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick={navigate(Screen.ALERTS)}) { Icon(Icons.Outlined.Notifications,"Notifications") }
                IconButton(onClick={navigate(Screen.SETTINGS)}, modifier=Modifier.background(MaterialTheme.colorScheme.surfaceVariant,CircleShape)) {
                    Icon(Icons.Outlined.PersonOutline,"Profile")
                }
            }
        }
        Reveal(45) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF2D2119),Tile,Color(0xFF100F0D))))
                .border(1.dp,Edge,RoundedCornerShape(30.dp)).padding(20.dp), verticalArrangement=Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().clickable { navigate(Screen.SETUP) },verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccountBalance,null,tint=Peach,modifier=Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(settings.bankName.ifBlank { "Set up bank & SIM" },color=Paper,modifier=Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight,null,tint=Quiet)
                }
                HorizontalDivider(color=Edge)
                Text("$summaryLabel · all time",color=Quiet,style=MaterialTheme.typography.bodySmall)
                Text(confirmed.sumText(),style=MaterialTheme.typography.displaySmall,color=Paper, fontWeight=FontWeight.SemiBold)
                Text("This month  ${confirmed.filter { it.month()==month }.sumText()}    /    Last  ${confirmed.filter { it.month()==month.minusMonths(1) }.sumText()}",
                    style=MaterialTheme.typography.bodySmall,color=Peach)
                Text("Personal records only · no wallet balance",style=MaterialTheme.typography.labelMedium,color=Quiet)
            }
        }
        Reveal(85) {
            Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(Modifier.background(MaterialTheme.colorScheme.surface,CircleShape).padding(4.dp)) {
                    listOf("QR Pay","Phone Pay").forEachIndexed { i, name ->
                        val chosen = (i==1)==phone
                        val fill by animateColorAsState(if(chosen) Amber else Color.Transparent,
                            tween(if(LocalMotion.current) 190 else 0),label="Payment mode")
                        Box(Modifier.weight(1f).heightIn(min=48.dp).background(fill,CircleShape).clip(CircleShape)
                            .clickable { phone=i==1 }.semantics { selected=chosen },contentAlignment=Alignment.Center) {
                            Text(name, color=if(chosen) Ink else MaterialTheme.colorScheme.onSurface,fontWeight=FontWeight.SemiBold)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween) {
                    Action(Icons.Outlined.QrCodeScanner,"Scan QR",!phone) { navigate(Screen.SCAN) }
                    Action(Icons.Outlined.Phone,"Phone",phone) { navigate(Screen.PAY_CONTACT) }
                    Action(Icons.Outlined.Dialpad,"Dialpad") { navigate(Screen.DIALPAD) }
                    Action(Icons.Outlined.AccountBalance,"Balance") { navigate(Screen.BANK) }
                }
                OutlinedButton(onClick={ if(phone) navigate(Screen.PAY_CONTACT) else typeId=true },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
                    Text(if(phone) "Enter number or choose contact" else "Enter a UPI ID")
                }
            }
        }
        Reveal(120) {
            Column(verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surface)
                    .clickable { navigate(Screen.QUEUE) }.padding(16.dp),verticalAlignment=Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule,null,tint=Amber)
                    Spacer(Modifier.width(12.dp))
                    Text("Queue & review",Modifier.weight(1f))
                    Text("$pending",color=MaterialTheme.colorScheme.primary)
                    Icon(Icons.Outlined.ChevronRight,null)
                }
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("Recent activity",Modifier.weight(1f),style=MaterialTheme.typography.titleLarge)
                    TextButton(onClick={navigate(Screen.HISTORY)}) { Text("See all") }
                }
                if (rows.isEmpty()) Text("Your payment records will appear here.",color=MaterialTheme.colorScheme.onSurfaceVariant)
                rows.take(5).forEachIndexed { i,row -> key(row.id) { Reveal(130+i*30) { PaymentRow(row) { open(row.id) } } } }
            }
        }
    }
    if(typeId) AlertDialog(onDismissRequest={typeId=false},title={Text("Enter UPI ID")},
        text={ OutlinedTextField(vpa,{vpa=it.take(100)},singleLine=true,label={Text("name@bank")}) },
        confirmButton={TextButton(enabled=UpiQrParser.isValidVpa(vpa),onClick={enterId(vpa.trim())}) { Text("Continue") }},
        dismissButton={TextButton(onClick={typeId=false}) { Text("Cancel") }})
}

@Composable
internal fun Insights(rows:List<PaymentIntent>) {
    var span by remember { mutableIntStateOf(6) }
    val end = YearMonth.now()
    val months = remember(span,end) { (span-1 downTo 0).map { end.minusMonths(it.toLong()) } }
    val data = remember(rows,months) { rows.filter { it.month() in months } }
    val confirmed = data.filter { it.inSummary() }
    val totals = months.map { m -> PaymentRules.total(confirmed.filter { it.month()==m }) }
    if (totals.any { it == null }) {
        Text("Total unavailable. Check individual records in Activity.", Modifier.padding(24.dp))
        return
    }
    val values = totals.filterNotNull().map { it.paise }
    val maximum = (values.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val motion = LocalMotion.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(span,motion) {
        progress.snapTo(0f)
        progress.animateTo(1f,tween(if(motion) 560 else 0))
    }
    ScreenColumn {
        Text(summaryLabel,style=MaterialTheme.typography.labelLarge)
        Text(confirmed.sumText(),style=MaterialTheme.typography.displaySmall)
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            listOf(3,6,12).forEach { n -> FilterChip(span==n,{ span=n },label={ Text("$n mo") }) }
        }
        val labels = months.map { it.format(DateTimeFormatter.ofPattern(if(span==12) "MMMMM" else "MMM")) }
        Column(Modifier.fillMaxWidth().background(Tile,RoundedCornerShape(26.dp)).padding(18.dp)) {
            Canvas(Modifier.fillMaxWidth().height(190.dp).semantics {
                contentDescription = months.indices.joinToString { "${months[it]} ${Money(values[it]).display()}" }
            }) {
                val w = size.width/span
                val gap = minOf(w/4.5f,size.height/21f)
                for ((i,v) in values.withIndex()) {
                    val count = if (v==0L) 0 else kotlin.math.ceil(20.0*v/maximum*progress.value).toInt()
                    for (r in 0 until 20) for (col in -1..1)
                        drawCircle(if(r>=count) Edge else if(i==span-1) Amber else Paper,
                            gap*.36f,Offset(w*(i+.5f)+col*gap,size.height-(r+.75f)*size.height/20))
                }
            }
            Row(Modifier.fillMaxWidth()) { labels.forEach { Box(Modifier.weight(1f),contentAlignment=Alignment.Center) { Text(it,color=Quiet,fontSize=11.sp) } } }
        }
        if(confirmed.isEmpty()) Text("No matches in this period.")
        Text("By route",style=MaterialTheme.typography.titleLarge)
        for ((channel,label) in listOf(HandoffChannel.USSD_99 to "*99#", HandoffChannel.IVR_123PAY to "123PAY")) {
            val part = confirmed.filter { it.channel==channel }
            Text("$label   ·   ${part.size}   ·   ${part.sumText()}")
            LinearProgressIndicator(progress={progress.value * part.size / confirmed.size.coerceAtLeast(1)},modifier=Modifier.fillMaxWidth())
        }
        Text("Other records",style=MaterialTheme.typography.titleLarge)
        data.filter { !it.inSummary() }.groupBy { it.displayStatus }.forEach { (status, list) ->
            Text("${statusLabel(status)} · ${list.size} · ${list.sumText()}")
        }
        Text(if (BuildConfig.AUTO_SMS) "Shared and pasted messages are excluded from the matched bank SMS total." else "Shared and pasted text can be edited. Check your bank statement to verify settlement.")
    }
}

@Composable
internal fun PaymentReview(row:PaymentIntent, settings:AppSettings, cancel:()->Unit, proceed:()->Unit) {
    val context=LocalContext.current
    val sims=SimInfo.activeSims(context)
    val ussd=row.channel==HandoffChannel.USSD_99
    val tested=if(ussd) settings.ussdTested else settings.ivrTested
    AlertDialog(onDismissRequest=cancel,title={Text("Review payment")}, text={
        Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Text(row.amount.display(),style=MaterialTheme.typography.headlineMedium)
            Text(row.payee, fontWeight=FontWeight.Bold)
            if(row.payeeName.isNotBlank()) Text(row.payeeName)
            if(row.qrReference.isNotBlank()) Text("Merchant reference · ${row.qrReference}")
            Text(if(ussd) "*99# · Send money" else "123PAY · ${settings.ivrNumber}")
            if(!tested) Text("Untested route. Verify service availability before using it.",color=MaterialTheme.colorScheme.error)
            SimInfo.warnings(sims,settings.primarySimSlot,ussd).forEach { Text(it) }
            Text("Check the SIM and the recipient shown by your bank. Opening the dialler does not confirm payment.")
        }
    }, confirmButton={ TextButton(onClick=proceed) { Text(if(tested) "Open dialler" else "Continue untested") } },
        dismissButton={ TextButton(onClick=cancel) { Text("Back") } })
}

@Composable
internal fun BankGuide(settings:AppSettings) {
    val context=LocalContext.current
    var opened by remember { mutableStateOf<Boolean?>(null) }
    ScreenColumn {
        Text(settings.bankName.ifBlank { "Your bank" },style=MaterialTheme.typography.headlineMedium)
        InfoCard("Balance inquiry","From the registered SIM choose Check Balance in the *99# menu. Hide any guide before entering a PIN.")
        InfoCard("Mini statement","Choose Transactions or Last transactions if available. On Jio use your bank’s phone service or check the 123PAY options.")
        Button(onClick={opened=Dialer.dialUssd(context,settings.ussdCode)},modifier=Modifier.fillMaxWidth()) { Text("Open ${settings.ussdCode}") }
        OutlinedButton(onClick={opened=Dialer.dialIvr(context,settings.ivrNumber)},modifier=Modifier.fillMaxWidth()) { Text("123PAY · Jio") }
        opened?.let {
            Text(if(it) "The dialler opened. Only your bank can display the result. If nothing appeared, check network coverage and SIM selection before retrying."
                else "Dialler unavailable. Check the phone app or use your bank’s official number.")
        }
        if(!GuideOverlayService.canDraw(context)) TextButton(onClick={
            runCatching { context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:" + context.packageName))) }
                .onFailure { Toast.makeText(context,"Open app permissions in Settings.",Toast.LENGTH_LONG).show() }
        }) { Text("Allow floating guide") }
    }
}

@Composable
internal fun Updates(rows:List<PaymentIntent>, open:(PaymentIntent)->Unit) {
    ScreenColumn {
        Text("Recent payment updates",style=MaterialTheme.typography.titleLarge)
        if(rows.isEmpty()) Text("No payment updates yet.")
        rows.take(25).forEach { row -> PaymentRow(row) { open(row) } }
    }
}

@Composable
internal fun Help() {
    ScreenColumn {
        InfoCard("How do I check a debit?", "Share a bank SMS from Messages to PayMesh, then review the sender and reference. A shared message can be edited. Check your statement.")
        InfoCard("No response?", "Review the queue and bank statement. Never retry just because a call ended. *99# requires a supported SIM. For Jio try 123PAY.")
        InfoCard("Terms of use", "PayMesh is a local guide. Your bank and carrier determine availability, fees and transaction limits. PayMesh cannot move funds, reverse payments or see balances.")
        InfoCard("Report a problem", "For an unexpected debit, contact your bank immediately. For an app issue visit github.com/mousammohan/PayMesh/issues. Never post account details or messages.")
    }
}
