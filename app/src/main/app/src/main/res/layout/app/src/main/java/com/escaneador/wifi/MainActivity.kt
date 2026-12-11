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
    private lateinit var redes: MutableList<String>
    private lateinit var adaptador: ArrayAdapter<String>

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
        redes = mutableListOf()
        adaptador = ArrayAdapter(this, android.R.layout.simple_list_item_1, redes)

        val listaRedes: ListView = findViewById(R.id.listaRedes)
        listaRedes.adapter = adaptador

        val botaoEscanear: Button = findViewById(R.id.botaoEscanear)
        botaoEscanear.setOnClickListener {
            verificarPermissoes()
        }

        val botaoScanner: Button = findViewById(R.id.botaoScanner)
        botaoScanner.setOnClickListener {
            val irParaScanner = Intent(this, NexusScannerActivity::class.java)
            startActivity(irParaScanner)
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
            val forca = calcularForca(r.level)
            val frequencia = if (r.frequency > 4000) "5GHz" else "2.4GHz"
            redes.add("${r.SSID}  |  Força: $forca  |  $frequencia")

            val pinEncontrado = extrairPinDoNomeDaRede(r.SSID)
            if (pinEncontrado != null) {
                Toast.makeText(this, "🔐 PIN ENCONTRADO: $pinEncontrado", Toast.LENGTH_LONG).show()
            }
        }

        adaptador.notifyDataSetChanged()
        unregisterReceiver(wifiScanReceiver)
    }

    private fun calcularForca(level: Int): String {
        return when {
            level >= -50 -> "●●●●●"
            level >= -60 -> "●●●●○"
            level >= -70 -> "●●●○○"
            level >= -80 -> "●●○○○"
            else -> "●○○○○"
        }
    }

    private fun extrairPinDoNomeDaRede(nomeRede: String): String? {
        val padrao = Regex("""\d{6}""")
        val resultado = padrao.find(nomeRede)
        return resultado?.value
    }
}
