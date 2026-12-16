# 4. Arhitektura i oblikovanje

| Arhitekturni pogled | Ključno inženjersko pitanje | Primijenjeni model ili dijagram |
| :--- | :--- | :--- |
| **Strategija rješenja** | Koji stil i temeljne odluke određuju program? | Tablica odluka (odjeljak 4.1) |
| **Struktura podsustava** | Koji su glavni dijelovi i kako komuniciraju? | Dijagram komponenata |
| **Model podataka** | Kako su strukturirani trajni podaci programa? | Relacijski ER dijagram |
| **Struktura koda** | Kako su dodijeljene odgovornosti i ključne klase? | Reprezentativni dijagram razreda |
| **Dinamičko ponašanje** | Kako moduli surađuju pri obradi ključnih transakcija? | sekvencijski dijagram |
| **Stanja sustava** | Kako ključni domenski objekt mijenja svoja stanja? | Dijagram stanja |
| **Fizički razmještaj** | Na kojim se izvršnim čvorovima program izvodi? | Dijagram razmještaja (poglavlje 6) |

## 4.1 Ključne arhitekturne odluke

| Odluka | Razmatrana alternativa | Projektno specifično obrazloženje i kompromis |
| --- | --- | --- |
| Razvoj poslužiteljskog dijela u Javi uz Spring Boot | Korištenje drugog programskog jezika i odgovarajućeg radnog okvira | Java uz Spring Boot odabrana je za razvoj poslužiteljskog dijela aplikacije. Backend će obrađivati zahtjeve korisnika, provoditi poslovna pravila i upravljati pristupom podacima. Takav pristup omogućuje organiziranu strukturu aplikacije i odvajanje poslužiteljske obrade od korisničkog sučelja. Odabir ovog rješenja zahtijeva razvoj i održavanje zasebnog poslužiteljskog dijela te dobro poznavanje mogućnosti Spring Boot radnog okvira |
| Razvoj prototipa poslužiteljskog dijela u TypeScriptu | Direktan razvoj poslužiteljskog dijela bez prototipa | TypeScript je odabran jer se mogao lako koristiti sa SvelteKit-om. Prototip se radio jer bi time smanjili moguće buduće probleme u razvoju poslužiteljskog dijela. | 
| Razvoj korisničkog sučelja korištenjem Sveltea i SvelteKita | Korištenje drugog frameworka za razvoj korisničkog sučelja | Svelte i SvelteKit odabrani su za razvoj korisničkog sučelja aplikacije KrvnaVeza. Omogućuju izradu interaktivnog i responzivnog sučelja za darivatelje, djelatnike transfuzijskih centara i organizatore akcija. Frontend će komunicirati s poslužiteljskim dijelom putem API-ja. Odabir zahtijeva upoznavanje s načinom rada odabranih tehnologija. |
| Komunikacija frontenda i backenda putem API-ja | Izravno povezivanje korisničkog sučelja s bazom podataka | Frontend komunicira s backendom putem API-ja, dok backend upravlja pristupom bazi podataka. Takav pristup posebno je prikladan za KrvnaVeza jer sustav ima različite korisničke uloge, obrađuje osjetljive osobne podatke darivatelja i provodi poslovna pravila vezana uz rezervacije termina i podobnost darivatelja. Backend omogućuje centraliziranu provjeru ovlasti i obradu zahtjeva. Ovakav pristup zahtijeva dodatni razvoj i održavanje API-ja te usklađivanje komunikacije između korisničkog sučelja i poslužiteljskog dijela. |
| Korištenje relacijske baze podataka PostgreSQL | Korištenje dokumentno orijentirane baze podataka | PostgreSQL odabran je zbog međusobne povezanosti podataka o darivateljima, transfuzijskim centrima, terminima, rezervacijama, darivanjima i zalihama krvi. Relacijski model omogućuje definiranje veza između tablica, korištenje primarnih i stranih ključeva te očuvanje referencijalne cjelovitosti podataka. Korištenje relacijske baze zahtijeva pažljivo definiranje strukture tablica i odnosa među podacima, a njihove promjene potrebno je uskladiti s promjenama zahtjeva sustava. |
| Prijava korisnika putem Googlea korištenjem OpenID Connecta i OAuth 2.0 | Samostalna implementacija prijave i upravljanja korisničkim vjerodajnicama | Google je odabran kao vanjski pružatelj identiteta jer omogućuje prijavu postojećim Google računom. Time se izbjegava potreba za samostalnim upravljanjem korisničkim lozinkama. Aplikacija će zasebno upravljati korisničkim ulogama i ovlastima. Prijava ovisi o dostupnosti Googleove usluge i njezinim uvjetima korištenja. |

