package com.socialai

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class SocialMediaAccessibilityService : AccessibilityService() {

    private val TAG = "AccessibilityService"
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    private lateinit var textClassifier: TextClassifier
    private lateinit var contentStatDao: ContentStatDao

    override fun onServiceConnected() {
        super.onServiceConnected()
        textClassifier = TextClassifier(this)
        val database = AppDatabase.getDatabase(this)
        contentStatDao = database.contentStatDao()
        Log.d(TAG, "onServiceConnected: service connected and initialized")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED) {
            val sourceNode = event.source
            if (sourceNode != null) {
                extractAndClassifyText(sourceNode)
                sourceNode.recycle()
            }
        }
    }

    private fun extractAndClassifyText(node: AccessibilityNodeInfo?) {
        if (node == null) return

        val textBuilder = StringBuilder()
        getTextFromNode(node, textBuilder)

        val extractedText = textBuilder.toString()
        if (extractedText.isNotBlank()) {
            val category = textClassifier.classify(extractedText)
            Log.d(TAG, "Extracted text classified as: $category")
            serviceScope.launch {
                saveCategory(category)
            }
        }
    }

    private fun getTextFromNode(node: AccessibilityNodeInfo?, builder: StringBuilder) {
        if (node == null) return

        if (node.text != null && node.text.isNotBlank()) {
            builder.append(node.text).append("\n")
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            getTextFromNode(child, builder)
            child?.recycle()
        }
    }

    private suspend fun saveCategory(category: String) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStartMillis = calendar.timeInMillis

        val existingStat = contentStatDao.getContentStatForDateAndCategory(todayStartMillis, category)

        if (existingStat != null) {
            val updatedStat = existingStat.copy(count = existingStat.count + 1)
            contentStatDao.update(updatedStat)
            Log.d(TAG, "Updated category '$category' count to ${updatedStat.count}")
        } else {
            val newStat = ContentStat(date = todayStartMillis, category = category, count = 1)
            contentStatDao.insert(newStat)
            Log.d(TAG, "Inserted new category '$category'")
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "onInterrupt: service interrupted")
    }
}
