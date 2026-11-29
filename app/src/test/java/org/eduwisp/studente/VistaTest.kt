// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Michele Salerno e i contributori di EduWISP
package org.eduwisp.studente

import org.eduwisp.studente.ponte.Vista
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/** La vista prodotta dal DPC 0.6.0 (StudentViewTest nel DPC usa la stessa forma). */
class VistaTest {
    private val json = """
        {"bridge_version":1,"state":"ok","last_sync":1772440000000,
         "settings":{"camera_disabled":false,"screen_capture_disabled":true},
         "apps":{"mode":"allowlist",
           "allowed":[
             {"id":"org.wikipedia","name":"Wikipedia","required":false,"until":1772445600000,"installed":true},
             {"id":"org.example.atlante","name":"Atlante","required":true,"until":null,"installed":false},
             {"id":"org.mozilla.firefox","name":"Firefox","required":false,"until":null,"installed":true}],
           "suspended":[
             {"id":"com.snapchat.android","name":"Snapchat","forbidden":true,"status":null,"can_ask":false},
             {"id":"org.example.scacchi","name":"Scacchi","forbidden":false,"status":"rejected","can_ask":true}]},
         "requests":[
           {"id":"org.example.dizionario","name":"Dizionario","status":"pending",
            "requested_at":"2027-03-01T09:10:00+01:00","family_support":true},
           {"id":"org.example.scacchi","name":"Scacchi","status":"rejected",
            "requested_at":"2027-02-20T10:00:00+01:00","decided_at":"2027-02-21T12:30:00+01:00",
            "reason":"Non serve per le lezioni.","family_support":false},
           {"id":"org.example.giochi","name":"Giochi","status":"not_personal"}],
         "family":{"granted":null,"pending":false}}
    """.trimIndent()

    @Test
    fun appDivisePerSezione() {
        val v = Vista.leggi(JSONObject(json))
        assertEquals(listOf("Wikipedia"), v.sbloccate.map { it.nome })
        assertEquals(listOf("Atlante"), v.obbligatorie.map { it.nome })
        assertEquals(listOf("Firefox"), v.altre.map { it.nome })
        val nonInstallata = JSONObject(json)
        nonInstallata.getJSONObject("apps").getJSONArray("allowed").getJSONObject(2).put("installed", false)
        assertTrue(Vista.leggi(nonInstallata).altre.isEmpty())
        assertFalse(v.obbligatorie.single().installata)
        assertTrue(v.sospese.first { it.id == "com.snapchat.android" }.vietata)
        assertNull(v.sospese.first().stato)
    }

    @Test
    fun richiesteConEsito() {
        val v = Vista.leggi(JSONObject(json))
        val scacchi = v.richieste.first { it.id == "org.example.scacchi" }
        assertEquals("Non serve per le lezioni.", scacchi.motivazione)
        assertEquals(false, scacchi.famigliaFavorevole)
        assertEquals(true, v.richieste.first { it.id == "org.example.dizionario" }.famigliaFavorevole)
        val giochi = v.richieste.first { it.id == "org.example.giochi" }
        assertNull(giochi.famigliaFavorevole)
        assertNull(giochi.chiestaIl)
        // la più recente in alto
        assertEquals("org.example.dizionario", v.richieste.first().id)
    }

    @Test
    fun famigliaEImpostazioni() {
        val v = Vista.leggi(JSONObject(json))
        assertNull(v.famiglia!!.consentito)
        assertEquals(true, v.impostazioni["screen_capture_disabled"])
        val senza = Vista.leggi(JSONObject(json).put("family", JSONObject.NULL))
        assertNull(senza.famiglia)
    }

    @Test
    fun versioneDelCanaleDiversa() {
        assertThrows(IllegalArgumentException::class.java) {
            Vista.leggi(JSONObject(json).put("bridge_version", 2))
        }
    }
}
