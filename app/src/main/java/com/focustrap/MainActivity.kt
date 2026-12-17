package com.focustrap

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AlertDialog
import android.view.ViewGroup
import java.util.Calendar

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("focus", MODE_PRIVATE) }
    private lateinit var namesBox: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        seedDefaultMessages()
        val outer = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(28, 32, 28, 24) }
        outer.addView(TextView(this).apply { text = "FOCUS TRAP"; textSize = 28f })
        outer.addView(TextView(this).apply { text = "Daily focus: 09:00 – 12:00"; textSize = 16f; setPadding(0,12,0,18) })
        val info = TextView(this).apply {
            text = "All reminders will address you as FK. 25 harsh reality-check messages. Works offline; reminders repeat every 2 minutes from 09:00 to 12:00."
            textSize = 14f
        }
        outer.addView(info)
        namesBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        outer.addView(namesBox)
        val add = Button(this).apply { text = "Add FK message"; setOnClickListener { addPersonDialog() } }
        outer.addView(add)
        val start = Button(this).apply { text = "Save & enable daily focus"; setOnClickListener { saveAndSchedule() } }
        outer.addView(start)
        val stop = Button(this).apply { text = "Disable schedule"; setOnClickListener { AlarmScheduler.cancel(this@MainActivity); prefs.edit().putBoolean("enabled", false).apply(); Toast.makeText(this@MainActivity,"Schedule disabled",Toast.LENGTH_SHORT).show() } }
        outer.addView(stop)
        val note = TextView(this).apply {
            text = "\nStrict focus note: Android does not let an ordinary app make itself impossible to close or block the whole phone. This version opens a full-screen focus prompt and sends local reminders. Emergency exit and Android system controls remain available."
            textSize = 12f
        }
        outer.addView(note)
        setContentView(ScrollView(this).apply { addView(outer) })
        renderPeople()
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        if (Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) {
            // Exact alarm access can be granted from Android Settings.
        }
    }

    private fun seedDefaultMessages() {
        if ((prefs.getString("people", "") ?: "").isNotBlank()) return
        val defaults = listOf(
            "Uth ja! Kitni dair apni zindagi ko yunhi zaya karega? Kaam shuru kar.",
            "Ghar ki majbooriyan khatam nahi hongi. Tera waqt zaroor khatam ho raha hai.",
            "Tere ghar walon ki umeedein hain tujh se. Mobile ko ghurte rehne se kuch nahi badlega.",
            "Halaat mushkil hain? To phir mehnat aur bhi zaroori hai. Bahane band kar.",
            "Kal ka intezar karte karte kitne kal barbaad karega? Abhi kaam kar.",
            "Apni zimmedariyon se bhaagna band kar. Koi aur aa kar tera bojh nahi uthayega.",
            "Tujhe apni zindagi badalni hai ya bas uske khwab dekhne hain? Faisla kar.",
            "Waqt kisi ke liye nahi rukta. Tu ruk gaya to duniya aage nikal jayegi.",
            "Har roz ka yahi drama? Thori sharam kar aur apna kaam mukammal kar.",
            "Majbooriyan haqeeqat hain, lekin susti ka licence nahi. Uth aur lag ja.",
            "Jeb khali hone ka dukh hai, magar waqt bharpoor zaya karne ka shauq bhi hai? Wah.",
            "Teri manzil ko tere excuses se koi dilchaspi nahi. Sirf kaam karne se farq padega.",
            "Apne mustaqbil ko apni aaj ki laaparwahi ki saza mat de.",
            "Thak gaya? Break le, magar haar maan kar phone mein ghus mat ja.",
            "Koi tujhe roz dhakka dene nahi aayega. Apne aap ko sambhal aur kaam kar.",
            "Zimmedariyan sirf sochne se poori nahi hotin. Uth, apna hissa ada kar.",
            "Tu waqt ka malik banna chahta hai, magar do minute focus bhi nahi kar pata?",
            "Aaj phir din haath se nikal gaya to raat ko khud ko kya jawab dega?",
            "Apni qismat ko kosne se pehle apni aadaton ka hisaab kar.",
            "Bohat ho gaya. Phone side par rakh. Ab kaam hoga, bahane nahi.",
            "Teri mushkilaat ko teri mehnat chahiye, teri bekaar scrolling nahi.",
            "Jo zimmedari aaj taal raha hai, kal wohi tere sar par aur bhaari hogi.",
            "Apne ghar ke halaat yaad kar. Phir bata, abhi bhi waqt zaya karna hai?",
            "Khud se kiya hua wada yaad kar. Har baar khud ko dhoka dena band kar.",
            "Aukaat waqt aur amal se banti hai. Uth, apne amal se sabit kar."
        )
        prefs.edit().putString("people", defaults.joinToString("\n") { "FK|$it" }).apply()
    }

    private fun people(): MutableList<Pair<String,String>> {
        val raw = prefs.getString("people", "") ?: ""
        return raw.split("\n").filter { it.contains("|") }.map {
            val p=it.split("|", limit=2); p[0] to p[1]
        }.toMutableList()
    }
    private fun renderPeople() {
        namesBox.removeAllViews()
        people().forEach { (n,m) ->
            namesBox.addView(TextView(this).apply { text = "$n: $m"; textSize=14f; setPadding(0,8,0,8) })
        }
        if (people().isEmpty()) namesBox.addView(TextView(this).apply { text="No messages added yet."; setPadding(0,12,0,12) })
    }
    private fun addPersonDialog() {
        val layout = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,8,24,0) }
        val name = EditText(this).apply { hint="Name (fixed: FK)" }
        val msg = EditText(this).apply { hint="Your message"; minLines=3; gravity=android.view.Gravity.TOP }
        layout.addView(name); layout.addView(msg)
        AlertDialog.Builder(this).setTitle("Add message for FK").setView(layout)
            .setPositiveButton("Save") { _, _ ->
                val n="FK"; val m=msg.text.toString().trim()
                if(n.isNotBlank() && m.isNotBlank()) {
                    val list=people(); list.add(n to m)
                    prefs.edit().putString("people", list.joinToString("\n") { it.first+"|"+it.second }).apply()
                    renderPeople()
                }
            }.setNegativeButton("Cancel",null).show()
    }
    private fun saveAndSchedule() {
        prefs.edit().putBoolean("enabled",true).putString("start","09:00").putString("end","12:00").apply()
        AlarmScheduler.schedule(this)
        Toast.makeText(this,"Daily focus schedule enabled (09:00–12:00)",Toast.LENGTH_LONG).show()
        if (Build.VERSION.SDK_INT >= 31 && !getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
        }
    }
}
