package com.example.logiquiz.ui.profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.logiquiz.R
import com.example.logiquiz.ui.login.LoginActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Vistas
        val imgAvatar = findViewById<ImageView>(R.id.imgAvatar)
        val txtName = findViewById<TextView>(R.id.txtName)
        val txtEmail = findViewById<TextView>(R.id.txtEmail)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Leer datos guardados en el login
        val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)
        val name = prefs.getString("user_name", "Invitado")
        val email = prefs.getString("user_email", "sin correo")

        txtName.text = name
        txtEmail.text = email

        // (Opcional) podrías cambiar el avatar según inicial del nombre más adelante

        // CERRAR SESIÓN
        btnLogout.setOnClickListener {
            // Borrar TODO
            prefs.edit().clear().apply()

            // Ir al login y limpiar el back stack
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            // no hace falta finish() por las flags, pero se puede dejar
            finish()
        }
    }
}
