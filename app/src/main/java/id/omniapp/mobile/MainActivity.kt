package id.omniapp.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF172B4D)
private val Muted = Color(0xFF7B8AA3)
private val Blue = Color(0xFF5B9DF5)
private val PaleBlue = Color(0xFFEAF4FF)
private val SurfaceBlue = Color(0xFFF5F9FF)
private val Line = Color(0xFFE9EFF7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OmniApp() }
    }
}

private enum class Destination(val label: String) {
    Home("Beranda"), Finance("DompetKu"), School("SekolahKu"),
    Activities("Ingatkan"), Documents("DokumenKu"), Assistant("AI"), Profile("Profil")
}

@Composable
private fun OmniApp() {
    var destination by remember { mutableStateOf(Destination.Home) }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue, onPrimary = Color.White, background = Color(0xFFF8FAFE),
            surface = Color.White, onSurface = Ink
        )
    ) {
        Scaffold(
            containerColor = Color(0xFFF8FAFE),
            bottomBar = {
                OmniBottomBar(
                    selected = destination,
                    onSelect = { destination = it }
                )
            }
        ) { padding ->
            AnimatedContent(
                targetState = destination,
                modifier = Modifier.padding(padding),
                label = "screen"
            ) { screen ->
                when (screen) {
                    Destination.Home -> HomeScreen(
                        onOpen = { destination = it },
                        onAssistant = { destination = Destination.Assistant }
                    )
                    Destination.Finance -> ModuleScreen("DompetKu", "Kelola keuangan dengan lebih teratur.", Icons.Outlined.AccountBalanceWallet,
                        listOf("Catat pemasukan", "Catat pengeluaran", "Anggaran bulanan", "Utang dan piutang", "Statistik keuangan", "Laporan PDF"))
                    Destination.School -> ModuleScreen("SekolahKu", "Semua kebutuhan belajar dalam satu tempat.", Icons.Outlined.School,
                        listOf("Jadwal pelajaran", "Tugas sekolah", "Jadwal ujian", "Catatan belajar", "Target belajar", "Ringkasan dengan AI"))
                    Destination.Activities -> ModuleScreen("Ingatkan", "Atur kegiatan dan jangan lewatkan hal penting.", Icons.Outlined.CalendarMonth,
                        listOf("Kalender kegiatan", "Daftar tugas", "Pengingat", "Daftar belanja", "Target harian dan mingguan", "Pengingat pembayaran"))
                    Destination.Documents -> ModuleScreen("DokumenKu", "Buat dan kelola dokumen dengan praktis.", Icons.Outlined.Description,
                        listOf("Surat resmi", "CV dan lamaran kerja", "Undangan", "Surat izin", "Editor dokumen", "Ekspor PDF", "Buat draf dengan AI"))
                    Destination.Assistant -> AssistantScreen()
                    Destination.Profile -> ModuleScreen("Profil", "Pengaturan dan informasi akun OmniApp.", Icons.Outlined.Person,
                        listOf("Informasi akun", "Pengaturan aplikasi", "Preferensi notifikasi", "Tentang OmniApp"))
                }
            }
        }
    }
}

