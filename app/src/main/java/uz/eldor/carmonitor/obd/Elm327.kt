package uz.eldor.carmonitor.obd

enum class ElmFailure {
    UNABLE_TO_CONNECT, BUS_ERROR, CAN_ERROR, BUFFER_FULL, STOPPED,
    UNKNOWN_COMMAND, DATA_ERROR, EMPTY_RESPONSE,
}

/** ELM327 xom javobining tozalangan ko'rinishi. */
sealed interface ElmReply {
    /** Bo'shliqsiz, katta harfli qatorlar (echo, prompt va "SEARCHING..." olib tashlangan). */
    data class Lines(val lines: List<String>) : ElmReply
    data object NoData : ElmReply
    data class Failure(val kind: ElmFailure, val raw: String) : ElmReply
}

object ElmResponseCleaner {
    fun clean(raw: String, echoedCommand: String? = null): ElmReply {
        val echo = echoedCommand?.filter { !it.isWhitespace() }?.uppercase()
        val kept = ArrayList<String>()

        for (rawLine in raw.split('\r', '\n')) {
            val c = rawLine.replace(">", "").uppercase().filter { !it.isWhitespace() }
            if (c.isEmpty()) continue
            if (echo != null && c == echo) continue
            if (c.startsWith("SEARCHING")) continue
            if (c.startsWith("BUSINIT")) {
                if (c.contains("ERROR")) return ElmReply.Failure(ElmFailure.BUS_ERROR, raw)
                continue
            }
            when {
                c == "NODATA" -> return ElmReply.NoData
                c == "UNABLETOCONNECT" -> return ElmReply.Failure(ElmFailure.UNABLE_TO_CONNECT, raw)
                c == "CANERROR" -> return ElmReply.Failure(ElmFailure.CAN_ERROR, raw)
                c.contains("BUSERROR") || c.contains("FBERROR") || c.contains("BUSBUSY") ->
                    return ElmReply.Failure(ElmFailure.BUS_ERROR, raw)
                c == "BUFFERFULL" -> return ElmReply.Failure(ElmFailure.BUFFER_FULL, raw)
                c == "STOPPED" -> return ElmReply.Failure(ElmFailure.STOPPED, raw)
                c == "?" -> return ElmReply.Failure(ElmFailure.UNKNOWN_COMMAND, raw)
                c.contains("DATAERROR") -> return ElmReply.Failure(ElmFailure.DATA_ERROR, raw)
            }
            kept += c
        }
        if (kept.isEmpty()) return ElmReply.Failure(ElmFailure.EMPTY_RESPONSE, raw)
        return ElmReply.Lines(kept)
    }
}

/** Faqat kerakli diagnostika buyruqlari. Noma'lum buyruq avtomatik yuborilmaydi. */
object Elm327Commands {
    val INIT_SEQUENCE = listOf("ATZ", "ATE0", "ATL0", "ATS0", "ATH0", "ATSP0")
    const val DESCRIBE_PROTOCOL_NUMBER = "ATDPN"
    const val SUPPORTED_PIDS_00 = "0100"
    const val STORED_DTC = "03"
    const val PENDING_DTC = "07"
    const val PERMANENT_DTC = "0A"
    const val CLEAR_DTC = "04"

    fun live(pid: Int) = "01%02X".format(pid)
    fun supportedPids(base: Int) = "01%02X".format(base)
    fun freezeFrame(pid: Int, frame: Int = 0) = "02%02X%02X".format(pid, frame)
}
