package my.perisaimuslim

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar

/** Waktu seterusnya (ms) bagi [minit] selepas tengah malam, sentiasa selepas [kini]. */
fun masaSeterusnya(kini: Calendar, minit: Int): Long {
    val c = kini.clone() as Calendar
    c.set(Calendar.HOUR_OF_DAY, minit / 60)
    c.set(Calendar.MINUTE, minit % 60)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    if (c.timeInMillis <= kini.timeInMillis) c.add(Calendar.DAY_OF_MONTH, 1)
    return c.timeInMillis
}

object Peringatan {
    private const val SALURAN = "zikir"
    const val KUNCI = "kunci"

    fun bolehMaklum(k: Context) = NotificationManagerCompat.from(k).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(k, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)

    /** Susun semula semua peringatan mengikut tetapan. Selamat dipanggil berulang kali. */
    fun susun(k: Context, tetapan: Map<Waktu, Tetap>) {
        val am = k.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for ((w, t) in tetapan) {
            val pi = PendingIntent.getBroadcast(k, w.ordinal,
                Intent(k, PenerimaPeringatan::class.java).putExtra(KUNCI, w.kunci),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            am.cancel(pi)
            if (!t.hidup) continue
            val masa = masaSeterusnya(Calendar.getInstance(), t.minit)
            // Penggera tidak tepat boleh lewat berjam-jam, jadi guna yang tepat jika dibenarkan.
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, masa, pi)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, masa, pi)
        }
    }

    @SuppressLint("MissingPermission") // disemak oleh bolehMaklum
    fun maklum(k: Context, w: Waktu) {
        if (!bolehMaklum(k)) return
        if (Build.VERSION.SDK_INT >= 26) k.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(SALURAN, "Peringatan zikir", NotificationManager.IMPORTANCE_HIGH))
        val buka = PendingIntent.getActivity(k, 100 + w.ordinal,
            Intent(k, MainActivity::class.java).putExtra(KUNCI, w.kunci)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        NotificationManagerCompat.from(k).notify(w.ordinal, NotificationCompat.Builder(k, SALURAN)
            .setSmallIcon(R.drawable.ic_maklum)
            .setContentTitle(w.tajuk)
            .setContentText(if (w == Waktu.TIDUR) "Jom baca doa sebelum tidur. Tekan di sini." else "Sudah masuk waktu berzikir. Tekan di sini.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(buka).setAutoCancel(true).build())
    }
}

/** Menerima penggera, dan menyusun semula selepas telefon dihidupkan atau jam diubah. */
class PenerimaPeringatan : BroadcastReceiver() {
    override fun onReceive(k: Context, i: Intent) {
        val simpanan = buatSimpanan(k)
        Waktu.entries.find { it.kunci == i.getStringExtra(Peringatan.KUNCI) }
            ?.takeIf { simpanan.peringatan.getValue(it).hidup }
            ?.let { Peringatan.maklum(k, it) }
        Peringatan.susun(k, simpanan.peringatan)
    }
}
