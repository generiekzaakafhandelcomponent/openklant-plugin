# Release notes

Overzicht van wijzigingen per versie van de Open Klant-plugin.

## Nog niet uitgebracht

- **`klant:emailadres` en `klant:telefoonnummer`.** De value resolver geeft nu ook het e-mailadres en het
  telefoonnummer dat de klant het laatst voor de zaak heeft opgegeven, zodat een dossier daar geen eigen kopie van hoeft
  te bewaren. Zie `plugin.md` voor de volgorde. `OpenKlantService` heeft de nieuwe methode
  `getContactgegevens` (met een standaardimplementatie).
- **`klant:contactgegevensHistorie`.** Wanneer en door wie het e-mailadres en telefoonnummer voor de zaak zijn toegevoegd
  of gewijzigd, als platte lijst voor een tabel in een formulier of dossiertab.
- **`klant:klantcontactenOverzicht`.** De klantcontacten van de zaak als platte lijst om te tonen, ook met wie er contact
  was, wat die persoon opgaf, of er nog een interne taak openstaat en op welk klantcontact het volgt. Alles in een
  verzoek. `klant:klantcontacten` en `klant:klantcontactenOrNull` zijn niet gewijzigd. `OpenKlantService` heeft de nieuwe
  methode `getKlantcontactenOverzicht` (met een standaardimplementatie die een fout geeft).

## 3.0.0

Vereist Valtimo 13.58.0 of hoger. De plugin is bijgewerkt naar Spring Boot 4 en Jackson 3 en werkt daardoor niet
meer met eerdere Valtimo-versies.

## 2.9.0

- **Zoekwaarden worden volledig gecodeerd.** Filterwaarden in `queryParams` (en de filters voor klantcontacten) gaan
  als URI-variabele naar Open Klant. Een `+` kwam eerder aan als spatie, een `&` begon een nieuwe parameter en een `{`
  gaf een fout. Let op: wie een waarde zelf al codeerde (bijvoorbeeld `%2B` voor `+`), moet dat weghalen; anders wordt
  de waarde dubbel gecodeerd. Lege filters voor klantcontacten worden niet meer meegestuurd.
- **Alle pagina's voor digitale adressen en klantcontacten.** `get-digitale-adressen` met een filter en het ophalen
  van klantcontacten (onder meer de contactgeschiedenis) gaven alleen de eerste 100 resultaten. Nu komen alle pagina's
  terug, zoals bij de andere lijstacties. `get-digitale-adressen` zonder filter geeft nog steeds alleen de eerste
  pagina.
- **Gewijzigd gedrag bij meer dan 100 pagina's.** Alle lijstacties die alle pagina's ophalen, geven nu een fout als er
  meer dan 100 pagina's zijn. Voorheen kapte de plugin de lijst daar stil af (alleen een melding in het log), en
  rekende een proces verder met een onvolledige lijst. Filter verder, of haal met `page` één pagina op. Een resultaat
  dat tijdens het ophalen naar de volgende pagina verschuift (doordat er intussen iets is aangemaakt), komt nu één keer
  terug in plaats van twee keer.
- **Organisatienaam en naamwijzigingen.** `create-partij` en `update-partij` hebben de nieuwe eigenschap
  `organisatienaam`. `update-partij` met een naam stuurt nu de soort partij mee; zonder soort negeerde Open Klant een
  naamwijziging stil. Lege naamdelen en `werkteVoorPartij` van een contactpersoon blijven behouden. Daarvoor haalt
  `update-partij` bij een naamwijziging of een `soortPartij` eerst de partij op (één extra verzoek). Een wissel tussen
  persoon en contactpersoon neemt de naam mee; een wissel van of naar organisatie zonder nieuwe naam geeft een fout,
  omdat Open Klant de naam per soort partij bewaart en de huidige naam anders verloren gaat.
- **Digitaal adres zonder partij.** `create-digitaal-adres` vraagt een partij, een betrokkene of allebei; voorheen
  was de partij verplicht. `isStandaardAdres` zonder partij geeft vooraf een duidelijke fout. In het
  configuratiescherm zijn de velden die Open Klant optioneel vindt nu ook optioneel.
