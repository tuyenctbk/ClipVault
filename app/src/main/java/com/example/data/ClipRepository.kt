package com.example.data

import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.util.ClipCategory
import com.example.util.ClipClassifier
import com.example.util.ClipboardHelper
import com.example.util.ClipboardMonitorService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ClipRepository(
    private val clipDao: ClipDao,
    private val context: Context
) {

    fun getSharedPreferences() = context.getSharedPreferences("clipvault_prefs", Context.MODE_PRIVATE)

    fun syncService() {
        try {
            val intent = Intent(context, ClipboardMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (e: Exception) {
            // Ignore
        }
    }

    val allClips: Flow<List<ClipItem>> = clipDao.getAllClips()
    val pinnedClips: Flow<List<ClipItem>> = clipDao.getPinnedClips()
    val clipCount: Flow<Int> = clipDao.getClipCount()
    val pinnedCount: Flow<Int> = clipDao.getPinnedCount()

    fun searchClips(query: String): Flow<List<ClipItem>> {
        return if (query.isBlank()) {
            clipDao.getAllClips()
        } else {
            clipDao.searchClips(query)
        }
    }

    fun searchClipsWithCategory(query: String, categoryName: String): Flow<List<ClipItem>> {
        return if (query.isBlank()) {
            clipDao.getClipsByCategory(categoryName)
        } else {
            clipDao.searchClipsWithCategory(query, categoryName)
        }
    }

    fun searchPinnedClips(query: String): Flow<List<ClipItem>> {
        return if (query.isBlank()) {
            clipDao.getPinnedClips()
        } else {
            clipDao.searchPinnedClips(query)
        }
    }

    fun getClipsByCategory(category: ClipCategory): Flow<List<ClipItem>> {
        return when (category) {
            ClipCategory.ALL -> clipDao.getAllClips()
            ClipCategory.PINNED -> clipDao.getPinnedClips()
            else -> clipDao.getClipsByCategory(category.name)
        }
    }

    suspend fun initializeStarterDataIfEmpty() {
        val count = clipDao.getClipCount().first()
        if (count == 0) {
            val defaultSnippets = ClipboardHelper.getDefaultVaultSnippets()
            defaultSnippets.forEach { clip ->
                clipDao.insertClip(clip)
            }
        }
    }

    suspend fun saveCapturedText(
        text: String,
        sourceApp: String = "Clipboard",
        label: String = "",
        isSensitive: Boolean = false
    ): ClipItem? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null

        // Check if item already exists
        val existing = clipDao.findByContent(trimmed)
        if (existing != null) {
            val updated = existing.copy(
                timestamp = System.currentTimeMillis(),
                copyCount = existing.copyCount + 1,
                label = if (label.isNotBlank()) label else existing.label
            )
            clipDao.updateClip(updated)
            return updated
        } else {
            val category = ClipClassifier.classify(trimmed)
            val newClip = ClipItem(
                content = trimmed,
                category = category.name,
                isPinned = false,
                isSensitive = isSensitive,
                timestamp = System.currentTimeMillis(),
                copyCount = 1,
                label = label,
                sourceApp = sourceApp
            )
            val newId = clipDao.insertClip(newClip)
            return newClip.copy(id = newId)
        }
    }

    suspend fun insertClip(clip: ClipItem): Long {
        return clipDao.insertClip(clip)
    }

    suspend fun togglePin(clip: ClipItem) {
        val updated = clip.copy(isPinned = !clip.isPinned)
        clipDao.updateClip(updated)
    }

    suspend fun updateClip(clip: ClipItem) {
        clipDao.updateClip(clip)
    }

    suspend fun deleteClip(clip: ClipItem) {
        clipDao.deleteClip(clip)
    }

    suspend fun recordCopyAction(clip: ClipItem) {
        clipDao.recordCopyAction(clip.id)
        ClipboardHelper.copyToClipboard(context, clip.content, if (clip.label.isNotBlank()) clip.label else clip.category)
    }

    suspend fun clearUnpinnedClips() {
        clipDao.clearUnpinnedClips()
    }

    suspend fun clearAllClips() {
        clipDao.clearAllClips()
    }

    suspend fun autoPurgeSensitiveClips() {
        // Clear sensitive clips older than 60s
        val all = clipDao.getAllClips().first()
        val now = System.currentTimeMillis()
        all.filter { it.isSensitive && (now - it.timestamp > 60_000) }.forEach {
            clipDao.deleteClip(it)
        }
    }

    fun exportVaultToJson(clips: List<ClipItem>): String {
        val sb = StringBuilder()
        sb.append("[\n")
        clips.forEachIndexed { index, clip ->
            val escapedContent = clip.content.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
            val escapedLabel = clip.label.replace("\\", "\\\\").replace("\"", "\\\"")
            sb.append("  {\n")
            sb.append("    \"id\": ${clip.id},\n")
            sb.append("    \"content\": \"$escapedContent\",\n")
            sb.append("    \"category\": \"${clip.category}\",\n")
            sb.append("    \"isPinned\": ${clip.isPinned},\n")
            sb.append("    \"label\": \"$escapedLabel\",\n")
            sb.append("    \"timestamp\": ${clip.timestamp}\n")
            sb.append("  }${if (index < clips.size - 1) "," else ""}\n")
        }
        sb.append("]")
        return sb.toString()
    }

    suspend fun importClipsFromJson(jsonStr: String): Int {
        var importCount = 0
        try {
            val jsonArray = org.json.JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val content = obj.optString("content", "").trim()
                if (content.isEmpty()) continue

                // Check if already exists in DB
                val existing = clipDao.findByContent(content)
                if (existing == null) {
                    val category = obj.optString("category", ClipClassifier.classify(content).name)
                    val isPinned = obj.optBoolean("isPinned", false)
                    val label = obj.optString("label", "")
                    val sourceApp = obj.optString("sourceApp", "Imported Backup")
                    val timestamp = obj.optLong("timestamp", System.currentTimeMillis())

                    val clip = ClipItem(
                        content = content,
                        category = category,
                        isPinned = isPinned,
                        isSensitive = false,
                        timestamp = timestamp,
                        copyCount = 1,
                        label = label,
                        sourceApp = sourceApp
                    )
                    clipDao.insertClip(clip)
                    importCount++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
        return importCount
    }
}
