# Pubblicazione su Google Play

Tutto quello che serve per portare OpenSticker sul Play Store: decisioni prese, lavori al codice, materiale della scheda, risposte ai moduli della console, test chiuso e giorno del lancio.

Requisiti di Google controllati il 21/12/2026. Cambiano spesso: ricontrollarli prima di ogni passo.

## Decisioni (21/12/2026)

- **Solo Play Store dopo il lancio.** Fino al lancio resta tutto com'è (Release GitHub e avviso di versione nuova). Il giorno del lancio spariscono il download dell'APK da GitHub e l'avviso (vedi [Giorno del lancio](#giorno-del-lancio)). Il codice resta pubblico.
- **Tutto il mondo**, non solo l'Italia.
- **Quante più lingue possibile**: le 12 elencate sotto, confermate.
- **Tour completo ed esaustivo** prima del lancio.
- **Sentry solo fino al lancio.** Resta nella versione GitHub finché l'app non è pubblicata; la versione Play non lo ha mai, così l'app su Play non usa internet e non raccoglie dati. Al lancio sparisce del tutto.
- **Account personale** Google Play, ancora da aprire.
- **12 tester**: Manfredi li trova.
- **Gratis per sempre**, senza pubblicità né acquisti: su Play si dichiara non commerciante (21/12/2026).
- **Codice: tutti i diritti riservati** (`LICENSE`), pubblico solo da leggere (21/12/2026).
- **Email di contatto**: manfredi.apps@gmail.com, comune a tutte le app di Manfredi (21/12/2026). È nei documenti legali e va nella scheda dello store.

## 1. Account sviluppatore

