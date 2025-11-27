package com.example.logiquiz.ui.home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.logiquiz.MainActivity
import com.example.logiquiz.R
import com.example.logiquiz.data.remote.client.ApiClient
import com.example.logiquiz.ui.profile.ProfileActivity
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Vistas del header y tarjetas
        val txtWelcomeTitle     = findViewById<TextView>(R.id.txtWelcomeTitle)
        val txtRankNumber       = findViewById<TextView>(R.id.txtRankNumber)
        val txtStreak           = findViewById<TextView>(R.id.txtStreak)
        val txtAccuracy         = findViewById<TextView>(R.id.txtAccuracy)
        val txtProgressPercent  = findViewById<TextView>(R.id.txtProgressPercent)
        val progressWeekly      = findViewById<ProgressBar>(R.id.progressWeekly)
        val btnProfile          = findViewById<TextView>(R.id.btnProfile)
        val btnPlayNow          = findViewById<Button>(R.id.btnPlayNow)

        // ====== Prefs: nombre y token guardados en el login ======
        val prefs = getSharedPreferences("auth", Context.MODE_PRIVATE)
        val name  = prefs.getString("user_name", "Jugador") ?: "Jugador"
        val token = prefs.getString("token", null)

        // Saludo inicial usando el nombre
        txtWelcomeTitle.text = "¡Hola, $name!\n¿Listo para un desafío?"

        // Click en el icono de perfil → ir a ProfileActivity
        btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // (Por ahora) botón Jugar Ahora solo muestra un mensaje
        btnPlayNow.setOnClickListener {
            Toast.makeText(this, "Aquí iría la pantalla de juego :)", Toast.LENGTH_SHORT).show()
        }

        // Si no hay token, regresamos al login
        if (token.isNullOrBlank()) {
            Toast.makeText(this, "Sesión vencida, vuelve a iniciar sesión", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // ====== Llamar a /me/stats para rank y stats ======
        lifecycleScope.launch {
            try {
                val response = ApiClient.auth.getMyStats("Bearer $token")

                if (response.isSuccessful) {
                    val body = response.body() ?: return@launch
                    val stats = body.stats

                    // Puesto en el ranking
                    txtRankNumber.text = "#${stats.rank}"

                    // Racha actual (usamos streak_best de momento)
                    txtStreak.text = stats.streak_best.toString()

                    // Precisión = correct / (correct + wrong)
                    val totalAnswers = stats.total_correct + stats.total_wrong
                    val accuracy = if (totalAnswers > 0) {
                        (stats.total_correct * 100) / totalAnswers
                    } else {
                        0
                    }
                    txtAccuracy.text = "$accuracy%"

                    // Progreso semanal: de momento lo ligamos al total_score
                    val progress = min(100, max(0, stats.total_score))
                    progressWeekly.progress = progress
                    txtProgressPercent.text = "$progress%"

                } else {
                    Toast.makeText(
                        this@HomeActivity,
                        "No se pudieron cargar tus estadísticas",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@HomeActivity,
                    "Error de red al cargar estadísticas: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
