package com.example.taskflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskflow.ui.theme.GreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onSignUpSuccess: (name: String, email: String, password: String) -> Unit,
    onLoginClick: () -> Unit,
    onBack: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var agreedToTerms by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(8.dp))

        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground)
        }

        Spacer(Modifier.height(16.dp))

        Text("Create Account", fontSize = 28.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Text("Sign up to get started with TaskFlow", fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(28.dp))

        LabeledTextField(
            label = "Full Name",
            value = fullName,
            onValueChange = { fullName = it; error = null },
            placeholder = "John Doe"
        )

        Spacer(Modifier.height(16.dp))

        LabeledTextField(
            label = "Email",
            value = email,
            onValueChange = { email = it; error = null },
            placeholder = "john@example.com",
            keyboardType = KeyboardType.Email
        )

        Spacer(Modifier.height(16.dp))

        LabeledTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it; error = null },
            placeholder = "Enter your password",
            isPassword = true,
            passwordVisible = passwordVisible,
            onTogglePassword = { passwordVisible = !passwordVisible }
        )

        Spacer(Modifier.height(16.dp))

        LabeledTextField(
            label = "Confirm Password",
            value = confirmPassword,
            onValueChange = { confirmPassword = it; error = null },
            placeholder = "Confirm your password",
            isPassword = true,
            passwordVisible = confirmVisible,
            onTogglePassword = { confirmVisible = !confirmVisible }
        )

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = agreedToTerms, onCheckedChange = { agreedToTerms = it },
                colors = CheckboxDefaults.colors(checkedColor = GreenPrimary))
            Text("I agree to the ", fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground)
            Text("Terms & Conditions", fontSize = 13.sp, color = GreenPrimary,
                fontWeight = FontWeight.Medium)
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                when {
                    fullName.isBlank() -> error = "Please enter your name"
                    email.isBlank() || !email.contains("@") -> error = "Please enter a valid email"
                    password.length < 6 -> error = "Password must be at least 6 characters"
                    password != confirmPassword -> error = "Passwords don't match"
                    else -> onSignUpSuccess(fullName.trim(), email.trim().lowercase(), password)
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            enabled = agreedToTerms
        ) {
            Text("Sign Up", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Already have an account? ", fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Log in", fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                color = GreenPrimary, modifier = Modifier.clickable { onLoginClick() })
        }

        Spacer(Modifier.height(24.dp))
    }
}