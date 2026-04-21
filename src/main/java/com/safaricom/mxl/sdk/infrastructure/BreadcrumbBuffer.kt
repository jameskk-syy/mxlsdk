package com.safaricom.mxl.sdk.infrastructure

import com.safaricom.mxl.sdk.model.data.Breadcrumb
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ConcurrentLinkedQueue

class BreadcrumbBuffer(private val maxCapacity: Int = 100) {
    private val buffer = ConcurrentLinkedQueue<Breadcrumb>()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    fun add(category: String, message: String, level: String = "info") {
        if (buffer.size >= maxCapacity) {
            buffer.poll()
        }
        buffer.add(
            Breadcrumb(
                timestamp = dateFormat.format(Date()),
                category = category,
                message = message,
                level = level
            )
        )
    }

    fun getAll(): List<Breadcrumb> = buffer.toList()

    fun clear() {
        buffer.clear()
    }
}
