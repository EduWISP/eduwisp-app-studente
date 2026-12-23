<p align="center"><img src="https://raw.githubusercontent.com/EduWISP/.github/main/branding/eduwisp-mark.svg" alt="EduWISP" height="72"></p>

# eduwisp-app-studente

**App per lo studente** · *Student app*

App Android per lo studente, **solo sul tablet della scuola** ([ADR-0023](https://eduwisp.org/docs/decisioni/0023-app-studente/)). Nessun account, nessuna password e **nessun accesso a Internet**: l'app parla solo con il [DPC](https://github.com/EduWISP/eduwisp-android-dpc) sullo stesso tablet, attraverso un canale riservato alle app firmate con la stessa chiave.

| Scheda | Cosa vede e fa lo studente |
|---|---|
| Le mie app | app sbloccate ora dal docente (con l'orario di fine), app installate dalla scuola, app consentite installate; app sospese con **«Chiedi alla scuola»** e motivazione facoltativa ([ADR-0021](https://eduwisp.org/docs/decisioni/0021-richieste-di-app/)); le app vietate senza pulsante |
| Richieste | stato e date, **motivazione del docente**, se la famiglia è favorevole (sì/no, mai il testo dei pareri) |
| Famiglia | solo dai 18 anni: la scelta sull'accesso dei familiari, confermata con il blocco schermo ([ADR-0018](https://eduwisp.org/docs/decisioni/0018-interfaccia-per-ruoli/)) |
| Regole | cosa la scuola vede e non vede, impostazioni attive, informativa |

> 🧪 **Stato: prototipo v0.** Provata sull'emulatore Android 15 con il DPC 0.6.0 registrato sulla [demo](https://demo-school.eduwisp.org) (solo dati fittizi).

🇬🇧 *Android app for students, on the school tablet only (ADR-0023): no account, no password and no Internet access; it talks only to the EduWISP DPC on the same tablet through a signature-protected local channel. Tabs: my apps (unlocked, required, allowed; ask the school for suspended apps), requests (status, teacher's reason, whether the family agrees), family (adult students' choice, confirmed with the screen lock), rules (what the school sees and does not see). **Status: prototype v0.***

## Scelte / Design choices

- Kotlin e Jetpack Compose; **nessun servizio Google** ([ADR-0009](https://eduwisp.org/docs/decisioni/0009-solo-software-libero/)).
- **Niente permesso `INTERNET`**: i dati li ha già il DPC; l'app non salva niente di suo.
- Canale con il DPC: `ContentResolver.call` sull'autorità `org.eduwisp.dpc.studente`, permesso `org.eduwisp.permission.STUDENT_BRIDGE` di livello `signature` ([contratto](https://github.com/EduWISP/eduwisp-android-dpc/blob/main/docs/developer/README.md#canale-per-lapp-dello-studente)). **L'app va firmata con la stessa chiave del DPC**; il DPC non la sospende mai, ma solo se la firma coincide.
- Non è su Google Play: la distribuisce il server della scuola e la installa il DPC.

## Compilare / Build

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Prova sull'emulatore: [`docs/developer/`](docs/developer/).

## Privacy

[PRIVACY.md](PRIVACY.md) e l'[informativa per gli studenti](https://eduwisp.org/docs/sicurezza-privacy/app-studente/). Il rispetto della normativa su privacy e minori è un vincolo bloccante ([ADR-0008](https://eduwisp.org/docs/decisioni/0008-conformita-normativa/)).

## Licenza / License

**AGPL-3.0-or-later**, con termini aggiuntivi di attribuzione e tutela del nome (sezione 7): vedi [LICENSE](LICENSE) e [NOTICE.md](NOTICE.md). Chi usa o modifica EduWISP deve sempre indicare «Basato su EduWISP» e non può usare il nome e il logo per versioni modificate.

*AGPL-3.0-or-later with additional attribution and trademark terms (section 7): see LICENSE and NOTICE.md.*

I contributi richiedono il [DCO](https://github.com/EduWISP/.github/blob/main/CONTRIBUTING.md#dco) (`git commit -s`).
