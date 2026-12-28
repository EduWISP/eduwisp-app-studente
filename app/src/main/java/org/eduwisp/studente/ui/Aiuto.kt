// SPDX-License-Identifier: AGPL-3.0-or-later
// Copyright (C) 2026 Michele Salerno e i contributori di EduWISP
package org.eduwisp.studente.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.eduwisp.studente.R
import org.eduwisp.studente.ponte.Docente
import org.eduwisp.studente.ponte.Segnalazione

/** Scheda «Aiuto» (ADR-0043): segnalazioni e numeri a cui chiedere aiuto. */
internal fun LazyListScope.aiuto(azioni: Azioni) {
    item {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.aiuto_pericolo_titolo), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.aiuto_pericolo_testo))
            }
        }
    }
    item { PulsanteSegnalazione("bullismo", R.string.aiuto_bullismo, R.string.aiuto_bullismo_chi, azioni) }
    item { PulsanteSegnalazione("docente", R.string.aiuto_docente, R.string.aiuto_docente_chi, azioni) }
    item {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.aiuto_parlare_titolo), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.aiuto_parlare_testo))
                Text(stringResource(R.string.aiuto_parlare_nessuno), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun PulsanteSegnalazione(tipo: String, @StringRes titolo: Int, @StringRes chi: Int, azioni: Azioni) {
    var aperto by rememberSaveable { mutableStateOf(false) }
    var inviata by rememberSaveable { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(titolo), fontWeight = FontWeight.Bold)
            Text(stringResource(chi), style = MaterialTheme.typography.bodySmall)
            if (inviata) Text(stringResource(R.string.segnalazione_inviata))
            Button(onClick = { aperto = true }) { Text(stringResource(R.string.segnala)) }
        }
    }
    if (aperto) {
        DialogoSegnalazione(tipo, titolo, azioni, onChiudi = { aperto = false }, onInviata = { aperto = false; inviata = true })
    }
}

@Composable
private fun DialogoSegnalazione(
    tipo: String,
    @StringRes titolo: Int,
    azioni: Azioni,
    onChiudi: () -> Unit,
    onInviata: () -> Unit,
) {
    var testo by rememberSaveable { mutableStateOf("") }
    var luogo by rememberSaveable { mutableStateOf("") }
    var daQuando by rememberSaveable { mutableStateOf("") }
    var docente by rememberSaveable { mutableStateOf<Int?>(null) }
    var docenti by remember { mutableStateOf<List<Docente>?>(null) }
    var errore by rememberSaveable { mutableStateOf<String?>(null) }
    var inCorso by rememberSaveable { mutableStateOf(false) }
    if (tipo == "docente") {
        LaunchedEffect(Unit) { azioni.docenti { elenco, e -> docenti = elenco; if (e != null) errore = e } }
    }
    val pronta = testo.isNotBlank() && (tipo != "docente" || docente != null) && !inCorso
    AlertDialog(
        onDismissRequest = { if (!inCorso) onChiudi() },
        title = { Text(stringResource(titolo)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (tipo == "docente") {
                    Text(stringResource(R.string.segnala_quale_docente))
                    docenti?.forEach { d ->
                        Row(
                            Modifier.fillMaxWidth().selectable(selected = docente == d.id, onClick = { docente = d.id }),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = docente == d.id, onClick = { docente = d.id })
                            Text(d.nome)
                        }
                    }
                    if (docenti == null && errore == null) Text(stringResource(R.string.segnala_carico_docenti))
                } else {
                    Text(stringResource(R.string.segnala_dove))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "scuola" to R.string.luogo_scuola,
                            "online" to R.string.luogo_online,
                            "fuori" to R.string.luogo_fuori,
                        ).forEach { (k, s) ->
                            FilterChip(selected = luogo == k, onClick = { luogo = if (luogo == k) "" else k }, label = { Text(stringResource(s)) })
                        }
                    }
                    OutlinedTextField(
                        value = daQuando,
                        onValueChange = { daQuando = it.take(100) },
                        label = { Text(stringResource(R.string.segnala_da_quando)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(
                    value = testo,
                    onValueChange = { testo = it.take(4000) },
                    label = { Text(stringResource(R.string.segnala_cosa)) },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.segnala_privacy), style = MaterialTheme.typography.bodySmall)
                errore?.let { Text(stringResource(testoErrore(it)), color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                enabled = pronta,
                onClick = {
                    inCorso = true
                    errore = null
                    azioni.segnala(Segnalazione(tipo, testo, luogo, daQuando, docente)) { e ->
                        inCorso = false
                        if (e == null) onInviata() else errore = e
                    }
                },
            ) { Text(stringResource(if (inCorso) R.string.invio_in_corso else R.string.invia)) }
        },
        dismissButton = { OutlinedButton(onClick = onChiudi, enabled = !inCorso) { Text(stringResource(R.string.annulla)) } },
    )
}

@StringRes
internal fun testoErrore(codice: String) = when (codice) {
    "offline" -> R.string.errore_offline
    "not_personal_device" -> R.string.errore_tablet_condiviso
    "not_ready" -> R.string.errore_non_pronto
    else -> R.string.errore_generico
}
