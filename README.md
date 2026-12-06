# ASAP — Automatska Semantička Analiza Proizvoda

U prodavnici često držimo proizvod o kojem ne znamo dovoljno: deklaracija je na stranom jeziku, a slični proizvodi
drugih proizvođača nisu na vidiku. ASAP je mobilna aplikacija koja na to odgovara za nekoliko sekundi. Korisnik
skenira barkod, a aplikacija pokaže šta je proizvod i ponudi desetak sličnih, ali međusobno različitih proizvoda.
Što više proizvoda korisnik pogleda, to preporuke više odgovaraju njegovim interesovanjima, i uz svaku piše zašto je
predložena. Preporuke se mogu oceniti, a korisnik na mapi vidi kojim vrstama proizvoda najviše pripada.

Aplikacija „razume“ proizvode po značenju njihovog opisa, a ne po tačnom nazivu, pa povezuje i proizvode opisane na
različitim jezicima. Podaci potiču iz otvorenih, javno dostupnih baza proizvoda. Aplikacija ne traži nalog, a istorija
pregleda ostaje samo na telefonu korisnika. Svaki deo sistema zasnovan na veštačkoj inteligenciji proveren je merenjem
pre nego što je uključen u aplikaciju.

Ceo opis rešenja, korišćenih tehnologija i podataka, razvoja i rezultata nalazi se u izveštaju, u folderu
[`report/`](report/).

## Kako radi

```mermaid
flowchart LR
    A["Skeniranje<br/>barkoda ili naziv"] --> B["Proizvod<br/>naziv, brend, kategorija"]
    B --> C["Slični proizvodi<br/>po značenju opisa"]
    C --> D["Lični izbor<br/>prema pregledanim<br/>proizvodima"]
    D --> E["Deset raznovrsnih<br/>preporuka, svaka<br/>sa razlogom"]
    E -. "ocene sviđa mi se / ne sviđa mi se" .-> D
```

Svaki proizvod je tačka u prostoru značenja, pa slični proizvodi leže blizu jedni drugima. Na slici je taj prostor
sveden na dve dimenzije: sivo su proizvodi, zeleno 150 kategorija proizvoda, a narandžasta zvezda je primer korisnika
koji je gledao hranu za ljubimce i šampone.

<p align="center"><img src="report/slike/pca-mapa.png" width="720" alt="Mapa kategorija proizvoda"></p>

## Aplikacija

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/1-skeniranje.png" width="250" alt="Skeniranje"><br><sub>Skeniranje barkoda ili unos naziva</sub></td>
    <td align="center"><img src="docs/screenshots/2-proizvod.png" width="250" alt="Proizvod"><br><sub>Proizvod i njegova kategorija</sub></td>
    <td align="center"><img src="docs/screenshots/3-preporuke.png" width="250" alt="Preporuke"><br><sub>Raznovrsne preporuke, svaka sa razlogom</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/4-pretraga.png" width="250" alt="Pretraga"><br><sub>Pretraga po nazivu</sub></td>
    <td align="center"><img src="docs/screenshots/5-mapa.png" width="250" alt="Mapa kategorija"><br><sub>Mapa kategorija i položaj korisnika</sub></td>
    <td align="center"><img src="docs/screenshots/6-analitika.png" width="250" alt="Analitika"><br><sub>Najčešće kategorije i aktivnost</sub></td>
  </tr>
</table>
