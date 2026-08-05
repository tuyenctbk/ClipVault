package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.ClipItem
import androidx.core.content.FileProvider
import java.io.File

object ClipboardHelper {

    fun getPrimaryClipText(context: Context): String? {
        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            if (clipboard != null && clipboard.hasPrimaryClip()) {
                val clipData = clipboard.primaryClip
                if (clipData != null && clipData.itemCount > 0) {
                    val text = clipData.getItemAt(0).text
                    text?.toString()?.takeIf { it.isNotBlank() }
                } else null
            } else null
        } catch (e: Throwable) {
            null
        }
    }

    fun copyToClipboard(context: Context, text: String, label: String = "ClipVault") {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText(label, text)
            clipboard?.setPrimaryClip(clip)
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        } catch (e: Throwable) {
            Toast.makeText(context, "Failed to copy", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUrl(context: Context, url: String) {
        try {
            var formattedUrl = url.trim()
            if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
                formattedUrl = "https://$formattedUrl"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open URL", Toast.LENGTH_SHORT).show()
        }
    }

    fun composeEmail(context: Context, email: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            copyToClipboard(context, email, "Email")
        }
    }

    fun dialPhone(context: Context, phone: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            copyToClipboard(context, phone, "Phone")
        }
    }

    fun shareText(context: Context, text: String) {
        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, text)
                type = "text/plain"
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            val shareIntent = Intent.createChooser(sendIntent, "Share clip via").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Share failed", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareImage(context: Context, filePath: String) {
        try {
            val file = File(filePath)
            val uri = FileProvider.getUriForFile(
                context,
                "com.example.clipvault.fileprovider",
                file
            )
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_STREAM, uri)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val shareIntent = Intent.createChooser(sendIntent, "Share image via").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Share image failed", Toast.LENGTH_SHORT).show()
        }
    }

    fun viewImage(context: Context, filePath: String) {
        try {
            val file = File(filePath)
            val uri = FileProvider.getUriForFile(
                context,
                "com.example.clipvault.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "image/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open image", Toast.LENGTH_SHORT).show()
        }
    }

    fun getDefaultVaultSnippets(): List<ClipItem> {
        return listOf(
            ClipItem(
                content = "https://github.com/aistudio/clipvault",
                category = "LINK",
                isPinned = true,
                label = "Project Repo",
                sourceApp = "ClipVault Vault"
            ),
            ClipItem(
                content = "#00E5FF",
                category = "COLOR",
                isPinned = true,
                label = "Electric Cyan",
                sourceApp = "Design Palette"
            ),
            ClipItem(
                content = """{\n  "app": "ClipVault",\n  "status": "ready",\n  "latency": "<200ms",\n  "mode": "OLED Dark"\n}""",
                category = "JSON",
                isPinned = true,
                label = "App Config JSON",
                sourceApp = "Dev Snippet"
            ),
            ClipItem(
                content = "fun main() {\n    println(\"Welcome to ClipVault - Ultra-fast minimalist snippet hub!\")\n}",
                category = "CODE",
                isPinned = false,
                label = "Kotlin Hello World",
                sourceApp = "Dev Snippet"
            ),
            ClipItem(
                content = "support@clipvault.local",
                category = "EMAIL",
                isPinned = false,
                label = "Support Email",
                sourceApp = "Contacts"
            ),
            ClipItem(
                content = "+1 (800) 555-0199",
                category = "PHONE",
                isPinned = false,
                label = "Customer Hotline",
                sourceApp = "Contacts"
            ),
            ClipItem(
                content = "123 Innovation Way, Suite 400, San Francisco, CA 94105",
                category = "TEXT",
                isPinned = true,
                label = "Shipping Address",
                sourceApp = "Personal Note"
            )
        )
    }
}
