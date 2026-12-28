// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Michele Salerno e i contributori di EduWISP
package org.eduwisp.studente.ponte

import android.content.Context
import android.net.Uri
import android.os.Bundle
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Esito della lettura dal DPC. */
sealed interface Lettura {
    data class Pronta(val vista: Vista) : Lettura

    /** Il DPC non c'è, è di una versione diversa o non si fida di questa app (firma diversa). */
    data class NonDisponibile(val motivo: Motivo) : Lettura

    enum class Motivo { DPC_ASSENTE, NON_AUTORIZZATA, VERSIONE }
}

/** Esito dell'SOS: [id] se è partito, [errore] altrimenti. */
data class EsitoSos(val id: String?, val zona: String?, val annullaSecondi: Int, val errore: String?)

data class Docente(val id: Int, val nome: String)

/** Segnalazione da inviare: [tipo] è "bullismo" o "docente", [luogo] "" se non indicato. */
data class Segnalazione(
    val tipo: String,
    val testo: String,
    val luogo: String,
    val daQuando: String,
    val docente: Int?,
    /** «me» o «compagni»: per conto di chi non ha il coraggio di segnalare. */
    val riguarda: String = "me",
)

/** Canale con il DPC sullo stesso tablet (ADR-0023): l'app non ha accesso a Internet. */
class Ponte(private val context: Context) {
    fun leggi(): Lettura = try {
        val json = chiama(VIEW)?.getString(KEY_JSON) ?: return Lettura.NonDisponibile(Lettura.Motivo.DPC_ASSENTE)
        Lettura.Pronta(Vista.leggi(JSONObject(json)))
    } catch (e: SecurityException) {
        Lettura.NonDisponibile(Lettura.Motivo.NON_AUTORIZZATA)
    } catch (e: IllegalArgumentException) {
        // Provider assente (Android) o versione del canale diversa (Vista.leggi).
        Lettura.NonDisponibile(if (e.message?.contains("canale") == true) Lettura.Motivo.VERSIONE else Lettura.Motivo.DPC_ASSENTE)
    } catch (e: JSONException) {
        Lettura.NonDisponibile(Lettura.Motivo.VERSIONE)
    }

    /** Chiede alla scuola un'app sospesa (ADR-0021); [nota] facoltativa. */
    fun chiedi(id: String, nota: String): Boolean =
        esito(chiama(REQUEST, Bundle().apply { putString(KEY_ID, id); putString(KEY_NOTE, nota.trim().take(300)) }))

    /** Da chiamare solo dopo la conferma con il blocco schermo (ADR-0018). */
    fun sceltaFamiglia(consenti: Boolean): Boolean =
        esito(chiama(FAMILY_CHOICE, Bundle().apply { putBoolean(KEY_GRANTED, consenti) }))

    fun sincronizza(): Boolean = esito(chiama(SYNC))

    /** Docenti della classe (ADR-0043); in caso di errore il codice dato dal DPC. */
    fun docenti(): Pair<List<Docente>?, String?> {
        val b = chiama(REPORT_TEACHERS) ?: return null to ERR_DPC
        if (!esito(b)) return null to (b.getString(KEY_ERROR) ?: ERR_DPC)
        return try {
            val a = JSONArray(b.getString(KEY_JSON) ?: "[]")
            (0 until a.length()).map { a.getJSONObject(it).let { d -> Docente(d.getInt("id"), d.getString("name")) } } to null
        } catch (e: JSONException) {
            null to ERR_DPC
        }
    }

    /** SOS (ADR-0045): il DPC ascolta i beacon per pochi secondi e lo manda. */
    fun sos(): EsitoSos {
        val b = chiama(SOS) ?: return EsitoSos(null, null, 0, ERR_DPC)
        if (!esito(b)) return EsitoSos(null, null, 0, b.getString(KEY_ERROR) ?: ERR_DPC)
        return EsitoSos(b.getString(KEY_ID), b.getString(KEY_ZONE), b.getInt(KEY_UNDO, 0), null)
    }

    fun annullaSos(id: String): String? {
        val b = chiama(SOS_CANCEL, Bundle().apply { putString(KEY_ID, id) }) ?: return ERR_DPC
        return if (esito(b)) null else b.getString(KEY_ERROR) ?: ERR_DPC
    }

    /** Invia una segnalazione (ADR-0043): restituisce null se è partita, altrimenti il codice d'errore. */
    fun segnala(s: Segnalazione): String? {
        val b = chiama(
            REPORT,
            Bundle().apply {
                putString(KEY_KIND, s.tipo)
                putString(KEY_TEXT, s.testo.trim().take(4000))
                putString(KEY_PLACE, s.luogo)
                putString(KEY_SINCE, s.daQuando.trim().take(100))
                s.docente?.let { putInt(KEY_TEACHER, it) }
                putString(KEY_ABOUT, s.riguarda)
            },
        ) ?: return ERR_DPC
        return if (esito(b)) null else b.getString(KEY_ERROR) ?: ERR_DPC
    }

    private fun esito(b: Bundle?) = b?.getBoolean(KEY_OK, false) == true

    private fun chiama(metodo: String, extra: Bundle? = null): Bundle? = try {
        context.contentResolver.call(URI, metodo, null, extra)
    } catch (e: SecurityException) {
        if (metodo == VIEW) throw e else null
    } catch (e: IllegalArgumentException) {
        if (metodo == VIEW) throw e else null
    }

    companion object {
        const val AUTORITA = "org.eduwisp.dpc.studente"
        val URI: Uri = Uri.parse("content://$AUTORITA")
        private const val VIEW = "view"
        private const val REQUEST = "request"
        private const val FAMILY_CHOICE = "family_choice"
        private const val SYNC = "sync"
        private const val REPORT_TEACHERS = "report_teachers"
        private const val REPORT = "report"
        private const val SOS = "sos"
        private const val SOS_CANCEL = "sos_cancel"
        private const val KEY_ZONE = "zone"
        private const val KEY_UNDO = "undo_seconds"
        private const val KEY_KIND = "kind"
        private const val KEY_TEXT = "text"
        private const val KEY_PLACE = "place"
        private const val KEY_SINCE = "since"
        private const val KEY_TEACHER = "teacher"
        private const val KEY_ABOUT = "about"
        private const val KEY_ERROR = "error"
        const val ERR_DPC = "dpc"
        private const val KEY_JSON = "json"
        private const val KEY_ID = "id"
        private const val KEY_NOTE = "note"
        private const val KEY_GRANTED = "granted"
        private const val KEY_OK = "ok"
    }
}
