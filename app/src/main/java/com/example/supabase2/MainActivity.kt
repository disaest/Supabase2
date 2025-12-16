@file:Suppress("DEPRECATION")

package com.example.supabase2

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.supabase2.ui.theme.Supabase2Theme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.PasswordVisualTransformation

object SupabaseConnect {
    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = "https://wwavbtrdkyifgyfqmjyr.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind3YXZidHJka3lpZmd5ZnFtanlyIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjU0OTM5ODYsImV4cCI6MjA4MTA2OTk4Nn0.23xMTG8Tu-f-FBB0Q_w2PoMN1VKdeI_Yjeqq-COiT30"
    ) {
        install(Postgrest)
        install(Auth)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Supabase2Theme {
                WorldCinemaApp()
            }
        }
    }
}

@Composable
fun WorldCinemaApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(
                onSignUpClick = { navController.navigate("register") },
                onLoginSuccess = {
                    navController.navigate("main") { popUpTo("login") { inclusive = true } }
                }
            )
        }


        composable("register") {
            RegisterScreen(
                onRegisterClick = {
                    navController.navigate("main")
                },
                onHaveAccountClick = {
                    navController.popBackStack()
                }
            )
        }

        composable("main") {
            MainScreen(
                navToLogin = {
                    navController.navigate("login") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
fun LoginScreen(
    onSignUpClick: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2E266F))
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(60.dp))

        Image(
            painter = painterResource(id = R.drawable.frame_70),
            contentDescription = null,
            modifier = Modifier.size(180.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        AuthTextField(
            hint = "E-mail",
            value = email,
            onValueChange = { email = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            hint = "Пароль",
            value = password,
            isPassword = true,
            onValueChange = { password = it }
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                scope.launch {
                    val success = AuthService.login(email, password)
                    if (success) {
                        onLoginSuccess()
                    } else {
                        println("Неверный логин или пароль")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE63600)
            )
        ) {
            Text("Войти", color = Color.White, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onSignUpClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.dp,
                brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF9A8EC1))
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFE63600)
            )
        ) {
            Text("Регистрация", fontSize = 16.sp)
        }
    }
}

@Composable
fun RegisterScreen(
    onRegisterClick: () -> Unit,
    onHaveAccountClick: () -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var repeatPassword by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2E266F))
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(60.dp))

        Image(
            painter = painterResource(id = R.drawable.frame_70),
            contentDescription = null,
            modifier = Modifier.size(180.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        AuthTextField("Имя", firstName) { firstName = it }
        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField("Фамилия", lastName) { lastName = it }
        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField("E-mail", email) { email = it }
        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            hint = "Пароль",
            value = password,
            isPassword = true
        ) { password = it }

        Spacer(modifier = Modifier.height(12.dp))

        AuthTextField(
            hint = "Повторите пароль",
            value = repeatPassword,
            isPassword = true
        ) { repeatPassword = it }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                if (password != repeatPassword) return@Button
                scope.launch {
                    val result = AuthService.register(firstName, lastName, email, password)
                    if (result.isSuccess) onRegisterClick()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63600))
        ) {
            Text("Зарегистрироваться", color = Color.White)
        }


        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onHaveAccountClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 1.dp,
                brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF9A8EC1))
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFE63600)
            )
        ) {
            Text("У меня уже есть аккаунт", fontSize = 14.sp)
        }
    }
}

@Composable
fun MainScreen(navToLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2E266F))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.image_1),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
            )

            Image(
                painter = painterResource(id = R.drawable._6ad23c366234e012e61c1dd26a9fe4615a3020c),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .height(120.dp)
                    .align(Alignment.Center)
            )

            Row (
                modifier = Modifier.align(Alignment.BottomCenter)
            ){
                Button(
                    onClick = { /* Смотрим фильм */ },
                    modifier = Modifier
                        .padding(bottom = 20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63600))
                ) { Text("Смотреть", color = Color.White, fontSize = 16.sp) }

                Button(
                    onClick = { navToLogin() },
                    modifier = Modifier
                        .padding(bottom = 20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE63600))
                ) {
                    Text("Выйти", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("В тренде", color = Color(0xFFE63600), fontSize = 20.sp)
            Text("Новое", color = Color(0xFFE63600), fontSize = 20.sp)
            Text("Для Вас", color = Color(0xFFE63600), fontSize = 20.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(start = 16.dp)
        ) {
            MoviePoster(R.drawable.rectangle_1)
            MoviePoster(R.drawable.rectangle_5)
            MoviePoster(R.drawable.rectangle_6)
            MoviePoster(R.drawable._edddba7295561be720b12959e41eaf4ede182d7)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun MoviePoster(resId: Int) {
    Image(
        painter = painterResource(id = resId),
        contentDescription = null,
        modifier = Modifier
            .padding(end = 12.dp)
            .size(width = 120.dp, height = 170.dp)
    )
}

object AuthService {

    suspend fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            SupabaseConnect.client.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }
            val user = SupabaseConnect.client.auth.currentUserOrNull()
                ?: return Result.failure(Exception("User is null"))

            SupabaseConnect.client
                .from("profiles")
                .insert(
                    mapOf(
                        "id" to user.id,
                        "first_name" to firstName,
                        "last_name" to lastName,
                        "mail" to email
                    )
                )

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Boolean {
        return try {
            SupabaseConnect.client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            SupabaseConnect.client.auth.currentUserOrNull() != null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

@Composable
fun AuthTextField(
    hint: String,
    value: String,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(hint, color = Color(0xFF9A8EC1)) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF9A8EC1), RoundedCornerShape(6.dp)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF9A8EC1),
            unfocusedBorderColor = Color(0xFF9A8EC1),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color.White
        )
    )
}