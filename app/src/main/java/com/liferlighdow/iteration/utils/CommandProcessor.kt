package com.liferlighdow.iteration.utils

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri
import android.provider.AlarmClock
import android.provider.Settings
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.liferlighdow.iteration.R

data class CommandResult(
    val label: String,
    val description: String,
    val icon: ImageVector,
    val action: (Context) -> Unit
)

object CommandProcessor {
    fun process(query: String, context: Context): List<CommandResult> {
        val q = query.lowercase().trim()
        val results = mutableListOf<CommandResult>()

        // WiFi
        if ("wifi".contains(q) || q == "wi-fi" || q == "無線網路" || q == "網路") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_wifi_label),
                description = context.getString(R.string.cmd_wifi_desc),
                icon = Icons.Default.Wifi,
                action = { 
                    try {
                        it.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_unable_to_open_wifi), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        // Bluetooth
        if ("bluetooth".contains(q) || q == "bt" || q == "藍牙") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_bluetooth_label),
                description = context.getString(R.string.cmd_bluetooth_desc),
                icon = Icons.Default.Bluetooth,
                action = { 
                    try {
                        it.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_unable_to_open_bluetooth), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        // Alarm
        if (q.startsWith("alarm") || q.startsWith("鬧鐘")) {
            val timePart = q.removePrefix("alarm").removePrefix("鬧鐘").trim()
            val timeMatch = Regex("""(\d{1,2})[:：\s]*(\d{2})""").find(timePart)
            if (timeMatch != null) {
                val hour = timeMatch.groupValues[1].toInt()
                val minute = timeMatch.groupValues[2].toInt()
                if (hour in 0..23 && minute in 0..59) {
                    val timeStr = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
                    results.add(CommandResult(
                        label = context.getString(R.string.cmd_alarm_at_label, timeStr),
                        description = context.getString(R.string.cmd_alarm_at_desc),
                        icon = Icons.Default.Alarm,
                        action = {
                            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                                putExtra(AlarmClock.EXTRA_HOUR, hour)
                                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                            }
                            try {
                                it.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (e: Exception) {
                                Toast.makeText(it, it.getString(R.string.toast_no_alarm_app), Toast.LENGTH_SHORT).show()
                            }
                        }
                    ))
                }
            } else {
                results.add(CommandResult(
                    label = context.getString(R.string.cmd_alarms_label),
                    description = context.getString(R.string.cmd_alarms_desc),
                    icon = Icons.Default.Alarm,
                    action = { 
                    try {
                        it.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_no_alarm_app), Toast.LENGTH_SHORT).show()
                    }
                }
                ))
            }
        }

        // Timer
        if (q.startsWith("timer") || q.startsWith("計時器") || q.startsWith("倒數")) {
            val durationPart = q.removePrefix("timer").removePrefix("計時器").removePrefix("倒數").trim()
            val seconds = durationPart.toIntOrNull()
            if (seconds != null && seconds > 0) {
                results.add(CommandResult(
                    label = context.getString(R.string.cmd_timer_seconds_label, seconds),
                    description = context.getString(R.string.cmd_timer_seconds_desc),
                    icon = Icons.Default.Timer,
                    action = {
                        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                            putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                        }
                        try {
                            it.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (e: Exception) {
                            Toast.makeText(it, it.getString(R.string.toast_no_timer_app), Toast.LENGTH_SHORT).show()
                        }
                    }
                ))
            } else {
                results.add(CommandResult(
                    label = context.getString(R.string.cmd_timers_label),
                    description = context.getString(R.string.cmd_timers_desc),
                    icon = Icons.Default.Timer,
                    action = { 
                        try {
                            it.startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (e: Exception) {
                            Toast.makeText(it, it.getString(R.string.toast_no_timer_app), Toast.LENGTH_SHORT).show()
                        }
                    }
                ))
            }
        }
        
        // Torch
        if ("torch".contains(q) || "flashlight".contains(q) || q == "手電筒") {
             results.add(CommandResult(
                label = context.getString(R.string.cmd_flashlight_label),
                description = context.getString(R.string.cmd_flashlight_desc),
                icon = Icons.Default.FlashlightOn,
                action = { 
                    try {
                        it.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_unable_to_open_display), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        // Display/Brightness
        if ("brightness".contains(q) || "display".contains(q) || q == "亮度" || q == "螢幕") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_display_label),
                description = context.getString(R.string.cmd_display_desc),
                icon = Icons.Default.Brightness6,
                action = { 
                    try {
                        it.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_unable_to_open_display), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        // Battery
        if ("battery".contains(q) || q == "電池" || q == "電量") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_battery_label),
                description = context.getString(R.string.cmd_battery_desc),
                icon = Icons.Default.BatteryChargingFull,
                action = { 
                    val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        it.startActivity(intent)
                    } catch (e: Exception) {
                        try {
                            // Fallback to battery saver settings if summary is not available
                            it.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (e2: Exception) {
                            // Last resort: open generic settings
                            it.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }
                }
            ))
        }

        // Airplane Mode
        if ("airplane".contains(q) || q == "飛航模式" || q == "飛行模式") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_airplane_label),
                description = context.getString(R.string.cmd_airplane_desc),
                icon = Icons.Default.AirplaneTicket,
                action = { 
                    try {
                        it.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_unable_to_open_airplane), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        // System Settings
        if (q == "settings" || q == "系統設定" || q == "設定") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_settings_label),
                description = context.getString(R.string.cmd_settings_desc),
                icon = Icons.Default.Settings,
                action = { 
                    try {
                        it.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_unable_to_open_system), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        // Calendar
        if (q == "calendar" || q == "日曆" || q == "行事曆") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_calendar_label),
                description = context.getString(R.string.cmd_calendar_desc),
                icon = Icons.Default.Event,
                action = {
                    val intent = Intent(Intent.ACTION_VIEW).setData("content://com.android.calendar/time/".toUri())
                    try {
                        it.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_no_calendar_app), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        // Files
        if (q == "files" || q == "檔案" || q == "文件") {
            results.add(CommandResult(
                label = context.getString(R.string.cmd_files_label),
                description = context.getString(R.string.cmd_files_desc),
                icon = Icons.Default.Folder,
                action = {
                    val intent = Intent(Intent.ACTION_GET_CONTENT).apply { type = "*/*" }
                    try {
                        it.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (e: Exception) {
                        Toast.makeText(it, it.getString(R.string.toast_no_file_manager), Toast.LENGTH_SHORT).show()
                    }
                }
            ))
        }

        return results
    }
}
