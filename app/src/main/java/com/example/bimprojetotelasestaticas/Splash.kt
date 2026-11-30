package com.example.bimprojetotelasestaticas

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private val abrirLogin = Runnable {
        startActivity(Intent(this, Login::class.java))
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Força o aplicativo a usar sempre o Tema Claro (Light Mode)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        handler.postDelayed(abrirLogin, 2_000L)
    }

    override fun onDestroy() {
        handler.removeCallbacks(abrirLogin)
        super.onDestroy()
    }
}