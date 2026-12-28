package com.liferlighdow.iteration.ui

import android.app.AlertDialog
import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.liferlighdow.iteration.R

/**
 * 顯示原生風格的卸載確認對話框
 * 使用 DeviceDefault 主題以模擬系統原生 APP 的卸載體驗
 */
fun showNativeUninstallDialog(
    context: Context,
    appName: String,
    onConfirm: () -> Unit
) {
    val configuredTheme = context.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
        .getString("theme_mode", "FOLLOW_SYSTEM")
    val isDarkTheme = when (configuredTheme) {
        "LIGHT" -> false
        "DARK" -> true
        else -> (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
    }
    val dialogTheme = if (isDarkTheme) {
        android.R.style.Theme_DeviceDefault_Dialog_Alert
    } else {
        android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
    }
    val dialog = AlertDialog.Builder(context, dialogTheme)
        .setTitle(context.getString(R.string.pwa_uninstall_title, appName))
        .setMessage(context.getString(R.string.pwa_uninstall_message))
        .setPositiveButton(context.getString(R.string.pwa_uninstall_ok)) { dialog, _ ->
            onConfirm()
            dialog.dismiss()
        }
        .setNegativeButton(context.getString(R.string.cancel)) { dialog, _ ->
            dialog.dismiss()
        }
        .create()
    
    dialog.show()

    val googleBlue = context.getColor(R.color.google_blue)
    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(googleBlue)
    dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(googleBlue)
}

data class DialogOption(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val tint: Color = Color.Unspecified,
    val containerColor: Color = Color.Unspecified,
    val onClick: () -> Unit
)

/**
 * 通用的精美二選一卡片式對話框
 */
@Composable
fun TwoOptionCardDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    option1: DialogOption,
    option2: DialogOption
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (message.isNotEmpty()) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Option 1
                Surface(
                    onClick = {
                        option1.onClick()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (option1.containerColor == Color.Unspecified) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else option1.containerColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = option1.icon,
                            contentDescription = null,
                            tint = if (option1.tint == Color.Unspecified) MaterialTheme.colorScheme.primary else option1.tint
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = option1.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (option1.tint == Color.Unspecified) MaterialTheme.colorScheme.onSurface else option1.tint
                            )
                            if (option1.description.isNotEmpty()) {
                                Text(
                                    text = option1.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Option 2
                Surface(
                    onClick = {
                        option2.onClick()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (option2.containerColor == Color.Unspecified) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else option2.containerColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = option2.icon,
                            contentDescription = null,
                            tint = if (option2.tint == Color.Unspecified) MaterialTheme.colorScheme.primary else option2.tint
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = option2.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (option2.tint == Color.Unspecified) MaterialTheme.colorScheme.onSurface else option2.tint
                            )
                            if (option2.description.isNotEmpty()) {
                                Text(
                                    text = option2.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

/**
 * Material 3 設計的精美對話框：詢問從桌面上移除或是解除安裝
 */
@Composable
fun RemoveOrUninstallDialog(
    appName: String,
    onDismiss: () -> Unit,
    onRemoveFromDesktop: () -> Unit,
    onUninstall: () -> Unit
) {
    TwoOptionCardDialog(
        title = appName,
        message = stringResource(R.string.remove_or_uninstall_msg),
        onDismiss = onDismiss,
        option1 = DialogOption(
            title = stringResource(R.string.menu_delete_home),
            description = stringResource(R.string.delete_home_desc),
            icon = Icons.Default.Home,
            tint = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            onClick = onRemoveFromDesktop
        ),
        option2 = DialogOption(
            title = stringResource(R.string.menu_uninstall),
            description = stringResource(R.string.uninstall_desc),
            icon = Icons.Default.DeleteForever,
            tint = MaterialTheme.colorScheme.error,
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f),
            onClick = onUninstall
        )
    )
}
