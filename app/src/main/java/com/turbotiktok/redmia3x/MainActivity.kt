package com.turbotiktok.redmia3x

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.os.SystemClock
import android.os.storage.StorageManager
import android.provider.Settings
import android.view.WindowManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.StatFs
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Bg = Color(0xFF080B12)
private val Panel = Color(0xFF111927)
private val Cyan = Color(0xFF00E5FF)
private val Green = Color(0xFF35E69A)
private val Amber = Color(0xFFFFC24B)
private val Red = Color(0xFFFF5C6C)
private val Muted = Color(0xFF91A0B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TurboApp() }
    }
}

data class DeviceStats(
    val totalRam: String,
    val availableRam: String,
    val usedRamPercent: Int,
    val lowMemory: Boolean,
    val freeStorage: String,
    val totalStorage: String,
    val freeStorageBytes: Long,
    val storageFreePercent: Int,
    val batteryPercent: String,
    val batteryLevel: Int,
    val batteryStatus: String,
    val charging: Boolean,
    val temperature: String,
    val temperatureC: Float?,
    val network: String,
    val networkDetail: String,
    val internetValidated: Boolean,
    val metered: Boolean,
    val updatedAt: String
)

enum class Severity { GOOD, WATCH, ACTION }

data class Recommendation(
    val title: String,
    val detail: String,
    val severity: Severity
)

data class DiagnosticResult(
    val score: Int,
    val recommendations: List<Recommendation>
)