**Analiza odluka:** Arhitektura sustava KrvnaVeza temelji se na odvajanju korisničkog sučelja, poslužiteljskog dijela i baze podataka. Korisničko sučelje razvijat će se korištenjem Sveltea i SvelteKita, dok će se poslužiteljski dio razvijati u Javi uz Spring Boot. Komunikacija između tih dijelova odvijat će se putem API-ja. Za trajnu pohranu podataka odabran je relacijski model koji omogućuje povezivanje podataka o darivateljima, transfuzijskim centrima, terminima, rezervacijama, darivanjima i zalihama krvi, a za njegovu implementaciju koristit će se PostgreSQL. Ovakva arhitektura omogućuje jasno razdvajanje odgovornosti između korisničkog sučelja, poslužiteljskog dijela i baze podataka. Prijava korisnika ostvarit će se putem Googlea korištenjem OpenID Connecta i OAuth 2.0, dok će se korisničkim ulogama i ovlastima zasebno upravljati unutar aplikacije.

## 4.2 Gradivni blokovi i UML dijagram komponenata

**Cilj:** Prikazati logičku podjelu programa na komponente, njihova sučelja i vanjske integracije. Dijagram komponenata prikazuje logičku organizaciju, dok dijagram razmještaja prikazuje fizičko izvođenje. Ovaj prikaz ažurirajte kako sustav poprima konačan oblik.

**Dijagram komponenata:** [Ugradite čitljiv UML dijagram komponenata.]  
**PlantUML izvor:** [Poveznica na odgovarajuću `.puml` datoteku.]

| Komponenta | Odgovornost | Razlog za ovu granicu |
| --- | --- | --- |
|  |  |  |

Započnite crtanjem granice oko predloženog sustava. Unutar nje prepoznajte dijelove s različitim odgovornostima; planiranu bazu podataka aplikacije smjestite unutar granice, a usluge trećih strana izvan nje. Važne veze označite podatkom ili uslugom koja njima prolazi. Logička komponenta može biti modul unutar jedne poslužiteljske aplikacije: zaseban pravokutnik ne znači zasebno postavljenu uslugu. Tijekom implementacije ažurirajte dijagram kada se promijene odgovornosti ili veze. U završnoj inačici čitatelj treba moći povezati njegove dijelove s kodom. Dijagram razmještaja odgovara na pitanje gdje se ti dijelovi stvarno izvode.

## 4.3 Model podataka i oblikovanje razreda

### 4.3.1 ER dijagram i model podataka

![ER dijagram KrvnaVeza](./assets/diagrams/4-2-KrvnaVeza-data-ERD.svg)

[Puni SVG za povećavanje](./assets/diagrams/4-2-KrvnaVeza-data-ERD.svg) · [PlantUML izvor](./puml/4-2-KrvnaVeza-data-ERD.puml) · [Analiza modela](./ER-model.md)

**Implementacija:** [db/schema.sql](../db/schema.sql). Relacijski model prikazuje svih 25 tablica, 150 stupaca i 41 strani ključ postojeće sheme, s primarnim ključevima, obveznošću i kardinalnostima. Primjerice, darivatelj ima 0..N rezervacija, a svaka rezervacija pripada jednom darivatelju. Rezervacija ima točno jednu lokaciju: centar ili terensku akciju; to XOR pravilo nadopunjuje dvije pojedinačne veze 0..1. Analiza modela opisuje složena ograničenja, izvedene poglede i razlike između definicije baze i još nedovršenih poslovnih procesa. Ovo je model pohranjenih podataka, odvojen od UML razreda u nastavku.

### 4.3.2 Reprezentativni UML dijagram razreda

**Dijagram razreda:**

![UML dijagram razreda za UC-11 i UC-12](./assets/diagrams/4-3-KrvnaVeza-domain-CD.svg)

**PlantUML izvor:** [4-3-KrvnaVeza-domain-CD.puml](./puml/4-3-KrvnaVeza-domain-CD.puml)

**Referenca na kod pri završnom pregledu:** Poveznicu na implementaciju dodati nakon njezina dovršetka.


