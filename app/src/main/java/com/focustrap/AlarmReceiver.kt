package com.focustrap

import android.app.*
import android.content.*
import android.os.Build
import androidx.core.app.NotificationCompat
import kotlin.random.Random

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val p=context.getSharedPreferences("focus",Context.MODE_PRIVATE)
        if(!p.getBoolean("enabled",false)) return
        val now=java.util.Calendar.getInstance()
        val hour=now.get(java.util.Calendar.HOUR_OF_DAY)
        if(hour>=9 && hour<12) {
            val raw=p.getString("people","") ?: ""
            val entries=raw.split("\n").filter { it.contains("|") }
            val chosen=entries.randomOrNull()
            val parts=chosen?.split("|",limit=2)
            val title=parts?.getOrNull(0) ?: "FK"
            val body=parts?.getOrNull(1) ?: "Your export work is waiting. Start now."
            val nm=context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if(Build.VERSION.SDK_INT>=26) nm.createNotificationChannel(NotificationChannel("focus","Focus reminders",NotificationManager.IMPORTANCE_HIGH))
            val open=PendingIntent.getActivity(context,2,Intent(context,FocusActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val n=NotificationCompat.Builder(context,"focus").setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title).setContentText(body).setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_MAX).setCategory(NotificationCompat.CATEGORY_REMINDER).setFullScreenIntent(open,true).setAutoCancel(true).build()
            nm.notify(Random.nextInt(1000,999999),n)
            // Repeat every 2 minutes during the scheduled window (Android may defer exact delivery under battery restrictions).
            val next=java.util.Calendar.getInstance().apply { add(java.util.Calendar.MINUTE,2) }
            val pi=PendingIntent.getBroadcast(context,1,Intent(context,AlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.timeInMillis,pi)
        } else {
            AlarmScheduler.schedule(context)
        }
    }
}
