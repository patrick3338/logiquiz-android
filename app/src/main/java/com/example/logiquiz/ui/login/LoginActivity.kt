package com.example.logiquiz.ui.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.logiquiz.R
import com.example.logiquiz.data.remote.client.ApiClient
import com.example.logiquiz.data.remote.dto.LoginRequest
import com.example.logiquiz.ui.home.HomeActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Usamos tu layout de login (activity_main.xml)
        setContentView(R.layout.activity_main)

        // 1) Referencias a las vistas del XML
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        // 2) Click en el botón de login
        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Ingresa email y contraseña", Toast.LENGTH_SHORT).show()
            } else {
                // Llamada real a tu API
                doLogin(email, password)
            }
        }
    }

    private fun doLogin(email: String, password: String) {
        // Corrutina para no bloquear la UI
        lifecycleScope.launch {
            try {
                val response = ApiClient.auth.login(
                    LoginRequest(email = email, password = password)
                )

                // Log para ver qué está pasando
                Log.d("LOGIN", "code=${response.code()}")

                // ⬇️ Aquí va exactamente la lógica que quieres
                val responseBody = response.body()

                if (response.isSuccessful && responseBody != null) {

                    // Guardar token, nombre y email en SharedPreferences
                    val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)
                    with(prefs.edit()) {
                        putString("token", responseBody.token)
                        putString("user_name", responseBody.user.name)
                        putString("user_email", responseBody.user.email)
                        apply()
                    }

                    Toast.makeText(
                        this@LoginActivity,
                        "Inicio de sesión: ${responseBody.user.name}",
                        Toast.LENGTH_LONG
                    ).show()

                    // Ir al HOME
                    startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                    finish() // para que no vuelva al login con el botón Atrás

                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Credenciales inválidas",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Error de red: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
