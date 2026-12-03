package uz.eldor.carmonitor.obd

/**
 * ELM327 javoblarini (ATH0, ATS0, ATE0 sozlamalarida) parse qiladi.
 * Noto'g'ri, to'liq bo'lmagan yoki boshqa PID javobi uchun null qaytaradi —
 * hech qachon taxminiy qiymat yasamaydi.
 */
object ObdParser {
    private val HEX_ONLY = Regex("^[0-9A-F]+$")

    private fun hexToInts(s: String): IntArray? {
        if (s.isEmpty() || s.length % 2 != 0 || !HEX_ONLY.matches(s)) return null
        return IntArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16) }
    }

    /**
     * Xabarlarni ajratadi. CAN ko'p freymli javobda ("008", "0:...", "1:...")
     * uzunlik qatori tashlanadi va indeksli qatorlar birlashtiriladi.
     */
    private fun messages(reply: ElmReply): List<String> {
        if (reply !is ElmReply.Lines) return emptyList()
        val isMultiFrame = reply.lines.any { it.length > 2 && it[1] == ':' }
        if (isMultiFrame) {
            val sb = StringBuilder()
            for (l in reply.lines) if (l.length >= 2 && l[1] == ':') sb.append(l.substring(2))
            return listOf(sb.toString())
        }
        return reply.lines.filter { HEX_ONLY.matches(it) }
    }

    /** Mode 01, PID 00/20/40/60...: ECU qo'llab-quvvatlaydigan PIDlar to'plami. */
    fun parseSupportedPids(reply: ElmReply, base: Int): Set<Int>? {
        val prefix = "41%02X".format(base)
        val msg = messages(reply).firstOrNull { it.startsWith(prefix) } ?: return null
        val data = hexToInts(msg.substring(4)) ?: return null
        if (data.size < 4) return null
        val out = LinkedHashSet<Int>()
        for (i in 0 until 32) {
            if (((data[i / 8] shr (7 - i % 8)) and 1) == 1) out += base + i + 1
        }
        return out
    }

    /** Mode 01 jonli qiymat. */
    fun parseLive(reply: ElmReply, pid: Int, nowMs: Long): PidReading? {
        val def = ObdPids.byPid[pid] ?: return null
        val prefix = "41%02X".format(pid)
        val msg = messages(reply).firstOrNull { it.startsWith(prefix) } ?: return null
        val data = hexToInts(msg.substring(4)) ?: return null
        if (data.size < def.dataBytes) return null
        val d = data.copyOfRange(0, def.dataBytes)
        return PidReading(pid, def.decode(d), def.unit, def.label?.invoke(d), nowMs)
    }

    /** Mode 02 Freeze Frame qiymati ("42 PID FRAME data..."). */
    fun parseFreezeFrame(reply: ElmReply, pid: Int, nowMs: Long): PidReading? {
        val def = ObdPids.byPid[pid] ?: return null
        val prefix = "42%02X".format(pid)
        val msg = messages(reply).firstOrNull { it.startsWith(prefix) } ?: return null
        if (msg.length < 6) return null
        val data = hexToInts(msg.substring(6)) ?: return null // 2 bayt: PID, keyin freym raqami
        if (data.size < def.dataBytes) return null
        val d = data.copyOfRange(0, def.dataBytes)
        return PidReading(pid, def.decode(d), def.unit, def.label?.invoke(d), nowMs)
    }

    /** Mode 02 PID 02: freeze frame'ni keltirib chiqargan DTC. Yo'q bo'lsa null. */
    fun parseFreezeFrameDtc(reply: ElmReply): String? {
        val msg = messages(reply).firstOrNull { it.startsWith("4202") } ?: return null
        val data = hexToInts(msg.substring(4)) ?: return null
        if (data.size < 3) return null // frame, A, B
        if (data[1] == 0 && data[2] == 0) return null
        return decodeDtc(data[1], data[2])
    }

    /**
     * Mode 03 (stored), 07 (pending), 0A (permanent) javobi.
     * - null: javob yo'q yoki noto'g'ri (qo'llab-quvvatlanmaydi yoki aloqa xatosi),
     * - bo'sh ro'yxat: ECU "xatolik yo'q" deb javob berdi.
     * CAN protokollarida birinchi bayt DTC soni; boshqalarida 2 baytli juftliklar, 0000 — to'ldirgich.
     */
    fun parseDtcs(reply: ElmReply, mode: Int, isCan: Boolean): List<String>? {
        val respHex = "%02X".format(mode or 0x40)
        val msgs = messages(reply).filter { it.startsWith(respHex) }
        if (msgs.isEmpty()) return null
        val out = LinkedHashSet<String>()
        for (m in msgs) {
            val body = m.substring(2)
            val data: IntArray = if (body.isEmpty()) IntArray(0) else (hexToInts(body) ?: return null)
            var start = 0
            var end = data.size
            if (isCan) {
                if (data.isEmpty()) return null
                start = 1
                end = minOf(data.size, 1 + data[0] * 2)
            }
            var i = start
            while (i + 1 < end) {
                val a = data[i]
                val b = data[i + 1]
                if (a != 0 || b != 0) out += decodeDtc(a, b)
                i += 2
            }
        }
        return out.toList()
    }

    /** Mode 04 javobi: ECU "44" bilan tasdiqlagan bo'lsa true. */
    fun isClearConfirmed(reply: ElmReply): Boolean =
        messages(reply).any { it.startsWith("44") }

    /** 2 bayt -> "P0133" ko'rinishidagi kod. */
    fun decodeDtc(a: Int, b: Int): String {
        val letter = when ((a shr 6) and 0x3) {
            0 -> 'P'
            1 -> 'C'
            2 -> 'B'
            else -> 'U'
        }
        val digit2 = (a shr 4) and 0x3
        return "%c%d%X%02X".format(letter, digit2, a and 0xF, b)
    }
}
