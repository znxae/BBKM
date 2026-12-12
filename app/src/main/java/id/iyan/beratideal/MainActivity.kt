package id.iyan.beratideal

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.RadioButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val idLocale = Locale("id", "ID")

    private lateinit var etAge: TextInputEditText
    private lateinit var etHeight: TextInputEditText
    private lateinit var etWeight: TextInputEditText
    private lateinit var tilAge: TextInputLayout
    private lateinit var tilHeight: TextInputLayout
    private lateinit var tilWeight: TextInputLayout
    private lateinit var rbMale: RadioButton
    private lateinit var cardResult: MaterialCardView
    private lateinit var tvBmi: TextView
    private lateinit var tvCategory: TextView
    private lateinit var tvDetails: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etAge = findViewById(R.id.etAge)
        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)
        tilAge = findViewById(R.id.tilAge)
        tilHeight = findViewById(R.id.tilHeight)
        tilWeight = findViewById(R.id.tilWeight)
        rbMale = findViewById(R.id.rbMale)
        cardResult = findViewById(R.id.cardResult)
        tvBmi = findViewById(R.id.tvBmi)
        tvCategory = findViewById(R.id.tvCategory)
        tvDetails = findViewById(R.id.tvDetails)

        findViewById<MaterialButton>(R.id.btnCalculate).setOnClickListener { calculate() }
        findViewById<MaterialButton>(R.id.btnReset).setOnClickListener { reset() }
        etWeight.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                calculate(); true
            } else false
        }
    }

    /** Menerima koma maupun titik sebagai pemisah desimal. */
    private fun readNumber(et: TextInputEditText): Double? =
        et.text?.toString()?.trim()?.replace(',', '.')?.toDoubleOrNull()

    private fun fmt(value: Double, decimals: Int = 1): String {
        val nf = NumberFormat.getNumberInstance(idLocale)
        nf.minimumFractionDigits = decimals
        nf.maximumFractionDigits = decimals
        return nf.format(value)
    }

    private fun calculate() {
        tilAge.error = null
        tilHeight.error = null
        tilWeight.error = null

        val age = readNumber(etAge)
        val height = readNumber(etHeight)
        val weight = readNumber(etWeight)
        var valid = true

        if (age == null || age < 2 || age > 120) {
            tilAge.error = "Isi usia antara 2 dan 120 tahun"; valid = false
        }
        if (height == null || height < 80 || height > 250) {
            tilHeight.error = "Isi tinggi antara 80 dan 250 cm"; valid = false
        }
        if (weight == null || weight < 10 || weight > 350) {
            tilWeight.error = "Isi berat antara 10 dan 350 kg"; valid = false
        }
        if (!valid) {
            cardResult.visibility = View.GONE
            return
        }

        hideKeyboard()
        val male = rbMale.isChecked
        val bmi = Calculator.bmi(weight!!, height!!)
        val (low, high) = Calculator.normalRange(height)

        tvBmi.text = fmt(bmi)

        val sb = StringBuilder()
        if (age!! < 18) {
            tvCategory.text = "Kategori dewasa tidak berlaku"
            tvCategory.setTextColor(0xFF5F6B68.toInt())
            sb.append("Untuk usia di bawah 18 tahun, BMI dinilai dengan grafik pertumbuhan sesuai usia dan jenis kelamin, ")
                .append("bukan kategori dewasa. Rumus berat ideal di bawah juga dibuat untuk orang dewasa.\n\n")
        } else {
            val cat = Calculator.category(bmi)
            tvCategory.text = cat.name
            tvCategory.setTextColor(cat.color)
        }

        sb.append("Rentang berat dengan BMI normal untuk tinggi ")
            .append(fmt(height, 0)).append(" cm: ")
            .append(fmt(low)).append(" sampai ").append(fmt(high)).append(" kg\n\n")
        sb.append("Perkiraan berat ideal:\n")
        if (height > 100) {
            sb.append("• Rumus Broca: ").append(fmt(Calculator.broca(height, male))).append(" kg\n")
        }
        sb.append("• Rumus Devine: ").append(fmt(Calculator.devine(height, male))).append(" kg\n\n")
        sb.append("Kategori BMI dewasa (Kemenkes RI): kurus di bawah 18,5; normal 18,5 sampai 25,0; gemuk di atas 25,0.")

        tvDetails.text = sb.toString()
        cardResult.visibility = View.VISIBLE
    }

    private fun reset() {
        etAge.text = null
        etHeight.text = null
        etWeight.text = null
        tilAge.error = null
        tilHeight.error = null
        tilWeight.error = null
        rbMale.isChecked = true
        cardResult.visibility = View.GONE
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
    }
}
