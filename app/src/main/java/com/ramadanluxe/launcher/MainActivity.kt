package com.ramadanluxe.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.graphics.BitmapFactory
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.view.HapticFeedbackConstants
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val wallpapers = intArrayOf(
        R.drawable.ramadan_wall_01, R.drawable.ramadan_wall_02, R.drawable.ramadan_wall_03,
        R.drawable.ramadan_wall_04, R.drawable.ramadan_wall_05, R.drawable.ramadan_wall_06,
        R.drawable.ramadan_wall_07, R.drawable.ramadan_wall_08, R.drawable.ramadan_wall_09,
        R.drawable.ramadan_wall_10, R.drawable.ramadan_wall_11, R.drawable.ramadan_wall_12,
        R.drawable.ramadan_wall_13, R.drawable.ramadan_wall_14, R.drawable.ramadan_wall_15,
        R.drawable.ramadan_wall_16, R.drawable.ramadan_wall_17, R.drawable.ramadan_wall_18,
        R.drawable.ramadan_wall_19, R.drawable.ramadan_wall_20
    )
    private var selected = 3
    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout
    private val gold = Color.rgb(230, 197, 126)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selected = getPreferences(MODE_PRIVATE).getInt("wallpaper", 3).coerceIn(0, wallpapers.lastIndex)
        showHome()
    }

    override fun onResume() { super.onResume(); if (back == null) showHome() }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); showHome() }
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { back?.invoke() }

    private var back: (() -> Unit)? = null
    private val prefs by lazy { getPreferences(MODE_PRIVATE) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun base(title: String, onBack: (() -> Unit)? = { showHome() }) {
        back = onBack
        root = FrameLayout(this).apply { layoutDirection = View.LAYOUT_DIRECTION_RTL }
        root.addView(ImageView(this).apply { setImageResource(wallpapers[selected]); scaleType = ImageView.ScaleType.CENTER_CROP }, FrameLayout.LayoutParams(-1, -1))
        root.addView(View(this).apply { setBackgroundColor(0x8007110F.toInt()) }, FrameLayout.LayoutParams(-1, -1))
        val scroll = ScrollView(this).apply { fitsSystemWindows = true }
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(18), dp(16), dp(18), dp(24)) }
        scroll.addView(content); root.addView(scroll); setContentView(root)
        if (title.isNotEmpty()) content.addView(text(title, 25, gold, true), margin(0, 8, 0, 18))
    }

    private fun hijri(): String = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ar")).format(HijrahDate.now()) + " هـ"

    private fun ramadanStatus(): String {
        val now = HijrahDate.now()
        val month = now.get(ChronoField.MONTH_OF_YEAR)
        if (month == 9) return "اليوم ${now.get(ChronoField.DAY_OF_MONTH)} من رمضان المبارك"
        val year = now.get(ChronoField.YEAR) + if (month > 9) 1 else 0
        return "باقي ${HijrahDate.of(year, 9, 1).toEpochDay() - now.toEpochDay()} يوماً على رمضان"
    }

    private fun showHome() {
        base("", null)
        content.addView(text("☾  رمضان لوكس  ✦", 27, gold, true), margin(0, 12, 0, 8))
        content.addView(TextClock(this).apply { format12Hour = "h:mm"; format24Hour = "HH:mm"; textSize = 58f; setTextColor(Color.WHITE); gravity = Gravity.CENTER }, margin(0, 0, 0, 0))
        content.addView(text(SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).format(Date()), 16, Color.WHITE), margin(0, 0, 0, 4))
        content.addView(text(hijri(), 15, gold), margin(0, 0, 0, 16))
        card("🌙  " + ramadanStatus(), "التاريخ الهجري حسابي (أم القرى) وقد يختلف يوماً عن الرؤية.")
        val row1 = LinearLayout(this); val row2 = LinearLayout(this)
        addTile(row1, "🕌", "ركن رمضان") { showRamadan() }
        addTile(row1, "📿", "المسبحة") { showTasbeeh() }
        addTile(row2, "📱", "التطبيقات") { showApps() }
        addTile(row2, "⚙", "الإعدادات") { showSettings() }
        content.addView(row1, margin(0, 6, 0, 0)); content.addView(row2, margin(0, 0, 0, 12))
        button("🎨 الخلفيات") { showThemes() }
    }

    private fun showAzkar() {
        base("🤲 الأذكار") { showRamadan() }
        card("سيد الاستغفار", "اللهم أنت ربي لا إله إلا أنت، خلقتني وأنا عبدك، وأنا على عهدك ووعدك ما استطعت، أعوذ بك من شر ما صنعت، أبوء لك بنعمتك علي، وأبوء بذنبي فاغفر لي فإنه لا يغفر الذنوب إلا أنت.")
        card("صباحاً ومساءً (3 مرات)", "بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم.")
        card("بعد الصلاة", "أستغفر الله (3)، سبحان الله (33)، الحمد لله (33)، الله أكبر (33).")
        card("دعاء الإفطار", "ذهب الظمأ وابتلت العروق وثبت الأجر إن شاء الله.")
    }

    private fun showRamadan() {
        base("✦  ركن رمضان")
        button("🤲 الأذكار والأدعية") { showAzkar() }
        content.addView(text("متابعة عبادة اليوم", 18, gold, true), margin(0, 12, 0, 8))
        val day = LocalDate.now().toString()
        listOf("الصلوات الخمس", "الورد القرآني", "صلاة التراويح", "الصدقة", "صلة الرحم").forEachIndexed { i, task ->
            content.addView(CheckBox(this).apply {
                text = task; textSize = 17f; setTextColor(Color.WHITE); background = panel(); setPadding(dp(12), dp(14), dp(12), dp(14))
                isChecked = prefs.getBoolean("$day-$i", false)
                setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("$day-$i", v).apply() }
            }, margin(0, 0, 0, 8))
        }
    }

    private fun showTasbeeh() {
        base("📿  المسبحة الإلكترونية")
        content.addView(text("سُبْحَانَ اللهِ وَبِحَمْدِهِ", 23, Color.WHITE, true), margin(0, 30, 0, 20))
        var n = prefs.getInt("dhikr", 0)
        val count = text(n.toString(), 72, gold, true)
        content.addView(count, margin(0, 8, 0, 25))
        fun set(v: Int) { n = v; count.text = v.toString(); prefs.edit().putInt("dhikr", v).apply() }
        button("تسبيحة +1") { set(n + 1); count.performHapticFeedback(if (n % 33 == 0) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.KEYBOARD_TAP) }
        button("تصفير العداد") { set(0) }
    }

    private fun showThemes() {
        base("🎨  معرض الخلفيات")
        val options = BitmapFactory.Options().apply { inSampleSize = 8 }
        wallpapers.toList().chunked(3).forEachIndexed { r, items ->
            val row = LinearLayout(this)
            for (c in 0 until 3) {
                val index = r * 3 + c
                val img = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
                if (c < items.size) {
                    img.setImageBitmap(BitmapFactory.decodeResource(resources, items[c], options))
                    img.contentDescription = "خلفية ${index + 1}"
                    if (index == selected) { img.background = GradientDrawable().apply { setColor(gold) }; img.setPadding(dp(3), dp(3), dp(3), dp(3)) }
                    img.setOnClickListener { selected = index; prefs.edit().putInt("wallpaper", index).apply(); toast("تم تطبيق الخلفية"); showHome() }
                }
                row.addView(img, LinearLayout.LayoutParams(0, dp(170), 1f).apply { setMargins(dp(4), dp(4), dp(4), dp(4)) })
            }
            content.addView(row)
        }
        button("تعيين الخلفية المختارة لخلفية الهاتف") {
            val res = wallpapers[selected]
            Thread {
                val ok = runCatching { WallpaperManager.getInstance(applicationContext).setResource(res) }.isSuccess
                runOnUiThread { toast(if (ok) "تم تعيين خلفية الهاتف" else "تعذر تعيين الخلفية") }
            }.start()
        }
    }

    private fun showApps() {
        base("📱  تطبيقاتي")
        val pm = packageManager
        val apps = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .filter { it.activityInfo.packageName != packageName }
            .map { it to it.loadLabel(pm).toString() }.sortedBy { it.second.lowercase() }
        val search = EditText(this).apply { hint = "🔍 ابحث عن تطبيق"; setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); background = panel(); setPadding(dp(16), dp(12), dp(16), dp(12)); isSingleLine = true }
        content.addView(search, margin(0, 0, 0, 12))
        val rows = apps.map { (info, label) ->
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), dp(10), dp(12), dp(10)); background = panel() }
            row.addView(ImageView(this).apply { setImageDrawable(info.loadIcon(pm)) }, LinearLayout.LayoutParams(dp(42), dp(42)))
            row.addView(TextView(this).apply { text = label; textSize = 16f; setTextColor(Color.WHITE); setPadding(dp(12), 0, dp(12), 0) })
            val pkg = info.activityInfo.packageName
            row.setOnClickListener { runCatching { startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setClassName(pkg, info.activityInfo.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.onFailure { toast("تعذر فتح التطبيق") } }
            row.setOnLongClickListener { runCatching { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg"))) }; true }
            content.addView(row, margin(0, 0, 0, 7))
            row to label
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { rows.forEach { (row, label) -> row.visibility = if (label.contains(s.toString().trim(), true)) View.VISIBLE else View.GONE } }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun showSettings() {
        base("⚙  الإعدادات")
        button("تعيين كشاشة رئيسية افتراضية") {
            runCatching { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }.onFailure { startActivity(Intent(Settings.ACTION_SETTINGS)) }
        }
        button("تغيير الخلفية") { showThemes() }
        button("حول التطبيق") { AlertDialog.Builder(this).setTitle("رمضان لوكس").setMessage("الإصدار 1.1.0\nDeveloper: khader abo salha\nmankhader@gmail.com").setPositiveButton("حسناً", null).show() }
    }

    private fun addTile(row: LinearLayout, icon: String, label: String, action: () -> Unit) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; background = panel(); setPadding(dp(8), dp(14), dp(8), dp(14)) }
        text(icon, 28, gold, true).also { box.addView(it) }; text(label, 15, Color.WHITE, true).also { box.addView(it, margin(0, 5, 0, 0)) }
        box.setOnClickListener { action() }
        row.addView(box, LinearLayout.LayoutParams(0, dp(112), 1f).apply { setMargins(dp(5), dp(5), dp(5), dp(5)) })
    }
    private fun card(title: String, body: String) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = panel(); setPadding(dp(18), dp(15), dp(18), dp(15)) }
        text(title, 18, gold, true).also { box.addView(it) }; text(body, 14, Color.WHITE).also { box.addView(it, margin(0, 7, 0, 0)) }
        content.addView(box, margin(0, 0, 0, 12))
    }
    private fun button(label: String, action: () -> Unit) {
        val b = TextView(this).apply { text = label; textSize = 16f; typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.rgb(36, 29, 15)); gravity = Gravity.CENTER; setPadding(dp(18), dp(15), dp(18), dp(15)); background = GradientDrawable().apply { cornerRadius = dp(24).toFloat(); setColor(gold) }; setOnClickListener { action() } }
        content.addView(b, margin(0, 5, 0, 10))
    }
    private fun text(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply { text = value; textSize = size.toFloat(); setTextColor(color); gravity = Gravity.CENTER; if (bold) typeface = Typeface.DEFAULT_BOLD }
    private fun panel() = GradientDrawable().apply { setColor(0xB814211D.toInt()); cornerRadius = dp(18).toFloat(); setStroke(dp(1), 0x88E6C77E.toInt()) }
    private fun margin(l: Int, t: Int, r: Int, b: Int) = LinearLayout.LayoutParams(-1, -2).apply { setMargins(dp(l), dp(t), dp(r), dp(b)) }
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