- **`get-or-create-partij` voor organisaties.** Nieuwe eigenschappen `kvkNummer` en `organisatienaam`; precies één
  van `bsn` en `kvkNummer` moet een waarde hebben. Een KVK-nummer wordt bij elke soort partij gezocht, ook bij een
  persoon (eenmanszaak); zonder treffer wordt een organisatie aangemaakt. Let op: een lege BSN geeft nu een fout.
  Voorheen gaf Open Klant dan alle personen terug en nam de plugin de eerste. Een BSN of KVK-nummer moet bij één en
  dezelfde identificator horen; Open Klant filtert de velden los, waardoor een partij met die cijfers in een andere
  identificator voorheen ook als treffer gold. Maken twee processen tegelijk dezelfde partij aan, dan krijgen ze
  allebei dezelfde partij in plaats van een fout. `OpenKlantService` heeft de nieuwe methode `getOrCreateOrganisatie`
  (met een standaardimplementatie).
- **Nieuwe actie `get-or-create-digitaal-adres`.** Geeft het bestaande adres van de partij (of betrokkene) terug of
  maakt het aan, en vergelijkt na normaliseren: hoofdletters in e-mail en de schrijfwijze van telefoonnummers
  (`06 12 34 56 78`, `+31612345678`, `612345678`) leveren geen dubbel adres meer op. Een nieuw telefoonnummer wordt
  zonder scheidingstekens bewaard, een buitenlands nummer met `+` (E.164). GZAC-processen zoeken en maken hetzelfde
  adres na elkaar aan, onder een slot in de GZAC-database (PostgreSQL advisory lock), ook met meerdere
  GZAC-instanties; op MySQL alleen binnen één instantie.
  Een dubbel door een systeem buiten GZAC wordt achteraf opgeruimd. De plugin gebruikt hiervoor de `DataSource` van
  GZAC.
  `OpenKlantService` heeft de nieuwe methode `getOrCreateDigitaalAdres` (met een standaardimplementatie).

## 2.8.2

Bugfix: updateDigitaleAdressenForPartij was overbodig & de patchPartij call resulteerde in een Bad Request vanuit 
OpenKlant. Foutieve patchPartij overload is weggehaald, updateDigitaleAdressenForPartij is weggehaald. De functionele 
werking van createAndStoreNewPartij / updateExistingPartij is hetzelfde gebleven.

## 2.8.1

Ondersteuning voor Valtimo 13.48.0.

## 2.8.0

Alle resources van de klantinteracties-API zijn nu als plugin-actie beschikbaar. Waar de plugin eerder 10 acties had,
zijn dat nu 67.

## 2.7.0

De Open Klant-plugin vereist geen ENV-variabelen meer. De klantinteracties-URL en het token worden nu runtime uit de
plugin-configuratie gehaald.

## 2.6.2

Fix voor 'Registreer nieuw klantcontact': de instelling 'Heeft betrokkene' werd niet opgeslagen in de
proceskoppeling, waardoor de service task altijd faalde.

## 2.6.1

Ondersteuning voor Valtimo 13.42.0.

## 2.6.0
Voor aanmaken van een klantcontact, character limiet voor "reactie" en de "metadata" values verhoogd naar 4000 en 255 tekens. 

## 2.5.0
Acties toegevoegd om digitale adressen aan te maken, op te halen en bij te werken, met aanvullende documentatie.

## 2.4.0
Verbeteringen aan het aanmaken van partijen en aan het procesverloop bij klantcontact.

## 2.3.3
Vertaling- en configuratieschermfix voor Open Klant v2.3.3.

## 2.3.1
Hotfix voor de authenticatie-header bij REST-calls op Valtimo v13.

## 2.0.0
Nieuwe release op Valtimo v13, gebaseerd op de v12-versie van de plugin.

## 1.1.2
Configuratiemetadata toegevoegd en Maven-naam en -beschrijving rechtgezet.

## 1.0.0
Eerste publieke release: klantgegevens beheren in Open Klant.
