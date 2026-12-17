package com.focustrap

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object AlarmScheduler {
    fun schedule(context: Context) {
        val am=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent=Intent(context, AlarmReceiver::class.java)
        val pi=PendingIntent.getBroadcast(context,1,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val now=Calendar.getInstance()
        val next=Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY,9); set(Calendar.MINUTE,0); set(Calendar.SECOND,0); set(Calendar.MILLISECOND,0); if(!after(now)) add(Calendar.DAY_OF_YEAR,1) }
        if (android.os.Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.timeInMillis,pi)
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.timeInMillis,pi)
    }
    fun cancel(context: Context) {
        val pi=PendingIntent.getBroadcast(context,1,Intent(context,AlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi)
    }
    private fun Calendar.after(other: Calendar)=timeInMillis>other.timeInMillis
}
