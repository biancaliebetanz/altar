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
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.ChipGroup
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private val roxo = Color.parseColor("#34346B")
    private val cinza = Color.parseColor("#696985")
    private val vermelho = Color.parseColor("#D93644")
    private val borda = Color.parseColor("#E1E0E9")

    data class Paroquia(
        val nome: String,
        val endereco: String,
        val horarios: String,
        val regiao: String,
        val posicao: GeoPoint
    )

    private val paroquias = listOf(
        Paroquia(
            "Paróquia São José",
            "R. das Flores, 120 · Centro",
            "Seg-Sex 19h | Dom 8h, 10h e 19h",
            "Centro",
            GeoPoint(-23.5505, -46.6333)
        ),
        Paroquia(
            "Paróquia Nossa Senhora",
            "Av. Paulista, 1500 · Zona Sul",
            "Ter-Sáb 18h | Dom 9h e 18h",
            "Zona Sul",
            GeoPoint(-23.5613, -46.6560)
        ),
        Paroquia(
            "Santuário Central",
            "Praça da Sé, 50 · Centro",
            "Diariamente 7h, 12h e 18h",
            "Santuários",
            GeoPoint(-23.5475, -46.6361)
        ),
        Paroquia(
            "Paróquia São Francisco",
            "R. das Oliveiras, 220 · Zona Oeste",
            "Sáb 19h | Dom 10h e 17h",
            "Zona Oeste",
            GeoPoint(-23.5580, -46.6680)
        )
    )

    private var paroquiasExibidas = paroquias.toList()
    private var indiceAtual = 0

    private lateinit var mapa: MapView
    private lateinit var btAnterior: Button
    private lateinit var btProximo: Button
    private lateinit var btnEventos: MaterialButton
    private lateinit var btnMapa: MaterialButton
    private lateinit var campoPesquisa: EditText
    private lateinit var grupoFiltros: ChipGroup
    private lateinit var containerListaParoquias: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        // Configuração do osmdroid antes do setContentView
        Configuration.getInstance().userAgentValue = "BimProjetoTelasEstaticas/1.0"

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        btAnterior = findViewById(R.id.btnAnterior)
        btProximo = findViewById(R.id.btnProximo)
        btnEventos = findViewById(R.id.btnEventos)
        btnMapa = findViewById(R.id.btnMapa)
        campoPesquisa = findViewById(R.id.etBarraPesquisaParoquias)
        grupoFiltros = findViewById(R.id.chipGroupFiltrosParoquias)
        containerListaParoquias = findViewById(R.id.containerListaParoquias)

        mapa = findViewById(R.id.mapa)
        mapa.setTileSource(TileSourceFactory.MAPNIK)
        mapa.setMultiTouchControls(true)
        mapa.controller.setZoom(15.0)

        // Botões de navegação no mapa
        btAnterior.setOnClickListener {
            mostrarLocal(indiceAtual - 1)
        }
        btProximo.setOnClickListener {
            mostrarLocal(indiceAtual + 1)
        }

        // Barra de navegação inferior
        btnEventos.setOnClickListener {
            startActivity(Intent(this, telaEventos::class.java))
        }
        btnMapa.setOnClickListener {
            // Já está no Mapa
        }

        // Filtro de pesquisa por texto
        campoPesquisa.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                atualizarFiltro()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filtro por Chip de Região
        grupoFiltros.setOnCheckedStateChangeListener { _, _ ->
            atualizarFiltro()
        }

        atualizarFiltro()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun atualizarFiltro() {
        val termo = campoPesquisa.text.toString().trim().lowercase()

        val regiaoSelecionada = when (grupoFiltros.checkedChipId) {
            R.id.chCentro -> "Centro"
            R.id.chZonaSul -> "Zona Sul"
            R.id.chZonaOeste -> "Zona Oeste"
            R.id.chSantuarios -> "Santuários"
            else -> "Todas"
        }

        paroquiasExibidas = paroquias.filter { p ->
            val bateRegiao = regiaoSelecionada == "Todas" || p.regiao.equals(regiaoSelecionada, ignoreCase = true)
            val bateTexto = termo.isEmpty() || p.nome.lowercase().contains(termo) || p.endereco.lowercase().contains(termo)
            bateRegiao && bateTexto
        }

        atualizarMarcadoresMapa()
        atualizarListaCards()

        if (paroquiasExibidas.isNotEmpty()) {
            mostrarLocal(0)
        }
    }

    private fun atualizarMarcadoresMapa() {
        mapa.overlays.clear()
        val iconeVermelho = ContextCompat.getDrawable(this, R.drawable.ic_marker_red)

        for (paroquia in paroquiasExibidas) {
            val marcador = Marker(mapa).apply {
                position = paroquia.posicao
                title = paroquia.nome
                snippet = paroquia.endereco
                icon = iconeVermelho
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                setOnMarkerClickListener { m, _ ->
                    val idx = paroquiasExibidas.indexOfFirst { it.posicao == m.position }
                    if (idx != -1) indiceAtual = idx
                    m.showInfoWindow()
                    true
                }
            }
            mapa.overlays.add(marcador)
        }
        mapa.invalidate()
    }

    private fun atualizarListaCards() {
        containerListaParoquias.removeAllViews()

        for (paroquia in paroquiasExibidas) {
            val params = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                topMargin = dp(12)
            }
            containerListaParoquias.addView(criarCardParoquia(paroquia), params)
        }
    }

    private fun criarCardParoquia(paroquia: Paroquia): MaterialCardView {
        val informacoes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        val iconePin = ImageView(this).apply {
            setImageResource(R.drawable.ic_marker_red)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = fundoArredondado("#EEEEF4", 12)
        }
        informacoes.addView(iconePin, LinearLayout.LayoutParams(dp(40), dp(40)))

        val textos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            addView(texto(paroquia.nome, 15f, roxo).apply {
                setTypeface(typeface, Typeface.BOLD)
            })
            addView(texto(paroquia.endereco, 12f, cinza))
            addView(texto("Missas: ${paroquia.horarios}", 12f, cinza))
        }

        informacoes.addView(textos, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply {
            marginStart = dp(10)
            marginEnd = dp(6)
        })

        val seloAberta = texto("Aberta", 11f, Color.parseColor("#187747")).apply {
            background = fundoArredondado("#E9F8EF", 20)
            setPadding(dp(8), dp(3), dp(8), dp(3))
            setTypeface(typeface, Typeface.BOLD)
        }
        informacoes.addView(seloAberta)

        val acoes = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL

            val verNoMapa = texto("Ver no Mapa", 14f, roxo).apply {
                gravity = Gravity.CENTER
                setOnClickListener {
                    val idx = paroquiasExibidas.indexOf(paroquia)
                    if (idx != -1) {
                        mostrarLocal(idx)
                    }
                }
            }
            addView(verNoMapa, LinearLayout.LayoutParams(0, MATCH_PARENT, 1f))

            val divisor = View(context).apply { setBackgroundColor(borda) }
            addView(divisor, LinearLayout.LayoutParams(dp(1), MATCH_PARENT))

            val verEventos = texto("Ver Eventos", 14f, vermelho).apply {
                gravity = Gravity.CENTER
                setTypeface(typeface, Typeface.BOLD)
                setOnClickListener {
                    startActivity(Intent(this@MainActivity, telaEventos::class.java))
                }
            }
            addView(verEventos, LinearLayout.LayoutParams(0, MATCH_PARENT, 1f))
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

    private fun mostrarLocal(indice: Int) {
        if (paroquiasExibidas.isEmpty()) return

        indiceAtual = (indice + paroquiasExibidas.size) % paroquiasExibidas.size
        val paroquia = paroquiasExibidas[indiceAtual]

        mapa.controller.animateTo(paroquia.posicao)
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

    override fun onResume() {
        super.onResume()
        mapa.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapa.onPause()
    }
}