**Analiza dijagrama:** `Darivatelj` rezervira termine darivanja i daruje krv, dok `DjelatnikCentra` evidentira dolaske, odgode i prikupljene doze u pripadajućem centru. `Rezervacija` sadrži podatke o terminu i statusu darivanja, a lokacija može biti centar ili terenska akcija. Povezana `Samoprocjena` obuhvaća pitanja i odgovore kojima se procjenjuje podobnost darivatelja. `OdgodaDarivanja` evidentira privremene i trajne odgode. `ObradaDolaskaService` koordinira obradu dolaska darivatelja, dok `EvidencijaDozeService` upravlja evidentiranjem, testiranjem i izdavanjem prikupljenih doza. `DozaKrvi` sadrži podatke o prikupljenoj dozi i njezinu statusu, a `ZalihaCentra` prikazuje stanje zaliha prema krvnim grupama i definiranim pragovima. `ZapisPristupa` služi za evidenciju pristupa podacima, a `Obavijest` za obavještavanje korisnika. Repozitoriji definiraju operacije pohrane i dohvaćanja podataka. Dijagram prikazuje raspodjelu odgovornosti između aplikacijskog i domenskog sloja te predstavlja prijedlog oblikovanja koji je potrebno uskladiti sa završnom implementacijom.

## 4.4 Ponašanje tijekom izvođenja

**Cilj:** Objasniti jednu važnu interakciju među dijelovima koji se izvode i životni ciklus jednog smislenog objekta. Odaberite primjere koji otkrivaju odluke ili neuspješne putove umjesto izrade dijagrama za svaku CRUD radnju.

### 4.4.1 Reprezentativni UML sekvencijski dijagram

**Cilj:** Prikazati redoslijed poruka za jedan reprezentativni scenarij i odgovore na važnu alternativu.

**Scenarij:** UC-11 - provjera QR koda i evidencija dolaska (koraci 1-2 i alternativa 1a).

![Sekvencijski dijagram dolaska darivatelja](./assets/diagrams/4-4-KrvnaVeza-check-in-SD.svg)

[Puni SVG](./assets/diagrams/4-4-KrvnaVeza-check-in-SD.svg) · [PlantUML izvor](./puml/4-4-KrvnaVeza-check-in-SD.puml) · [Analiza, izvori i status implementacije](./UML-ponasanje.md)

**Analiza dijagrama:** Prijavljen djelatnik skenira QR kod. Sučelje, `ObradaDolaskaService`, `RezervacijaRepository` i `Rezervacija` surađuju pri provjeri rezervacije i prijelazu `RESERVED → ARRIVED`. Fragmenti `alt` odvajaju nevaljan ili nepoznat kod, neovlašten pristup, pogrešno stanje te uspješnu i neuspješnu pohranu. Potvrda dolaska slijedi tek nakon uspješne transakcije. Pristup upitniku pripada sljedećem koraku UC-11 i zahtijeva zapis u dnevniku pristupa.

**Status:** Ciljno oblikovanje prema zahtjevima i timskim razredima. Početni backend sadrži nazive razreda i operacija, ali obrada QR-a, provjere ovlasti i transakcijski tijek još nisu dovršeni. Dijagram ne predstavlja dokaz već implementiranog ponašanja.

### 4.4.2 Reprezentativni UML dijagram stanja

**Cilj:** Prikazati važna stanja jednog domenskog objekta ili eksplicitno upravljanog načina rada sustava te događaje ili uvjete koji ih mijenjaju.

**Vlasnik stanja i razlog odabira:** Jedna `Rezervacija`, pohranjena u `Appointment`; stanje određuje `AppointmentStatus`. Njezin životni ciklus povezuje rezerviranje i otkazivanje s dolaskom, pregledom i ishodom darivanja (UC-05, UC-06, UC-11). Svih osam stanja iz zadatka imaju odgovarajuće vrijednosti u SQL-u.

![Dijagram stanja rezervacije](./assets/diagrams/4-5-KrvnaVeza-appointment-SM.svg)

[Puni SVG](./assets/diagrams/4-5-KrvnaVeza-appointment-SM.svg) · [PlantUML izvor](./puml/4-5-KrvnaVeza-appointment-SM.puml) · [Tablica prijelaza i granice implementacije](./UML-ponasanje.md)

**Analiza dijagrama:** Redovni put je `RESERVED → ARRIVED → SCREENING → DONATING → FINISHED`. Iz rezerviranog stanja moguće je pravodobno otkazivanje ili evidentiranje nedolaska, a iz pregleda odbijanje uz razlog i odgodu. Uvjeti i učinci nalaze se na prijelazima; završni čvor označava završetak ciklusa, ne brisanje podataka. Doza krvi nakon darivanja ima zaseban ciklus u UC-12. Parametri pravila preuzeti su iz `Constants`; razlika između mjeseca iz zadatka i 30 dana iz sheme navedena je u analizi.