@Composable
private fun TurboApp() {
    val context = LocalContext.current
    var stats by remember { mutableStateOf(readStats(context)) }
    var notice by remember { mutableStateOf("Run Smart Check to get recommendations based on your phone's live readings.") }
    var diagnostic by remember { mutableStateOf<DiagnosticResult?>(null) }
    val ramHistory = remember { mutableStateListOf<Int>() }

    LaunchedEffect(Unit) {
        while (true) {
            stats = readStats(context)
            ramHistory.add(stats.usedRamPercent)
            while (ramHistory.size > 30) ramHistory.removeAt(0)
            delay(2000)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, secondary = Green, background = Bg, surface = Panel,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(modifier = Modifier.fillMaxSize().background(Bg), containerColor = Bg) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().background(Bg).padding(padding)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("TIKTOK", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("TURBO  /  REDMI EDITION", color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = Color(0xFF103329), shape = RoundedCornerShape(30.dp)) {
                        Text("● NON-ROOT", color = Green, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Surface(color = Panel, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("DEVICE PROFILE", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("REDMI A3x", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("3 GB RAM  •  Android ${Build.VERSION.RELEASE}  •  Gaming Neon", color = Muted, fontSize = 12.sp)
                        Text(deviceExtraLine(context), color = Muted, fontSize = 11.sp)
                        LinearProgressIndicator(progress = { stats.usedRamPercent / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = if (stats.lowMemory) Red else Cyan, trackColor = Color(0xFF263447))
                        Text("Memory in use: ${stats.usedRamPercent}%  •  Available: ${stats.availableRam}", color = Muted, fontSize = 11.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("LIVE DEVICE MONITOR", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Updated ${stats.updatedAt}", color = Muted, fontSize = 10.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("RAM", stats.totalRam, "${stats.availableRam} free", Icons.Default.Memory, Modifier.weight(1f))
                    MetricCard("STORAGE", stats.freeStorage, "of ${stats.totalStorage} free (${stats.storageFreePercent}%)", Icons.Default.Storage, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard("BATTERY", stats.batteryPercent, stats.batteryStatus, Icons.Default.BatteryChargingFull, Modifier.weight(1f))
                    MetricCard("TEMP", stats.temperature, "battery sensor", Icons.Default.Thermostat, Modifier.weight(1f))
                }
                MetricCard("NETWORK", stats.network, stats.networkDetail, Icons.Default.NetworkCheck, Modifier.fillMaxWidth())

                Surface(color = Panel, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("RAM HISTORY (LAST MINUTE)", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        RamGraph(ramHistory)
                        Text("Now ${stats.usedRamPercent}%  •  Peak ${ramHistory.maxOrNull() ?: stats.usedRamPercent}%", color = Muted, fontSize = 11.sp)
                    }
                }

                TikTokCard(context, onNotice = { notice = it })

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickButton("BATTERY", Modifier.weight(1f)) { openSettings(context, Settings.ACTION_BATTERY_SAVER_SETTINGS, onNotice = { notice = it }) }
                    QuickButton("STORAGE", Modifier.weight(1f)) { openSettings(context, Settings.ACTION_INTERNAL_STORAGE_SETTINGS, onNotice = { notice = it }) }
                    QuickButton("WI-FI", Modifier.weight(1f)) { openSettings(context, Settings.ACTION_WIFI_SETTINGS, onNotice = { notice = it }) }
                }

                Button(
                    onClick = {
                        val fresh = readStats(context)
                        stats = fresh
                        diagnostic = diagnose(fresh)
                        notice = "Check complete at ${fresh.updatedAt}. No processes were killed and no settings were changed."
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color(0xFF001016))
                ) {
                    Icon(Icons.Default.CleaningServices, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("RUN SMART CHECK", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }

                OutlinedButton(
                    onClick = { launchTikTok(context, onMissing = { notice = it }) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Cyan),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Panel, contentColor = Cyan)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Cyan)
                    Spacer(Modifier.width(7.dp))
                    Text("OPEN TIKTOK", color = Cyan, fontWeight = FontWeight.Bold)
                }

                Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(if (diagnostic == null) "SMART ASSISTANT" else "CHECK RESULT", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            diagnostic?.let {
                                Text("Score ${it.score}/100", color = scoreColor(it.score), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                        Text(notice, color = Color(0xFFD5DFEA), fontSize = 12.sp)
                        diagnostic?.recommendations?.forEach { recommendation ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier.padding(top = 4.dp).size(9.dp)
                                        .background(severityColor(recommendation.severity), CircleShape)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(recommendation.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(recommendation.detail, color = Muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                Text("Phase 3 • TikTok check • No fake RAM boost", color = Muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, detail: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(color = Panel, shape = RoundedCornerShape(17.dp), modifier = modifier) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(title, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Text(value, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 10.sp)
        }
    }
}

private fun severityColor(severity: Severity): Color = when (severity) {
    Severity.GOOD -> Green
    Severity.WATCH -> Amber
    Severity.ACTION -> Red
}

private fun scoreColor(score: Int): Color = when {
    score >= 85 -> Green
    score >= 65 -> Amber
    else -> Red
}

private fun diagnose(stats: DeviceStats): DiagnosticResult {
    val recommendations = mutableListOf<Recommendation>()

    when {
        stats.lowMemory || stats.usedRamPercent >= 85 -> recommendations += Recommendation(
            "RAM is under pressure",
            "Memory use is ${stats.usedRamPercent}% with ${stats.availableRam} available. Close apps you are not using from Recents, then open TikTok again. This app cannot force-free RAM without root.",
            Severity.ACTION
        )
        stats.usedRamPercent >= 70 -> recommendations += Recommendation(
            "RAM use is high",
            "Memory use is ${stats.usedRamPercent}%. TikTok should still run, but closing unused apps can reduce reloads on this 3 GB phone.",
            Severity.WATCH
        )
        else -> recommendations += Recommendation(
            "RAM looks healthy",
            "Memory use is ${stats.usedRamPercent}% with ${stats.availableRam} available.",
            Severity.GOOD
        )
    }

    val freeGb = stats.freeStorageBytes / (1024.0 * 1024.0 * 1024.0)
    when {
        freeGb < 2.0 || stats.storageFreePercent < 5 -> recommendations += Recommendation(
            "Storage is almost full",
            "Only ${stats.freeStorage} is free. Delete large unused videos or app data in Settings before recording or downloading more.",
            Severity.ACTION
        )
        freeGb < 5.0 || stats.storageFreePercent < 15 -> recommendations += Recommendation(
            "Storage is getting low",
            "${stats.freeStorage} free (${stats.storageFreePercent}%). Freeing some space can help updates and video caching.",
            Severity.WATCH
        )
        else -> recommendations += Recommendation(
            "Storage looks healthy",
            "${stats.freeStorage} free (${stats.storageFreePercent}% of ${stats.totalStorage}).",
            Severity.GOOD
        )
    }

    when {
        stats.batteryLevel in 0..15 && !stats.charging -> recommendations += Recommendation(
            "Battery is low",
            "Battery is ${stats.batteryPercent}. Charge the phone before a long TikTok session.",
            Severity.ACTION
        )
        stats.batteryLevel in 16..30 && !stats.charging -> recommendations += Recommendation(
            "Battery is getting low",
            "Battery is ${stats.batteryPercent}. Lower screen brightness if you need it to last longer.",
            Severity.WATCH
        )
        stats.charging -> recommendations += Recommendation(
            "Battery is charging",
            "Battery is ${stats.batteryPercent} and charging. Heavy use while charging can raise temperature.",
            Severity.GOOD
        )
        else -> recommendations += Recommendation(
            "Battery looks healthy",
            "Battery is ${stats.batteryPercent}.",
            Severity.GOOD
        )
    }

    val temp = stats.temperatureC
    when {
        temp == null -> recommendations += Recommendation(
            "Temperature unavailable",
            "This phone did not expose a battery temperature value right now.",
            Severity.WATCH
        )
        temp >= 45f -> recommendations += Recommendation(
            "Phone is hot",
            "Battery temperature is ${stats.temperature}. Stop heavy use, remove the cover if you use one, and let the phone cool down.",
            Severity.ACTION
        )
        temp >= 40f -> recommendations += Recommendation(
            "Phone is warm",
            "Battery temperature is ${stats.temperature}. A short break can help performance stay smooth.",
            Severity.WATCH
        )
        else -> recommendations += Recommendation(
            "Temperature looks normal",
            "Battery temperature is ${stats.temperature}.",
            Severity.GOOD
        )
    }

    when {
        stats.network == "Offline" -> recommendations += Recommendation(
            "No network connection",
            "Turn on Wi-Fi or mobile data before opening TikTok.",
            Severity.ACTION
        )
        !stats.internetValidated -> recommendations += Recommendation(
            "Internet may not be working",
            "You are connected to ${stats.network}, but Android has not validated internet access. TikTok may not load.",
            Severity.WATCH
        )
        stats.metered -> recommendations += Recommendation(
            "Metered connection",
            "You are on ${stats.network}. TikTok video can use a lot of mobile data.",
            Severity.WATCH
        )
        else -> recommendations += Recommendation(
            "Network looks ready",
            "Connected to ${stats.network} with validated internet access.",
            Severity.GOOD
        )
    }

    var score = 100
    recommendations.forEach {
        score -= when (it.severity) {
            Severity.GOOD -> 0
            Severity.WATCH -> 7
            Severity.ACTION -> 15
        }
    }
    return DiagnosticResult(score.coerceIn(0, 100), recommendations)
}

private fun readStats(context: Context): DeviceStats {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memory = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val used = if (memory.totalMem > 0) {
        (((memory.totalMem - memory.availMem).toDouble() / memory.totalMem) * 100).toInt().coerceIn(0, 100)
    } else 0

    val stat = StatFs(context.filesDir.absolutePath)
    val totalStorage = stat.totalBytes
    val freeStorage = stat.availableBytes
    val storageFreePercent = if (totalStorage > 0) {
        ((freeStorage.toDouble() / totalStorage) * 100).toInt().coerceIn(0, 100)
    } else 0

    val battery = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val batteryLevel = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else -1
    val batteryPercent = if (batteryLevel >= 0) "$batteryLevel%" else "N/A"
    val status = battery?.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        ?: BatteryManager.BATTERY_STATUS_UNKNOWN
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    val batteryStatus = when (status) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "charging"
        BatteryManager.BATTERY_STATUS_FULL -> "full"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "discharging"
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "not charging"
        else -> "battery level"
    }
    val tempTenths = battery?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
    val temperatureC = if (tempTenths != Int.MIN_VALUE) tempTenths / 10f else null
    val temperature = temperatureC?.let { String.format(Locale.US, "%.1f°C", it) } ?: "N/A"

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val capabilities = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
    val network = capabilities?.let {
        when {
            it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile data"
            it.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }
    } ?: "Offline"
    val internetValidated = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
    val metered = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == false
    val downstreamKbps = capabilities?.linkDownstreamBandwidthKbps ?: 0
    val networkDetail = when {
        capabilities == null -> "no connection"
        !internetValidated -> "connected, internet not validated"
        downstreamKbps > 0 -> String.format(Locale.US, "internet OK • ~%.0f Mbps link estimate", downstreamKbps / 1000.0)
        else -> "internet OK"
    }

    return DeviceStats(
        totalRam = formatBytes(memory.totalMem),
        availableRam = formatBytes(memory.availMem),
        usedRamPercent = used,
        lowMemory = memory.lowMemory,
        freeStorage = formatBytes(freeStorage),
        totalStorage = formatBytes(totalStorage),
        freeStorageBytes = freeStorage,
        storageFreePercent = storageFreePercent,
        batteryPercent = batteryPercent,
        batteryLevel = batteryLevel,
        batteryStatus = batteryStatus,
        charging = charging,
        temperature = temperature,
        temperatureC = temperatureC,
        network = network,
        networkDetail = networkDetail,
        internetValidated = internetValidated,
        metered = metered,
        updatedAt = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
    )
}

private fun formatBytes(bytes: Long): String {
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 1) String.format(Locale.US, "%.1f GB", gb) else String.format(Locale.US, "%.0f MB", bytes / (1024.0 * 1024.0))
}

private fun launchTikTok(context: Context, onMissing: (String) -> Unit) {
    val intent = context.packageManager.getLaunchIntentForPackage("com.zhiliaoapp.musically")
        ?: context.packageManager.getLaunchIntentForPackage("com.ss.android.ugc.trill")
    if (intent != null) context.startActivity(intent) else onMissing("TikTok was not found. Install TikTok or open it manually.")
}

@Composable
private fun RamGraph(history: List<Int>) {
    Canvas(modifier = Modifier.fillMaxWidth().height(56.dp)) {
        if (history.size < 2) return@Canvas
        val stepX = size.width / (history.size - 1).coerceAtLeast(1)
        for (i in 1 until history.size) {
            val x1 = stepX * (i - 1)
            val x2 = stepX * i
            val y1 = size.height - (history[i - 1] / 100f) * size.height
            val y2 = size.height - (history[i] / 100f) * size.height
            drawLine(color = Cyan, start = Offset(x1, y1), end = Offset(x2, y2), strokeWidth = 3f)
        }
    }
}

@Composable
private fun QuickButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF263447)),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Panel, contentColor = Cyan)
    ) {
        Text(label, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

private data class TikTokInfo(
    val installed: Boolean,
    val version: String,
    val usageAccess: Boolean,
    val screenTimeToday: String,
    val cacheSize: String,
    val totalSize: String
)

@Composable
private fun TikTokCard(context: Context, onNotice: (String) -> Unit) {
    val info = remember { mutableStateOf(readTikTokInfo(context)) }
    Surface(color = Panel, shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("TIKTOK CHECK", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(info.value.version, color = Muted, fontSize = 11.sp)
            }
            if (!info.value.installed) {
                Text("TikTok is not installed on this phone.", color = Muted, fontSize = 12.sp)
            } else if (!info.value.usageAccess) {
                Text("Allow Usage Access to see TikTok screen time today and cache size. This stays on your phone.", color = Muted, fontSize = 12.sp)
                Button(
                    onClick = { openSettings(context, Settings.ACTION_USAGE_ACCESS_SETTINGS, onNotice) },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color(0xFF001016))
                ) { Text("ALLOW USAGE ACCESS", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
            } else {
                Text("Screen time today: ${info.value.screenTimeToday}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("Cache: ${info.value.cacheSize}  •  Total app size: ${info.value.totalSize}", color = Muted, fontSize = 12.sp)
                Text("Clearing cache does not delete your account or drafts in most cases, but check drafts before clearing app data. This app cannot clear another app's cache without root, so the button opens TikTok settings for you.", color = Muted, fontSize = 11.sp)
            }
            if (info.value.installed) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickButton("REFRESH", Modifier.weight(1f)) { info.value = readTikTokInfo(context) }
                    QuickButton("TIKTOK SETTINGS", Modifier.weight(1f)) {
                        val pkg = tikTokPackage(context)
                        if (pkg != null) {
                            try {
                                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")))
                            } catch (e: Exception) {
                                onNotice("Could not open TikTok settings. Open Settings > Apps > TikTok manually.")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tikTokPackage(context: Context): String? {
    val pm = context.packageManager
    return when {
        pm.getLaunchIntentForPackage("com.zhiliaoapp.musically") != null -> "com.zhiliaoapp.musically"
        pm.getLaunchIntentForPackage("com.ss.android.ugc.trill") != null -> "com.ss.android.ugc.trill"
        else -> null
    }
}

private fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    }
    return mode == AppOpsManager.MODE_ALLOWED
}

private fun readTikTokInfo(context: Context): TikTokInfo {
    val pkg = tikTokPackage(context)
        ?: return TikTokInfo(false, "not installed", false, "N/A", "N/A", "N/A")
    val version = try {
        "v" + (context.packageManager.getPackageInfo(pkg, 0).versionName ?: "?")
    } catch (e: Exception) {
        "installed"
    }
    val access = hasUsageAccess(context)
    if (!access) return TikTokInfo(true, version, false, "N/A", "N/A", "N/A")

    var screenTime = "0 min"
    try {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val statsList = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, cal.timeInMillis, System.currentTimeMillis())
        val totalMs = statsList.filter { it.packageName == pkg }.sumOf { it.totalTimeInForeground }
        val minutes = totalMs / 60000
        screenTime = if (minutes >= 60) "${minutes / 60}h ${minutes % 60}m" else "$minutes min"
    } catch (e: Exception) {
        screenTime = "N/A"
    }

    var cache = "N/A"
    var total = "N/A"
    try {
        val ssm = context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
        val s = ssm.queryStatsForPackage(StorageManager.UUID_DEFAULT, pkg, Process.myUserHandle())
        cache = formatBytes(s.cacheBytes)
        total = formatBytes(s.appBytes + s.dataBytes + s.cacheBytes)
    } catch (e: Exception) {
        // Keep N/A values; some phones restrict storage stats.
    }
    return TikTokInfo(true, version, true, screenTime, cache, total)
}

private fun deviceExtraLine(context: Context): String {
    val refresh = try {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        @Suppress("DEPRECATION")
        String.format(Locale.US, "%.0f Hz", wm.defaultDisplay.refreshRate)
    } catch (e: Exception) {
        "N/A Hz"
    }
    val cores = Runtime.getRuntime().availableProcessors()
    val uptimeHours = SystemClock.elapsedRealtime() / 3600000
    return "Display $refresh  •  $cores CPU cores  •  Uptime ${uptimeHours}h"
}

private fun openSettings(context: Context, action: String, onNotice: (String) -> Unit) {
    try {
        context.startActivity(Intent(action))
    } catch (e: Exception) {
        onNotice("Could not open that settings page on this phone.")
    }
}
