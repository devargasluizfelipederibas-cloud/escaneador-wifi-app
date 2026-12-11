import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class GeradorPinActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gerador_pin)

        val pinGerado: TextView = findViewById(R.id.pinGerado)
        val botaoGerar: Button = findViewById(R.id.botaoGerar)

        // Gera um PIN novo ao abrir a tela
        gerarPinAleatorio(pinGerado)

        // Gera um PIN novo cada vez que tocar no botão
        botaoGerar.setOnClickListener {
            gerarPinAleatorio(pinGerado)
        }
    }

    private fun gerarPinAleatorio(visualizador: TextView) {
        val pin = StringBuilder()
        for (i in 1..6) {
            val digito = Random.nextInt(0, 10)
            pin.append(digito)
        }
        visualizador.text = pin.toString()
    }
}
