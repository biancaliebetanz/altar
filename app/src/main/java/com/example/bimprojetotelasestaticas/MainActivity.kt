package com.example.bimprojetotelasestaticas

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker


class MainActivity : AppCompatActivity() {
    data class Local(val nome: String, val posicao: GeoPoint)
    private lateinit var mapa: MapView
    private var indiceAtual = 0
    private lateinit var btAnterior : Button
    private lateinit var btProximo : Button
    private lateinit var btnEventos : MaterialButton
    private lateinit var btnMapa : MaterialButton
    // Lista dos pontos que terão marcador.
// Para adicionar um local, basta incluir uma linha aqui.
    private var locais = listOf(
        Local("Paróquia São José", GeoPoint(-23.5505, -46.6333)),
        Local("Paróquia Nossa Senhora", GeoPoint(-23.5613, -46.6560)),
        Local("Santuário Central", GeoPoint(-23.5475, -46.6361))
    )
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        // Precisa vir ANTES do setContentView
        Configuration.getInstance().userAgentValue = "BimProjetoTelasEstaticas/1.0"

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        btAnterior = findViewById(R.id.btnAnterior)
        btProximo = findViewById(R.id.btnProximo)
        btnEventos = findViewById(R.id.btnEventos)
        btnMapa = findViewById(R.id.btnMapa)
        mapa = findViewById(R.id.mapa)
        mapa.setTileSource(TileSourceFactory.MAPNIK)
        mapa.setMultiTouchControls(true)             // permite pinça para zoom
        mapa.controller.setZoom(15.0)

        val iconeVermelho = ContextCompat.getDrawable(this, R.drawable.ic_marker_red)

        // Cria os marcadores
        for (local in locais) {
            val marcador = Marker(mapa)
            marcador.position = local.posicao
            marcador.title = local.nome
            marcador.icon = iconeVermelho
            marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

            // Ao tocar no marcador, atualiza o índice atual
            marcador.setOnMarkerClickListener { m, _ ->
                val indice = locais.indexOfFirst { it.posicao == m.position }
                if (indice != -1) indiceAtual = indice
                m.showInfoWindow() // mostra o balão com o nome
                true
            }

            mapa.overlays.add(marcador)
        }

        // Botões de navegação
        btAnterior.setOnClickListener {
            mostrarLocal(indiceAtual - 1)
        }
        btProximo.setOnClickListener {
            mostrarLocal(indiceAtual + 1)
        }
        btnEventos.setOnClickListener {
            telaEventos();
        }
        btnMapa.setOnClickListener {
            telaMapa();
        }

        mostrarLocal(0)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    // Move o mapa até o local de índice informado
    private fun mostrarLocal(indice: Int) {
        if (locais.isEmpty()) return

        // Depois do último volta ao primeiro, e antes do primeiro vai ao último
        indiceAtual = (indice + locais.size) % locais.size

        val local = locais[indiceAtual]
        mapa.controller.animateTo(local.posicao)
    }

    // O mapa precisa saber quando a tela aparece ou some
    override fun onResume() {
        super.onResume()
        mapa.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapa.onPause()
    }

    private fun telaEventos(){
        var tela: Intent
        tela = Intent(this, telaEventos::class.java)
        startActivity(tela)
    }

    private fun telaMapa(){
        var tela: Intent
        tela = Intent(this, MainActivity::class.java)
        startActivity(tela)
    }
}