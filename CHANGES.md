# Changelog — eduwisp-app-studente

## Non rilasciato / Unreleased

- Segnalazioni: si sceglie chi riguarda (me, oppure uno o più compagni che non hanno il coraggio di segnalare). Prima dell'invio una conferma spiega che la segnalazione non è anonima, chi la riceve (genitori, coordinatore, dirigente e vicepresidi, referente per il bullismo) e che una segnalazione falsa fatta di proposito incide sul voto di comportamento. / *Reports: who they concern, and a confirmation explaining they are not anonymous.*

## 0.2.0 — 2026-12-28

- SOS (ADR-0045, proposta): in cima alla scheda «Aiuto», si tiene premuto 2 secondi e parte; mostra la zona in cui lo cercano e permette di annullarlo per qualche secondo. Serve il DPC con i metodi `sos` e `sos_cancel`.

- Nuova scheda «Aiuto» (ADR-0043): segnalazione di bullismo e di un docente, con chi la riceve scritto chiaro; «Voglio parlare con qualcuno» con i numeri 19696 e 114, senza avvisare nessuno. Il testo passa dal DPC e non resta sul tablet. Serve il DPC con i metodi `report_teachers` e `report`.

## 0.1.4 — 24 dicembre 2026

- Indirizzo della demo aggiornato: `demo.eduwisp.org` non esiste più, ora `demo-school.eduwisp.org` (scuola) e `demo-family.eduwisp.org` (famiglia). / *Demo address updated: `demo.eduwisp.org` no longer exists.*
- Strumenti di build aggiornati: Gradle 9.9.4, Android Gradle Plugin 9.5.3 (Kotlin integrato), Kotlin 2.4.21 (la più recente supportata da CodeQL), Compose BOM 2026.12.00, compileSdk 37.1 (targetSdk invariato). / *Build tools updated: Gradle 9.9.4, AGP 9.5.3 with built-in Kotlin, Kotlin 2.4.21, Compose BOM 2026.12.00, compileSdk 37.1; targetSdk unchanged.*

- 0.1.3 — Nome corto «Studente» e icona propria. «Regole» mostra anche il blocco degli account. / *0.1.3 — The Rules tab lists the account restriction.*
- 0.1.2 — Dalle prove sul tablet vero: icone della barra in basso (prima erano quadrati pieni) e «Regole» mostra anche il blocco delle modifiche a VPN e DNS privato. / *0.1.2 — Proper bottom bar icons; the Rules tab also lists the VPN and private DNS restrictions.*
- 0.1.1 — La scheda «Richieste» mostra quante richieste sono in attesa; prima versione aggiornata dal DPC con l'APK del server (DPC 0.7.0). / *0.1.1 — Pending requests count on the Requests tab.*
- 0.1.0 — Prototipo (ADR-0023): schede «Le mie app» (sbloccate, installate dalla scuola, consentite; app sospese con «Chiedi alla scuola»), «Richieste» (stato, date, motivazione del docente, parere della famiglia sì/no), «Famiglia» per i maggiorenni con conferma del blocco schermo, «Regole» con cosa la scuola vede e non vede; nessun accesso a Internet, canale con il DPC 0.6.0 protetto dalla firma; italiano e inglese. / *0.1.0 — Prototype.*
