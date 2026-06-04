package com.julia.cat_schedules

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    var screen by remember { mutableStateOf("home") }

    if (screen == "home") {
        HomeScreen(
            onMakeClick = { screen = "add" }
        )
    } else {
        AddScheduleScreen(
            onBackClick = { screen = "home" }
        )
    }
}

@Composable
fun HomeScreen(onMakeClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFFF7EC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🐱", fontSize = 90.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Text("안녕 리아!", fontSize = 30.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Text("오늘도 화이팅냥 💛", fontSize = 18.sp)

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = onMakeClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFC8DD)
                )
            ) {
                Text("시간표 만들기")
            }
        }
    }
}

@Composable
fun AddScheduleScreen(onBackClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFFF7EC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(50.dp))

            Text("📚 시간표 추가", fontSize = 28.sp)

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text("과목 또는 일정 이름") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text("시작 시간 예: 15:00") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text("끝나는 시간 예: 16:00") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD36E)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("저장하기 🐾")
            }

            Spacer(modifier = Modifier.height(12.dp))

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