@Composable
private fun OmniBottomBar(selected: Destination, onSelect: (Destination) -> Unit) {
    Surface(
        color = Color.White,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().height(76.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavItem("Beranda", Icons.Outlined.Home, selected == Destination.Home) { onSelect(Destination.Home) }
            BottomNavItem("Menu", Icons.Outlined.GridView, selected == Destination.Finance || selected == Destination.School || selected == Destination.Documents) {
                onSelect(Destination.Home)
            }
            Column(
                Modifier.weight(1f).fillMaxHeight().clickable { onSelect(Destination.Assistant) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier.size(54.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF08B8F5), Color(0xFF3157E8)))),
                    contentAlignment = Alignment.Center
                ) {
                    AiHeadIcon(Modifier.size(38.dp))
                }
                Text("AI", color = if (selected == Destination.Assistant) Blue else Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            BottomNavItem("Kalender", Icons.Outlined.CalendarMonth, selected == Destination.Activities) { onSelect(Destination.Activities) }
            BottomNavItem("Profil", Icons.Outlined.Person, selected == Destination.Profile) { onSelect(Destination.Profile) }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        Modifier.width(64.dp).fillMaxHeight().clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) Blue else Muted, modifier = Modifier.size(23.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = if (selected) Blue else Ink, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun HomeScreen(onOpen: (Destination) -> Unit, onAssistant: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 108.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("OMNIAPP", color = Color(0xFF8B96AB), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.2.sp)
                    Text("Ruang kendalimu.", color = Color(0xFF101B35), fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-.7).sp)
                }
                Surface(onClick = { onOpen(Destination.Profile) }, shape = CircleShape, color = Color.White, shadowElevation = 3.dp) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Person, "Profil", tint = Color(0xFF25365B), modifier = Modifier.size(21.dp)) }
                }
                Spacer(Modifier.width(9.dp))
                Surface(onClick = { }, shape = CircleShape, color = Color.White, shadowElevation = 3.dp) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.NotificationsNone, "Notifikasi", tint = Color(0xFF25365B), modifier = Modifier.size(21.dp))
                        Box(Modifier.align(Alignment.TopEnd).padding(top = 9.dp, end = 10.dp).size(7.dp).clip(CircleShape).background(Color(0xFF6E8BFF)))
                    }
                }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().height(205.dp).clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(listOf(Color(0xFF101A35), Color(0xFF172D59), Color(0xFF294B91))))) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(Color(0xFF638BFF).copy(alpha = .18f), size.minDimension * .53f, Offset(size.width * .88f, size.height * .22f))
                    drawCircle(Color(0xFF9B8BFF).copy(alpha = .18f), size.minDimension * .31f, Offset(size.width * .94f, size.height * .75f))
                    drawCircle(Color.White.copy(alpha = .07f), size.minDimension * .19f, Offset(size.width * .70f, size.height * .91f))
                }
                Column(Modifier.fillMaxWidth(.76f).align(Alignment.CenterStart).padding(start = 21.dp, top = 20.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF77E4D2)))
                        Text("SATU EKOSISTEM UNTUKMU", color = Color(0xFFB8C9F2), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    }
                    Text("Semua hal penting,\ndalam satu kendali.", color = Color.White, fontSize = 24.sp, lineHeight = 29.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-.6).sp)
                    Text("Keuangan, sekolah, agenda, dan dokumen.", color = Color(0xFFB8C7E3), fontSize = 10.sp)
                    Row(Modifier.clip(RoundedCornerShape(30.dp)).background(Color(0xFF6D8EFF)).clickable { onOpen(Destination.Activities) }.padding(horizontal = 13.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Atur harimu", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(7.dp))
                        Icon(Icons.Outlined.ArrowUpward, null, tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                }
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(91.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Color(0xFF91B5FF).copy(alpha = .38f), Color(0xFF91B5FF).copy(alpha = .03f)))), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(61.dp).clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF8FB4FF), Color(0xFF6579E8)))), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(31.dp))
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStat("04", "Ruang produktif", Color(0xFF17264A), Modifier.weight(1f))
                MiniStat("01", "Asisten AI", Color(0xFF6F66C9), Modifier.weight(1f))
                MiniStat("∞", "Kemungkinan", Color(0xFF268F83), Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Pusat aktivitas", color = Color(0xFF14213D), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-.4).sp)
                    Text("Pilih ruang yang ingin kamu buka", color = Color(0xFF8994A9), fontSize = 10.sp)
                }
                Text("LIHAT 4", color = Color(0xFF617FE8), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(Modifier.height(13.dp))
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    PremiumFeature("DompetKu", "Keuangan lebih terkendali", "01", Icons.Outlined.AccountBalanceWallet, Color(0xFF17264A), Color(0xFF91B6FF), Modifier.weight(1.15f), 150.dp) { onOpen(Destination.Finance) }
                    PremiumFeature("SekolahKu", "Belajar terarah", "02", Icons.Outlined.School, Color(0xFFEBF0FF), Color(0xFF6679D9), Modifier.weight(.85f), 150.dp) { onOpen(Destination.School) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    PremiumFeature("Ingatkan", "Agenda tanpa terlewat", "03", Icons.Outlined.CalendarMonth, Color(0xFFE5F5F0), Color(0xFF278E79), Modifier.weight(.85f), 142.dp) { onOpen(Destination.Activities) }
                    PremiumFeature("DokumenKu", "Buat dokumen praktis", "04", Icons.Outlined.Description, Color(0xFFF0ECFF), Color(0xFF806BCB), Modifier.weight(1.15f), 142.dp) { onOpen(Destination.Documents) }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Omni AI", color = Color(0xFF14213D), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Asisten untuk ide dan pekerjaanmu", color = Color(0xFF8994A9), fontSize = 10.sp)
                }
                Text("BUKA CHAT  ↗", color = Color(0xFF657FE4), fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onAssistant() })
            }
            Row(Modifier.fillMaxWidth().padding(top = 11.dp).clip(RoundedCornerShape(23.dp)).background(Brush.linearGradient(listOf(Color(0xFFE9EEFF), Color(0xFFF5F2FF)))).clickable { onAssistant() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(17.dp)).background(Color.White), contentAlignment = Alignment.Center) { RobotFace(Modifier.size(34.dp), Color(0xFF647BE4)) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Mulai percakapan", color = Color(0xFF1A2850), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Tanya sesuatu atau kembangkan ide.", color = Color(0xFF7F8BA7), fontSize = 9.sp)
                }
                Box(Modifier.size(31.dp).clip(CircleShape).background(Color(0xFF647BE4)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.ArrowForward, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
            }
        }
        item {
            Text("OMNIAPP  /  ALL YOUR LIFE, IN ONE PLACE", Modifier.fillMaxWidth().padding(top = 2.dp), color = Color(0xFFAAB3C2), fontSize = 8.sp, letterSpacing = 1.1.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, accent: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Color.White).padding(13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = accent, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color(0xFF8792A8), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PremiumFeature(title: String, subtitle: String, number: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    background: Color, accent: Color, modifier: Modifier, cardHeight: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Column(modifier.height(cardHeight).clip(RoundedCornerShape(24.dp)).background(background).clickable { onClick() }.padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Box(Modifier.size(39.dp).clip(RoundedCornerShape(14.dp)).background(if (background == Color(0xFF17264A)) Color.White.copy(alpha = .12f) else Color.White.copy(alpha = .85f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (background == Color(0xFF17264A)) Color(0xFF9CB9FF) else accent, modifier = Modifier.size(20.dp))
            }
            Text(number, color = if (background == Color(0xFF17264A)) Color(0xFF8293B7) else accent.copy(alpha = .7f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = if (background == Color(0xFF17264A)) Color.White else Color(0xFF17243F), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = if (background == Color(0xFF17264A)) Color(0xFFB3C0D9) else Color(0xFF8490A5), fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DashboardStat(value: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, accent: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Color.White).padding(horizontal = 10.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(Modifier.size(25.dp).clip(RoundedCornerShape(8.dp)).background(tint), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(14.dp))
            }
            Text(value, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(label, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(subtitle, fontSize = 11.sp, color = Muted)
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                        tint: Color, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(22.dp)).background(Color.White).clickable { onClick() }.padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(15.dp)).background(tint), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Icon(Icons.Outlined.ArrowOutward, null, tint = Color(0xFFB7C3D3), modifier = Modifier.size(16.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(17.dp)).background(Color.White).clickable { onClick() }.padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Icon(icon, null, tint = Blue)
        Text(title, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun ModuleScreen(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, features: List<String>) {
    var selected by remember { mutableStateOf(-1) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(50.dp).clip(RoundedCornerShape(17.dp)).background(PaleBlue), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = Blue, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(13.dp))
                Column {
                    Text(title, fontSize = 22.sp, color = Ink, fontWeight = FontWeight.Bold)
                    Text(description, fontSize = 11.sp, color = Muted)
                }
            }
        }
        item { Spacer(Modifier.height(4.dp)); SectionHeading("Menu utama", "Pilih fitur yang ingin kamu gunakan") }
        items(features) { feature ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color.White)
                .clickable { selected = features.indexOf(feature) }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(35.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceBlue), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.CheckCircleOutline, null, tint = Blue, modifier = Modifier.size(19.dp))
                }
                Text(feature, Modifier.weight(1f).padding(start = 12.dp), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
            }
        }
        if (selected >= 0) {
            item {
                Text("Fitur “${features[selected]}” akan disiapkan pada tahap pengembangan berikutnya.", color = Muted, fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(PaleBlue).padding(14.dp))
            }
        }
    }
}

@Composable
private fun AssistantScreen() {
    var prompt by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf("Halo! Aku asisten OmniApp. Aku bisa membantumu menyusun ide, belajar, dan membuat draf dokumen.")) }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 17.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(PaleBlue), contentAlignment = Alignment.Center) { RobotFace(Modifier.size(30.dp), Blue) }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("Asisten OmniApp", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("AI online · Siap membantu", color = Muted, fontSize = 10.sp)
            }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(messages) { message ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    Text(message, color = Ink, fontSize = 13.sp, lineHeight = 19.sp,
                        modifier = Modifier.fillMaxWidth(0.88f).clip(RoundedCornerShape(18.dp)).background(Color.White).padding(14.dp))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(25.dp)).background(Color.White).padding(7.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.padding(start = 7.dp).size(34.dp).clip(CircleShape).background(PaleBlue), contentAlignment = Alignment.Center) { RobotFace(Modifier.size(25.dp), Blue) }
            TextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("Tanya OmniApp...", fontSize = 12.sp, color = Muted) },
                colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent), maxLines = 4)
            IconButton(onClick = {
                if (prompt.isNotBlank()) {
                    messages = messages + prompt.trim() + "Fitur AI online belum dihubungkan ke server. Antarmuka chat sudah siap; koneksi AI akan ditambahkan setelah backend dipilih."
                    prompt = ""
                }
            }) { Icon(Icons.Outlined.Send, null, tint = Blue) }
        }
    }
}