- Si apre da <https://play.google.com/console/signup>, tipo **personale**. 25 $ una volta sola, verifica dell'identità con un documento, telefono Android per la verifica del dispositivo.
- L'email di contatto è pubblica sulla scheda dello store: conviene un indirizzo dedicato all'app.
- Per gli account personali nuovi la produzione si sblocca solo dopo il [test chiuso](#4-test-chiuso): 12 tester per 14 giorni di fila.

## 2. Lavori al codice prima del test chiuso

| Lavoro | Perché | Note |
|---|---|---|
| `targetSdk` e `compileSdk` 36 (Android 16) | Obbligatorio per app nuove e aggiornamenti dal 31/8/2026 | Su schermi grandi (tablet, pieghevoli aperti) Android 16 ignora il blocco in verticale: l'overlay assume il verticale, va almeno controllato che non si rompa. Edge-to-edge già attivo in tutte le activity. |
| Action produce anche `.aab` (`bundleRelease`) | Play accetta solo App Bundle | L'APK per GitHub resta fino al lancio. |
| Versione per Play senza avviso di versione nuova e senza Sentry | Le norme Play vietano di proporre aggiornamenti fuori dallo store, anche nel test chiuso; senza Sentry il modulo sui dati dice "nessun dato raccolto" | Due varianti di build (`github` e `play`): solo `github` chiede a GitHub l'ultima Release e ha "Invia segnalazione". La variante `play` non ha il permesso `INTERNET`. Al lancio resta solo `play`. |
| R8 e riduzione delle risorse | APK oggi ~20 MB | Servono regole `proguard` per il `ContentProvider` e le classi chiamate per nome. Da provare a fondo sul telefono. |
| Versione `1.0.<run>` | Lancio | `versionCode` resta il numero della run (cresce sempre, come vuole Play). |
| Traduzioni | Pubblico mondiale | Vedi [Lingue](#lingue). |
| Destra-sinistra (arabo, urdu) | Lingue proposte | Fatto il 21/12/2026 (mockup confermati): `android:supportsRtl="true"`, regole in `docs/design/UX.md`. Da provare sul telefono in arabo. |
| Tour rivisto | Richiesta di Manfredi | Fatto il 21/12/2026 (mockup confermati): otto passi, nuovi "Aggiungi a WhatsApp" e "Se qualcosa non va". Da provare sul telefono. |

### Firma

Play usa **Play App Signing**: Google tiene la chiave con cui firma l'app per gli utenti, noi carichiamo con una chiave di upload.

Scelta consigliata: alla creazione dell'app, in "Firma dell'app", **caricare la chiave attuale** (`firma/clipsticker-release.jks`) come chiave di firma dell'app, invece di farla generare a Google. Così l'app installata oggi da GitHub e quella di Play hanno la stessa firma: Play può aggiornare la versione GitHub senza disinstallarla, e sticker e registrazioni restano. Come chiave di upload se ne crea una nuova, da tenere in `firma/` e nei secret del repo.

Se invece la chiave la genera Google, chi ha la versione GitHub deve disinstallarla (perdendo sticker e registrazioni) e reinstallare da Play.

### Lingue

Oggi: italiano e inglese (~290 testi in `strings.xml`). Chi ha il telefono in un'altra lingua vede l'inglese.

Confermate il 21/12/2026, coprono gran parte degli utenti di WhatsApp: inglese, italiano, spagnolo, portoghese (Brasile), francese, tedesco, russo, turco, arabo, hindi, indonesiano, urdu.

- Traduzioni fatte da Claude, non rilette da madrelingua: annotarlo in `STATO.md`.
- Stesse lingue per i testi della scheda dello store.
- Aggiungere `android:localeConfig` così l'utente può scegliere la lingua dell'app dalle impostazioni di Android (13+).

## 3. Scheda dello store

### Testi (per ogni lingua)

| Campo | Limite |
|---|---|
| Nome | 30 caratteri |
| Descrizione breve | 80 caratteri |
| Descrizione completa | 4000 caratteri |

Regole sul marchio WhatsApp (norme Play su impersonificazione e proprietà intellettuale):

- **"WhatsApp" non va nel nome, né nell'icona, né nella grafica.** Niente logo o colori di WhatsApp.
- Nella descrizione si può dire che funziona con WhatsApp, solo per indicare la compatibilità.
- In fondo alla descrizione: "OpenSticker non è affiliato a WhatsApp né a Meta."

### Grafica

| Elemento | Formato |
|---|---|
| Icona | 512×512 PNG, fino a 1 MB |
| Immagine in evidenza | 1024×500 JPG o PNG, obbligatoria |
| Screenshot telefono | da 2 a 8, lato tra 320 e 3840 px, proporzione fino a 2:1 |

Mockup sulla tela prima di produrli. Negli screenshot niente contenuti di altri (post Instagram, sticker altrui, nomi di persone reali): usare immagini fatte apposta.

### Documenti legali

Bozze scritte da Claude il 21/12/2026, **non riviste da un avvocato**. Tutte nella radice del repo, si aprono dalle Impostazioni dell'app (riga Privacy, Termini d'uso, Licenze; pagina italiana se il telefono è in italiano, altrimenti inglese).

| File | Obbligatorio? | Cosa dice |
|---|---|---|
| `PRIVACY.md` / `PRIVACY.it.md` | Sì: Play lo chiede a ogni app, va nel campo della console e deve aprirsi anche dall'app | Chi è responsabile e come contattarlo; cosa fa l'app con schermo, suono, microfono, file e WhatsApp; cosa esce dal telefono (ML Kit attraverso Google Play services, arresti raccolti da Play, nella versione GitHub controllo versione e segnalazioni a Sentry con server in Germania, cancellate dopo 90 giorni); base giuridica, conservazione, sicurezza, diritti (GDPR e California), bambini sotto i 13 anni |
| `TERMS.md` / `TERMS.it.md` | No, ma consigliati | App gratis "così com'è"; chi registra è responsabile di diritti d'autore, privacy degli altri e blocchi delle app; non affiliata a WhatsApp né a Meta; termini di Google per "Soggetto"; limiti di responsabilità senza togliere i diritti dei consumatori; legge italiana |
| `NOTICES.md` | Le licenze dei font chiedono di accompagnare il font con la licenza (i testi sono già in `assets/licenses`) | Font, librerie e marchi |

Regole di Google per l'informativa: pagina pubblica, non PDF, non modificabile da altri, con la parola "privacy" nel titolo, il nome dello sviluppatore o dell'app, un contatto, come si conservano e si cancellano i dati. I termini di ML Kit chiedono di informare gli utenti sui dati tecnici che ML Kit manda a Google: è nella sezione "Soggetto".

Ogni volta che cambia cosa esce dal telefono (un servizio nuovo, un permesso nuovo) si aggiornano informativa, modulo "Sicurezza dei dati" e data in cima ai documenti.

## 4. Moduli della console

| Modulo | Risposta |
|---|---|
| Accesso all'app | Tutte le funzioni sono disponibili senza account. |
| Annunci | Nessun annuncio. |
| Classificazione dei contenuti (IARC) | Categoria "Utilità/strumenti". Niente violenza, sesso, gioco d'azzardo, nessuna interazione tra utenti, nessun contenuto condiviso con altri dall'app. |
| Pubblico di destinazione | 13 anni e più. L'app non è pensata per bambini (così non si applicano le norme Famiglie). |
| App di notizie, governo, finanza, salute | No. |
| Sicurezza dei dati | La variante `play` non ha Sentry né internet; gli arresti li raccoglie la console di Play (Android vitals) e non vanno dichiarati. "Soggetto" usa ML Kit attraverso Google Play services: la foto resta sul telefono, ma i termini di ML Kit dicono che manda a Google dati tecnici (prestazioni, uso, errori, informazioni sul dispositivo), cifrati con HTTPS e non passati a terzi. La pagina di Google per il modulo ([ML Kit data disclosure](https://developers.google.com/ml-kit/android-data-disclosure)) non nomina "Subject Segmentation". Scelta prudente: dichiarare **raccolti** "Info e prestazioni dell'app → Log degli arresti e Diagnostica" e "ID dispositivo o altri ID", scopo "Analisi" e "Funzionalità dell'app", **non condivisi**, **cifrati in transito**, raccolta **obbligatoria** (non si può spegnere), nessuna cancellazione su richiesta (li tiene Google). Ricontrollare la pagina prima di compilare. |
| Stato di commerciante (Unione europea) | Obbligatorio per pubblicare nell'UE. Deciso il 21/12/2026: l'app resta gratis, senza pubblicità né acquisti, quindi Manfredi si dichiara **non commerciante**: su Play non compaiono indirizzo e telefono, e compare che i diritti dei consumatori UE verso di lui non si applicano. Se un giorno l'app guadagna, va cambiato in commerciante (con indirizzo, telefono e iscrizione pubblici). |
| Servizi in primo piano | Tipo `mediaProjection`. Descrizione: l'utente avvia la registrazione di un'area dello schermo dalla cornice o dal riquadro della tendina; il servizio resta attivo solo mentre registra o cerca le aree, con notifica e pulsante per fermare. Serve un **video breve** (link YouTube non in elenco o Drive) che mostra avvio, registrazione e stop: lo gira Manfredi. |
| Permessi sensibili | `SYSTEM_ALERT_WINDOW` e `RECORD_AUDIO` non hanno moduli propri, ma devono essere spiegati nell'informativa e nella descrizione. `<queries>` è limitato ai pacchetti di WhatsApp (niente `QUERY_ALL_PACKAGES`). |

## 5. Test chiuso

1. Caricare il primo `.aab` nella traccia **Test interno** per provarlo subito (fino a 100 tester, nessuna revisione lunga).
2. Creare la traccia **Test chiuso**, una lista email con almeno 12 persone, e mandare loro il link di adesione. Devono accettare e installare dal Play Store.
3. Devono restare iscritte **14 giorni di fila**. Se qualcuno esce, il conteggio può non bastare: meglio partire con 14-15 persone.
4. Durante il test pubblicare qualche aggiornamento e raccogliere commenti: alla richiesta di accesso alla produzione Google chiede cosa si è imparato dal test.
5. Dopo i 14 giorni: "Richiedi accesso alla produzione" e questionario. La risposta arriva di solito in pochi giorni.

## Giorno del lancio

Da fare nel commit che precede il primo rilascio in produzione:

- **Passaggio di chi ha la versione GitHub.** Prima di togliere tutto si pubblica un'ultima Release GitHub (variante `github`): l'avviso di versione nuova la propone come sempre, e da lì in poi l'avviso dice che l'app è sul Play Store e apre la sua pagina. Con la stessa chiave di firma Play installa sopra senza perdere niente. La variante `github` resta in quella Release finché serve; poi non se ne pubblicano altre.
- Togliere la variante `github`, `UpdateRepository`, il pop-up nella home e le stringhe `update_*` (le norme Play vietano aggiornamenti fuori dallo store).
- Togliere Sentry: `CrashRepository.send()`, il pulsante "Invia segnalazione", il DSN in `app/build.gradle.kts` e il permesso `INTERNET`. Resta "Copia dettagli". Aggiornare la sezione Sentry di `RELEASE.md`.
- Togliere dal primo avvio l'aiuto "Consenti impostazioni con limitazioni" e il collegamento alla pagina dell'app (da Play non serve). Aggiornare `docs/design/UX.md`.
- Action: niente più Release con l'APK; produce solo l'`.aab` da caricare su Play (a mano, o in seguito con un caricamento automatico).
- README: al posto del link all'APK, il link al Play Store. Le Release vecchie su GitHub si possono lasciare o cancellare.
- Informativa privacy (`PRIVACY.md`, `PRIVACY.it.md`): togliere la sezione sulla versione GitHub, la base giuridica di Sentry e i 90 giorni; nuova data in cima.
- Aggiornare `RELEASE.md`, `STATO.md` e questo file.

## Stato

- [ ] Account sviluppatore aperto
- [x] Decisione su Sentry (solo fino al lancio, mai nella versione Play)
- [x] Lingue confermate
- [ ] Codice pronto (tabella del punto 2). Fatti il 21/12/2026, da provare sul telefono: API 36, varianti `github`/`play`, `.aab`, R8, 10 lingue. Destra-sinistra e tour fatti dopo, stessa data. Resta: versione 1.0.
- [ ] Documenti legali pubblicati (bozze pronte il 21/12/2026: privacy, termini, licenze; con email e link nelle Impostazioni; da pubblicare con la scheda)
- [ ] Testi e grafica della scheda
- [ ] Moduli della console compilati
- [ ] Video del servizio in primo piano
- [ ] Test chiuso avviato (data: )
- [ ] Accesso alla produzione richiesto
- [ ] Lancio
