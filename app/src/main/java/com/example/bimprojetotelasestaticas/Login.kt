package com.example.bimprojetotelasestaticas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar

class Login : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        val campoUsuario = findViewById<EditText>(R.id.edtUsuario)
        val campoSenha = findViewById<EditText>(R.id.edtSenha)
        val botaoEntrar = findViewById<Button>(R.id.btnEntrar)
        val botaoCriarConta = findViewById<Button>(R.id.btnCriarConta)

        botaoEntrar.setOnClickListener {
            val usuario = campoUsuario.text.toString().trim().lowercase()
            val senha = campoSenha.text.toString()

            when {
                ( usuario == "paroquia") && senha == "123456" -> {
                    startActivity(Intent(this, PainelParoquia::class.java))
                }

                (usuario == "usuario") && senha == "78910" -> {
                    startActivity(Intent(this, MainActivity::class.java))
                }

                else -> {
                    Snackbar.make(
                        botaoEntrar,
                        "Usuário ou senha inválidos.",
                        2_000
                    ).show()
                }
            }
        }
        botaoCriarConta.setOnClickListener {
            startActivity(Intent(this, Cadastro::class.java))
        }
    }
}