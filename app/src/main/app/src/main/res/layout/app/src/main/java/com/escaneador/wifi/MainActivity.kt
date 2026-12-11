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
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NexusScannerActivity : AppCompatActivity() {

    private lateinit var wifiManager: WifiManager
    private lateinit var listaRedes: ListView
    private lateinit var tvUltimaVarredura: TextView
    private val redes = mutableListOf<String>()

    private val wifiScanReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val sucesso = intent?.getBooleanExtra(WifiManager.SCAN_RESULTS_UPDATED, false)
            if (sucesso == true) {
                carregarResultados()
            } else {
                Toast.makeText(this@NexusScannerActivity, "Falha no escaneamento", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wifi_scanner)

        wifiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        listaRedes = findViewById(R.id.listaRedesWiFi)
        tvUltimaVarredura = findViewById(R.id.tvUltimaVarredura)
        val btnScanWiFi: Button = findViewById(R.id.btnScanWiFi)

        btnScanWiFi.setOnClickListener {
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

        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val horario = sdf.format(Date())
        tvUltimaVarredura.text = "Última varredura: $horario"

        val resultados: List<ScanResult> = wifiManager.scanResults
        redes.clear()

        for (r in resultados) {
            val forca = calcularForca(r.level)
            val frequencia = if (r.frequency > 4000) "5GHz" else "2.4GHz"
            redes.add("${r.SSID}\nForça: $forca | $frequencia")

            val codigosEncontrados = extrairCodigosDoNomeDaRede(r.SSID)
            if (codigosEncontrados.isNotEmpty()) {
                Toast.makeText(this, "📜 CÓDIGOS REVELADOS NO ESCANEAMENTO: $codigosEncontrados", Toast.LENGTH_LONG).show()
            }
        }

        val adaptador = ArrayAdapter(this, android.R.layout.simple_list_item_1, redes)
        listaRedes.adapter = adaptador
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

    private fun extrairCodigosDoNomeDaRede(nomeRede: String): List<String> {
        val padrao = Regex("""[a-zA-Z0-9]+""")
        val blocosEncontrados = padrao.findAll(nomeRede)
        return blocosEncontrados.map { it.value }.toList()
    }
}
