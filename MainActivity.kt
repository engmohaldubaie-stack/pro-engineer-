package com.proengineer.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF101B2D)
private val Panel = Color(0xFF1B2A40)
private val Cyan = Color(0xFF26C6DA)
private val Green = Color(0xFF56D6A0)
private val Red = Color(0xFFFF7777)

private data class LearningPath(
    val id: String,
    val symbol: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ProEngineerApp() }
    }
}

@Composable
fun ProEngineerApp() {
    var english by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf("home") }
    var selectedPath by remember { mutableStateOf<LearningPath?>(null) }

    val paths = remember {
        listOf(
            LearningPath("basics", "⚡", "أساسيات الكهرباء", "Electrical basics",
                "قانون أوم، القدرة، الدوائر التوالي والتوازي، وقراءة المخططات.",
                "Ohm's law, power, series/parallel circuits, and schematics."),
            LearningPath("electronics", "▦", "مختبر الإلكترونيات", "Electronics lab",
                "الدايودات، الترانزستورات، التغذية العكسية، ودوائر التبديل.",
                "Diodes, transistors, biasing, and switching stages."),
            LearningPath("control", "◈", "التحكم الصناعي", "Industrial control",
                "الريليه، الكونتاكتور، القفل الذاتي (Latch)، ودوائر التشغيل والإيقاف.",
                "Relays, contactors, latching circuits, and start/stop logic."),
            LearningPath("motors", "◉", "المحركات والقدرة", "Motors & power",
                "المحركات الحثية، ستار-دلتا، الحماية الحرارية، ومعامل القدرة.",
                "Induction motors, star-delta, thermal overload, and power factor."),
            LearningPath("plc", "▤", "PLC و HMI و SCADA", "PLC / HMI / SCADA",
                "المداخل والمخارج، منطق السلم، ربط الشاشات، ومراقبة العمليات.",
                "I/O mapping, ladder logic, HMI screens, and supervisory monitoring."),
            LearningPath("meters", "⌁", "أجهزة القياس", "Measurement tools",
                "الأفوميتر، الكلامب ميتر، فحص الاستمرارية، وقياس العزل.",
                "Multimeters, clamp meters, continuity checks, and insulation testing.")
        )
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Navy, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Navy) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (english) "PRO ENGINEER" else "المهندس المحترف",
                            color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (english) "Electrical learning laboratory" else "مختبر تعليم الكهرباء والإلكترونيات",
                            color = Color.LightGray, fontSize = 12.sp
                        )
                    }
                    TextButton(onClick = { english = !english }) {
                        Text(if (english) "العربية" else "EN", color = Cyan)
                    }
                }
                Spacer(Modifier.height(22.dp))

                when {
                    page == "lab" -> RelayLab(
                        english = english,
                        onBack = { page = "home" }
                    )
                    page == "path" && selectedPath != null -> PathDetail(
                        english = english,
                        path = selectedPath!!,
                        onBack = { page = "home" },
                        onOpenLab = { page = "lab" }
                    )
                    else -> Home(
                        english = english,
                        paths = paths,
                        onSelectPath = { path ->
                            selectedPath = path
                            page = "path"
                        },
                        onOpenLab = { page = "lab" }
                    )
                }
            }
        }
    }
}

