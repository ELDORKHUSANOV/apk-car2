package uz.eldor.carmonitor.obd

/** ELM327 `ATDPN` javobidagi protokol raqami. CAN protokollarida DTC javobi count baytidan boshlanadi. */
enum class ObdProtocol(val code: Char, val title: String, val isCan: Boolean) {
    J1850_PWM('1', "SAE J1850 PWM", false),
    J1850_VPW('2', "SAE J1850 VPW", false),
    ISO9141_2('3', "ISO 9141-2", false),
    KWP_SLOW('4', "ISO 14230-4 KWP (5 baud init)", false),
    KWP_FAST('5', "ISO 14230-4 KWP (fast init)", false),
    CAN_11_500('6', "ISO 15765-4 CAN (11 bit, 500 kbaud)", true),
    CAN_29_500('7', "ISO 15765-4 CAN (29 bit, 500 kbaud)", true),
    CAN_11_250('8', "ISO 15765-4 CAN (11 bit, 250 kbaud)", true),
    CAN_29_250('9', "ISO 15765-4 CAN (29 bit, 250 kbaud)", true),
    J1939('A', "SAE J1939 CAN", true),
    USER1_CAN('B', "USER1 CAN", true),
    USER2_CAN('C', "USER2 CAN", true);

    companion object {
        /** `ATDPN` javobi: masalan "A6" (auto, CAN 11/500) yoki "3". Noma'lum bo'lsa null. */
        fun fromAtdpn(response: String): ObdProtocol? {
            var s = response.uppercase().filter { !it.isWhitespace() && it != '>' }
            if (s.length == 2 && s[0] == 'A') s = s.substring(1)
            if (s.length != 1) return null
            return entries.firstOrNull { it.code == s[0] }
        }
    }
}
