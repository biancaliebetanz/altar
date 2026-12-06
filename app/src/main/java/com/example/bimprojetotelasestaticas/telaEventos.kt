package com.example.bimprojetotelasestaticas

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.ChipGroup
import kotlin.math.roundToInt

class telaEventos : AppCompatActivity() {

    private val roxo = Color.parseColor("#34346B")
    private val cinza = Color.parseColor("#696985")
    private val vermelho = Color.parseColor("#D93644")
    private val borda = Color.parseColor("#E1E0E9")

    private data class Evento(
        val titulo: String,
        val dataELocal: String,
        val detalhes: String,
        val categoria: String
    )

    private val eventos = listOf(
        Evento(
            "Missa de Corpus Christi",
            "19/06/2026 às 09:00 · Nossa Senhora",
            "Missa · 200 vagas",
            "Missa"
        ),
        Evento(
            "Retiro Jovem Altar 2026",
            "21/06/2026 às 08:00 · São Francisco",
            "Retiro · 40 vagas",
            "Retiro"
        ),
        Evento(
            "Adoração ao Santíssimo",
            "20/06/2026 às 19h30 · Santo Antônio",
            "Adoração · 80 vagas",
            "Adoração"
        ),
        Evento(
            "Bazar Beneficente",
            "22/06/2026 às 10h · São José",
            "Evento Social · 150 vagas",
            "Social"
        )
    )

    private lateinit var containerLista: LinearLayout
    private lateinit var campoPesquisa: EditText
    private lateinit var grupoFiltros: ChipGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_eventos)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        containerLista = findViewById(R.id.containerListaEventos)
        campoPesquisa = findViewById(R.id.etBarraPesquisaEventos)
        grupoFiltros = findViewById(R.id.chipGroupFiltros)

        // Configura o menu de navegação inferior
        findViewById<MaterialButton>(R.id.btnMapa)?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        findViewById<MaterialButton>(R.id.btnEventos)?.setOnClickListener {
            // Já está na tela de eventos
        }

        // Filtro por texto na barra de pesquisa
        campoPesquisa.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                atualizarLista()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filtro por categoria nos Chips
        grupoFiltros.setOnCheckedStateChangeListener { _, _ ->
            atualizarLista()
        }

        atualizarLista()
    }

    private fun atualizarLista() {
        containerLista.removeAllViews()
        val termo = campoPesquisa.text.toString().trim().lowercase()

        val idChecked = grupoFiltros.checkedChipId
        val categoriaSelecionada = when (idChecked) {
            R.id.chMissa -> "Missa"
            R.id.chRetiro -> "Retiro"
            R.id.chAdoracao -> "Adoração"
            else -> "Todos"
        }

        val eventosFiltrados = eventos.filter { ev ->
            val bateCategoria = categoriaSelecionada == "Todos" || ev.categoria.equals(categoriaSelecionada, ignoreCase = true)
            val bateTexto = termo.isEmpty() || ev.titulo.lowercase().contains(termo) || ev.dataELocal.lowercase().contains(termo)
            bateCategoria && bateTexto
        }

        for (evento in eventosFiltrados) {
            val params = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = dp(12)
            }
            containerLista.addView(criarCard(evento), params)
        }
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

        val seloDisponivel = texto("Disponível", 11f, Color.parseColor("#187747")).apply {
            background = fundoArredondado("#E9F8EF", 20)
            setPadding(dp(8), dp(3), dp(8), dp(3))
            setTypeface(typeface, Typeface.BOLD)
        }
        informacoes.addView(seloDisponivel)

        val acoes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL

            val verDetalhes = texto("Ver Detalhes", 14f, roxo).apply {
                gravity = Gravity.CENTER
            }
            addView(verDetalhes, LinearLayout.LayoutParams(0, MATCH_PARENT, 1f))

            val divisor = View(context).apply { setBackgroundColor(borda) }
            addView(divisor, LinearLayout.LayoutParams(dp(1), MATCH_PARENT))

            val garantirVaga = texto("Garantir Vaga", 14f, vermelho).apply {
                gravity = Gravity.CENTER
                setTypeface(typeface, Typeface.BOLD)
            }
            addView(garantirVaga, LinearLayout.LayoutParams(0, MATCH_PARENT, 1f))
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