@Composable
private fun Home(
    english: Boolean,
    paths: List<LearningPath>,
    onSelectPath: (LearningPath) -> Unit,
    onOpenLab: () -> Unit
) {
    Text(
        if (english) "Learning paths" else "مسارات التعلم",
        color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(12.dp))

    paths.forEach { path ->
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
                .clickable { onSelectPath(path) }
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(path.symbol, color = Cyan, fontSize = 25.sp)
                Spacer(Modifier.width(14.dp))
                Text(
                    if (english) path.titleEn else path.titleAr,
                    color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)
                )
                Text("›", color = Cyan, fontSize = 22.sp)
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    Button(
        onClick = onOpenLab,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Cyan)
    ) {
        Text(
            if (english) "Enter practical lab" else "الدخول إلى المختبر العملي",
            color = Navy, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PathDetail(
    english: Boolean,
    path: LearningPath,
    onBack: () -> Unit,
    onOpenLab: () -> Unit
) {
    TextButton(onClick = onBack) {
        Text(if (english) "← Back" else "← رجوع", color = Cyan)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("${path.symbol}  ${if (english) path.titleEn else path.titleAr}",
                color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(
                if (english) path.summaryEn else path.summaryAr,
                color = Color.LightGray, fontSize = 14.sp
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onOpenLab,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan)
            ) {
                Text(
                    if (english) "Open relay training bench" else "فتح مختبر تدريب الريليه",
                    color = Navy, fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RelayLab(english: Boolean, onBack: () -> Unit) {
    var coilOn by remember { mutableStateOf(false) }
    var selectedBrand by remember { mutableStateOf("Generic / عام") }
    val state = RelaySimulator.evaluate(coilOn)

    TextButton(onClick = onBack) { Text(if (english) "← Back" else "← رجوع", color = Cyan) }
    Text(
        if (english) "Relay training bench" else "مختبر تدريب الريليه",
        color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(10.dp))
    Text(
        if (english) "Manufacturer / family" else "الشركة المصنعة / العائلة",
        color = Color.LightGray, fontSize = 13.sp
    )
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selectedBrand, color = Color.White)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            listOf("Generic / عام", "Siemens", "Schneider Electric", "ABB", "Omron", "Mitsubishi Electric").forEach { brand ->
                DropdownMenuItem(
                    text = { Text(brand) },
                    onClick = { selectedBrand = brand; expanded = false }
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                if (english) "Relay component • schematic terminal view" else "مكوّن الريليه • عرض أطراف التوصيل",
                color = Color.White, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF152338), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("┌────────────────────┐", color = Cyan, fontSize = 18.sp)
                    Text("│       RELAY        │", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("│   A1         A2    │", color = Cyan)
                    Text("└────────────────────┘", color = Cyan, fontSize = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Terminal("13", "COM")
                        Terminal("14", if (state.noClosed) "CLOSED" else "OPEN", state.noClosed)
                        Terminal("21", "COM")
                        Terminal("22", if (state.ncClosed) "CLOSED" else "OPEN", state.ncClosed)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            StatusLine(if (english) "Coil A1-A2" else "ملف التشغيل A1-A2", state.coilVoltagePresent)
            StatusLine(if (english) "NO contact 13-14" else "نقطة مفتوحة NO 13-14", state.noClosed)
            StatusLine(if (english) "NC contact 21-22" else "نقطة مغلقة NC 21-22", state.ncClosed)
        }
    }
    Spacer(Modifier.height(12.dp))
    Button(
        onClick = { coilOn = !coilOn },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = if (coilOn) Red else Green)
    ) {
        Text(
            if (coilOn) (if (english) "Switch coil OFF" else "فصل ملف الريليه")
            else (if (english) "Energize coil" else "تغذية ملف الريليه"),
            color = Navy, fontWeight = FontWeight.Bold
        )
    }
    Spacer(Modifier.height(10.dp))
    Text(
        if (english) "Training model only: the contact states change with the coil state. Manufacturer selection is a catalog placeholder; exact part data must be verified against each manufacturer's datasheet."
        else "نموذج تدريبي فقط: تتغير حالات نقاط التلامس حسب حالة الملف. اختيار الشركة حالياً تمهيدي؛ يجب اعتماد بيانات كل موديل من كتالوج الشركة قبل إضافته كمكوّن حقيقي.",
        color = Color.LightGray, fontSize = 12.sp
    )
    Spacer(Modifier.height(12.dp))
    Text(
        if (english) "Next build: drag-and-drop wiring, circuit solver, and verified 3D component models."
        else "المرحلة التالية: توصيل الأسلاك بالسحب والإفلات، محرك حل الدوائر، ومجسمات ثلاثية الأبعاد موثقة.",
        color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun Terminal(number: String, label: String, active: Boolean = false) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .border(1.dp, if (active) Green else Color.Gray, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Text(number, color = Color.White, fontWeight = FontWeight.Bold)
        Text(label, color = if (active) Green else Color.LightGray, fontSize = 9.sp)
    }
}

@Composable
private fun StatusLine(label: String, active: Boolean) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(if (active) Green else Color.Gray, RoundedCornerShape(50)))
        Spacer(Modifier.width(9.dp))
        Text(label, color = Color.White, modifier = Modifier.weight(1f), fontSize = 13.sp)
        Text(if (active) "ON" else "OFF", color = if (active) Green else Color.LightGray, fontSize = 12.sp)
    }
}
