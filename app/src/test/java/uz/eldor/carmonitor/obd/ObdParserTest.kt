package uz.eldor.carmonitor.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ObdParserTest {
    private fun r(raw: String, echo: String? = null) = ElmResponseCleaner.clean(raw, echo)

    // ---- Tozalash ----
    @Test fun cleaner_stripsPromptAndSearching() {
        val reply = r("SEARCHING...\r41 0C 1A F8\r\r>")
        assertEquals(ElmReply.Lines(listOf("410C1AF8")), reply)
    }

    @Test fun cleaner_stripsEcho() {
        val reply = r("010C\r41 0C 0F A0 \r\r>", echo = "010C")
        assertEquals(ElmReply.Lines(listOf("410C0FA0")), reply)
    }

    @Test fun cleaner_noData() = assertEquals(ElmReply.NoData, r("NO DATA\r\r>"))

    @Test fun cleaner_unableToConnect() {
        val reply = r("UNABLE TO CONNECT\r\r>")
        assertTrue(reply is ElmReply.Failure && reply.kind == ElmFailure.UNABLE_TO_CONNECT)
    }

    @Test fun cleaner_busInitError() {
        val reply = r("BUS INIT: ...ERROR\r\r>")
        assertTrue(reply is ElmReply.Failure && reply.kind == ElmFailure.BUS_ERROR)
    }

    @Test fun cleaner_unknownCommand() {
        val reply = r("?\r\r>")
        assertTrue(reply is ElmReply.Failure && reply.kind == ElmFailure.UNKNOWN_COMMAND)
    }

    @Test fun cleaner_emptyIsFailure() {
        val reply = r("\r\r>")
        assertTrue(reply is ElmReply.Failure && reply.kind == ElmFailure.EMPTY_RESPONSE)
    }

    // ---- Jonli PIDlar ----
    @Test fun rpm() {
        val x = ObdParser.parseLive(r("41 0C 1A F8"), ObdPids.RPM, 1000L)
        assertNotNull(x)
        assertEquals(1726.0, x!!.value, 0.001)
        assertEquals("RPM", x.unit)
        assertEquals(1000L, x.timestampMs)
    }

    @Test fun rpm_idle1000() {
        assertEquals(1000.0, ObdParser.parseLive(r("41 0C 0F A0"), ObdPids.RPM, 0)!!.value, 0.001)
    }

    @Test fun speed() =
        assertEquals(60.0, ObdParser.parseLive(r("41 0D 3C"), ObdPids.SPEED, 0)!!.value, 0.001)

    @Test fun coolant() =
        assertEquals(83.0, ObdParser.parseLive(r("41 05 7B"), ObdPids.COOLANT_TEMP, 0)!!.value, 0.001)

    @Test fun coolant_negative() =
        assertEquals(-40.0, ObdParser.parseLive(r("41 05 00"), ObdPids.COOLANT_TEMP, 0)!!.value, 0.001)

    @Test fun intakeTemp() =
        assertEquals(25.0, ObdParser.parseLive(r("41 0F 41"), ObdPids.INTAKE_TEMP, 0)!!.value, 0.001)

    @Test fun engineLoad_full() =
        assertEquals(100.0, ObdParser.parseLive(r("41 04 FF"), ObdPids.ENGINE_LOAD, 0)!!.value, 0.001)

    @Test fun throttle_half() =
        assertEquals(50.196, ObdParser.parseLive(r("41 11 80"), ObdPids.THROTTLE, 0)!!.value, 0.001)

    @Test fun map_kpa() =
        assertEquals(35.0, ObdParser.parseLive(r("41 0B 23"), ObdPids.MAP, 0)!!.value, 0.001)

    @Test fun maf() =
        assertEquals(12.34, ObdParser.parseLive(r("41 10 04 D2"), ObdPids.MAF, 0)!!.value, 0.001)

    @Test fun voltage() =
        assertEquals(14.2, ObdParser.parseLive(r("41 42 37 78"), ObdPids.CONTROL_MODULE_VOLTAGE, 0)!!.value, 0.001)

    @Test fun fuelStatus_closedLoop() {
        val x = ObdParser.parseLive(r("41 03 02 00"), ObdPids.FUEL_SYSTEM_STATUS, 0)
        assertEquals("Yopiq sikl: lambda datchik bo'yicha", x!!.label)
    }

    // ---- Noto'g'ri javoblar ----
    @Test fun live_truncatedIsNull() = assertNull(ObdParser.parseLive(r("41 0C 1A"), ObdPids.RPM, 0))

    @Test fun live_wrongPidIsNull() = assertNull(ObdParser.parseLive(r("41 0C 1A F8"), ObdPids.SPEED, 0))

    @Test fun live_noDataIsNull() = assertNull(ObdParser.parseLive(ElmReply.NoData, ObdPids.RPM, 0))

    @Test fun live_nonHexIsNull() = assertNull(ObdParser.parseLive(r("41 0C ZZ XX"), ObdPids.RPM, 0))

    @Test fun live_unsupportedPidDefinitionIsNull() =
        assertNull(ObdParser.parseLive(r("41 99 01"), 0x99, 0))

    // ---- Qo'llab-quvvatlanadigan PIDlar ----
    @Test fun supportedPids_00() {
        val s = ObdParser.parseSupportedPids(r("41 00 BE 3F A8 13"), 0x00)!!
        assertTrue(s.containsAll(listOf(0x01, 0x03, 0x04, 0x05, 0x06, 0x07, 0x0B, 0x0C, 0x0D, 0x0F, 0x10, 0x11)))
        assertTrue(0x20 in s) // keyingi diapazon bor
        assertFalse(0x02 in s)
        assertFalse(0x08 in s)
    }

    @Test fun supportedPids_wrongBaseIsNull() =
        assertNull(ObdParser.parseSupportedPids(r("41 00 BE 3F A8 13"), 0x20))

    // ---- DTC ----
    @Test fun dtcDecode_prefixes() {
        assertEquals("P0133", ObdParser.decodeDtc(0x01, 0x33))
        assertEquals("P0300", ObdParser.decodeDtc(0x03, 0x00))
        assertEquals("P0420", ObdParser.decodeDtc(0x04, 0x20))
        assertEquals("P0171", ObdParser.decodeDtc(0x01, 0x71))
        assertEquals("P2195", ObdParser.decodeDtc(0x21, 0x95))
        assertEquals("C0123", ObdParser.decodeDtc(0x41, 0x23))
        assertEquals("B1234", ObdParser.decodeDtc(0x92, 0x34))
        assertEquals("U0100", ObdParser.decodeDtc(0xC1, 0x00))
    }

    @Test fun dtc_can_singleFrame() {
        val codes = ObdParser.parseDtcs(r("43 02 01 33 04 20 00"), 0x03, isCan = true)
        assertEquals(listOf("P0133", "P0420"), codes)
    }

    @Test fun dtc_can_none() {
        assertEquals(emptyList<String>(), ObdParser.parseDtcs(r("43 00"), 0x03, true))
        assertEquals(emptyList<String>(), ObdParser.parseDtcs(r("43 00 00 00 00 00 00"), 0x03, true))
    }

    @Test fun dtc_can_multiFrame() {
        val raw = "008\r0: 43 03 01 33 03 00\r1: 04 20 00 00 00 00 00\r>"
        assertEquals(listOf("P0133", "P0300", "P0420"), ObdParser.parseDtcs(r(raw), 0x03, true))
    }

    @Test fun dtc_nonCan() {
        assertEquals(listOf("P0133"), ObdParser.parseDtcs(r("43 01 33 00 00 00"), 0x03, false))
    }

    @Test fun dtc_pendingMode07() {
        assertEquals(listOf("P0171"), ObdParser.parseDtcs(r("47 01 01 71 00 00 00"), 0x07, true))
    }

    @Test fun dtc_permanentMode0A() {
        assertEquals(listOf("P0420"), ObdParser.parseDtcs(r("4A 01 04 20 00 00 00"), 0x0A, true))
    }

    @Test fun dtc_wrongModeIsNull() {
        assertNull(ObdParser.parseDtcs(r("47 01 01 71"), 0x03, true))
    }

    @Test fun dtc_noDataIsNull() {
        assertNull(ObdParser.parseDtcs(ElmReply.NoData, 0x0A, true))
    }

    @Test fun dtc_malformedIsNull() {
        assertNull(ObdParser.parseDtcs(r("43 02 0Z 33"), 0x03, true))
    }

    @Test fun dtc_duplicatesFromTwoEcusAreMerged() {
        val raw = "43 01 01 33 00 00 00\r43 01 01 33 00 00 00"
        assertEquals(listOf("P0133"), ObdParser.parseDtcs(r(raw), 0x03, true))
    }

    // ---- Mode 04 ----
    @Test fun clear_confirmed() = assertTrue(ObdParser.isClearConfirmed(r("44")))
    @Test fun clear_notConfirmedOnNoData() = assertFalse(ObdParser.isClearConfirmed(ElmReply.NoData))
    @Test fun clear_notConfirmedOnGarbage() = assertFalse(ObdParser.isClearConfirmed(r("41 0C 1A F8")))

    // ---- Freeze Frame ----
    @Test fun freezeFrame_rpm() {
        val x = ObdParser.parseFreezeFrame(r("42 0C 00 1A F8"), ObdPids.RPM, 5L)
        assertEquals(1726.0, x!!.value, 0.001)
    }

    @Test fun freezeFrame_dtc() {
        assertEquals("P0300", ObdParser.parseFreezeFrameDtc(r("42 02 00 03 00")))
    }

    @Test fun freezeFrame_dtcNone() {
        assertNull(ObdParser.parseFreezeFrameDtc(r("42 02 00 00 00")))
    }

    // ---- Protokol ----
    @Test fun protocol_parse() {
        assertEquals(ObdProtocol.CAN_11_500, ObdProtocol.fromAtdpn("A6\r>"))
        assertEquals(ObdProtocol.ISO9141_2, ObdProtocol.fromAtdpn("3"))
        assertTrue(ObdProtocol.fromAtdpn("6")!!.isCan)
        assertFalse(ObdProtocol.fromAtdpn("5")!!.isCan)
        assertNull(ObdProtocol.fromAtdpn("AUTO"))
        assertNull(ObdProtocol.fromAtdpn(""))
    }

    // ---- Buyruqlar ----
    @Test fun commands() {
        assertEquals("010C", Elm327Commands.live(0x0C))
        assertEquals("0120", Elm327Commands.supportedPids(0x20))
        assertEquals("020C00", Elm327Commands.freezeFrame(0x0C))
    }
}