**Status:** Zahtijevani poslovni model. SQL provodi popis stanja, redovno otkazivanje i vremenske oznake, ali provjera svih dopuštenih prijelaza i pripadajućih učinaka još zahtijeva implementaciju.

## 4.5 Zapisi arhitekturnih odluka

**Cilj:** Sačuvati razloge i obrazložiti odabrane važne arhitekturne odluke kada tablica u odjelku 4.1 nije dovoljna za očuvanje konteksta, razmatranih alternativa i prihvaćenih kompromisa.

Napišite nekoliko ADR-a za važne odluke čije obrazloženje, alternative i kompromis treba sačuvati. Ostale arhitekturne odluke dovoljno je zabilježiti u tablici.

**Detaljni zapis arhitekturne odluke (engl. Architecture Decision Record, ADR), kada odluka zahtijeva dodatno objašnjenje:**

### ADR-01: Prijava putem Google računa

| Polje | Zapis odluke |
| --- | --- |
| Kontekst i cilj | Korisnici se moraju prijaviti prije korištenja zaštićenih funkcionalnosti, a sustav obrađuje osjetljive osobne podatke. |
| Kriteriji odluke | Korištenje vanjskog pružatelja identiteta i izbjegavanje pohrane lozinki. |
| Razmatrane alternative | Vlastita prijava e-poštom i lozinkom. |
| Odluka i obrazloženje | Prijava putem Googlea (OpenID Connect / OAuth 2.0). Aplikacija ne pohranjuje lozinke, ali prijava ovisi o dostupnosti Googlea i korisnik mora imati Google račun. |
| Status | Prihvaćeno. |

ADR pišite samo za odluku čije će obrazloženje ostati važno i nakon promjene implementacije. Značajna promjena odluke može se zabilježiti novim ADR-om koji zamjenjuje stari; rutinski odabiri alata ne trebaju detaljne zapise. Promjene dogovorenog opsega pripadaju zahtjevima i njihovoj povijesti promjena; povratna informacija o zadatku ostaje uz odgovarajući zadatak.

## 4.6 Zajednička pravila oblikovanja (engl. Cross-cutting concerns)

**Cilj:** Prepoznati i opisati globalna pravila i mehanizme oblikovanja koji se primjenjujuju u više dijelova aplikacije, navesti gdje se planira primijeniti i ažurirati objašnjenje kako implementacija poprima konačan oblik. Uključite samo pravila koja su važna za ovaj projekt.

**Implementirani mehanizmi:**

| Aspekt | Mehanizam | Pravilo | Mjesto primjene |
| --- | --- | --- | --- |
| Sigurnost | Prijava putem vanjskog pružatelja identiteta | Korisnik se prijavljuje Google računom; aplikacija ne pohranjuje lozinke. | SvelteKit prototip (Better Auth). |
| Cjelovitost podataka | Ograničenja `CHECK` i `UNIQUE` | Baza odbija npr. nepoznatu krvnu grupu, neispravan format e-pošte i kapacitet termina koji nije veći od nule. | `db/schema.sql`. |

## 4.7 Arhitekturni rizici i tehnički dug

**Cilj:** Navesti stvarne tehničke ili domenske rizike i svjesno prihvaćene kompromise oblikovanja, njihove posljedice i način na koji ih tim obrađuje.

**Tehnički rizici i dug**

| Rizik ili kompromis | Posljedica | Odgovor na rizik  |
| --- | --- | --- |
| *Npr. Pohrana slika u lokalni file sustav* | *Pri ponovnom pokretanju kontejnera slike će biti izgubljene.* | *Prihvaćeni tehnički dug za demo verziju. U budućnosti planirana migracija na S3 (AWS).* |
| *Npr. Nepostojanje paginacije na API-ju* | *Moguće usporenje klijenta pri dohvaćanju velike količine podataka iz baze.* | *Ograničen broj testnih unosa. Dodavanje paginacije ostavljeno za sljedeću iteraciju.* |
|  |  |  |

**Poslovni ili domenski rizici, ako su značajni**

| Rizik | Posljedica | Odgovor na rizik |
| --- | --- | --- |
|  |  |  |

---


>**Završna provjera:** Usporedite dijagrame komponenata, podataka, razreda, sekvencijski dijagram i dijagram stanja s implementiranim kodom, ponašanjem aplikacije i stvarnim razmještajem. Ažurirajte zastarjele opise oblikovanja i objasnite svaku važnu razliku koja ostaje; poveznice na odgovarajući kod ili ispitivanja korisne su kada odgovaraju na konkretno pitanje.
