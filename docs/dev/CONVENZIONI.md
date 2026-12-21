# Convenzioni di codice

## Lingua

| Cosa | Lingua |
|---|---|
| Codice: classi, funzioni, variabili, **commenti**, log | Inglese |
| Testi dell'interfaccia | Italiano e inglese, nelle risorse; tradotti anche in altre 10 lingue |
| Documenti di sviluppo (`AGENTS.md`, `docs/`) | Italiano |
| `README.md` | Inglese, con link a `README.it.md` |
| Messaggi di commit | Italiano |

## Testi dell'interfaccia

- **Nessuna stringa visibile all'utente scritta nel codice.** Sempre `stringResource(R.string.…)` / `getString(…)`.
- `res/values/strings.xml` = inglese (lingua di riserva per tutte le altre lingue).
- `res/values-it/strings.xml` = italiano.
- Altre lingue (dal 21/12/2026, per il Play Store): `values-es`, `values-pt` (portoghese del Brasile, vale per tutto il portoghese), `values-fr`, `values-de`, `values-ru`, `values-tr`, `values-ar`, `values-hi`, `values-in` (indonesiano: Android usa ancora il codice vecchio `in`), `values-ur`. Tradotte da Claude, mai rilette da madrelingua. Elenco ripetuto in `res/xml/locales_config.xml` (lingua dell'app dalle impostazioni di Android 13+): tenerli allineati.
- Lessico fisso per lingua: lo sticker è "figurinha" in portoghese, "çıkartma" in turco, "stiker" in indonesiano, "ملصق" in arabo; i nomi dei permessi e delle Impostazioni rapide seguono quelli di Android in quella lingua.
- L'app segue la lingua del telefono. Ogni chiave nuova va scritta in italiano e inglese e tradotta in tutte le altre lingue nello stesso commit. Plurali con le quantità di ogni lingua (russo `one/few/many/other`, arabo `zero/one/two/few/many/other`, indonesiano solo `other`).
- Nomi delle chiavi: `schermata_elemento` in inglese, es. `home_record_button`, `preview_error_sticker_too_heavy`.
- Vale anche per notifiche, riquadro nella tendina, overlay e descrizioni di accessibilità.

## Kotlin

- Stile ufficiale Kotlin, verificato da **ktlint** nella CI (vedi `PROCESSO.md`).
- Un file per classe principale; nome del file = nome della classe.
- Composable: `PascalCase`, parametro `modifier` come primo opzionale; le schermate si chiamano `XxxScreen`, i ViewModel `XxxViewModel`, lo stato `XxxUiState`.
- Niente numeri magici nell'interfaccia: colori, misure e font arrivano dai token (`ui/theme/`).
- Commenti solo dove spiegano il *perché* (vincoli di Android, di WhatsApp, scelte non ovvie).
- Eccezioni: si catturano dove si può fare qualcosa di utile; verso l'utente arrivano come messaggi nel formato di `docs/design/UX.md`, mai come testo dell'eccezione.

## Dipendenze

Si aggiunge una libreria solo se serve davvero e non c'è un'alternativa ragionevole nel framework. Niente NDK. Ogni nuova dipendenza va motivata in `ARCHITETTURA.md`.

## Nomi

Niente nome dell'app nei nomi di classi, componenti o file: prefisso neutro `App` per ciò che è del design system (`AppTheme`, `AppCard`…), nomi descrittivi per il resto (`RecordTileService`). Il nome dell'app compare solo dove serve davvero: identificativo, testi, documenti.
