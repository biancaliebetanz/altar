package com.example.bimprojetotelasestaticas

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.card.MaterialCardView
import kotlin.math.roundToInt

class PainelParoquia : AppCompatActivity() {

    private val roxo = Color.parseColor("#34346B")
    private val cinza = Color.parseColor("#696985")
    private val vermelho = Color.parseColor("#D93644")
    private val borda = Color.parseColor("#E1E0E9")

    private data class Evento(
        val titulo: String,
        val dataELocal: String,
        val detalhes: String
    )

    private val eventos = listOf(
        Evento(
            "Missa de Corpus Christi",
            "19/06/2026 às 09:00 · Nossa Senhora",
            "Missa · 200 vagas"
        ),
        Evento(
            "Retiro Jovem Altar 2026",
            "21/06/2026 às 08:00 · São Francisco",
            "Retiro · 40 vagas"
        ),
        Evento(
            "Adoração ao Santíssimo",
            "20/06/2026 às 19h30 · Santo Antônio",
            "Adoração · 80 vagas"
        ),
        Evento(
            "Bazar Beneficente",
            "22/06/2026 às 10h · São José",
            "Evento Social · 150 vagas"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_painel_paroquia)

        val raiz = findViewById<View>(R.id.painelAdminRoot)
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { view, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        findViewById<View>(R.id.btnVoltarPainel).setOnClickListener {
            finish()
        }

        val lista = findViewById<LinearLayout>(R.id.listaEventosAdmin)
        for (evento in eventos) {
            val margens = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
            margens.topMargin = dp(12)
            lista.addView(criarCard(evento), margens)
        }

        findViewById<View>(R.id.abaParoquiaAdmin).setOnClickListener {
            mostrarEventos(false)
        }

        findViewById<View>(R.id.abaEventosAdmin).setOnClickListener {
            mostrarEventos(true)
        }

        mostrarEventos(savedInstanceState?.getBoolean("abaEventos") == true)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val abaEventos = findViewById<View>(R.id.abaEventosAdmin)
        outState.putBoolean("abaEventos", abaEventos.isSelected)
    }

    private fun mostrarEventos(ativo: Boolean) {
        val abaParoquia = findViewById<TextView>(R.id.abaParoquiaAdmin)
        val abaEventos = findViewById<TextView>(R.id.abaEventosAdmin)

        abaParoquia.isSelected = !ativo
        abaEventos.isSelected = ativo
        abaParoquia.setTextColor(if (ativo) cinza else vermelho)
        abaEventos.setTextColor(if (ativo) vermelho else cinza)

        findViewById<View>(R.id.indicadorParoquiaAdmin).visibility =
            if (ativo) View.INVISIBLE else View.VISIBLE

        findViewById<View>(R.id.indicadorEventosAdmin).visibility =
            if (ativo) View.VISIBLE else View.INVISIBLE

        findViewById<View>(R.id.conteudoParoquiaAdmin).visibility =
            if (ativo) View.GONE else View.VISIBLE

        findViewById<View>(R.id.conteudoEventosAdmin).visibility =
            if (ativo) View.VISIBLE else View.GONE
    }

    private fun criarCard(evento: Evento): MaterialCardView {
        val informacoes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val calendario = ImageView(this).apply {
            setImageResource(R.drawable.iccalendar)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = fundoArredondado("#EEEEF4", 12)
        }
        informacoes.addView(calendario, LinearLayout.LayoutParams(dp(40), dp(40)))

        val textos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            addView(texto(evento.titulo, 15f, roxo).apply {
                setTypeface(typeface, Typeface.BOLD)
            })
            addView(texto(evento.dataELocal, 12f, cinza))
            addView(texto(evento.detalhes, 12f, cinza))
        }

        informacoes.addView(textos, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply {
            marginStart = dp(10)
            marginEnd = dp(6)
        })

        val seloAtivo = texto("Ativo", 11f, Color.parseColor("#187747")).apply {
            background = fundoArredondado("#E9F8EF", 20)
            setPadding(dp(8), dp(3), dp(8), dp(3))
            setTypeface(typeface, Typeface.BOLD)
        }
        informacoes.addView(seloAtivo)

        val acoes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL

            val editar = texto("Editar", 14f, roxo).apply {
                gravity = Gravity.CENTER
            }
            addView(editar, LinearLayout.LayoutParams(0, MATCH_PARENT, 1f))

            val divisor = View(context).apply { setBackgroundColor(borda) }
            addView(divisor, LinearLayout.LayoutParams(dp(1), MATCH_PARENT))

            val remover = texto("Remover", 14f, vermelho).apply {
                gravity = Gravity.CENTER
            }
            addView(remover, LinearLayout.LayoutParams(0, MATCH_PARENT, 1f))
        }

        val conteudo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(informacoes, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

            val divisor = View(context).apply { setBackgroundColor(borda) }
            addView(divisor, LinearLayout.LayoutParams(MATCH_PARENT, dp(1)))

            addView(acoes, LinearLayout.LayoutParams(MATCH_PARENT, dp(48)))
        }

        return MaterialCardView(this).apply {
            setCardBackgroundColor(Color.WHITE)
            radius = dp(16).toFloat()
            cardElevation = dp(2).toFloat()
            strokeWidth = dp(1)
            setStrokeColor(borda)
            addView(conteudo)
        }
    }

    private fun texto(valor: String, tamanho: Float, cor: Int): TextView {
        return TextView(this).apply {
            text = valor
            textSize = tamanho
            setTextColor(cor)
        }
    }

    private fun fundoArredondado(cor: String, raio: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(cor))
            cornerRadius = dp(raio).toFloat()
        }
    }

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).roundToInt()
}