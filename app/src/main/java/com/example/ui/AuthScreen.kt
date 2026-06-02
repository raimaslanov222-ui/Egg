package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: GameViewModel) {
    var emailInput by remember { mutableStateOf("") }
    var codeInput by remember { mutableStateOf("") }
    var nicknameInput by remember { mutableStateOf("") }
    var authError by remember { mutableStateOf<String?>(null) }
    var showGoogleAccountPicker by remember { mutableStateOf(false) }
    var showNotificationDialog by remember { mutableStateOf<String?>(null) }

    // Stepper state:
    // 0 = Landing (Choose Google or Email)
    // 1 = Email Input Mode
    // 2 = OTP Code Verification
    // 3 = Entering Nickname Final Selection
    var currentStep by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A), // Slate 900
                        Color(0xFF020617)  // Slate 950
                    )
                )
            )
            .testTag("auth_screen_container")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Visual Logo / Hero Graphic
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B))
                    .border(2.dp, Color(0xFFFFD700), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🥚",
                    fontSize = 54.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Яичный Симулятор",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Войдите через Google или Gmail для сохранения монет,",
                color = Color(0xFF94A3B8),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Dynamic Step Form Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151929)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (currentStep) {
                        0 -> {
                            // LANDING SELECTOR
                            Text(
                                text = "Авторизация профиля",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Google button
                            Button(
                                onClick = { showGoogleAccountPicker = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_login_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text("🔵 🔴 🟡 🟢", fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp))
                                    Text(
                                        "Войти через Google",
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Email standard button
                            OutlinedButton(
                                onClick = { currentStep = 1 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("email_login_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF6366F1)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6366F1))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.Email, contentDescription = "Email", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Войти по Email / Gmail",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        1 -> {
                            // EMAIL INPUT MODE
                            Text(
                                text = "Введите ваш Email",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "На ваш Gmail придет разовый код безопасности для активации профиля",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("Email (например, mail@gmail.com)") },
                                placeholder = { Text("your.email@gmail.com") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("email_input_field"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            if (authError != null) {
                                Text(
                                    text = authError ?: "",
                                    color = Color(0xFFEF4444),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    if (emailInput.contains("@") && emailInput.contains(".")) {
                                        authError = null
                                        viewModel.sendOtpCodeToEmail(emailInput)
                                        showNotificationDialog = "Код подтверждения был отправлен на $emailInput! Введите полученный код на следующем шаге."
                                        currentStep = 2
                                    } else {
                                        authError = "Пожалуйста, введите корректный адрес электронной почты!"
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("send_code_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Получить код в Gmail", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            TextButton(onClick = { currentStep = 0 }) {
                                Text("Назад", color = Color(0xFF94A3B8))
                            }
                        }

                        2 -> {
                            // OTP CODE VERIFICATION SCREEN
                            Text(
                                text = "Ввод подтверждения",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Смотрите письмо во входящих на почте $emailInput",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it },
                                label = { Text("Код из Gmail (6 цифр)") },
                                placeholder = { Text("Например: 777777") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("otp_code_input_field"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Подсказка для теста: введите 777777 или реальный сдгенерированный код",
                                color = Color(0xFFFFD700).copy(0.7f),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            if (authError != null) {
                                Text(
                                    text = authError ?: "",
                                    color = Color(0xFFEF4444),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 8.dp),
                                    textAlign = TextAlign.Center
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.verifyOtpAndContinue(
                                        enteredCode = codeInput,
                                        onVerified = {
                                            authError = null
                                            currentStep = 3
                                        },
                                        onError = {
                                            authError = it
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("verify_otp_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Проверить код", fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(onClick = { currentStep = 1 }) {
                                    Text("Назад", color = Color(0xFF94A3B8))
                                }

                                TextButton(
                                    onClick = {
                                        viewModel.sendOtpCodeToEmail(emailInput)
                                        showNotificationDialog = "Новый код подтверждения был выслан!"
                                    },
                                    enabled = viewModel.otpConfirmationTimer <= 0
                                ) {
                                    val timerText = if (viewModel.otpConfirmationTimer > 0) " (${viewModel.otpConfirmationTimer}с)" else ""
                                    Text("Выслать повторно$timerText", color = Color(0xFF6366F1))
                                }
                            }
                        }

                        3 -> {
                            // CHOOSE NICKNAME SCREEN (FINAL STAGE)
                            Text(
                                text = "Регистрация профиля",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Введите ваш никнейм для сохранения в таблице рекордов и игры в Дуэлях",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = nicknameInput,
                                onValueChange = { nicknameInput = it },
                                label = { Text("Придумайте Никнейм") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth().testTag("nickname_input_field"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Suggestions nicknames inside
                            Text(
                                text = "Рекомендованные ники:",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val suggested = listOf("SuperHen", "EggSlayer", "YolkBoss")
                                suggested.forEach { sug ->
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                            .clickable { nicknameInput = sug }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(sug, color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (authError != null) {
                                Text(
                                    text = authError ?: "",
                                    color = Color(0xFFEF4444),
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    if (nicknameInput.trim().length >= 3) {
                                        authError = null
                                        viewModel.completeRegistrationAndSave(nicknameInput.trim())
                                        showNotificationDialog = "Добро пожаловать в игру, $nicknameInput! Ваш профиль успешно зарегистрирован."
                                    } else {
                                        authError = "Никнейм должен быть не короче 3 символов!"
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("submit_registration_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "Зарегистрироваться и играть!",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animated Google Accounts Selection Dialog Simulator
        if (showGoogleAccountPicker) {
            Dialog(onDismissRequest = { showGoogleAccountPicker = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFF334155))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Выберите аккаунт Google",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        val sampleGmailAccounts = listOf(
                            "raimaslanov222@gmail.com",
                            "eggdrop.champion@gmail.com",
                            "gamingpro@gmail.com"
                        )

                        sampleGmailAccounts.forEach { sampleEmail ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF151929)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable {
                                        emailInput = sampleEmail
                                        showGoogleAccountPicker = false
                                        // Auto-step to sending Gmail Verification Code matching the requested behavior
                                        viewModel.sendOtpCodeToEmail(sampleEmail)
                                        showNotificationDialog = "Защитный Gmail-код был выслан на $sampleEmail! Введите его для верификации."
                                        currentStep = 2
                                    },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF334155))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF6366F1)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = sampleEmail.first().uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = sampleEmail,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "google.com/accounts",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        TextButton(onClick = { showGoogleAccountPicker = false }) {
                            Text("Отмена", color = Color(0xFF94A3B8))
                        }
                    }
                }
            }
        }

        // Notification Prompt Alert Simulator (shows the generated actual code so the user knows exactly what to type!)
        showNotificationDialog?.let { alertText ->
            Dialog(onDismissRequest = { showNotificationDialog = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, Color(0xFFFFD700))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Уведомление системы 📬",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700),
                            fontSize = 18.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Text(
                            text = alertText,
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // If OTP was sent, show the actual verification code for convenience
                        if (viewModel.isOtpCodeSent && currentStep == 2) {
                            Text(
                                text = "Код подтверждения:",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp
                            )
                            Text(
                                text = viewModel.otpSentCode,
                                color = Color(0xFF4ADE80),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        Button(
                            onClick = { showNotificationDialog = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Продолжить", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
