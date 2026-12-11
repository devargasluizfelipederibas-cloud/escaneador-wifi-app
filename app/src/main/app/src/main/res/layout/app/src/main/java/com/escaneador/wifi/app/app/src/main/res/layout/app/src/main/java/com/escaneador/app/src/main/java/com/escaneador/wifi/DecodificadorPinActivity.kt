import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DecodificadorPinActivity : AppCompatActivity() {

    private val pinOriginal = "121212"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_decodificador)

        val campoEntrada: EditText = findViewById(R.id.campoEntrada)
        val botaoAnalisar: Button = findViewById(R.id.botaoAnalisar)
        val botaoDecodificar: Button = findViewById(R.id.botaoDecodificar)
        val resultado: TextView = findViewById(R.id.resultado)

        botaoAnalisar.setOnClickListener {
            val entrada = campoEntrada.text.toString().trim()
            if (entrada.length != 6) {
                resultado.text = "⚠️ Digite um PIN de 6 dígitos"
                return@setOnClickListener
            }
            val padrao = identificarPadrao(entrada)
            resultado.text = "📋 Padrão identificado:\n$padrao"
        }

        botaoDecodificar.setOnClickListener {
            val entrada = campoEntrada.text.toString().trim()
            if (entrada.length != 6) {
                resultado.text = "⚠️ Digite um PIN de 6 dígitos"
                return@setOnClickListener
            }
            val tentativa = decodificarPorPadrao(entrada)
            resultado.text = if (tentativa == pinOriginal) {
                "✅ PIN REVELADO: $tentativa\n\n🔓 Padrão confirmado!"
            } else {
                "❌ Não foi possível decodificar\nTentativa: $tentativa\n\nO PIN não segue esse padrão."
            }
        }
    }

    private fun identificarPadrao(pin: String): String {
        val digitos = pin.map { it.toString().toInt() }

        return when {
            ehSequenciaCrescente(digitos) -> "📈 Sequência crescente"
            ehSequenciaDecrescente(digitos) -> "📉 Sequência decrescente"
            ehRepeticaoTotal(digitos) -> "🔁 Repetição total (mesmo dígito)"
            ehRepeticaoAlternada(digitos) -> "🔂 Alternância de dois dígitos (ex: 121212)"
            ehRepeticaoEmGrupo(digitos) -> "📦 Repetição em grupo (ex: 112233)"
            else -> "❌ Sem padrão lógico reconhecível — sequência aleatória"
        }
    }

    private fun decodificarPorPadrao(pin: String): String {
        val digitos = pin.map { it.toString().toInt() }

        return when {
            ehSequenciaCrescente(digitos) -> {
                val primeiro = digitos.first()
                (0..5).map { (primeiro + it) % 10 }.joinToString("")
            }
            ehSequenciaDecrescente(digitos) -> {
                val primeiro = digitos.first()
                (0..5).map { (primeiro - it + 10) % 10 }.joinToString("")
            }
            ehRepeticaoTotal(digitos) -> digitos.first().toString().repeat(6)
            ehRepeticaoAlternada(digitos) -> {
                val d1 = digitos[0]
                val d2 = digitos[1]
                listOf(d1, d2, d1, d2, d1, d2).joinToString("")
            }
            ehRepeticaoEmGrupo(digitos) -> {
                val g1 = digitos[0]
                val g2 = digitos[2]
                val g3 = digitos[4]
                listOf(g1, g1, g2, g2, g3, g3).joinToString("")
            }
            else -> "??????"
        }
    }

    private fun ehSequenciaCrescente(d: List<Int>): Boolean {
        for (i in 1 until d.size) if (d[i] != d[i-1] + 1) return false
        return true
    }

    private fun ehSequenciaDecrescente(d: List<Int>): Boolean {
        for (i in 1 until d.size) if (d[i] != d[i-1] - 1) return false
        return true
    }

    private fun ehRepeticaoTotal(d: List<Int>): Boolean {
        return d.all { it == d.first() }
    }

    private fun ehRepeticaoAlternada(d: List<Int>): Boolean {
        if (d[0] != d[2] || d[0] != d[4]) return false
        if (d[1] != d[3] || d[1] != d[5]) return false
        return true
    }

    private fun ehRepeticaoEmGrupo(d: List<Int>): Boolean {
        return d[0]==d[1] && d[2]==d[3] && d[4]==d[5]
    }
}
