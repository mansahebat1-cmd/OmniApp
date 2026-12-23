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
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(46.dp).clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF5EA8FF), Color(0xFF4771E8)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("O", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("OmniApp", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("Your everyday companion", fontSize = 10.sp, color = Muted, letterSpacing = .25.sp)
                    }
                }
                Surface(
                    onClick = { onOpen(Destination.Profile) },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Person, contentDescription = "Profil", tint = Blue, modifier = Modifier.size(22.dp))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = { },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.NotificationsNone, contentDescription = "Notifikasi", tint = Ink, modifier = Modifier.size(22.dp))
                        Box(Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 9.dp).size(7.dp).clip(CircleShape).background(Color(0xFFFF8A70)))
                    }
                }
            }
        }
        item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF3678E8), Color(0xFF5A9EF5), Color(0xFF7BC5F5))))
            ) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(Color.White.copy(alpha = .09f), size.minDimension * .75f, Offset(size.width * .94f, size.height * .08f))
                    drawCircle(Color.White.copy(alpha = .08f), size.minDimension * .48f, Offset(size.width * .84f, size.height * .93f))
                    drawCircle(Color.White.copy(alpha = .07f), size.minDimension * .27f, Offset(size.width * .68f, size.height * .18f))
                }
                Column(Modifier.fillMaxWidth(.82f).padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("RUANG DIGITALMU", color = Color.White.copy(alpha = .82f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Text("Satu tempat.\nBanyak kemungkinan.", color = Color.White, fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Atur hal penting dalam hidupmu dengan lebih mudah.", color = Color.White.copy(alpha = .91f), fontSize = 11.sp, lineHeight = 17.sp)
                    Spacer(Modifier.height(3.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(30.dp)).background(Color.White).clickable { onOpen(Destination.Activities) }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mulai sekarang", color = Color(0xFF356FD1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Outlined.ArrowForward, null, tint = Color(0xFF356FD1), modifier = Modifier.size(14.dp))
                    }
                }
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 13.dp).size(76.dp).clip(CircleShape).background(Color.White.copy(alpha = .15f)), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(57.dp).clip(CircleShape).background(Color.White.copy(alpha = .20f)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(31.dp))
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardStat("4", "Fitur utama", Icons.Outlined.Apps, Color(0xFFEAF3FF), Blue, Modifier.weight(1f))
                DashboardStat("24/7", "Siap digunakan", Icons.Outlined.Bolt, Color(0xFFFFF4E8), Color(0xFFE99A4B), Modifier.weight(1f))
                DashboardStat("AI", "Asisten pintar", Icons.Outlined.AutoAwesome, Color(0xFFF1EDFF), Color(0xFF8C72D8), Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                SectionHeading("Jelajahi OmniApp", "Semua kebutuhan dalam genggaman")
                Text("4 layanan", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    FeatureCard("DompetKu", "Keuangan lebih teratur", Icons.Outlined.AccountBalanceWallet, Color(0xFFEAF3FF), Blue, Modifier.weight(1f)) { onOpen(Destination.Finance) }
                    FeatureCard("SekolahKu", "Belajar lebih fokus", Icons.Outlined.School, Color(0xFFFFF3E8), Color(0xFFE99A4B), Modifier.weight(1f)) { onOpen(Destination.School) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    FeatureCard("Ingatkan", "Agenda dan pengingat", Icons.Outlined.CalendarMonth, Color(0xFFEAF8F1), Color(0xFF36A77B), Modifier.weight(1f)) { onOpen(Destination.Activities) }
                    FeatureCard("DokumenKu", "Dokumen jadi praktis", Icons.Outlined.Description, Color(0xFFF2EDFF), Color(0xFF8C72D8), Modifier.weight(1f)) { onOpen(Destination.Documents) }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                SectionHeading("Asisten AI", "Teman berpikir dan berkarya")
                Text("Buka chat", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onAssistant() })
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 11.dp).clip(RoundedCornerShape(22.dp))
                    .background(Color.White).clickable { onAssistant() }.padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(49.dp).clip(RoundedCornerShape(17.dp)).background(PaleBlue), contentAlignment = Alignment.Center) {
                    RobotFace(Modifier.size(35.dp), Blue)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ada yang bisa dibantu?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Tanya, susun ide, atau buat draf.", color = Muted, fontSize = 10.sp)
                }
                Box(Modifier.size(32.dp).clip(CircleShape).background(SurfaceBlue), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.ArrowForward, null, tint = Blue, modifier = Modifier.size(17.dp))
                }
            }
        }
        item {
            SectionHeading("Akses cepat", "Lanjutkan aktivitasmu")
            Row(Modifier.fillMaxWidth().padding(top = 11.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("Tugas", Icons.Outlined.CheckCircleOutline, Modifier.weight(1f)) { onOpen(Destination.Activities) }
                QuickTile("Catatan", Icons.Outlined.EditNote, Modifier.weight(1f)) { onOpen(Destination.School) }
                QuickTile("Dokumen", Icons.Outlined.FolderOpen, Modifier.weight(1f)) { onOpen(Destination.Documents) }
            }
        }
        item {
            Text("OMNIAPP  •  ALL IN ONE", Modifier.fillMaxWidth().padding(top = 2.dp), color = Color(0xFFB0BBCB), fontSize = 9.sp, letterSpacing = 1.2.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
