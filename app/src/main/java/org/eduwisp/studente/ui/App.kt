// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Michele Salerno e i contributori di EduWISP
package org.eduwisp.studente.ui

import android.content.Intent
import android.net.Uri
import android.text.format.DateFormat
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.eduwisp.studente.BuildConfig
import org.eduwisp.studente.R
import org.eduwisp.studente.ponte.AppConsentita
import org.eduwisp.studente.ponte.AppSospesa
import org.eduwisp.studente.ponte.Docente
import org.eduwisp.studente.ponte.EsitoSos
import org.eduwisp.studente.ponte.Lettura
import org.eduwisp.studente.ponte.Richiesta
import org.eduwisp.studente.ponte.Segnalazione
import org.eduwisp.studente.ponte.Vista
import java.util.Date

/** Azioni della schermata, eseguite da MainActivity. */
class Azioni(
    val aggiorna: () -> Unit,
    val chiedi: (id: String, nota: String) -> Unit,
    val sceglieFamiglia: (consenti: Boolean) -> Unit,
    val apri: (id: String) -> Unit,
    val chiudiAvviso: () -> Unit,
    val docenti: (fatto: (List<Docente>?, String?) -> Unit) -> Unit = { it(null, null) },
    val segnala: (Segnalazione, fatto: (String?) -> Unit) -> Unit = { _, fatto -> fatto(null) },
    val sos: (fatto: (EsitoSos) -> Unit) -> Unit = { it(EsitoSos(null, null, 0, "dpc")) },
    val annullaSos: (id: String, fatto: (String?) -> Unit) -> Unit = { _, fatto -> fatto(null) },
)

private enum class Scheda(@StringRes val titolo: Int, @DrawableRes val icona: Int) {
    APP(R.string.tab_app, R.drawable.ic_app),
    RICHIESTE(R.string.tab_richieste, R.drawable.ic_richieste),
    FAMIGLIA(R.string.tab_famiglia, R.drawable.ic_famiglia),
    REGOLE(R.string.tab_regole, R.drawable.ic_regole),
    AIUTO(R.string.tab_aiuto, R.drawable.ic_aiuto),
}

