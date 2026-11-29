# Privacy — eduwisp-app-studente

Documento vivo: va aggiornato a ogni modifica che riguarda dati personali. Informativa per gli studenti: <https://eduwisp.org/docs/sicurezza-privacy/app-studente/>. Decisione: [ADR-0023](https://eduwisp.org/docs/decisioni/0023-app-studente/).

## Dati trattati

| Dato | Da dove | Dove resta | Perché |
|---|---|---|---|
| App consentite, obbligatorie, sbloccate e sospese; impostazioni attive | dal DPC (policy già ricevuta) | solo in memoria, mentre l'app è aperta | mostrarle allo studente |
| Richieste di app: stato, date, motivazione del docente, parere favorevole della famiglia sì/no | dal DPC | solo in memoria | mostrare l'esito |
| Nuova richiesta con motivazione facoltativa (300 caratteri) | scritta dallo studente | passata al DPC, che la invia al server della scuola | ADR-0021 |
| Scelta del maggiorenne sull'accesso dei familiari | scelta dello studente, confermata con il blocco schermo | passata al DPC, che la invia al server | ADR-0018 |

- **Nessun accesso a Internet** (nessun permesso `INTERNET`), nessun dato salvato sul tablet, nessun backup.
- Nessuna statistica, pubblicità o libreria di terzi; niente posizione, fotocamera, microfono, contatti o file.
- Non arrivano mai all'app il testo dei pareri dei familiari né il nome del docente.

Titolare del trattamento è la scuola; base giuridica, informativa completa e DPIA sono in carico alla scuola ([ADR-0008](https://eduwisp.org/docs/decisioni/0008-conformita-normativa/)).

---

🇬🇧 *The app has no Internet permission and stores nothing: it shows, in memory only, what the DPC already received (apps, settings, request outcomes with the teacher's reason and whether the family agrees, never the family's texts). New requests and the adult student's choice are handed to the DPC, which sends them to the school server. No analytics, ads or third-party libraries.*
