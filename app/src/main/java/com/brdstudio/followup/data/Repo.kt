package com.brdstudio.followup.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.brdstudio.followup.model.AppData
import com.brdstudio.followup.model.Customer
import com.brdstudio.followup.model.Inquiry
import com.brdstudio.followup.model.Payment
import com.brdstudio.followup.model.Settings
import java.io.File

/**
 * Everything lives in one small JSON file in the app's own storage.
 * No server, no account, nothing leaves the phone unless a backup is written.
 */
class Repo private constructor(private val file: File) {

    /** Folder holding the About page pictures of every PC. */
    val imageDir: File = File(file.parentFile, "about")

    var data by mutableStateOf(AppData())
        private set

    /** Bumped on every change so the backup code can tell there is something new. */
    var revision by mutableStateOf(0)
        private set

    private fun load() {
        data = try {
            if (file.exists()) Json.decode(file.readText(), imageDir) else AppData()
        } catch (t: Throwable) {
            AppData()
        }
    }

    private fun persist() {
        try {
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(Json.encode(data))
            if (file.exists()) file.delete()
            tmp.renameTo(file)
        } catch (_: Throwable) {
        }
    }

    private fun update(block: (AppData) -> AppData) {
        data = block(data)
        revision += 1
        persist()
        cleanOrphans()
    }

    /** Deletes pictures no PC points to any more. Recent files are kept: an edit may be open. */
    private fun cleanOrphans() {
        try {
            val used = data.customers.flatMap { c -> c.pcs.map { it.aboutImage } }
                .filter { it.isNotEmpty() }.toSet()
            val now = System.currentTimeMillis()
            imageDir.listFiles()?.forEach { f ->
                if (f.name !in used && now - f.lastModified() > 600_000L) f.delete()
            }
        } catch (_: Throwable) {
        }
    }

    fun customer(id: String?): Customer? = data.customers.firstOrNull { it.id == id }

    fun upsert(c: Customer) = update { d ->
        val i = d.customers.indexOfFirst { it.id == c.id }
        if (i >= 0) {
            val list = d.customers.toMutableList()
            list[i] = c
            d.copy(customers = list)
        } else {
            d.copy(customers = d.customers + c)
        }
    }

    fun inquiry(id: String?): Inquiry? = data.inquiries.firstOrNull { it.id == id }

    fun upsertInquiry(q: Inquiry) = update { d ->
        val i = d.inquiries.indexOfFirst { it.id == q.id }
        if (i >= 0) {
            val list = d.inquiries.toMutableList()
            list[i] = q
            d.copy(inquiries = list)
        } else {
            d.copy(inquiries = d.inquiries + q)
        }
    }

    fun deleteInquiry(id: String) = update { d ->
        d.copy(inquiries = d.inquiries.filterNot { it.id == id })
    }

    fun deleteCustomer(id: String) = update { d ->
        d.copy(customers = d.customers.filterNot { it.id == id })
    }

    fun addPayment(customerId: String, p: Payment) = update { d ->
        d.copy(customers = d.customers.map {
            if (it.id == customerId) it.copy(payments = it.payments + p) else it
        })
    }

    fun deletePayment(customerId: String, paymentId: String) = update { d ->
        d.copy(customers = d.customers.map {
            if (it.id == customerId) {
                it.copy(payments = it.payments.filterNot { p -> p.id == paymentId })
            } else {
                it
            }
        })
    }

    fun settings(block: (Settings) -> Settings) = update { it.copy(settings = block(it.settings)) }

    /**
     * Records where the last backup went. On purpose this does not bump [revision],
     * so writing a backup never triggers another backup.
     */
    fun markBackedUp(uri: String, name: String, at: Long) {
        data = data.copy(
            settings = data.settings.copy(backupUri = uri, backupName = name, lastBackup = at)
        )
        persist()
    }

    /** The backup text, with the About pictures inside it. */
    fun exportJson(snapshot: AppData = data): String = Json.encode(snapshot, imageDir, true)

    fun importJson(text: String): Boolean = try {
        val parsed = Json.decode(text, imageDir)
        // Keep the backup location of this phone, not the one inside the file.
        data = parsed.copy(
            settings = parsed.settings.copy(
                backupUri = data.settings.backupUri,
                backupName = data.settings.backupName
            )
        )
        revision += 1
        persist()
        cleanOrphans()
        true
    } catch (t: Throwable) {
        false
    }

    companion object {
        @Volatile
        private var instance: Repo? = null

        fun get(context: Context): Repo {
            instance?.let { return it }
            return synchronized(this) {
                instance ?: Repo(File(context.applicationContext.filesDir, "followup.json"))
                    .also { it.load(); instance = it }
            }
        }
    }
}
