import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var wifiManager: WifiManager
    private lateinit var listaRedes: ListView
    private val redes = mutableListOf<String>()

    private val wifiScanReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val sucesso = intent?.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
            if (sucesso == true) {
                carregarResultados()
            } else {
                Toast.makeText(this@MainActivity, "Falha no escaneamento", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        listaRedes = findViewById(R.id.listaRedes)
        val btnScan: Button = findViewById(R.id.botaoEscanear)

        btnScan.setOnClickListener {
            verificarPermissoes()
        }
    }

    private fun verificarPermissoes() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                101
            )
            return
        }
        iniciarEscaneamento()
    }

    private fun iniciarEscaneamento() {
        val filtro = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        registerReceiver(wifiScanReceiver, filtro)
        val deuCerto = wifiManager.startScan()
        if (!deuCerto) {
            Toast.makeText(this, "Não foi possível iniciar o escaneamento", Toast.LENGTH_SHORT).show()
        }
    }

    private fun carregarResultados() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val resultados: List<ScanResult> = wifiManager.scanResults
        redes.clear()
        for (r in resultados) {
            redes.add("${r.SSID}  |  Sinal: ${r.level} dBm")

            // 🔍 AQUI É A NOVIDADE: procurar um PIN dentro do nome da rede
            val pinEncontrado = extrairPinDoNomeDaRede(r.SSID)
            if (pinEncontrado != null) {
                Toast.makeText(this, "🔐 PIN ENCONTRADO NO ESCANEAMENTO: $pinEncontrado", Toast.LENGTH_LONG).show()
            }
        }
        val adaptador = ArrayAdapter(this, android.R.layout.simple_list_item_1, redes)
        listaRedes.adapter = adaptador
        unregisterReceiver(wifiScanReceiver)
    }

    // 🧩 Função que busca números (PIN) dentro do nome da rede Wi‑Fi
    private fun extrairPinDoNomeDaRede(nomeRede: String): String? {
        val digitos = nomeRede.filter { it.isDigit() }
        return if (digitos.length >= 6) digitos.take(6) else null
    }
}
