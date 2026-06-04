package com.julia.cat_schedules

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource

data class DailyPlan(
    val id: Long,
    val day: String,
    val title: String,
    val startHour: Float,
    val endHour: Float,
    val color: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NyangApp()
        }
    }
}

@Composable
fun NyangApp() {
    val context = LocalContext.current

    var screen by remember { mutableStateOf("home") }

    val plans = remember {
        mutableStateListOf<DailyPlan>().apply {
            addAll(loadPlans(context))
        }
    }

    if (screen == "home") {
        NyangClockHome(
            plans = plans,
            onEditClick = { screen = "edit" },
            onDeleteClick = { id ->
                plans.removeAll { it.id == id }
                savePlans(context, plans)
            }
        )
    } else {
        ScheduleEditScreen(
            onBackClick = { screen = "home" },
            onSaveClick = { day, title, start, end ->
                plans.add(
                    DailyPlan(
                        id = System.currentTimeMillis(),
                        day = day,
                        title = title,
                        startHour = parseTime(start),
                        endHour = parseTime(end),
                        color = Color(0xFFFFC8DD)
                    )
                )

                savePlans(context, plans)
                screen = "home"
            }
        )
    }
}

@Composable
fun NyangClockHome(
    plans: List<DailyPlan>,
    onEditClick: () -> Unit,
    onDeleteClick: (Long) -> Unit

) {
    val calendar = Calendar.getInstance()

    val todayDay = when (calendar.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "월"
        Calendar.TUESDAY -> "화"
        Calendar.WEDNESDAY -> "수"
        Calendar.THURSDAY -> "목"
        Calendar.FRIDAY -> "금"
        Calendar.SATURDAY -> "토"
        else -> "일"
    }

    val todayText = SimpleDateFormat("yyyy년 M월 d일", Locale.KOREA)
        .format(calendar.time)

    val currentHour =
        calendar.get(Calendar.HOUR_OF_DAY) +
                calendar.get(Calendar.MINUTE) / 60f
    var selectedDay by remember { mutableStateOf(todayDay) }
    val todayPlans = plans.filter { it.day == selectedDay }

    val currentPlan = todayPlans.find {
        currentHour >= it.startHour && currentHour < it.endHour
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFFF7EC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Text("🐱 리아의 냥생활시계", fontSize = 27.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("${todayText} ${todayDay}요일", fontSize = 16.sp)

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("월", "화", "수", "목", "금", "토", "일").forEach { day ->
                    Button(
                        onClick = { selectedDay = day },
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (selectedDay == day)
                                    Color(0xFFFFD36E)
                                else
                                    Color(0xFFE8DDFF)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(day, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.size(330.dp),
                contentAlignment = Alignment.Center
            ) {
                DailyCircleClock(plans = todayPlans)

                Image(
                    painter = painterResource(id = R.drawable.little_cat),
                    contentDescription = null,
                    modifier = Modifier.size(120.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("지금은", fontSize = 18.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                currentPlan?.let { "${it.title} 시간이에요 🐾" } ?: "등록된 일정이 없어요 🐱",
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onEditClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFC8DD)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("일정 입력/수정")
            }
            Spacer(modifier = Modifier.height(16.dp))

            todayPlans.forEach { item ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(item.title)

                            Text(
                                "${formatTime(item.startHour)} ~ ${formatTime(item.endHour)}"
                            )
                        }

                        Button(
                            onClick = {
                                onDeleteClick(item.id)
                            }
                        ) {
                            Text("🗑")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleEditScreen(
    onBackClick: () -> Unit,
    onSaveClick: (String, String, String, String) -> Unit
) {
    var day by remember { mutableStateOf("월") }
    var title by remember { mutableStateOf("") }

    var startHour by remember { mutableStateOf("17") }
    var startMinute by remember { mutableStateOf("00") }
    var endHour by remember { mutableStateOf("18") }
    var endMinute by remember { mutableStateOf("00") }

    val days = listOf("월", "화", "수", "목", "금", "토", "일")
    val hours = (0..23).map { it.toString().padStart(2, '0') }
    val minutes = (0..55 step 5).map { it.toString().padStart(2, '0') }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFFF7EC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Text("✏️ 일정 입력", fontSize = 28.sp)

            Spacer(modifier = Modifier.height(20.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                days.forEach { item ->
                    Button(
                        onClick = { day = item },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (day == item) Color(0xFFFFD36E) else Color(0xFFE8DDFF)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(item)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("항목 이름 예: 수학") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text("시작 시간", fontSize = 18.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SimpleSelectBox(
                    value = startHour,
                    options = hours,
                    onSelected = { startHour = it },
                    modifier = Modifier.weight(1f)
                )

                Text(":", fontSize = 26.sp)

                SimpleSelectBox(
                    value = startMinute,
                    options = minutes,
                    onSelected = { startMinute = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text("끝나는 시간", fontSize = 18.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SimpleSelectBox(
                    value = endHour,
                    options = hours,
                    onSelected = { endHour = it },
                    modifier = Modifier.weight(1f)
                )

                Text(":", fontSize = 26.sp)

                SimpleSelectBox(
                    value = endMinute,
                    options = minutes,
                    onSelected = { endMinute = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSaveClick(
                            day,
                            title,
                            "$startHour:$startMinute",
                            "$endHour:$endMinute"
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD36E)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("저장하기 🐾")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onBackClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE8DDFF)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("뒤로가기")
            }
        }
    }
}

@Composable
fun DailyCircleClock(plans: List<DailyPlan>) {
    Canvas(modifier = Modifier.size(330.dp)) {
        val canvasSize = size.minDimension
        val radius = canvasSize / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val arcSize = Size(canvasSize, canvasSize)

        drawCircle(
            color = Color(0xFFFFFDF8),
            radius = radius,
            center = center
        )

        plans.forEach { item ->
            val startAngle = -90f + item.startHour / 24f * 360f
            val sweepAngle = (item.endHour - item.startHour) / 24f * 360f

            drawArc(
                color = item.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true,
                topLeft = Offset(0f, 0f),
                size = arcSize
            )

            val middleHour = (item.startHour + item.endHour) / 2f
            val textAngle = Math.toRadians((middleHour / 24.0 * 360.0) - 90.0)

            val textRadius = radius * 0.65f

            val textX = center.x + cos(textAngle).toFloat() * textRadius
            val textY = center.y + sin(textAngle).toFloat() * textRadius

            drawContext.canvas.nativeCanvas.drawText(
                item.title,
                textX,
                textY,
                Paint().apply {
                    color = android.graphics.Color.rgb(75, 59, 50)
                    textSize = 28f
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }
            )
        }

        drawCircle(
            color = Color(0xFFBDBDBD),
            radius = radius,
            center = center,
            style = Stroke(width = 3f)
        )

        for (hour in 0..23) {
            val angle = Math.toRadians((hour / 24.0 * 360.0) - 90.0)
            val outer = radius
            val inner = radius - 12f

            val start = Offset(
                center.x + cos(angle).toFloat() * inner,
                center.y + sin(angle).toFloat() * inner
            )

            val end = Offset(
                center.x + cos(angle).toFloat() * outer,
                center.y + sin(angle).toFloat() * outer
            )

            drawLine(
                color = Color(0xFF8D7B68),
                start = start,
                end = end,
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }

        drawCircle(
            color = Color(0xFFFFEEF5),
            radius = radius * 0.35f,
            center = center
        )

        val calendar = Calendar.getInstance()
        val currentHour =
            calendar.get(Calendar.HOUR_OF_DAY) +
                    calendar.get(Calendar.MINUTE) / 60f

        val currentAngle = Math.toRadians((currentHour / 24.0 * 360.0) - 90.0)
        val dotRadius = radius - 28f

        val dot = Offset(
            center.x + cos(currentAngle).toFloat() * dotRadius,
            center.y + sin(currentAngle).toFloat() * dotRadius
        )

        drawCircle(
            color = Color(0xFFFF5C8A),
            radius = 13f,
            center = dot
        )
    }
}
fun parseTime(time: String): Float {

    val parts = time.split(":")

    if (parts.size != 2) {
        return 0f
    }

    val hour = parts[0].toFloat()
    val minute = parts[1].toFloat()

    return hour + (minute / 60f)
}

@Composable
fun SimpleSelectBox(
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFFFFF),
                contentColor = Color(0xFF4B3B32)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(value, fontSize = 18.sp)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        onSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
fun formatTime(time: Float): String {

    val hour = time.toInt()
    val minute = ((time - hour) * 60).toInt()

    return "%02d:%02d".format(hour, minute)
}
fun savePlans(context: Context, plans: List<DailyPlan>) {
    val prefs = context.getSharedPreferences("nyang_plans", Context.MODE_PRIVATE)

    val text = plans.joinToString("|") {
        "${it.id},${it.day},${it.title},${it.startHour},${it.endHour}"
    }

    prefs.edit()
        .putString("plans", text)
        .apply()
}
fun loadPlans(context: Context): List<DailyPlan> {

    val prefs =
        context.getSharedPreferences(
            "nyang_plans",
            Context.MODE_PRIVATE
        )

    val text =
        prefs.getString("plans", "") ?: ""

    if (text.isBlank()) {
        return emptyList()
    }

    return text.split("|").mapNotNull { item ->

        val parts = item.split(",")

        if (parts.size < 5) {
            return@mapNotNull null
        }

        DailyPlan(
            id = parts[0].toLong(),
            day = parts[1],
            title = parts[2],
            startHour = parts[3].toFloat(),
            endHour = parts[4].toFloat(),
            color = Color(0xFFFFC8DD)
        )
    }
}