private val colori = lightColorScheme(
    primary = Color(0xFF1E3A8A),
    secondary = Color(0xFF14B8A6),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudenteApp(lettura: Lettura?, @StringRes avviso: Int?, azioni: Azioni) {
    MaterialTheme(colorScheme = colori) {
        val vista = (lettura as? Lettura.Pronta)?.vista
        val schede = Scheda.entries.filter { it != Scheda.FAMIGLIA || vista?.famiglia != null }
        var scelta by rememberSaveable { mutableStateOf(Scheda.APP) }
        if (scelta !in schede) scelta = Scheda.APP
        val snackbar = remember { SnackbarHostState() }
        val testoAvviso = avviso?.let { stringResource(it) }
        LaunchedEffect(testoAvviso) {
            if (testoAvviso != null) {
                snackbar.showSnackbar(testoAvviso)
                azioni.chiudiAvviso()
            }
        }
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    actions = { if (vista != null) TextButton(onClick = azioni.aggiorna) { Text(stringResource(R.string.aggiorna)) } },
                )
            },
            bottomBar = {
                if (vista != null) {
                    NavigationBar {
                        schede.forEach { s ->
                            NavigationBarItem(
                                selected = s == scelta,
                                onClick = { scelta = s },
                                icon = { Icon(painterResource(s.icona), contentDescription = null) },
                                label = {
                                    val inAttesa = vista.richieste.count { it.stato in setOf("pending", "sending") }
                                    Text(
                                        if (s == Scheda.RICHIESTE && inAttesa > 0) {
                                            stringResource(R.string.tab_richieste_in_attesa, inAttesa)
                                        } else {
                                            stringResource(s.titolo)
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbar) },
        ) { margini ->
            val modificatore = Modifier.padding(margini).fillMaxSize()
            when {
                lettura == null -> Column(modificatore) {}
                lettura is Lettura.NonDisponibile -> Messaggio(modificatore, messaggioNonDisponibile(lettura.motivo))
                vista != null -> LazyColumn(
                    modificatore.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { StatoTablet(vista) }
                    when (scelta) {
                        Scheda.APP -> mieApp(vista, azioni)
                        Scheda.RICHIESTE -> richieste(vista)
                        Scheda.FAMIGLIA -> famiglia(vista, azioni)
                        Scheda.REGOLE -> regole(vista)
                        Scheda.AIUTO -> aiuto(azioni)
                    }
                    item { Column(Modifier.padding(bottom = 16.dp)) {} }
                }
            }
        }
    }
}

@StringRes
private fun messaggioNonDisponibile(m: Lettura.Motivo) = when (m) {
    Lettura.Motivo.DPC_ASSENTE -> R.string.dpc_assente
    Lettura.Motivo.NON_AUTORIZZATA -> R.string.non_autorizzata
    Lettura.Motivo.VERSIONE -> R.string.versione_diversa
}

@Composable
private fun Messaggio(modifier: Modifier, @StringRes testo: Int) {
    Column(modifier.padding(24.dp)) { Text(stringResource(testo)) }
}

@Composable
private fun StatoTablet(vista: Vista) {
    val context = LocalContext.current
    val testo = when (vista.stato) {
        "not_configured" -> stringResource(R.string.stato_not_configured)
        "waiting" -> stringResource(R.string.stato_waiting)
        "retired" -> stringResource(R.string.stato_retired)
        else -> vista.ultimaSincronizzazione?.let {
            stringResource(R.string.ultimo_aggiornamento, quando(context, it))
        } ?: stringResource(R.string.mai_aggiornato)
    }
    Text(testo, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
}

private fun quando(context: android.content.Context, millis: Long): String =
    DateFormat.getDateFormat(context).format(Date(millis)) + " " + DateFormat.getTimeFormat(context).format(Date(millis))

private fun ora(context: android.content.Context, millis: Long): String = DateFormat.getTimeFormat(context).format(Date(millis))

@Composable
private fun Titolo(@StringRes testo: Int) {
    Text(stringResource(testo), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
}

private fun LazyListScope.mieApp(vista: Vista, azioni: Azioni) {
    if (vista.sbloccate.isNotEmpty()) {
        item { Titolo(R.string.sez_sbloccate) }
        items(vista.sbloccate, key = { "s-" + it.id }) { RigaApp(it, azioni) }
    }
    item { Titolo(R.string.sez_obbligatorie) }
    if (vista.obbligatorie.isEmpty()) item { Text(stringResource(R.string.nessuna_app)) }
    items(vista.obbligatorie, key = { "o-" + it.id }) { RigaApp(it, azioni) }
    item { Titolo(R.string.sez_consentite) }
    if (vista.modalita != "allowlist") {
        item { Text(stringResource(R.string.senza_elenco)) }
    } else {
        if (vista.altre.isEmpty()) item { Text(stringResource(R.string.nessuna_app)) }
        items(vista.altre, key = { "c-" + it.id }) { RigaApp(it, azioni) }
    }
    if (vista.sospese.isNotEmpty()) {
        item { Titolo(R.string.sez_sospese) }
        items(vista.sospese, key = { "x-" + it.id }) { RigaSospesa(it, azioni) }
    }
}

@Composable
private fun RigaApp(app: AppConsentita, azioni: Azioni) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(app.nome)
            val dettagli = listOfNotNull(
                app.fino?.let { stringResource(R.string.sbloccata_fino, ora(context, it)) },
                if (!app.installata && app.obbligatoria) stringResource(R.string.in_installazione) else null,
            )
            if (dettagli.isNotEmpty()) Text(dettagli.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
        }
        if (app.installata) TextButton(onClick = { azioni.apri(app.id) }) { Text(stringResource(R.string.apri)) }
    }
}

@Composable
private fun RigaSospesa(app: AppSospesa, azioni: Azioni) {
    var dialogo by rememberSaveable { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(app.nome, fontWeight = FontWeight.SemiBold)
            when {
                app.vietata -> Text(stringResource(R.string.vietata), style = MaterialTheme.typography.bodySmall)
                app.stato != null -> Text(stringResource(testoStato(app.stato)), style = MaterialTheme.typography.bodySmall)
            }
            if (app.puoChiedere) {
                OutlinedButton(onClick = { dialogo = true }) {
                    Text(stringResource(if (app.stato == null) R.string.chiedi else R.string.chiedi_ancora))
                }
            }
        }
    }
    if (dialogo) DialogoRichiesta(app, onChiudi = { dialogo = false }, onInvia = { nota -> dialogo = false; azioni.chiedi(app.id, nota) })
}

@Composable
private fun DialogoRichiesta(app: AppSospesa, onChiudi: () -> Unit, onInvia: (String) -> Unit) {
    var nota by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text(stringResource(R.string.chiedi_titolo, app.nome)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.chiedi_spiegazione), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it.take(300) },
                    label = { Text(stringResource(R.string.chiedi_nota)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = { Button(onClick = { onInvia(nota) }) { Text(stringResource(R.string.invia)) } },
        dismissButton = { TextButton(onClick = onChiudi) { Text(stringResource(R.string.annulla)) } },
    )
}

@StringRes
private fun testoStato(stato: String) = when (stato) {
    "pending" -> R.string.stato_pending
    "approved" -> R.string.stato_approved
    "rejected" -> R.string.stato_rejected
    "sending" -> R.string.stato_sending
    "not_personal" -> R.string.stato_not_personal
    else -> R.string.stato_error
}

private fun LazyListScope.richieste(vista: Vista) {
    if (vista.richieste.isEmpty()) {
        item { Text(stringResource(R.string.nessuna_richiesta), modifier = Modifier.padding(top = 12.dp)) }
        return
    }
    items(vista.richieste, key = { "r-" + it.id }) { SchedaRichiesta(it) }
}

@Composable
private fun SchedaRichiesta(r: Richiesta) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(r.nome, fontWeight = FontWeight.SemiBold)
            Text(stringResource(testoStato(r.stato)), color = MaterialTheme.colorScheme.primary)
            r.chiestaIl?.let { Text(stringResource(R.string.chiesta_il, quando(context, it)), style = MaterialTheme.typography.bodySmall) }
            r.decisaIl?.let { Text(stringResource(R.string.decisa_il, quando(context, it)), style = MaterialTheme.typography.bodySmall) }
            r.motivazione?.let { Text(stringResource(R.string.motivazione_docente, it)) }
            r.famigliaFavorevole?.let {
                Text(
                    stringResource(if (it) R.string.famiglia_favorevole else R.string.famiglia_nessun_parere),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

private fun LazyListScope.famiglia(vista: Vista, azioni: Azioni) {
    val f = vista.famiglia ?: return
    item { Titolo(R.string.famiglia_titolo) }
    item { Text(stringResource(R.string.famiglia_spiegazione)) }
    item {
        Text(
            stringResource(
                when {
                    f.inInvio -> R.string.famiglia_in_invio
                    f.consentito == true -> R.string.famiglia_si
                    f.consentito == false -> R.string.famiglia_no
                    else -> R.string.famiglia_nessuna
                },
            ),
            fontWeight = FontWeight.SemiBold,
        )
    }
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { azioni.sceglieFamiglia(true) }, enabled = f.consentito != true) {
                Text(stringResource(R.string.famiglia_consenti))
            }
            OutlinedButton(onClick = { azioni.sceglieFamiglia(false) }, enabled = f.consentito != false) {
                Text(stringResource(R.string.famiglia_nega))
            }
        }
    }
}

private val regoleNote = mapOf(
    "camera_disabled" to R.string.regola_camera_disabled,
    "screen_capture_disabled" to R.string.regola_screen_capture_disabled,
    "vpn_config_disabled" to R.string.regola_vpn_config_disabled,
    "private_dns_config_disabled" to R.string.regola_private_dns_config_disabled,
    "accounts_config_disabled" to R.string.regola_accounts_config_disabled,
)

private fun LazyListScope.regole(vista: Vista) {
    item { Titolo(R.string.regole_titolo) }
    item { Text(stringResource(R.string.regole_gestito)) }
    item { Text(stringResource(R.string.regole_cosa_vede)) }
    item { Text(stringResource(R.string.regole_cosa_non_vede)) }
    item { Titolo(R.string.regole_attive) }
    val attive = regoleNote.filterKeys { vista.impostazioni[it] == true }.values.toList()
    if (attive.isEmpty()) item { Text(stringResource(R.string.regola_nessuna)) }
    items(attive) { Text("• " + stringResource(it)) }
    item { Text(stringResource(R.string.regole_diritti), modifier = Modifier.padding(top = 12.dp)) }
    item { Informativa() }
    item { Text(stringResource(R.string.basato_su, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodySmall) }
}

@Composable
private fun Informativa() {
    val context = LocalContext.current
    val url = stringResource(R.string.informativa_url)
    TextButton(onClick = {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: android.content.ActivityNotFoundException) {
            // Nessun browser consentito sul tablet: il testo essenziale è già qui sopra.
        }
    }) { Text(stringResource(R.string.informativa)) }
}
