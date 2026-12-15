package uz.hamyon.demo

import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class MainActivity : FragmentActivity() {
    private val bg = Color.rgb(8, 13, 25)
    private val panel = Color.rgb(19, 29, 49)
    private val blue = Color.rgb(40, 119, 255)
    private val white = Color.WHITE
    private val prefs by lazy { getSharedPreferences("wallet", Context.MODE_PRIVATE) }
    private var balance = 0L
    private lateinit var root: LinearLayout
    private var pin = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        balance = prefs.getLong("balance", 1250000L)
        if (prefs.getString("history", null) == null) seedHistory()
        showLogin()
    }

    private fun base(): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 20)
            setBackgroundColor(bg)
        }
        return root
    }
    private fun text(s: String, size: Float, color: Int = white, bold: Boolean = false): TextView =
        TextView(this).apply { text = s; textSize = size; setTextColor(color); if (bold) setTypeface(null, Typeface.BOLD) }
    private fun button(s: String, action: () -> Unit): TextView =
        TextView(this).apply {
            text = s; textSize = 16f; setTextColor(white); gravity = Gravity.CENTER
            setPadding(14, 17, 14, 17); setBackgroundColor(blue)
            setOnClickListener { action() }
        }
    private fun gap(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, h.toPx()) }
    private fun Int.toPx(): Int = (this * resources.displayMetrics.density).toInt()
    private fun showLogin() {
        base()
        root.gravity = Gravity.CENTER
        root.addView(text("hamyon", 34f, white, true))
        root.addView(gap(12))
        root.addView(text("Xush kelibsiz", 18f, Color.LTGRAY))
        root.addView(gap(28))
        val dots = text("○  ○  ○  ○  ○", 28f, blue, true)
        root.addView(dots)
        root.addView(gap(12))
        root.addView(text("5 xonali kodni kiriting", 15f, Color.LTGRAY))
        root.addView(gap(18))
        val grid = GridLayout(this).apply { columnCount = 3 }
        for (n in listOf("1","2","3","4","5","6","7","8","9","⌫","0","✓")) {
            val b = TextView(this).apply {
                text=n; textSize=23f; gravity=Gravity.CENTER; setTextColor(white)
                setBackgroundColor(panel)
                layoutParams = android.view.ViewGroup.LayoutParams(82.toPx(), 58.toPx())
                setOnClickListener {
                    when(n) {
                        "⌫" -> if(pin.isNotEmpty()) pin=pin.dropLast(1)
                        "✓" -> Unit
                        else -> if(pin.length<5) pin+=n
                    }
                    dots.text = "● ".repeat(pin.length) + "○ ".repeat(5-pin.length)
                    if(pin.length==5) {
                        if(pin=="90708") showHome() else { pin=""; dots.text="○  ○  ○  ○  ○"; Toast.makeText(this@MainActivity,"Kod noto‘g‘ri",Toast.LENGTH_SHORT).show() }
                    }
                }
            }
            val lp = GridLayout.LayoutParams().apply { width=0; height=58.toPx(); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); setMargins(4,4,4,4) }
            b.layoutParams=lp; grid.addView(b)
        }
        root.addView(grid)
        root.addView(gap(18))
        val bio = button("Barmoq izi bilan kirish") { biometricLogin() }
        root.addView(bio)
        setContentView(root)
    }
    private fun biometricLogin() {
        val manager = BiometricManager.from(this)
        if(manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this,"Telefonda barmoq izi sozlanmagan yoki mavjud emas",Toast.LENGTH_LONG).show(); return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(this, executor, object: BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { showHome() }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) { Toast.makeText(this@MainActivity,errString,Toast.LENGTH_SHORT).show() }
        })
        prompt.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle("Hamyon").setSubtitle("Barmoq izingiz bilan tasdiqlang").setNegativeButtonText("PIN kod").build())
    }
    private fun card(title: String, body: String): LinearLayout {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(18,16,18,16); setBackgroundColor(panel) }
        box.addView(text(title,14f,Color.LTGRAY))
        box.addView(gap(8))
        box.addView(text(body,22f,white,true))
        return box
    }
    private fun showHome() {
        base()
        root.addView(text("hamyon",28f,white,true))
        root.addView(text("Janzakov Begdulla  ·  91 936 09 24",14f,Color.LTGRAY))
        root.addView(gap(22))
        root.addView(card("Umumiy balans",money(balance)+" so‘m"))
        root.addView(gap(14))
        root.addView(card("Virtual karta  ·  UZCARD maketi", "8600  ••••  ••••  "+cardTail()))
        root.addView(gap(14))
        root.addView(button("＋  Hisobga pul qo‘shish") { addMoney() })
        root.addView(gap(9))
        val disabled=button("O‘tkazma  ·  Hozircha mavjud emas") { Toast.makeText(this,"O‘tkazmalar hozircha ishlamaydi",Toast.LENGTH_SHORT).show() }
        disabled.setBackgroundColor(Color.rgb(55,65,82)); root.addView(disabled)
        root.addView(gap(16))
        root.addView(text("So‘nggi operatsiyalar",19f,white,true))
        root.addView(gap(6))
        val scroll=ScrollView(this)
        val list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        history().forEach { line ->
            val row=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(12,12,12,12); setBackgroundColor(panel) }
            row.addView(text(line,14f,white))
            row.addView(text("VIRTUAL OPERATSIYA  ·  CHEK",10f,Color.rgb(105,170,255),true))
            list.addView(row); list.addView(gap(5))
        }
        scroll.addView(list)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        root.addView(gap(10))
        root.addView(button("Sozlamalar") { showSettings() })
        setContentView(root)
    }
    private fun addMoney() {
        val input=EditText(this).apply { hint="Summa (so‘m)"; inputType=2 }
        AlertDialog.Builder(this).setTitle("Virtual hisobni to‘ldirish").setMessage("Bu faqat ilova ichidagi sinov balansi.").setView(input)
            .setPositiveButton("Qo‘shish") { _,_ ->
                val amount=input.text.toString().toLongOrNull()
                if(amount!=null && amount>0) {
                    balance+=amount; prefs.edit().putLong("balance",balance).apply()
                    addHistory("Kirim · "+money(amount)+" so‘m · "+randomName())
                    showHome()
                } else Toast.makeText(this,"Summani tekshiring",Toast.LENGTH_SHORT).show()
            }.setNegativeButton("Bekor qilish",null).show()
    }
    private fun showSettings() {
        base()
        root.addView(text("Sozlamalar",26f,white,true))
        root.addView(gap(20))
        root.addView(text("Foydalanuvchi",14f,Color.LTGRAY))
        root.addView(text("Janzakov Begdulla",20f,white,true))
        root.addView(gap(14))
        root.addView(text("Telefon",14f,Color.LTGRAY))
        root.addView(text("91 936 09 24",18f,white))
        root.addView(gap(20))
        root.addView(button("Hisobga pul qo‘shish") { addMoney() })
        root.addView(gap(12))
        root.addView(button("Bosh sahifaga qaytish") { showHome() })
        setContentView(root)
    }
    private fun seedHistory() {
        val names=listOf("Azamat Qodirov","Dilnoza Allambergenova","Jasur Esemuratov","Madina Joldasbaeva")
        val rows=(1..5).map { "Kirim · "+money(Random.nextLong(15000,180000))+" so‘m · "+names.random() }
        prefs.edit().putString("history",rows.joinToString("\n")).apply()
    }
    private fun randomName() = listOf("Azamat Qodirov","Dilnoza Allambergenova","Jasur Esemuratov","Madina Joldasbaeva","Sardor Jumaniyozov").random()
    private fun addHistory(s:String) { val all=(listOf(s)+history()).take(20); prefs.edit().putString("history",all.joinToString("\n")).apply() }
    private fun history() = (prefs.getString("history","") ?: "").lines().filter { it.isNotBlank() }
    private fun cardTail() = (1000..9999).random().toString()
    private fun money(v:Long)=DecimalFormat("#,###").format(v)
}
