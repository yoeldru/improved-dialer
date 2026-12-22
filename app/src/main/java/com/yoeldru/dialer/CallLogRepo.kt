// נכתב: 2026-11-01 10:55 (שעון ישראל) — חייגן משופר: יומן שיחות אחרונות
package com.yoeldru.dialer

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.core.content.ContextCompat

class RecentCall(
    val number: String,
    val name: String?,
    val type: Int,
    val date: Long,
    val photo: String?,
    val contactId: Long?,
    var count: Int,
    val durationSec: Long = 0L // נכתב: 2026-11-02 22:40 — משך השיחה (של האחרונה בקבוצה)
)

object CallLogRepo {
    /** דוח בדיקה: 8 הרשומות האחרונות ביומן השיחות של הטלפון, בלי סינון. נכתב: 2026-12-22 08:30 */
    fun debugReport(ctx: Context): String {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            return "אין הרשאת קריאת יומן שיחות"
        }
        val sb = StringBuilder()
        val fmt = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.US)
        try {
            ctx.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.TYPE, CallLog.Calls.DATE, CallLog.Calls.DURATION, CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME),
                null, null, CallLog.Calls.DATE + " DESC"
            )?.use { c ->
                sb.append("סה\"כ ביומן: ${c.count}\n\n")
                var n = 0
                while (c.moveToNext() && n < 8) {
                    n++
                    val type = when (c.getInt(1)) {
                        CallLog.Calls.INCOMING_TYPE -> "נכנסת"
                        CallLog.Calls.OUTGOING_TYPE -> "יוצאת"
                        CallLog.Calls.MISSED_TYPE -> "לא נענתה"
                        CallLog.Calls.REJECTED_TYPE -> "נדחתה"
                        else -> "סוג ${c.getInt(1)}"
                    }
                    val acc = c.getString(4)?.substringAfterLast('.') ?: "-"
                    sb.append("${fmt.format(java.util.Date(c.getLong(2)))} · $type · ${c.getString(0)} · ${c.getLong(3)}ש׳ · $acc\n")
                }
            }
        } catch (e: Exception) {
            sb.append("שגיאה: ").append(e.message)
        }
        return sb.toString()
    }

    fun load(ctx: Context, phones: List<PhoneEntry>, limit: Int = 300): List<RecentCall> {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            return emptyList()
        }
        val byLocal = HashMap<String, PhoneEntry>()
        for (p in phones) if (p.local.isNotEmpty()) byLocal.putIfAbsent(p.local, p)

        val out = ArrayList<RecentCall>()
        val proj = arrayOf(
            CallLog.Calls.NUMBER,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.CACHED_PHOTO_URI,
            CallLog.Calls.DURATION
        )
        try {
            ctx.contentResolver.query(CallLog.Calls.CONTENT_URI, proj, null, null, CallLog.Calls.DATE + " DESC")?.use { c ->
                var rows = 0
                while (c.moveToNext() && rows < limit) {
                    rows++
                    val number = c.getString(0) ?: ""
                    val type = c.getInt(2)
                    val date = c.getLong(3)
                    val last = out.lastOrNull()
                    // קיבוץ שיחות רצופות מאותו מספר ובאותו סוג
                    if (last != null && last.number == number && last.type == type) {
                        last.count++
                        continue
                    }
                    val entry = byLocal[PhoneUtils.localDigits(number)]
                    val name = c.getString(1)?.takeIf { it.isNotBlank() } ?: entry?.name
                        ?: NameVoiceStore.label(ctx, number)?.let { "🏷 $it" } // נכתב: 2026-11-08 10:50
                    val photo = c.getString(4) ?: entry?.photo
                    out.add(RecentCall(number, name, type, date, photo, entry?.contactId, 1, c.getLong(5)))
                }
            }
        } catch (e: Exception) {
        }
        return out
    }
}
