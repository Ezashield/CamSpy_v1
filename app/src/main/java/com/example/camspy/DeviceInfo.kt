package com.example.camspy

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import org.json.JSONObject

object DeviceInfo {
    fun snapshot(ctx: Context): JSONObject {
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val androidId = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID)
        val stat = StatFs(Environment.getDataDirectory().path)
        val freeMB = (stat.availableBlocksLong * stat.blockSizeLong) / 1024 / 1024
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        val ramFreeMB = (mi.availMem / 1024 / 1024).toInt()

        return JSONObject().apply {
            put("device_id", androidId)
            put("model", "${Build.MANUFACTURER} ${Build.MODEL}")
            put("android_id", androidId)
            put("battery", battery)
            put("sdk", Build.VERSION.SDK_INT)
            put("storage_free", freeMB)
            put("ram_free", ramFreeMB)
            put("is_charging", if (bm.isCharging) 1 else 0)
        }
    }

    fun installedApps(ctx: Context): List<Pair<String, String>> {
        val pm = ctx.packageManager
        return pm.getInstalledApplications(0).map {
            pm.getApplicationLabel(it).toString() to it.packageName
        }
    }
}
