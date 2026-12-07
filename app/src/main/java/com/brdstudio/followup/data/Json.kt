package com.brdstudio.followup.data

import com.brdstudio.followup.model.AppData
import com.brdstudio.followup.model.Customer
import com.brdstudio.followup.model.InqStatus
import com.brdstudio.followup.model.Inquiry
import com.brdstudio.followup.model.Kind
import com.brdstudio.followup.model.PayMode
import com.brdstudio.followup.model.Payment
import com.brdstudio.followup.model.Pc
import com.brdstudio.followup.model.PcType
import com.brdstudio.followup.model.Settings
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Plain JSON so a backup file stays readable and easy to fix by hand. */
object Json {

    fun encode(d: AppData, imageDir: File? = null, withImages: Boolean = false): String {
        val root = JSONObject()
        root.put("app", "Follow UP")
        root.put("v", 1)
        root.put("savedAt", System.currentTimeMillis())
        root.put("settings", encodeSettings(d.settings))
        val arr = JSONArray()
        d.customers.forEach { arr.put(encodeCustomer(it, imageDir, withImages)) }
        root.put("customers", arr)
        val inq = JSONArray()
        d.inquiries.forEach { inq.put(encodeInquiry(it)) }
        root.put("inquiries", inq)
        return root.toString(2)
    }

