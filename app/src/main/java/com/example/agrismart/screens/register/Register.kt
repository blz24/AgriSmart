package com.example.agrismart.screens.register

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.agrismart.data.AuthNavEvent
import com.example.agrismart.data.AuthViewModel
import com.example.agrismart.navigation.*

@Composable
fun RegisterScreen(
    navController: NavController,
) {

    val authViewModel: AuthViewModel = viewModel()
    val state = authViewModel.authState.collectAsState()
    val navEvent = authViewModel.navEvent.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(value = false) }
    var confirmPasswordVisible by remember { mutableStateOf(value = false) }

    var emailError by remember { mutableStateOf(value = false) }
    var passwordError by remember { mutableStateOf(value = false) }
    var confirmPasswordError by remember { mutableStateOf(value = false) }

    // ✅ Navigate AFTER success (important)
    LaunchedEffect(navEvent.value) {
        if (navEvent.value is AuthNavEvent.NavigateToLogin) {
            navController.navigate(ROUTE_LOGIN) {
                popUpTo(ROUTE_REGISTER) { inclusive = true }
            }
            authViewModel.resetNavEvent()
        }
    }

    val background = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F3D2E),
            Color(0xFF1B5E20),
            Color(0xFF43A047)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background),
        contentAlignment = Alignment.Center
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {

            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "🌿 AgriSmart",
                    fontSize = 28.sp,
                    color = Color(0xFF1B5E20)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Create your farming account",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // EMAIL
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = false
                    },
                    label = { Text("Email") },
                    isError = emailError,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                if (emailError) {
                    Text("Invalid email", color = Color.Red, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // PASSWORD
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = false
                    },
                    label = { Text("Password") },
                    isError = passwordError,
                    singleLine = true,
                    visualTransformation =
                        if (passwordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = {
                            passwordVisible = !passwordVisible
                        }) {
                            Text(if (passwordVisible) "Hide" else "Show")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (passwordError) {
                    Text("Password must be 6+ characters", color = Color.Red, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CONFIRM PASSWORD
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        confirmPasswordError = false
                    },
                    label = { Text("Confirm Password") },
                    isError = confirmPasswordError,
                    singleLine = true,
                    visualTransformation =
                        if (confirmPasswordVisible) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = {
                            confirmPasswordVisible = !confirmPasswordVisible
                        }) {
                            Text(if (confirmPasswordVisible) "Hide" else "Show")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (confirmPasswordError) {
                    Text("Passwords do not match", color = Color.Red, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // REGISTER BUTTON
                Button(
                    onClick = {

                        val emailValid =
                            Patterns.EMAIL_ADDRESS.matcher(email).matches()

                        val passValid = password.length >= 6
                        val match = password == confirmPassword

                        emailError = !emailValid
                        passwordError = !passValid
                        confirmPasswordError = !match

                        if (emailValid && passValid && match) {
                            authViewModel.register(email, password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1B5E20)
                    )
                ) {
                    Text("Create Account", color = Color.White)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 🔁 Back to Login
                TextButton(
                    onClick = {
                        navController.navigate(ROUTE_LOGIN) {
                            popUpTo(ROUTE_REGISTER) { inclusive = true }
                        }
                    }
                ) {
                    Text("Already have an account? Login")
                }

                // LOADING
                if (state.value.isLoading) {
                    Spacer(modifier = Modifier.height(10.dp))
                    CircularProgressIndicator()
                }

                // ERROR
                if (state.value.errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.value.errorMessage!!,
                        color = Color.Red
                    )
                }

                // SUCCESS MESSAGE (before redirect)
                if (navEvent.value is AuthNavEvent.NavigateToLogin) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Account created successfully 🎉",
                        color = Color(0xFF1B5E20)
                    )
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun Registerpreview(){
    RegisterScreen(rememberNavController())
}
