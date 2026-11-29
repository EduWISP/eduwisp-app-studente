# App studente — documentazione per sviluppatori

🇬🇧 *English summary at the end.*

## Struttura

| Percorso | Contenuto |
|---|---|
| `ponte/Vista.kt` | Lettura della vista JSON del DPC (canale versione 1), senza dipendenze Android: si prova sulla JVM |
| `ponte/Ponte.kt` | Chiamate al DPC con `ContentResolver.call`: `view`, `request`, `family_choice`, `sync` |
| `MainActivity.kt` | Rilegge la vista quando il DPC avvisa (`ContentObserver`), conferma del blocco schermo per la scelta del maggiorenne |
| `ui/App.kt` | Interfaccia Compose: Le mie app, Richieste, Famiglia, Regole |

Contratto del canale: [documentazione del DPC](https://github.com/EduWISP/eduwisp-android-dpc/blob/main/docs/developer/README.md#canale-per-lapp-dello-studente). Se il DPC manca, non si fida della firma o ha un'altra versione del canale, l'app lo spiega e non mostra altro.

## Firma

Il permesso del canale è di livello `signature`: **DPC e app studente vanno firmati con la stessa chiave**. Le build di debug usano entrambe la chiave di debug del PC, quindi si provano insieme senza altro. Per il rilascio la chiave è quella del DPC, conservata nel vault del progetto.

## Prova sull'emulatore

```sh
emulator -avd eduwisp-aosp-35 -wipe-data -no-snapshot &
adb install -t ../eduwisp-android-dpc/app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell dpm set-device-owner org.eduwisp.dpc/.EduWispAdminReceiver
# poi registrare il DPC sul server come in eduwisp-android-dpc/docs/developer
# e affidare il tablet a uno studente (fittizio) dall'admin del server
```

Se la policy vieta gli screenshot (`screen_capture_disabled`), `adb exec-out screencap` restituisce un'immagine nera: per leggere lo schermo usare `adb shell uiautomator dump`.

---

🇬🇧 *Layout: `ponte/` (pure-Kotlin parsing of the DPC's view, `ContentResolver.call` client), `MainActivity` (reloads on `ContentObserver`, screen-lock confirmation), `ui/` (Compose tabs). The bridge permission is signature-level: sign the DPC and this app with the same key (debug builds share the debug key). Screenshots are black when the policy disables screen capture; use `uiautomator dump`.*
