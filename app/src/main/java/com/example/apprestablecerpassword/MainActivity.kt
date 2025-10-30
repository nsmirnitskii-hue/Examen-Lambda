package com.example.apprestablecerpassword

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Headers
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ResetPasswordScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResetPasswordScreen() {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    fun resetPassword() {
        if (username.isBlank()) return

        isLoading = true
        scope.launch {
            try {
                /*TO DO: Crea una variable llamada url para almacenar la url a la que hacer el POST */
                val url = "https://6y56k7hwr2xkm4xzvbcobhjwsa0ogmnj.lambda-url.us-east-1.on.aws/"
                val token ="mF8Xk9u2l7OaB5FZqvH2j1sW9cR8yTzP6aQvB0xE3fI"

                val client = OkHttpClient()
                val jsonBody = "{\"email\":\"$username\"}"
                val body = jsonBody.toRequestBody("application/json".toMediaType())
                val header: Headers = Headers.Builder().add("x-api-key", token).build()
                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .headers(header)
                    .build()


                val response = withContext(Dispatchers.IO) {
                    client.newCall(request).execute()
                }


                val json = JSONObject(response.body?.string())
                val pass = json.optString("verification_code", "Sin contraseña")


                password = pass
            } catch (e: Exception) {
                password = "Error: ${e.message}"
            } finally {
                isLoading = false
                showDialog = true
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Restablecer contraseña") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Usuario") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { resetPassword() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Cargando..." else "Restablecer contraseña")
            }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { Text("Resultado") },
                    text = { Text("Contraseña: $password") },
                    confirmButton = {
                        TextButton(onClick = { showDialog = false }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
}
