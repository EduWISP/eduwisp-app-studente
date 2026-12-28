// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Michele Salerno e i contributori di EduWISP
package org.eduwisp.studente

import android.app.KeyguardManager
import android.database.ContentObserver
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import org.eduwisp.studente.ponte.Lettura
import org.eduwisp.studente.ponte.Ponte
import org.eduwisp.studente.ui.Azioni
import org.eduwisp.studente.ui.StudenteApp
import java.util.concurrent.Executors

/** Schermata unica dell'app dello studente (ADR-0023). */
class MainActivity : ComponentActivity() {
    private val ponte by lazy { Ponte(this) }
    private val lettura = mutableStateOf<Lettura?>(null)
    private val avviso = mutableStateOf<Int?>(null)
    private val lavoro = Executors.newSingleThreadExecutor()
    private val principale = Handler(Looper.getMainLooper())

    /** Il DPC avvisa quando cambiano policy, stato o richieste. */
    private val osservatore = object : ContentObserver(principale) {
        override fun onChange(selfChange: Boolean) = ricarica()
    }

    /** Scelta del maggiorenne in attesa della conferma con il blocco schermo (ADR-0018). */
    private var sceltaInCorso: Boolean? = null

    private val conferma = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val scelta = sceltaInCorso
        sceltaInCorso = null
        if (r.resultCode == RESULT_OK && scelta != null) {
            esegui { ponte.sceltaFamiglia(scelta) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedInstanceState?.let { if (it.containsKey(KEY_SCELTA)) sceltaInCorso = it.getBoolean(KEY_SCELTA) }
        val azioni = Azioni(
            aggiorna = {
                esegui { ponte.sincronizza() }
                avviso.value = R.string.aggiornamento_chiesto
            },
            chiedi = { id, nota ->
                esegui {
                    val ok = ponte.chiedi(id, nota)
                    principale.post { avviso.value = if (ok) R.string.richiesta_inviata else R.string.richiesta_non_inviata }
                }
            },
            sceglieFamiglia = ::chiediConferma,
            apri = { id -> packageManager.getLaunchIntentForPackage(id)?.let(::startActivity) },
            chiudiAvviso = { avviso.value = null },
            docenti = { fatto ->
                lavoro.execute {
                    val (elenco, errore) = ponte.docenti()
                    principale.post { fatto(elenco, errore) }
                }
            },
            sos = { fatto ->
                lavoro.execute {
                    val e = ponte.sos()
                    principale.post { fatto(e) }
                }
            },
            annullaSos = { id, fatto ->
                lavoro.execute {
                    val e = ponte.annullaSos(id)
                    principale.post { fatto(e) }
                }
            },
            segnala = { s, fatto ->
                lavoro.execute {
                    val errore = ponte.segnala(s)
                    principale.post { fatto(errore) }
                }
            },
        )
        setContent { StudenteApp(lettura.value, avviso.value, azioni) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        sceltaInCorso?.let { outState.putBoolean(KEY_SCELTA, it) }
    }

    override fun onStart() {
        super.onStart()
        try {
            contentResolver.registerContentObserver(Ponte.URI, true, osservatore)
        } catch (e: SecurityException) {
            // Senza DPC o senza permesso: la schermata lo spiega.
        }
        ricarica()
    }

    override fun onStop() {
        contentResolver.unregisterContentObserver(osservatore)
        super.onStop()
    }

    override fun onDestroy() {
        lavoro.shutdown()
        super.onDestroy()
    }

    private fun ricarica() = esegui {}

    /** Esegue [azione] fuori dal thread principale, poi rilegge la vista dal DPC. */
    private fun esegui(azione: () -> Unit) {
        if (lavoro.isShutdown) return
        lavoro.execute {
            azione()
            val nuova = ponte.leggi()
            principale.post { lettura.value = nuova }
        }
    }

    @Suppress("DEPRECATION") // createConfirmDeviceCredentialIntent: semplice e disponibile da API 21
    private fun chiediConferma(consenti: Boolean) {
        val keyguard = getSystemService(KeyguardManager::class.java)
        if (!keyguard.isDeviceSecure) {
            avviso.value = R.string.famiglia_serve_blocco
            return
        }
        val intent = keyguard.createConfirmDeviceCredentialIntent(
            getString(R.string.famiglia_conferma_titolo),
            getString(if (consenti) R.string.famiglia_conferma_si else R.string.famiglia_conferma_no),
        ) ?: return
        sceltaInCorso = consenti
        conferma.launch(intent)
    }

    private companion object {
        const val KEY_SCELTA = "scelta_famiglia"
    }
}