@Composable
private fun AiHeadIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val white = Color.White
        val dark = Color(0xFF102A62)
        val cyan = Color(0xFF54D9FF)
        // Side ear pieces and rounded robot head.
        drawRoundRect(white, Offset(w * .08f, h * .31f), androidx.compose.ui.geometry.Size(w * .84f, h * .56f),
            androidx.compose.ui.geometry.CornerRadius(w * .20f))
        drawRoundRect(dark, Offset(w * .18f, h * .39f), androidx.compose.ui.geometry.Size(w * .64f, h * .34f),
            androidx.compose.ui.geometry.CornerRadius(w * .14f))
        drawRoundRect(white, Offset(w * .02f, h * .43f), androidx.compose.ui.geometry.Size(w * .13f, h * .27f),
            androidx.compose.ui.geometry.CornerRadius(w * .07f))
        drawRoundRect(white, Offset(w * .85f, h * .43f), androidx.compose.ui.geometry.Size(w * .13f, h * .27f),
            androidx.compose.ui.geometry.CornerRadius(w * .07f))
        drawLine(white, Offset(w * .5f, h * .30f), Offset(w * .5f, h * .16f), strokeWidth = w * .055f, cap = StrokeCap.Round)
        drawCircle(cyan, w * .055f, Offset(w * .5f, h * .13f))
        drawCircle(cyan, w * .045f, Offset(w * .37f, h * .54f))
        drawCircle(cyan, w * .045f, Offset(w * .63f, h * .54f))
        drawLine(cyan, Offset(w * .39f, h * .64f), Offset(w * .61f, h * .64f), strokeWidth = w * .04f, cap = StrokeCap.Round)
    }
}

@Composable
private fun RobotFace(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(color, topLeft = Offset(w * .12f, h * .22f), size = androidx.compose.ui.geometry.Size(w * .76f, h * .62f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * .22f))
        drawLine(color, Offset(w * .5f, h * .22f), Offset(w * .5f, h * .06f), strokeWidth = w * .07f, cap = StrokeCap.Round)
        drawCircle(color, w * .07f, Offset(w * .5f, h * .05f))
        val eye = if (color == Color.White) Blue else Color.White
        drawCircle(eye, w * .055f, Offset(w * .35f, h * .48f))
        drawCircle(eye, w * .055f, Offset(w * .65f, h * .48f))
        drawLine(eye, Offset(w * .38f, h * .66f), Offset(w * .62f, h * .66f), strokeWidth = w * .045f, cap = StrokeCap.Round)
    }
}
