package com.example.logiquiz   // usa este package que ves en la parte de arriba del archivo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.logiquiz.data.remote.client.ApiClient
import com.example.logiquiz.data.remote.dto.LoginRequest
import com.example.logiquiz.ui.home.HomeActivity   // HomeActivity la creamos en el siguiente punto
import com.example.logiquiz.R
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tu login está en activity_main.xml
        setContentView(R.layout.activity_main)

        // Referencias a las vistas del XML
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = edtEmail.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Ingresa email y contraseña", Toast.LENGTH_SHORT).show()
            } else {
                doLogin(email, password)
            }
        }
    }

    private fun doLogin(email: String, password: String) {
        lifecycleScope.launch {
            try {
                // Llamada REAL a tu API Laravel
                val response = ApiClient.auth.login(
                    LoginRequest(email = email, password = password)
                )

                if (response.isSuccessful) {
                    val body = response.body()
                    val token = body?.token.orEmpty()
                    val userName = body?.user?.name.orEmpty()

                    // Guardamos el token
                    getSharedPreferences("auth", Context.MODE_PRIVATE)
                        .edit()
                        .putString("token", token)
                        .apply()

                    Toast.makeText(
                        this@MainActivity,
                        "Inicio de sesión: $userName",
                        Toast.LENGTH_LONG
                    ).show()

                    // Ir al HOME
                    val intent = Intent(this@MainActivity, HomeActivity::class.java)
                    startActivity(intent)
                    finish()

                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Credenciales inválidas",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Error de red: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
