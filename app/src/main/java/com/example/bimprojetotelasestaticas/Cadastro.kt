package com.example.bimprojetotelasestaticas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Cadastro : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)

        val btnCadastrar = findViewById<Button>(R.id.btnCadastrar)
        val btnFazerLogin = findViewById<Button>(R.id.btnFazerLogin)

        btnCadastrar.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
            finish()
        }

        btnFazerLogin.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
            finish()
        }
    }
}