    fun decode(text: String, imageDir: File? = null): AppData {
        val root = JSONObject(text)
        val settings = root.optJSONObject("settings")?.let { decodeSettings(it) } ?: Settings()
        val arr = root.optJSONArray("customers") ?: JSONArray()
        val customers = ArrayList<Customer>(arr.length())
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { customers.add(decodeCustomer(it, imageDir)) }
        }
        val inqArr = root.optJSONArray("inquiries") ?: JSONArray()
        val inquiries = ArrayList<Inquiry>(inqArr.length())
        for (i in 0 until inqArr.length()) {
            inqArr.optJSONObject(i)?.let { inquiries.add(decodeInquiry(it)) }
        }
        return AppData(customers = customers, settings = settings, inquiries = inquiries)
    }

    private fun encodeSettings(s: Settings) = JSONObject().apply {
        put("mainRate", s.mainRate)
        put("addonRate", s.addonRate)
        put("demoDays", s.demoDays)
        put("lockAccount", s.lockAccount)
        put("lockWholeApp", s.lockWholeApp)
        put("autoLockMinutes", s.autoLockMinutes)
        put("hideOnScreenshots", s.hideOnScreenshots)
        put("backupUri", s.backupUri)
        put("backupName", s.backupName)
        put("lastBackup", s.lastBackup)
        put("backupOnOpen", s.backupOnOpen)
        put("backupAfterChange", s.backupAfterChange)
        put("theme", s.theme)
        put("inquiryReminder", s.inquiryReminder)
        put("inquiryHour", s.inquiryHour)
        put("inquiryMinute", s.inquiryMinute)
    }

    private fun decodeSettings(o: JSONObject): Settings {
        val d = Settings()
        return Settings(
            mainRate = o.optInt("mainRate", d.mainRate),
            addonRate = o.optInt("addonRate", d.addonRate),
            demoDays = o.optInt("demoDays", d.demoDays),
            lockAccount = o.optBoolean("lockAccount", d.lockAccount),
            lockWholeApp = o.optBoolean("lockWholeApp", d.lockWholeApp),
            autoLockMinutes = o.optInt("autoLockMinutes", d.autoLockMinutes),
            hideOnScreenshots = o.optBoolean("hideOnScreenshots", d.hideOnScreenshots),
            backupUri = o.optString("backupUri", d.backupUri),
            backupName = o.optString("backupName", d.backupName),
            lastBackup = o.optLong("lastBackup", d.lastBackup),
            backupOnOpen = o.optBoolean("backupOnOpen", d.backupOnOpen),
            backupAfterChange = o.optBoolean("backupAfterChange", d.backupAfterChange),
            theme = o.optString("theme", d.theme),
            inquiryReminder = o.optBoolean("inquiryReminder", d.inquiryReminder),
            inquiryHour = o.optInt("inquiryHour", d.inquiryHour),
            inquiryMinute = o.optInt("inquiryMinute", d.inquiryMinute)
        )
    }

    private fun encodeCustomer(c: Customer, imageDir: File?, withImages: Boolean) = JSONObject().apply {
        put("id", c.id)
        put("shopName", c.shopName)
        put("city", c.city)
        put("phone", c.phone)
        put("kind", c.kind.name)
        put("planMonths", c.planMonths)
        put("demoStart", c.demoStart)
        put("notes", c.notes)
        val pcs = JSONArray()
        c.pcs.forEach { pc ->
            pcs.put(JSONObject().apply {
                put("id", pc.id)
                put("label", pc.label)
                put("machineId", pc.machineId)
                put("type", pc.type.name)
                put("version", pc.version)
                put("expiry", pc.expiry)
                put("aboutImage", pc.aboutImage)
                if (withImages && imageDir != null && pc.aboutImage.isNotEmpty()) {
                    val f = File(imageDir, pc.aboutImage)
                    if (f.exists()) {
                        put("aboutImageData", Base64.encodeToString(f.readBytes(), Base64.NO_WRAP))
                    }
                }
            })
        }
        put("pcs", pcs)
        val pays = JSONArray()
        c.payments.forEach { p ->
            pays.put(JSONObject().apply {
                put("id", p.id)
                put("date", p.date)
                put("amount", p.amount)
                put("mode", p.mode.name)
                put("note", p.note)
            })
        }
        put("payments", pays)
    }

    private fun decodeCustomer(o: JSONObject, imageDir: File?): Customer {
        val pcsArr = o.optJSONArray("pcs") ?: JSONArray()
        val pcs = ArrayList<Pc>(pcsArr.length())
        for (i in 0 until pcsArr.length()) {
            val p = pcsArr.optJSONObject(i) ?: continue
            val imgName = File(p.optString("aboutImage", "")).name
            val imgData = p.optString("aboutImageData", "")
            if (imgName.isNotEmpty() && imgData.isNotEmpty() && imageDir != null) {
                try {
                    imageDir.mkdirs()
                    File(imageDir, imgName).writeBytes(Base64.decode(imgData, Base64.DEFAULT))
                } catch (_: Throwable) {
                }
            }
            pcs.add(
                Pc(
                    id = p.optString("id", java.util.UUID.randomUUID().toString()),
                    label = p.optString("label", ""),
                    machineId = p.optString("machineId", ""),
                    type = enumOr(p.optString("type"), PcType.MAIN),
                    version = p.optString("version", ""),
                    expiry = p.optLong("expiry", 0L),
                    aboutImage = imgName
                )
            )
        }
        val paysArr = o.optJSONArray("payments") ?: JSONArray()
        val pays = ArrayList<Payment>(paysArr.length())
        for (i in 0 until paysArr.length()) {
            val p = paysArr.optJSONObject(i) ?: continue
            pays.add(
                Payment(
                    id = p.optString("id", java.util.UUID.randomUUID().toString()),
                    date = p.optLong("date", 0L),
                    amount = p.optInt("amount", 0),
                    mode = enumOr(p.optString("mode"), PayMode.UPI),
                    note = p.optString("note", "")
                )
            )
        }
        return Customer(
            id = o.optString("id", java.util.UUID.randomUUID().toString()),
            shopName = o.optString("shopName", ""),
            city = o.optString("city", ""),
            phone = o.optString("phone", ""),
            kind = enumOr(o.optString("kind"), Kind.DEMO),
            planMonths = o.optInt("planMonths", 6),
            demoStart = o.optLong("demoStart", 0L),
            notes = o.optString("notes", ""),
            pcs = pcs,
            payments = pays
        )
    }

    private fun encodeInquiry(q: Inquiry) = JSONObject().apply {
        put("id", q.id)
        put("name", q.name)
        put("reference", q.reference)
        put("phone", q.phone)
        put("place", q.place)
        put("note", q.note)
        put("status", q.status.name)
        put("customerId", q.customerId)
        put("createdAt", q.createdAt)
        put("followUp", q.followUp)
    }

    private fun decodeInquiry(o: JSONObject) = Inquiry(
        id = o.optString("id", java.util.UUID.randomUUID().toString()),
        name = o.optString("name", ""),
        reference = o.optString("reference", ""),
        phone = o.optString("phone", ""),
        place = o.optString("place", ""),
        note = o.optString("note", ""),
        status = when (o.optString("status")) {
            // Older saves used these names before the status list changed.
            "CONVERTED" -> InqStatus.DEMO_ACCEPTED
            "LOST" -> InqStatus.NOT_INTERESTED
            else -> enumOr(o.optString("status"), InqStatus.OPEN)
        },
        customerId = o.optString("customerId", ""),
        createdAt = o.optLong("createdAt", 0L),
        followUp = o.optLong("followUp", 0L)
    )

    private inline fun <reified T : Enum<T>> enumOr(name: String?, fallback: T): T {
        if (name.isNullOrBlank()) return fallback
        return enumValues<T>().firstOrNull { it.name == name } ?: fallback
    }
}
