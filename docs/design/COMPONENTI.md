# Componenti

Catalogo dei pezzi riutilizzabili. **Regola:** le schermate si compongono solo con questi; se serve qualcosa di nuovo, prima si aggiunge qui (e in `ui/components/`), poi si usa.

## Pulsanti

| Tipo | Aspetto | Uso |
|---|---|---|
| **Primario** | Pieno `primary`, testo bianco, raggio 8, altezza ≥ 48 | L'azione principale. **Uno solo per schermata** |
| **Secondario** | Trasparente, bordo 2 dp `primary`, testo `primary` | Azioni alternative (es. "Aggiungi a WhatsApp") |
| **Testo** | Solo testo `primary` | Azioni minori ("Più tardi", "Salta", "Apri", "Elimina") |
| **Secondario di scarto** | Come il secondario, bordo e testo `danger` | Buttare via quello che si sta guardando ("Scarta" nell'anteprima), sempre con conferma |

Il pulsante che avvia una registrazione mostra il pallino `recording` prima del testo.

## Card

Fondo `surface`, bordo 1 dp `outline`, raggio 12, padding 16. Niente ombra.

## Riga di lista

Card con: miniatura 44 dp (raggio 8) · titolo `body` 700 + dettaglio `bodySmall` · azione testo a destra.

## Miniatura sticker

Quadrata, fondo `primaryContainer`, raggio 12, in griglia a 3 colonne con spazio 8.

## Segno del suono

Altoparlante in un cerchio da 24 dp `surface`, in basso all'inizio della miniatura (`SoundBadge`). Solo sugli sticker che hanno il suono, nell'elenco dei pacchetti e dentro il pacchetto.

## Tipo del pacchetto

Nell'elenco, sotto il nome: icona da 20 dp e parola in `accent` (pellicola e "Video", oppure quadretto con le montagne e "Foto"), poi il numero di sticker in `onSurfaceVariant`. Un pacchetto vuoto non ha ancora un tipo: solo il numero.

## Stato vuoto

Testo `body` secondario che dice cosa manca e come rimediare, più eventuale pulsante. Mai una schermata bianca.

## Messaggi

- **Esito breve** (salvato, aggiunto): messaggio temporaneo in basso.
- **Errore**: vicino al punto in cui è successo, con il formato descritto in `UX.md`.

## Pop-up

Card al centro su sfondo scurito: titolo, testo breve, un'azione principale e una via d'uscita a testo. Per cose che non possono stare nella schermata (avviso di versione nuova) e per le conferme di eliminazione. Con una seconda azione le azioni vanno in colonna. Variante con campo di testo per i nomi (nuovo pacchetto, rinomina).

## Segno di selezione

Cerchio da 24 dp: vuoto con bordo `outline`, oppure pieno `primary` con la spunta. Compare su tutti gli elementi quando è attiva una selezione multipla.

"Seleziona tutto": riga sotto il titolo durante la selezione, testo secondario e segno di selezione a destra, nella stessa colonna dei segni degli elementi (`SelectAllRow`). Pieno quando sono presi tutti; toccato allora toglie tutto.

## Barra in basso

Tre voci con icona a linea e etichetta: `accent` quella attiva, `onSurfaceVariant` le altre. Fondo `surface`, bordo sottile sopra.

## Foglio dal basso

Per una scelta legata all'azione appena toccata (in quale pacchetto, in quale album): titolo, opzioni a riga con bordo (`accent` e pallino pieno quella scelta, `ChoiceRow`), azioni a testo, anche con icona e spiegazione, pulsante primario.

## Avanzamento

Barra lineare `primary` per ogni attesa oltre il mezzo secondo (es. generazione sticker). Mai uno schermo fermo.

## Passi (primo avvio)

Etichetta "Passo N di 3" + tre segmenti (pieni `primary` fino al passo corrente, `outline` gli altri).

## Scheda del tour

Sfondo scurito, componente illuminato con anello `primary`, scheda `surface` (raggio 12) con titolo, testo, contatore "N di M", "Salta" (testo) e "Avanti" (primario).

## Strumenti di modifica

- **Strumento** (`ToolButton`): cerchio da 48 dp `surface` con bordo `outline` e icona, nome sotto (12 sp, grassetto). Aperto: fondo `primaryContainer`, bordo e testo `accent`. Un pallino `primary` in alto a destra quando quello che fa è in uso sullo sticker.
- **Pagina dello strumento**: in alto `ToolHeader` (✕ a sinistra, nome dello strumento al centro, spunta a destra: cerchio 44 dp `primary`, icona `onPrimary`), sotto lo sticker grande (max 380 dp), ↶ ↷ a destra, poi le scelte. Niente card: le scelte stanno sullo sfondo della pagina.
- **Forma** (`ShapeTile`): riquadro alto 72 dp (raggio 12) con la sagoma, il nome sotto; tre per riga. Sullo sticker la forma ha il contorno tratteggiato `primary` e quattro maniglie tonde bianche bordate `primary`.
- **Scelta grande** (`BigChoice`): due per riga, alte 52 dp con icona e nome; scelta piena `onBackground`, altrimenti `surface` con bordo.
- **Icona tonda** (`RoundIcon`): cerchio 40 dp `surface` con bordo `outline`; spenta, icona `outline`. Così sono ↶ ↷ (`UndoButtons`).
- **Font** (`FontChip`): pillola col nome scritto nel suo font; scelto, piena `onBackground`. La fila scorre in orizzontale sopra i colori.
- **Stile della scritta** (`TextStyleButton`): cerchio 40 dp con una «A» disegnata nello stile attuale (bordo, riquadro pieno, solo contorno); ogni tocco passa al successivo.
- **Cestino della scritta** (`TextBin`): cerchio 64 dp `danger` con cestino bianco, 76 dp quando la scritta ci passa sopra.
- **Colore** (`ColorSwatch`): cerchio pieno del colore con bordo `outline`; scelto, anello `accent` attorno. "Nessuno" è un cerchio vuoto barrato in `danger`. «Altro» (`OtherColorSwatch`) è un cerchio arcobaleno con un "+" bianco al centro, o il colore scelto dalla tavolozza.
- **Tavolozza** (`ColorSpectrum`): rettangolo alto 120 dp (raggio 12), arcobaleno da sinistra a destra, più chiaro in alto e più scuro in basso; il punto scelto è un cerchio del colore con bordo bianco.
- **Cursore** (`LabeledSlider`): titolo sopra (facoltativo), parole agli estremi, binario `primary` / `outline`.
- I colori principali di contorno e scritta (bianco, nero `#111111`, giallo `#FFD43B`, rosso `#FF5A5F`, blu `#2347FF`) sono dello sticker, non dell'interfaccia: stanno in `StickerColor`. Dalla tavolozza si può scegliere qualsiasi altro colore.

## Overlay di selezione

- **Barra unica** scura (raggio 8) con bordo da 3 dp del colore della cornice (`primary` mentre si sceglie, `recording` mentre si registra) e sopra una linguetta dello stesso colore con il nome dell'app, così si vede anche sulle app in tema scuro e si capisce che comanda la cornice. Icone a linea, ciascuna 44–48 dp: sposta · auto · foto · registra/ferma · chiudi. Lo stesso bordo ce l'hanno la maniglia per spostare e la barra di Auto (con la sua linguetta). "Foto" è nascosto durante la registrazione. "Auto" è nascosto durante la registrazione.
- **Cornice**: `primary` mentre si sceglie l'area, `recording` mentre si registra. Resta fuori dall'area registrata.
- **✕ della cornice**: tonda `primary` in alto a destra dentro la cornice, come quella delle aree confermate; c'è solo con almeno un'area confermata e toglie la cornice.
- **Sfocato**: fuori dalle aree la pagina è sfocata con un velo scuro leggero (solo scurita dove Android non sfoca), solo quando la cornice non c'è (aree confermate sole) e durante la registrazione; mai mentre la cornice si può spostare.
- **Maniglia** di ridimensionamento tonda sull'angolo in basso a destra (nascosta durante la registrazione).
- **Contatore dei secondi** accanto al pulsante ferma, visibile solo in registrazione.
- **Aree trovate (modalità Auto)**: rettangolo riempito `primary` al 38%, senza bordo (il bordo è della cornice), non toccabile; al centro un'etichetta bianca "N · Tocca per usarla" (solo il numero se l'area è stretta), alta almeno 48 dp, che è l'unico punto che seleziona l'area; barra scura in basso con titolo, suggerimento e pulsante a contorno "A mano". Mai insieme alla cornice.
