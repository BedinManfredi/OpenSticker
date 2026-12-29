# Stato del progetto

_Ultimo aggiornamento: 29/12/2026_

## Scegliere l'album dove salvare (29/12/2026)

Mockup A di "Scegliere l'album dove salvare" confermato il 29/12/2026. Versione 0.1.115 (APK 4,8 MB), compilata dalla Action, **mai provata su un telefono**.
- "Salva immagine" e "Salva video" chiedono "In quale album?": l'ultimo usato è già scelto, poi gli altri usati (al massimo 6) e OpenSticker; "Nuovo album" e "Scegli dal telefono" salvano subito.
- L'app non può elencare da sola gli album del telefono (vedi `data/GalleryAlbum.kt` in ARCHITETTURA.md): uno già esistente si sceglie una volta dalla pagina di Android. Gli album creati dentro Google Foto possono non comparire, perché di solito non sono cartelle.
- "Elimina anche dalla galleria" ora elimina tutte le copie, se la stessa registrazione è stata salvata in più album (prima solo l'ultima).
- Testi nelle 12 lingue, tradotti da Claude; aggiornati anche il tour ("dove finiscono le cose") e l'informativa privacy.

Da controllare sul telefono: salvare una foto e un video in un album nuovo e vederli in galleria; "Scegli dal telefono" con un album già esistente, anche dopo aver chiuso e riaperto l'app; che alla volta dopo quell'album sia il primo dell'elenco; cancellare quell'album dalla galleria e riprovare (deve dire che non c'è più); tornare indietro dalla pagina di Android senza scegliere; "Elimina anche dalla galleria" su una registrazione salvata in due album; che il foglio "In quale pacchetto?" sia rimasto uguale.

## Elenco dei pacchetti: video o foto (23/12/2026)

Mockup B2 di "Elenco dei pacchetti: video o foto" confermato il 23/12/2026. Versione 0.1.113 (APK 4,8 MB), compilata dalla Action, **mai provato su un telefono**.
- Sotto il nome di ogni pacchetto: pellicola e «Video», oppure quadretto e «Foto», poi il numero di sticker (prima era a destra). Un pacchetto vuoto mostra solo il numero: il tipo lo decide il primo sticker.
- Altoparlante sulle miniature degli sticker con suono, come dentro il pacchetto. Nell'elenco si vedono gli ultimi 4 sticker: il suono di uno più vecchio si vede solo aprendo il pacchetto.
- Testi nelle 12 lingue, tradotti da Claude.

Da controllare sul telefono: un pacchetto di video, uno di foto e uno vuoto; tolti tutti gli sticker da un pacchetto il segno deve sparire; l'altoparlante solo dove c'è il suono; un nome lungo; tema scuro; in arabo l'ordine di icona, parola e numero.

## Documenti legali per il Play Store (21/12/2026)

Bozze scritte da Claude, non riviste da un avvocato. Dettagli e risposte per la console in `docs/dev/PLAY_STORE.md` (sezione "Documenti legali").
- `PRIVACY.md` / `PRIVACY.it.md` riviste: ML Kit per "Soggetto" (dati tecnici a Google, mai la foto), versione GitHub (controllo versione, Sentry con server in Germania, 90 giorni), base giuridica, diritti, sicurezza.
- Nuovi `TERMS.md` / `TERMS.it.md` (termini d'uso), `NOTICES.md` (licenze di font e librerie) e `LICENSE` (codice: tutti i diritti riservati, scelta di Manfredi).
- Decisioni di Manfredi: app gratis per sempre, senza pubblicità né acquisti, quindi su Play "non commerciante"; email di contatto manfredi.apps@gmail.com, comune a tutte le sue app, inserita nei documenti.
- App (mockup "Privacy, termini e licenze dentro l'app" confermato il 21/12/2026): nelle Impostazioni, scheda App sotto Lingua, tre righe Privacy, Termini d'uso, Licenze che aprono la pagina su GitHub nel browser (italiana se il telefono è in italiano, altrimenti inglese). Testi in tutte le 12 lingue, tradotti da Claude. I pacchetti dicono a WhatsApp gli indirizzi di privacy e termini (campi prima vuoti). Compilato dalla Action, **mai provato su un telefono**. Da controllare: che le tre righe aprano le pagine giuste in italiano e in un'altra lingua; che nei dettagli di un pacchetto in WhatsApp compaiano i link (va tolto e riaggiunto); che in arabo l'icona della freccia sia al posto giusto.

## Modificare lo sticker: una pagina per ogni strumento (21/12/2026)

Dopo la prova della 0.1.98 e gli esempi di altre app (sezioni "Esempi da altre app", "Come si arriva agli strumenti", "Dove mettere gli strumenti" e "Le pagine degli strumenti" sulla tela), Manfredi ha scelto la riga A e le pagine degli strumenti (21/12/2026). Versione 0.1.101 (APK 4,4 MB). Compilato dalla Action, **mai provato su un telefono**.
- Pagina principale: la riga dei cinque strumenti subito sotto lo sticker, sopra la striscia; in alto a destra «Ripristina» (con conferma: toglie tutte le modifiche e rimette l'immagine al centro; il soggetto torna com'era trovato). Scelta di Manfredi del 21/12/2026: l'anteprima è per guardare, ↶ ↷ stanno solo dentro gli strumenti. Versione 0.1.108, non ancora provata sul telefono. Niente barre in fondo (non piacciono a Manfredi).
- Ogni strumento apre la sua pagina: in alto ✕ (lascia tutto com'era all'apertura), il nome, ✓ (tiene e torna); lo sticker grande (fino a 380 dp, la stessa vista, quindi il video continua); ↶ ↷ sotto lo sticker, che dentro lo strumento tornano indietro solo fino all'apertura; dopo ✓ tutto quello fatto nella pagina diventa un solo passo, che ↶ nella pagina principale annulla in una volta (segnalazione di Manfredi sulla 0.1.105: prima ↶ ripercorreva i colpi di dito del Soggetto).; le scelte sotto. Il tasto indietro fa come ✓.
- Forma: sei forme grandi col nome. La forma si sposta col dito, si ingrandisce con due dita o tirando un angolo (maniglie sullo sticker). Nuovo in `StickerEdits`: `shapeX`, `shapeY`, `shapeScale`. Col quadrato le dita spostano e ingrandiscono la foto.
- Contorno e Scritta: i colori principali più «Altro», che apre la tavolozza con tutti i colori (`ColorSpectrum`). I colori ora sono numeri ARGB, non più solo `StickerColor`. Bordo della scritta bianco se la scritta è scura.
- Scritta: trascinandola compare il cestino sotto lo sticker; lasciata lì sopra sparisce. «Altro» abbassa la tastiera; toccando lo sticker torna.
- Soggetto: controllato il codice, ogni esito ha un messaggio, ma nella 0.1.98 stava nel pannello sotto gli strumenti, forse fuori schermo; e mentre cercava lo sticker restava uguale. Ora "Cerco il soggetto…" con la rotellina sta sopra lo sticker, e se non riesce sotto c'è anche il dettaglio dell'errore (resta sul telefono, non va a Sentry). Si cerca a ogni apertura della pagina se prima non aveva trovato niente. La causa del "non rileva nulla" non è ancora trovata: serve la prova sul telefono.
- Dopo la 0.1.101 (mockup "Scritta: font e stile" approvato il 21/12/2026, non ancora compilato): sei font per la scritta (Classico = Manrope, Fumetto = Bangers, Corsivo = Pacifico, Pennarello = Permanent Marker, Alto = Bebas Neue, Pixel = Silkscreen; licenze OFL/Apache in `app/src/main/assets/licenses/`, circa 590 KB di file) e il bottone «A» che cambia lo stile: col bordo, su sfondo pieno, solo contorno. Corretto: nel Soggetto un tocco sullo sticker salvava un passo vuoto (↶ acceso senza cambiamenti) quando non c'era un soggetto da ritoccare.
- Soggetto, causa trovata con la riga di controllo della 0.1.103 (foto del gatto: «99% / 99%»; col dito scendeva solo il primo numero). Due cose: (1) il riconoscimento di Google prende quasi tutto il disegno come soggetto, sfondo rosa compreso, perché è un'immagine disegnata e non una foto; lì si toglie lo sfondo a mano con «Cancella». (2) Bug: in `StickerLook.build` la maschera del soggetto (solo alpha, ALPHA_8) disegnata con DST_IN sul telefono non tagliava niente, quindi né il soggetto né il dito cambiavano lo sticker. Ora la maschera viene prima copiata in una bitmap a colori con lo stesso alpha (letto con getPixels, che sul telefono funziona). Correzione nella versione 0.1.105, provata da Manfredi: funziona. La riga provvisoria «Dettaglio: X% / Y%» è stata tolta dopo la 0.1.105.
- Tolto da questa versione rispetto a prima: il pannello e la barra leggera; restano ↶ ↷ (fino a 30 passi) e il tocco sulla scritta dalla pagina principale.

Da controllare sul telefono: Soggetto su una foto con una persona o un animale (cosa compare e quanto ci mette); ✕ dopo varie modifiche in uno strumento (deve tornare tutto com'era); spostare e ingrandire cuore e stella, anche dagli angoli, e che lo sticker in WhatsApp esca uguale; «Altro» per contorno e scritta; cestino della scritta; il video che continua aprendo e chiudendo uno strumento; la tastiera in Scritta.

## Modificare lo sticker (21/12/2026)

Mockup "Modificare lo sticker: forma, soggetto, contorno, scritta" confermati il 21/12/2026 (strumenti subito nell'anteprima, senza pagina a parte). Nell'anteprima, sotto lo sticker, c'è una riga di strumenti; toccandone uno si apre il suo pannello, "Fatto" lo chiude, un pallino blu segna quelli in uso. Si possono usare insieme. Dettagli in `docs/dev/STICKER_WHATSAPP.md`. Versione 0.1.98 (APK da 4,4 MB: 1,2 MB in più per ML Kit). Compilato dalla Action, **mai provato su un telefono**.

- **Forma**: quadrato, arrotondato, cerchio, cuore, stella, fumetto. Se il video o la foto non riempiono il quadrato, alla prima forma vengono ingranditi.
- **A mano**: si disegna col dito attorno a quello che si vuole tenere; "Ricomincia" torna al quadrato.
- **Soggetto** (solo foto, scelta di Manfredi): toglie lo sfondo da solo con ML Kit di Google (il modello lo scarica Google Play la prima volta), poi si ritocca col dito con "Cancella" / "Rimetti" e la grandezza del dito; "Rimetti tutto lo sfondo" lo spegne.
- **Contorno**: nessuno, bianco, nero, giallo, blu, con lo spessore.
- **Scritta**: una frase, cinque colori, si trascina con un dito e si ingrandisce con due.
- Fuori dal mockup: il riquadro dello sticker ha sempre lo sfondo a scacchi (prima era azzurrino), perché le parti trasparenti si vedano; il colore rosso c'è solo per la scritta.

Da controllare sul telefono:
1. Ogni forma su un video e su una foto: lo sticker in WhatsApp deve uscire uguale all'anteprima (forma, contorno, scritta nello stesso punto).
2. Il video dentro una forma non deve restare nero né andare a scatti (è tagliato da una maschera su un livello a parte).
3. A mano: disegnare un giro e vedere il resto sparire; mentre si disegna la pagina non deve scorrere.
4. Soggetto su una foto con una persona o un animale: la prima volta quanto ci mette (serve internet); poi Cancella e Rimetti col dito, anche col contorno acceso. Su un telefono senza Google Play deve dire che non riesce, senza chiudersi.
5. Contorno spesso su un video lungo: quanto ci mette a creare lo sticker e se resta sotto i 500 KB.
6. Scritta: tastiera, trascinamento, due dita; testi lunghi si rimpiccioliscono.
7. Più catture insieme: le modifiche di ognuna restano passando dall'una all'altra.
8. Il tour non parla ancora degli strumenti nuovi.

## Play Store (21/12/2026)

Deciso di pubblicare su Google Play, in tutto il mondo e in più lingue; dopo il lancio solo da lì. Procedura, decisioni e stato in `docs/dev/PLAY_STORE.md`. Bozze pronte: testi della scheda in `docs/store/SCHEDA.md` (italiano e inglese), informativa privacy in `PRIVACY.md` e `PRIVACY.it.md`. Codice (compilato dalla Action, mai provato su un telefono):
- **Android 16**: `targetSdk` e `compileSdk` 36, AGP 8.11, Gradle 8.13.
- **Due varianti**: `github` (l'APK di sempre, con avviso di versione nuova e Sentry) e `play` (`.aab` senza internet). La Release ora contiene anche `OpenSticker-play.aab`.
- **R8 acceso**: app più piccola, ma è il cambiamento più rischioso. Da controllare: tutto il giro (cornice, Auto, registrazione, foto, anteprima con suono, crea sticker, aggiungi a WhatsApp, Crea da galleria, tour), perché R8 può rompere cose che compilano bene.
- **10 lingue nuove**: spagnolo, portoghese, francese, tedesco, russo, turco, arabo, hindi, indonesiano, urdu. Tradotte da Claude, non rilette da madrelingua. Da Android 13 la lingua dell'app si sceglie anche da Impostazioni → App → OpenSticker → Lingua. Arabo e urdu da destra a sinistra (vedi sotto).
- APK da 20,5 MB a 3,2 MB (versione 0.1.93). Da controllare anche: con il telefono in spagnolo o tedesco che i testi più lunghi non escano dai pulsanti e dalla barra della cornice. Sentry resta solo nella versione GitHub fino al lancio; la versione Play non lo ha. Lingue confermate (12, con arabo e urdu). Manfredi deve aprire l'account sviluppatore.
- **Destra-sinistra** (mockup confermati il 21/12/2026, mai visto su un telefono): con il telefono in arabo o urdu l'app si specchia; striscia, tracce del suono e cursore restano da sinistra a destra. Anche la barra della cornice si specchia e la maniglia per spostarla va in alto a destra. Da controllare in arabo: home, anteprima (trascinare la striscia e le tracce del suono va nel verso giusto), cornice sopra un'altra app (la barra e le maniglie al posto giusto), tour, pacchetti.
- **Tour a otto passi** (mockup confermati il 21/12/2026, mai visto su un telefono): nuovi "Aggiungi a WhatsApp" (pagina di un pacchetto d'esempio con il pulsante evidenziato) e "Se qualcosa non va" (quattro domande con risposta, poi "Fine"). Testi in tutte le 12 lingue. Da controllare: che il riquadro evidenziato cada giusto sul pulsante e che le pagine non escano dai bordi su schermi stretti.

## Fatto e verificato sul telefono

- Installazione da GitHub Release (con sblocco "impostazioni con limitazioni" per il permesso overlay).
- Riquadro nella tendina aggiunto dalla matita delle Impostazioni rapide.
- Registrazione dell'area selezionata: il video corrisponde esattamente al riquadro.
- Creazione sticker: clip da 8,5 s → 421 KB, 10 fps, salvato nel pacchetto "OpenSticker".
- Aggiunta del pacchetto a WhatsApp: gli sticker compaiono, animazione e qualità buone, area rispettata.
- Versioni 0.1.29–0.1.37: toccando "Auto" su un'area stretta l'app si chiudeva. Causa trovata con i dettagli dell'errore salvati dall'app: il testo dell'etichetta veniva cambiato dopo averla misurata, quando non era ancora in una finestra (`TextView.checkForRelayout`). Corretto subito dopo.
- Versione 0.1.29: striscia del tratto con fotogrammi e maniglie vista a schermo, a posto; mancava solo il cursore di riproduzione.
- Versione 0.1.25: "Un giro" riconosciuto su una registrazione vera (giro da 2,2 s su 9,9 s).
- Versione 0.1.18: bordi giusti e foto riconosciute ("molto meglio"). Difetto: scorrendo la pagina sotto, le aree restavano dov'erano.
- Versione 0.1.16 (modalità Auto): funziona, ma l'area saliva fino al testo sopra la GIF (la barra dell'overlay copriva il bordo) e le foto non venivano considerate → corretti dopo.
- Versione 0.1.14: provata, "tutto perfetto"; l'area prende la GIF intera. Unico difetto: le aree proposte si confondevano con la cornice → sostituite dalla modalità Auto.
- Versione 0.1.12 (Versione 2): provata, funziona. Le aree vengono trovate, ma solo sulla parte in movimento della GIF (corretto nella 0.1.14).
- Versione 0.1.9 (regole del progetto applicate: MVVM, token, componenti, overlay nuovo, primo avvio, tour, avviso di versione): provata, funziona tutto. Il primo avvio parte dal passo 3 se i permessi ci sono già: corretto.

## Versione 2 (compilata, non ancora provata sul telefono)

1. **Navigazione**: barra in basso Registra / Sticker / Registrazioni. Sezione Registra alleggerita.
2. **Pacchetti con nome**: più pacchetti, "Nuovo pacchetto", rinomina, scelta del pacchetto a "Crea sticker" (ricorda l'ultimo usato).
3. **Eliminazioni**: singolo sticker (pressione lunga nel pacchetto), pacchetto intero, registrazioni (anche la copia in galleria). Sempre con conferma.
4. **Un giro solo**: l'anteprima riconosce se il video si ripete e propone un giro esatto.
5. **Aree trovate da sole**: mentre si sceglie l'area, i video in riproduzione vengono proposti numerati.

Scostamenti dai mockup, da confermare:

- Sezione Registra: l'ultima registrazione è una card con "Apri"; le card dei permessi mancanti restano.
- Pacchetto: "Rinomina" è l'icona a matita in alto; "Elimina pacchetto" è un'azione a testo sotto "Aggiungi a WhatsApp".
- Registrazioni: il cestino è su ogni riga.
- Il pacchetto che riceve lo sticker non viene più scelto in automatico: va sempre confermato nel foglio.

## Rinomina (17/12/2026)

L'app si chiamava ClipSticker; ora è **OpenSticker**, ovunque: nome visibile, identificativo (`com.bedinmanfredi.opensticker`), repository, file scaricabile, cartelle in galleria, documenti. Per Android è un'app nuova: la vecchia ClipSticker va disinstallata a mano, e sticker e registrazioni fatti con quella non passano (era solo prova). I pacchetti vanno riaggiunti a WhatsApp. Resta col nome vecchio solo la chiave di firma (`firma/clipsticker-release.jks`, alias `clipsticker`). I componenti del design system nel codice hanno nomi neutri, senza il nome dell'app (`AppTheme`, `AppColors`, `AppType`, `AppShapes`, `AppCard`, `AppDialog`); il riquadro della tendina è `RecordTileService`.

## Da verificare

Sticker con suono (compilato, mai provato su un telefono: da qui non si può provare né la cattura né WhatsApp):

- [x] **Sticker con suono in WhatsApp**: verificato da Manfredi il 18/12/2026 con WhatsApp 2.26.49.93. Con la 2.26.47.82 il pacchetto entrava muto (versione troppo vecchia: serve la 2.26.48.10); dopo l'aggiornamento il pacchetto va tolto da WhatsApp e riaggiunto.
- [ ] **Più aree insieme** (rivisto dopo la prova di Manfredi sulla 0.1.65: il pallino non si capiva, in alto finiva sotto la batteria, e c'erano due barre per la stessa cosa; mockup "Più aree, rivisto" confermati il 18/12/2026; scritto e compilato, mai provato su un telefono):
  - in Auto ogni area ha al centro la scritta "1 · Tocca per usarla" (mai sotto la barra di stato); la barra nera in basso dice solo quante ne ha trovate e offre "A mano", e sparisce al primo tocco;
  - toccata un'area, la cornice ci va sopra con la barra di sempre e si può ritoccare; le altre restano azzurre con "Tocca per aggiungerla";
  - toccata un'altra, quella sotto la cornice resta presa (bordo blu, "✓ 2 · Presa") e la cornice passa sulla nuova; nella barra compare "2 aree"; toccando un'area presa la si toglie (se veniva da Auto torna tra quelle da toccare); massimo 5;
  - il "+" fa lo stesso per un'area scelta a mano: fissa quella sotto la cornice e sposta la cornice;
  - "Foto": uno scatto, una foto per area; "Registra": un video per area, stessa durata e stesso suono, bordo rosso e barretta con stop e secondi fuori dalle aree se c'è posto;
  - anteprima: riga con le miniature, "1 di 3" e "Salta"; dopo "Crea sticker" passa alla successiva, dopo l'ultima apre il pacchetto;
  - **da controllare**: che le scritte si tocchino bene e non coprano la barra, che il telefono regga 5 video insieme (se non regge compare "errore di registrazione"), che la barretta dello stop non finisca dentro un video.
- [ ] **Più catture: si sistemano tutte, poi si creano insieme** (Manfredi, 19/12/2026; mockup "Più catture: si sistemano tutte, poi si creano insieme", scelte A e B insieme). Ogni cattura ha la riga "Va in questo pacchetto … Cambia" (parte dall'ultimo pacchetto usato); in fondo "Scarta" (rosso) e "Salva video", sotto "Avanti". Dopo l'ultima si apre "Pronti da creare": ogni sticker col suo pacchetto, "Cambia", tocco sulla riga per tornare a sistemarlo, e "Crea N sticker". "Scarta" chiede conferma, cancella la cattura e la toglie dalla fila (al posto del cestino in alto, anche con una cattura sola). Con una cattura sola: pacchetto sulla pagina e "Crea sticker" crea subito, senza il foglio dei pacchetti (il foglio si apre solo con "Cambia" o se non c'è un pacchetto). Spostandosi tra le catture tratto, inquadratura e suono restano. Se uno sticker non riesce (per esempio pacchetto pieno) ci si ferma su quella cattura con il motivo; quelli già creati spariscono dalla fila. Fuori dal mockup: colore nuovo `danger` per "Scarta". Il tour dice "le scarti" e "alla fine le crei tutte insieme". Mai provato su un telefono. Da controllare: con 3 catture video, sistemare la prima, passare alla terza dalle miniature e tornare: le modifiche devono esserci; due sticker in pacchetti diversi; pacchetto quasi pieno (deve fermarsi con il messaggio); Scarta sulla prima, sull'ultima e sull'unica; che 5 video aperti insieme non rallentino troppo l'anteprima.
- [ ] **Eliminare una cattura di una serie** (bug di Manfredi, 19/12/2026: con due catture insieme, eliminando la prima col cestino l'app tornava alla home e la seconda restava in Registrazioni senza essere mai stata vista). Causa, dal codice: dopo il cestino l'anteprima si chiudeva e basta; il passaggio alla successiva c'era solo dopo "Crea sticker" e "Scartala e vai avanti". Ora dopo il cestino si apre la successiva; se era l'ultima, la precedente ancora esistente; se non ne resta nessuna, la home. Miniature e "1 di 2" non contano più quella eliminata. La freccia indietro resta com'è (scelta di Manfredi): torna alla home e le altre restano in Registrazioni. Mai provato su un telefono. Da controllare: con 2 e con 3 catture, eliminare la prima, quella in mezzo e l'ultima. **Superato dalla voce sopra**: il cestino ora è "Scarta" e le catture stanno in una sola anteprima.
- [ ] **Pagina bloccata dopo aver scelto un'area** (bug di Manfredi, 19/12/2026: in Auto, prese 2 aree e poi scorsa la pagina, aree e cornice restavano dov'erano). Causa, dal codice: la pagina veniva tenuta d'occhio solo finché non si toccava un'area; al primo tocco Auto finiva e il controllo si spegneva. Scelta di Manfredi: niente azzeramento, ma appena si sceglie un'area (da Auto o con «+») lo schermo attorno si scurisce/sfoca e la pagina sotto non si tocca e non scorre più, nemmeno dentro le aree; lo stesso mentre si registra. Con la sola cornice, senza aver scelto niente, la pagina scorre come prima. «Auto» riparte da capo. Il blocco è una finestra trasparente a tutto schermo sotto tutte le altre, toccabile solo in quei momenti. Mai provato su un telefono. Da controllare: che dopo il tocco su un'area la pagina non scorra più (né fuori né dentro le aree); che cornice, maniglia, pallino, barra, ✕ e aree da toccare funzionino; che indietro e la tendina di Android funzionino; che lo scurito con la cornice torni al posto giusto quando si lascia il dito; che con la sola cornice la pagina scorra ancora.
- [ ] **Sfocato al posto dello scuro** (Manfredi, 19/12/2026: fuori dalle aree non va solo scurito ma sfocato, come una censura; scelta la proposta B del mockup "Fuori dalle aree: sfocato al posto dello scuro"): fuori dalle aree la pagina è sfocata e un po' scurita. Ogni pezzo dello scurito ora è una finestra fatta come un dialogo, perché Android sfoca quello che c'è sotto solo per quelle finestre (da Android 12). Dove la sfocatura è spenta (Android 10–11, risparmio energetico, alcuni telefoni) resta lo scuro di prima; se si accende o spegne il risparmio energetico mentre la cornice è aperta, si adegua. Mai provato su un telefono. Da controllare: che si veda davvero sfocato (Pixel 8), che i pezzi non lascino strisce nitide ai bordi delle aree, che la pagina sotto si possa ancora scorrere e toccare dove c'è lo sfocato, che non rallenti e che non finisca nei video.
- [ ] **Annullare la cornice e scurito rivisto** (segnalazioni di Manfredi sulla 0.1.79, 19/12/2026; mockup "Più aree: annullare la cornice aggiunta con «+»" confermato a voce). (1) Dopo «+» la cornice nuova non si poteva togliere: la ✕ della barra chiudeva tutto. Ora, con almeno un'area confermata, la cornice ha la sua ✕ blu in alto a destra: la toglie e si registra o si fotografa solo quello che è confermato; «+» la riporta accanto all'ultima area; togliendo l'ultima area confermata la cornice torna su di lei; toccando un'area trovata da Auto la cornice ci va sopra. (2) Trascinando la cornice lo scurito si ricomponeva a pezzi e la cornice andava a scatti. Causa, dal codice: lo scurito è fatto di fino a 40 finestre separate, e a ogni passo del dito venivano spostate una per una; il sistema le ridisegna in momenti diversi e tutte quelle chiamate rallentano la cornice. Ora, come chiesto da Manfredi, lo scurito c'è solo quando la cornice non c'è (aree confermate sole) e durante la registrazione (attorno alle aree registrate); mentre si trascina la cornice sparisce e torna al rilascio. Da controllare: che trascinare sia di nuovo fluido, che la ✕ della cornice non copra la maniglia o il pallino su aree piccole, che lo scurito in registrazione non finisca nel video.
- [ ] **Barra della cornice che si vede sempre** (Manfredi, 19/12/2026: su Instagram in tema scuro la barra nera si confondeva con lo sfondo; scelta la proposta C del mockup "Barra di cattura"): la barra resta nera, ma con un bordo blu come la cornice e sopra una linguetta blu "OpenSticker"; mentre si registra bordo e linguetta diventano rossi, come la cornice. Lo stesso bordo è sulla maniglia per spostare (rosso anche lui in registrazione) e sulla barra di Auto, anche lei con la linguetta. Da controllare: che si veda bene su Instagram scuro e su una pagina chiara, che la linguetta non finisca sopra un'area, e che ai lati della linguetta un tocco sulla pagina sotto non vada perso (la finestra della barra ora è un po' più alta).
- [ ] **Più aree, versione 2** (mockup "Più aree, versione 2", confermati il 19/12/2026; mai provato su un telefono): la barra non segue più la cornice: sta ferma in basso al centro e sale in alto (o al centro) se coprirebbe un'area; sulla cornice restano la maniglia per spostarla (in alto a sinistra) e il pallino per ridimensionarla. Ogni area confermata con «+» ha una ✕ blu in alto a destra, dentro l'area e mai sotto la barra di stato: la ✕ la toglie, toccare l'area rimette la cornice su di lei per risistemarla (quello su cui stava la cornice si lascia). Fuori dalle aree lo schermo è scurito. Fuori dal mockup: lo scurito non c'è durante la ricerca di Auto, la foto e la registrazione; le aree trovate da Auto ancora da toccare restano chiare. Limite tecnico: Android lascia passare il dito all'app sotto solo dove le finestre di OpenSticker non superano l'80% di opacità, quindi lo scurito è fatto di rettangoli attorno alle aree (mai sopra) e sulle aree confermate non si scorre più la pagina (il tocco le riapre). Da controllare: che sotto la cornice e nello scurito si possa ancora scorrere la pagina, che lo scurito segua la cornice quando la trascini, che non compaia nei video e nelle foto.
- [ ] **Barra di Auto sempre visibile** (bug trovato da Manfredi su Instagram con la 0.1.73: la barra "Niente trovato / A mano" compariva e spariva di continuo, non si faceva in tempo a toccarla e non si usciva più da Auto). Causa, dal codice: quando la pagina sotto si muove fuori dalle aree trovate (per esempio un video che va), Auto toglie tutto e cerca di nuovo; la barra veniva tolta insieme alle aree, ed è l'unica via d'uscita da Auto. Ora la barra resta per tutta la durata di Auto: all'inizio dice "Cerco video e immagini…", poi cosa ha trovato; quando ricerca dopo aver mostrato delle aree torna a "Cerco…", se non aveva trovato niente non cambia testo (niente sfarfallio). Da controllare sulla stessa pagina di Instagram.
- [ ] **Seleziona tutto** (mockup "Registrazioni: seleziona tutto", confermato il 18/12/2026; mai provato su un telefono): in selezione, nelle Registrazioni e dentro un pacchetto, sotto il titolo compare "Seleziona tutto" con la sua spunta, nella stessa colonna delle spunte delle card (nel pacchetto: degli sticker a destra). Piena quando sono prese tutte; toccandola allora si tolgono tutte e la selezione si chiude. Da controllare: che la spunta stia davvero in colonna con le altre.
- [ ] **Tour rifatto** (mockup "Tour rifatto per chi non sa niente dell'app", confermati il 18/12/2026; mai visto su un telefono): sei passi (otto dal 21/12/2026, vedi Play Store), con il nuovo "Oppure da un file" su "Crea da galleria"; la pagina della cornice spiega anche il «+» e più aree insieme; quella dell'anteprima anche inquadratura, «Cambia suono» e più sticker in fila. Tutti i testi riscritti per chi non conosce l'app. Da controllare: che il riquadro evidenziato cada giusto su "Crea da galleria" e che i disegni delle due pagine dimostrative non escano dai bordi su schermi stretti. Si rivede da Impostazioni → Rivedi il tour.
- [ ] **Cattura nera** (mockup "Cattura nera" confermati il 18/12/2026; mai provato su un telefono): quando l'app sotto non si lascia catturare (es. reel di Instagram a schermo intero) l'anteprima, aperta subito dopo la cattura, mostra "È uscita tutta nera" con "Riprova" (butta la cattura e torna alla home) e "Usala lo stesso" (tornano i comandi normali); in Auto, se non trova niente e lo schermo arriva nero, la barra dice "Qui vedo tutto nero". Fuori dal mockup: con più aree catturate insieme il pulsante è "Scartala e vai avanti" e passa alla successiva. Limiti: un blocco non si distingue da una scena davvero nera (per i video servono tutti e 6 i fotogrammi guardati neri); aprendo una registrazione vecchia dall'elenco l'avviso non compare.
- [ ] **Auto sui disegni chiari** (dopo la 0.1.61): terzo modo di cercare, usato solo quando gli altri due non trovano niente: riquadri che si staccano appena dal fondo (disegni in un riquadro grigio chiarissimo su pagina bianca). Sullo screenshot della chat con cinque sticker ne trova 3 (quelli con il riquadro); gli altri due (uno senza riquadro, uno con riquadro quasi bianco) vanno presi a mano con "+". Effetto collaterale: su pagine senza immagini ora può proporre schede e pannelli (prima diceva "Niente trovato").
- [ ] **Indietro dall'anteprima** (dopo la 0.1.61): fatte due registrazioni di fila, il gesto indietro dalla seconda anteprima deve portare alla home dell'app, non all'anteprima della prima. Prima ogni registrazione apriva la sua anteprima sopra quella di prima; ora l'anteprima si apre sempre sopra la sola home.
- [ ] **Inquadratura dentro lo sticker** (mockup "Inquadratura dentro lo sticker", confermato il 18/12/2026 senza le due etichette e senza il testo fisso): nell'anteprima il video o la foto stanno in un riquadro quadrato, che è lo sticker; con due dita si ingrandisce (fino a 5×), da ingrandito un dito sposta; compaiono "Quello che esce dal riquadro viene tagliato." e "Ripristina". Lo sticker creato deve uscire uguale al riquadro. **Il video ora è riprodotto in modo diverso** (su una texture, non più con la vista video di prima): controllare che parta, vada in pari con cursore e suono, e che non resti nero; controllare anche che sia sparita la forma nera che copriva il video nello screenshot delle 23:31.
- [ ] **Suono più corto del tratto** (mockup "Suono più corto del video", confermati il 17/12/2026): con un file o una registrazione col microfono più corti del tratto, la traccia mostra il tratto come riga grigia e il suono come blocco blu; il blocco si trascina dove deve partire, le maniglie lo accorciano da un lato o dall'altro; l'anteprima suona solo in quel punto. Nello sticker prima del suono c'è silenzio: **da verificare in WhatsApp** che animazione e suono partano insieme, altrimenti la posizione non torna.
- [ ] **Crea da galleria** (mockup "Sticker da un video o una foto già sul telefono", confermato il 17/12/2026): in Registra, "Crea da galleria" apre "Nuovo sticker" con il riquadro "Scegli un video o una foto"; dopo la scelta si apre l'anteprima di sempre (striscia del tratto solo con un video) e il file compare in Registrazioni. Da provare con video lunghi o pesanti, video girati in verticale e foto grandi.
- [ ] **Auto su sfondo sfocato** (dopo la 0.1.55): aprendo uno sticker o un'immagine a tutto schermo dai commenti di Instagram (pagina sfocata dietro), "Auto" deve trovare l'immagine con i bordi giusti. Prima diceva "Niente trovato": aloni e immagine diventavano un blocco unico non rettangolare. La ricerca nuova (dai bordi dritti e netti) parte solo quando quella di sempre non trova niente, quindi i casi che già funzionavano non cambiano. Da controllare che su pagine senza immagini non proponga riquadri a caso (schede, pannelli).
- [ ] **Cambia suono** (mockup "Suono dello sticker", approvati il 17/12/2026; scritto e compilato, mai provato su un telefono):
  - sopra l'onda c'è "Suono della registrazione" e "Cambia suono"; il pannello ha solo "Da un file" e "Registra con il microfono";
  - da un file: l'onda è ingrandita, la finestra blu resta ferma e l'audio scorre sotto col dito; i tempi ai lati e la barretta seguono; l'anteprima suona il pezzo scelto in pari col video;
  - "Torna al suono della registrazione" compare nel pannello solo dopo aver cambiato suono;
  - microfono: chiede il permesso solo lì, mostra le barre e il tempo, si ferma da solo a 10 s; "Annulla" non cambia niente;
  - foto e registrazioni mute: c'è "Aggiungi un suono"; con la foto le maniglie della finestra cambiano la durata (0,5–10 s);
  - **da verificare in WhatsApp**: uno sticker fermo con suono viene accettato? E un suono più corto dello sticker animato?
  - file audio lunghi o in formati strani (per esempio registrazioni vocali .opus/.amr): si caricano in tempi accettabili?
- [ ] **Icona nuova** (proposta C, scelta il 17/12/2026: adesivo dentro gli angoli della cornice, bianco su blu `#2347FF`; prima era viola): si vede bene nella schermata home, tonda o squadrata, e come icona a tinta unita con le icone a tema di Android 13+.
- [ ] **Tour in cinque passi** (Impostazioni → Rivedi il tour): Registra, cornice, anteprima, Sticker, Registrazioni. Ai passi 4 e 5 l'app passa da sola alla sezione e illumina la voce giusta della barra; "Salta" c'è su ogni passo tranne l'ultimo ("Fine"); alla fine si torna su Registra. Il disegno dell'anteprima deve leggersi bene anche col tema scuro.
- [ ] **Tour, passo 2**: la barra disegnata ha i cinque pulsanti di quella vera (sposta, Auto, foto, registra, chiudi) e sotto ci sono le spiegazioni di Auto e Foto.
- [ ] **Permesso**: alla prima registrazione Android chiede di poter registrare l'audio (una volta sola). Se si nega, tutto funziona come prima, senza suono.
- [ ] **Registrazione con suono**: registrando un reel con l'audio, il video nell'anteprima e quello salvato in galleria hanno il suono, in pari con le immagini. Il microfono non deve entrarci.
- [ ] **Registrazione muta**: senza niente in riproduzione, o con un'app che vieta la cattura, la traccia audio non compare nell'anteprima e tutto resta com'era.
- [ ] **Traccia audio nell'anteprima**: sotto i fotogrammi compare il pulsante altoparlante con l'onda; le barre sono blu dentro il tratto scelto; toccando il pulsante l'onda diventa grigia e l'anteprima ammutolisce.
- [ ] **Sticker con suono in WhatsApp** (serve WhatsApp 2.26.48.10 o successivo): il pacchetto si aggiunge e toccando lo sticker in chat si sente il suono del tratto scelto. Se WhatsApp rifiuta il pacchetto, provare a togliere lo sticker con suono: se così passa, il difetto è nel file audio.
- [ ] **Pacchetto con e senza suono**: sticker con e senza suono nello stesso pacchetto; nel pacchetto quelli con suono hanno l'altoparlante in basso a sinistra.
- [ ] **Video senza fotogrammi nuovi**: registrare una pagina ferma con musica sotto e fermare subito: la registrazione deve comunque salvarsi.

- [ ] **Invia segnalazione**: dopo un arresto, il pop-up offre "Invia segnalazione"; la segnalazione compare in Sentry con versione e modello del telefono.

Versione 2:

- [ ] Gli sticker già creati ci sono ancora, nel pacchetto "OpenSticker", e WhatsApp li vede come prima.
- [ ] Barra in basso: le tre sezioni.
- [ ] Nuovo pacchetto, rinomina, scelta del pacchetto a "Crea sticker", pacchetto pieno non selezionabile.
- [ ] Elimina sticker / pacchetto / registrazione. "Elimina anche dalla galleria" compare solo per i video salvati con questa versione in poi.
- [ ] Dopo aver tolto uno sticker, "Aggiungi a WhatsApp" aggiorna il pacchetto in WhatsApp.
- [ ] Rinomina: WhatsApp aggiorna il nome? (non si sa)
- [ ] **Un giro**: registrare una GIF per 2–3 giri → l'anteprima deve passare a "Un giro" con la durata giusta e lo sticker non deve uscire doppio. Su un video normale non deve comparire nulla.
- [ ] **Foto**: il pulsante con la macchina fotografica prende l'area senza cornice e apre l'anteprima con l'immagine; "Crea sticker" propone solo pacchetti vuoti o di sticker fermi; con 3 foto il pacchetto si aggiunge a WhatsApp come pacchetto fermo. Un video non deve poter finire in un pacchetto di foto e viceversa. La foto compare in Registrazioni come "Foto".
- [ ] **Timer accanto all'ora**: aprendo la cornice dalla tendina il timer non deve più scorrere finché non si tocca "Auto" o non si registra (resta solo l'icona di sistema, non eliminabile).
- [ ] **Primo avvio, collegamento alla pagina dell'app** (dopo la 0.1.42): nel passo "Sopra le altre app", "Apri la pagina di OpenSticker" deve aprire la pagina dell'app nelle impostazioni, dove ci sono i tre puntini.
- [ ] **Eliminazione in blocco** (dopo la 0.1.32): nel pacchetto e in Registrazioni, pressione lunga su uno, tocco sugli altri, cestino in alto; la conferma dice quanti; "indietro" annulla la selezione senza uscire dalla pagina.
- [ ] **Ultima registrazione** (dopo la 0.1.32): eliminando le registrazioni dalla sezione Registrazioni, tornando su Registra la card "Ultima registrazione" deve essere già sparita o aggiornata.
- [ ] **Cursore di riproduzione** (dopo la 0.1.29): linea blu con bordo chiaro che scorre dentro il tratto, in pari con il video.
- [ ] **Dopo "Crea sticker"**: l'anteprima si chiude, si apre il pacchetto con lo sticker nuovo e compare "Sticker aggiunto a …"; tornando indietro non si ripassa dall'anteprima.
- [ ] **Tratto per lo sticker** (dopo la 0.1.25): la striscia mostra i fotogrammi; il tratto si sposta trascinandolo e si allunga/accorcia dalle maniglie blu (tra 0,5 e 10 s); lo sticker creato deve corrispondere al tratto scelto.
- [ ] **Auto, scorrere sopra un'area** (dopo la 0.1.25): scorrendo col dito sopra un'area grande la pagina sotto deve scorrere e le aree aggiornarsi; l'area si seleziona solo toccando l'etichetta bianca. Verificare che un tocco sul velo arrivi all'app sotto.
- [ ] **Auto, lampeggio e sticker ritagliati** (dopo la 0.1.22): le aree non devono più lampeggiare quando c'è una GIF che si muove fuori da quelle mostrate; uno sticker animato ritagliato (senza sfondo rettangolare) deve comparire da solo un paio di secondi dopo il primo "Auto". Nella 0.1.22: "non trova niente" al primo tocco e 4 lampeggi al secondo.
- [ ] **Auto, scorrimenti ripetuti** (dopo la 0.1.22): con la tendina dei commenti mezza aperta (foto del post + sticker trovati), scorrere più volte i commenti: a ogni fermata le aree devono aggiornarsi. Nella 0.1.22 dopo il primo scorrimento non si aggiornavano più.
- [ ] **Auto mentre si scorre** (dopo la 0.1.18): con le aree a schermo, scorrendo i commenti le aree devono sparire e ricomparire al posto giusto quando la pagina si ferma (difetto della 0.1.18: restavano dov'erano). Verificare che non lampeggino in continuazione a pagina ferma.
- [ ] **Modalità Auto, bordi e foto** (dopo la 0.1.16): toccando "Auto" devono comparire sia le GIF/video sia le immagini ferme, ciascuna col bordo giusto (niente testo sopra o sotto). Avatar, emoji e testi non devono essere proposti. Da provare anche su una pagina chiara e su una senza sfondo uniforme (lì ci si aspetta "Niente trovato" o solo i video).
- [ ] **Registrazione dopo la modifica alla cattura**: il video deve uscire come prima (stessa area, niente schermo nero), sia toccando un'area proposta sia a mano.

Già aperti:

- [ ] Avviso di versione nuova: con una Release più recente pubblicata, all'avvio compare il pop-up e "Scarica" apre il download.
- [ ] **Avviso di versione nuova ad app aperta** (compilato, mai provato): con l'app già aperta, pubblicata una Release nuova, passare a un'altra app e tornare su OpenSticker (dopo almeno 2 minuti dall'ultimo controllo) → il pop-up compare senza chiudere l'app. "Più tardi" lo nasconde fino al prossimo avvio da zero.
- [ ] Con il telefono in inglese i testi escono in inglese.
- [ ] Spostamento del riquadro durante la registrazione.
- [ ] Pulsante "Aggiungi il riquadro alla tendina" (non ha funzionato al primo tentativo: verificare se compare il popup).
- [ ] Tempo di generazione dello sticker su clip lunghe.

## Note

- **Privacy:** l'app usa internet solo per chiedere a GitHub qual è l'ultima versione. Non invia dati. Le immagini dello schermo analizzate per trovare le aree restano in memoria e non vengono salvate.
- **Riquadro nella tendina senza testo (Pixel 8):** non è un difetto dell'app. In "Modifica riquadri" il riquadro OpenSticker entra in formato piccolo (solo icona); allargandolo da lì compare il testo (verificato). Il primo avvio lo spiega.
- **Perché minimo 3 sticker:** è un limite di WhatsApp, non dell'app.

## Backlog

- Crea da galleria: il suono si può aggiungere solo dopo aver scelto il video o la foto (semplificazione proposta e non contestata).

- Suono cambiato a mano: vale solo finché l'anteprima resta aperta (il file scelto e la registrazione col microfono stanno nella cache e non vengono ricordati con la registrazione).
- Sticker con suono: il permesso audio è chiesto dal solo dialogo di sistema, senza un passo di spiegazione nel primo avvio; non c'è modo di richiederlo dall'app dopo un rifiuto (solo dalle impostazioni di Android).

| Priorità | Voce |
|---|---|
| Media | Sticker con audio: WhatsApp li supporta, ma da capire se un'app esterna può fornirli; oggi non registriamo audio |
| Media | Ridurre l'APK (~20 MB): minify/R8 e shrink delle risorse |
| Alta | Pubblicazione sul Play Store (vedi `docs/dev/PLAY_STORE.md`) |
| Media | Avvio da dentro l'app: passo intermedio per scegliere su quale app aprire la cornice (da disegnare) |
| Bassa | Mostrare nelle card dei pacchetti se sono di sticker animati o fermi |
| Bassa | Spostare uno sticker da un pacchetto all'altro |
| Bassa | Impostazione per spegnere la ricerca automatica delle aree |
| Bassa | Tracking automatico dell'elemento durante lo scroll |
| Bassa | Scontorno del soggetto negli sticker |
| Bassa | Gestione della rotazione orizzontale |
