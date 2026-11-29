// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Michele Salerno e i contributori di EduWISP
package org.eduwisp.studente.ponte

import org.json.JSONArray
import org.json.JSONObject
import java.time.OffsetDateTime
import java.time.format.DateTimeParseException

/**
 * Vista del tablet ricevuta dal DPC (ADR-0023), versione 1 del canale.
 * Contratto: https://github.com/EduWISP/eduwisp-android-dpc/blob/main/docs/developer/README.md
 */
data class Vista(
    /** `ok`, `waiting`, `not_configured` o `retired`. */
    val stato: String,
    val ultimaSincronizzazione: Long?,
    /** Impostazioni sì/no attive sul tablet, per spiegare le regole. */
    val impostazioni: Map<String, Boolean>,
    /** `allowlist`, `blocklist` o `none`. */
    val modalita: String,
    val consentite: List<AppConsentita>,
    val sospese: List<AppSospesa>,
    val richieste: List<Richiesta>,
    /** Solo per gli studenti maggiorenni a cui la scuola chiede la scelta (ADR-0018). */
    val famiglia: SceltaFamiglia?,
) {
    val obbligatorie get() = consentite.filter { it.obbligatoria }
    val sbloccate get() = consentite.filter { it.fino != null }
    /** Altre app consentite, solo quelle installate: l'elenco della scuola può contenerne molte. */
    val altre get() = consentite.filter { !it.obbligatoria && it.fino == null && it.installata }

    companion object {
        const val VERSIONE_CANALE = 1

        fun leggi(json: JSONObject): Vista {
            val versione = json.optInt("bridge_version", 0)
            if (versione != VERSIONE_CANALE) throw IllegalArgumentException("Versione del canale non supportata: $versione")
            val app = json.optJSONObject("apps") ?: JSONObject()
            return Vista(
                stato = json.optString("state", "not_configured"),
                ultimaSincronizzazione = if (json.isNull("last_sync")) null else json.optLong("last_sync"),
                impostazioni = json.optJSONObject("settings")?.let { s ->
                    s.keys().asSequence().mapNotNull { k -> (s.opt(k) as? Boolean)?.let { k to it } }.toMap()
                } ?: emptyMap(),
                modalita = app.optString("mode", "none"),
                consentite = oggetti(app.optJSONArray("allowed")).map {
                    AppConsentita(
                        id = it.getString("id"),
                        nome = it.optString("name").ifBlank { it.getString("id") },
                        obbligatoria = it.optBoolean("required", false),
                        fino = if (it.isNull("until") || !it.has("until")) null else it.optLong("until"),
                        installata = it.optBoolean("installed", false),
                    )
                }.sortedBy { it.nome.lowercase() },
                sospese = oggetti(app.optJSONArray("suspended")).map {
                    AppSospesa(
                        id = it.getString("id"),
                        nome = it.optString("name").ifBlank { it.getString("id") },
                        vietata = it.optBoolean("forbidden", false),
                        stato = it.optString("status").takeIf { s -> s.isNotBlank() && s != "null" },
                        puoChiedere = it.optBoolean("can_ask", false),
                    )
                },
                richieste = oggetti(json.optJSONArray("requests")).map {
                    Richiesta(
                        id = it.getString("id"),
                        nome = it.optString("name").ifBlank { it.getString("id") },
                        stato = it.getString("status"),
                        chiestaIl = data(it.optString("requested_at")),
                        decisaIl = data(it.optString("decided_at")),
                        motivazione = it.optString("reason").takeIf { r -> r.isNotBlank() },
                        famigliaFavorevole = if (it.has("family_support")) it.optBoolean("family_support") else null,
                    )
                }.sortedWith(compareByDescending<Richiesta> { it.decisaIl ?: it.chiestaIl ?: 0L }.thenBy { it.nome.lowercase() }),
                famiglia = json.optJSONObject("family")?.let {
                    SceltaFamiglia(
                        consentito = if (it.isNull("granted")) null else it.optBoolean("granted"),
                        inInvio = it.optBoolean("pending", false),
                    )
                },
            )
        }
    }
}

data class AppConsentita(
    val id: String,
    val nome: String,
    val obbligatoria: Boolean,
    /** Fine dello sblocco temporaneo deciso dal docente, in millisecondi. */
    val fino: Long?,
    val installata: Boolean,
)

data class AppSospesa(
    val id: String,
    val nome: String,
    /** Vietata dalla piattaforma (social, VPN, Tor…): non si può chiedere. */
    val vietata: Boolean,
    val stato: String?,
    val puoChiedere: Boolean,
)

data class Richiesta(
    val id: String,
    val nome: String,
    /** `pending`, `approved`, `rejected`, oppure dal tablet `sending`, `not_personal`, `error`. */
    val stato: String,
    val chiestaIl: Long?,
    val decisaIl: Long?,
    /** Motivazione del docente (ADR-0023). */
    val motivazione: String?,
    /** Se almeno un familiare è favorevole; mai il testo dei pareri. */
    val famigliaFavorevole: Boolean?,
)

data class SceltaFamiglia(val consentito: Boolean?, val inInvio: Boolean)

private fun oggetti(a: JSONArray?): List<JSONObject> =
    if (a == null) emptyList() else (0 until a.length()).mapNotNull { a.optJSONObject(it) }

private fun data(s: String?): Long? = s?.takeIf { it.isNotBlank() }?.let {
    try {
        OffsetDateTime.parse(it).toInstant().toEpochMilli()
    } catch (e: DateTimeParseException) {
        null
    }
}
