# Open Klant

## Omschrijving

De Open Klant plug-in verzorgt:

- Plug-in acties:
    - Het opslaan van partij op basis van voor- en achternaam, e-mailadres, bsn en zaaknummer.
    - Het ophalen van klantcontacten
    - Ophalen, aanmaken, bijwerken en verwijderen van elke klantinteracties-resource
- Value resolver:
    - `klant:klantcontacten`
    - `klant:klantcontactenOrNull`
    - `klant:klantcontactenOverzicht`
    - `klant:emailadres`
    - `klant:telefoonnummer`
    - `klant:contactgegevensHistorie`
- Custom tabblad component:
    - Het tonen van klantcontacten

Het communiceert met een Open Klant (v2) implementatie.

## Plug-in properties:

* Open Klant klantinteracties URL (_bv. https://openklant.gemeente.nl/klantinteracties/api/v1/_)

* Open Klant Token

Een algemene beschrijving van het configureren van plug-ins vind je
hier:[https://docs.valtimo.nl/features/plugins#configuring-plugins](https://docs.valtimo.nl/features/plugins#configuring-plugins)

De configuratie kan ook worden geautodeployed. Voorbeeld `*.pluginconfig.json`:

```json   
{
    "id": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "title": "Open Klant",
    "pluginDefinitionKey": "openklant",
    "properties": {
        "klantinteractiesUrl": "https://openklant.gemeente.nl/klantinteracties/api/v1/",
        "token": "${OPENKLANT_AUTHORIZATION_TOKEN}"
    }
}   
```

Elke waarde kan een `${ENV_VARIABELE}`-placeholder zijn. Gebruik dit voor het token, zodat het niet in de repository
terechtkomt.

## Opslaan partij:

![opslaan partij configuratie](img/opslaan-contactinfo-in-openklant.png)

Voorbeeld `*.processlink.json`:

```json
{
    "activityId": "Activity_OpslaanPartij",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "store-contact-info",
    "actionProperties": {
        "bsn": "doc:/persoonsgegevens/bsn",
        "firstName": "doc:/persoonsgegevens/voornaam",
        "inFix": "doc:/persoonsgegevens/tussenvoegsel",
        "lastName": "doc:/persoonsgegevens/achternaam",
        "emailAddress": "doc:/contactgegevens/emailadres",
        "caseNumber": "zaak:identificatie"
    },
    "processLinkType": "plugin"
}
```

## Versturen van klantcontact

![versturen klantcontact](img/versturen-klantcontact.png)

Voorbeeld `*.processlink.json`

```json
{
    "activityId": "verstuurKlantcontact",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "register-klantcontact",
    "actionProperties": {
        "hasBetrokkene": true,
        "kanaal": "doc:/klantcontact/kanaal",
        "onderwerp": "doc:/klantcontact/onderwerp",
        "inhoud": "doc:/klantcontact/inhoud",
        "vertrouwelijk": "doc:/klantcontact/vertrouwelijk",
        "taal": "doc:/klantcontact/taal",
        "plaatsgevondenOp": "doc:/klantcontact/plaatsgevondenOp",
        "partijUuid": "doc:/klantcontact/betrokkene/partijUuid",
        "voorletters": "doc:/klantcontact/betrokkene/voorletters",
        "voornaam": "doc:/klantcontact/betrokkene/voornaam",
        "voorvoegselAchternaam": "doc:/klantcontact/betrokkene/voorvoegselAchternaam",
        "achternaam": "doc:/klantcontact/betrokkene/achternaam"
    },
    "processLinkType": "plugin"
}
```

zonder betrokkene:

```json
{
    "activityId": "verstuurKlantcontactZonderBetrokkene",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "register-klantcontact",
    "actionProperties": {
        "hasBetrokkene": false,
        "kanaal": "doc:/klantcontact/kanaal",
        "onderwerp": "doc:/klantcontact/onderwerp",
        "inhoud": "doc:/klantcontact/inhoud",
        "vertrouwelijk": "doc:/klantcontact/vertrouwelijk",
        "taal": "doc:/klantcontact/taal",
        "plaatsgevondenOp": "doc:/klantcontact/plaatsgevondenOp"
    },
    "processLinkType": "plugin"
}
```

## Instellen van standaard digitaal adres

![Zet standaard digitaal adres](img/zet-standaard-digitaal-adres.png)
Bij het instellen van een standaard digitaal adres wordt het volgende gedaan:

- Er wordt een nieuw digitaal adres aangemaakt
- Dit adres krijgt de referentie "PortaalVoorkeur"
- Het adres wordt aangevinkt als standaardadres
- Bij bestaande adressen van hetzelfde soort wordt de referentie "PortaalVoorkeur" verwijderd

Voorbeeld `*.processlink.json`

```json
    {
    "activityId": "zetStandaardDigitaalAdres",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "set-default-digitaal-adres",
    "actionProperties": {
        "resultPvName": "digitaalAdresUuid",
        "partijUuid": "doc:/partijUuid",
        "adres": "doc:/apiRequest/setDefaultDigitaalAdres/apiRequest/adres",
        "soortDigitaalAdres": "doc:/apiRequest/setDefaultDigitaalAdres/soortDigitaalAdres",
        "verificatieDatum": "doc:/apiRequest/setDefaultDigitaalAdres/verificatieDatum"
    },
    "processLinkType": "plugin"
}
```

## Digitale Adressen ophalen

![Digitale adressen ophalen](img/haal-digitale-adressen-op.png)

Hiermee kan een lijst van digitale adressen opgehaald worden.

Het `resultPvName`-veld is verplicht, maar ook het gebruik van `queryParams` wordt sterk aangeraden. Met een filter
haalt de plugin alle pagina's op, zodat ook een partij met meer dan 100 adressen volledig terugkomt. Zonder filter
(alleen `page` of `pageSize`, of niets) haalt de plugin alleen de eerste pagina op, zoals voorheen: alle adressen uit
Open Klant in één procesvariabele is nooit de bedoeling. Geef je zelf `page` mee, dan wordt precies die pagina opgehaald.

`queryParams` moeten als volgt geformatteerd worden:

```json
[
    {
        "key": "verstrektDoorPartij__partijIdentificator__objectId",
        "value": "053799793"
    },
    {
        "key": "soortDigitaalAdres",
        "value": "email"
    }
]
```

In dit bovenstaande voorbeeld wordt gefilterd op een specifiek `verstrektDoorPartij__partijIdentificator__objectId`,
oftewel BSN, en op het `email`-adrestype. Zie voor een complete lijst van mogelijk
queryParams <a href='https://redocly.github.io/redoc/?url=https://raw.githubusercontent.com/maykinmedia/open-klant/2.16.0/src/openklant/components/klantinteracties/openapi.yaml#tag/digitale-adressen/operation/digitaleadressenList' target='_blank'>
de Open-Klant-API-docs</a>.

Hieronder een voorbeeld van een proceskoppeling voor het ophalen van digitale adressen:

```json
{
    "activityId": "haalDigitaleAdressenOp",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "get-digitale-adressen",
    "actionProperties": {
        "resultPvName": "digitaleAdressen",
        "queryParams": "doc:/apiRequest/getDigitaleAdressen/queryParams"
    },
    "processLinkType": "plugin"
}
```

## Digitaal Adres aanmaken

![Digitaal adres aanmaken](img/maak-digitaal-adres-aan-1.png)
![Digitaal adres aanmaken](img/maak-digitaal-adres-aan-2.png)
Een nieuw digitaal adres kan worden aangemaakt met de onderstaande proceskoppeling. De volgende velden zijn verplicht:

- `resultPvName` (in deze procesvariabele wordt het resultaat opgeslagen)
- `adres`
- `soortDigitaalAdres` (`email`, `telefoonnummer` of `overig`)
- `verstrektDoorPartij`, `verstrektDoorBetrokkene` of allebei. Een adres van alleen een betrokkene is bijvoorbeeld
  het e-mailadres dat iemand zonder BSN of KVK-nummer bij een klantcontact opgaf. `isStandaardAdres` kan alleen bij
  een adres van een partij; Open Klant weigert het anders.

```json
{
    "activityId": "maakDigitaalAdresAan",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "create-digitaal-adres",
    "actionProperties": {
        "resultPvName": "digitaalAdres",
        "verstrektDoorBetrokkene": "doc:/apiRequest/createDigitaalAdres/verstrektDoorBetrokkene",
        "verstrektDoorPartij": "doc:/partijUuid",
        "adres": "doc:/apiRequest/createDigitaalAdres/adres",
        "soortDigitaalAdres": "doc:/apiRequest/createDigitaalAdres/soortDigitaalAdres",
        "isStandaardAdres": "doc:/apiRequest/createDigitaalAdres/isStandaardAdres",
        "omschrijving": "doc:/apiRequest/createDigitaalAdres/omschrijving",
        "referentie": "doc:/apiRequest/createDigitaalAdres/referentie",
        "verificatieDatum": "doc:/apiRequest/createDigitaalAdres/verificatieDatum"
    },
    "processLinkType": "plugin"
}
```

## Digitaal adres ophalen of aanmaken

`get-or-create-digitaal-adres` geeft het adres terug dat de partij al heeft, of maakt het aan. Zonder partij wordt
gekeken naar de adressen van de betrokkene. Adressen worden na normaliseren vergeleken, zodat hetzelfde adres in een
andere schrijfwijze geen dubbel adres oplevert:

| Soort | Vergelijking |
|---|---|
| `email` | zonder spaties eromheen en zonder verschil in hoofdletters |
| `telefoonnummer` | zonder spaties, streepjes, punten en haakjes; `+31` en `0031` (met of zonder `(0)`) gelezen als `0`; negen cijfers die met `6` beginnen krijgen een `0` ervoor (`612345678` wordt `0612345678`); een buitenlands nummer met `00` of `+` wordt geschreven met `+` (`0032470123456` wordt `+32470123456`), behalve een nummer van minder dan 9 cijfers, dat houdt `00` |
| `overig` | zonder spaties eromheen |

Een nieuw e-mailadres of overig adres wordt bewaard zoals het is ingevoerd. Een nieuw telefoonnummer wordt bewaard in
de vergeleken vorm (bijvoorbeeld `0612345678` of `+32470123456`), omdat Open Klant geen spaties of streepjes in een
telefoonnummer accepteert. Open Klant staat na `+` 9 tot 15 cijfers toe en na `00` 7 tot 13; met `+` past dus elk
buitenlands nummer volgens E.164, en alleen een korter nummer krijgt `00`. Een bestaand adres wordt niet gewijzigd.
De UUID van het adres komt in `resultPvName`; `createdPvName` (optioneel) krijgt `true` als het adres nieuw is.

```json
{
    "activityId": "emailVastleggen",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "get-or-create-digitaal-adres",
    "actionProperties": {
        "verstrektDoorPartij": "pv:partijUuid",
        "adres": "doc:/contactgegevens/email",
        "soortDigitaalAdres": "email",
        "resultPvName": "emailUuid",
        "createdPvName": "emailAangemaakt"
    },
    "processLinkType": "plugin"
}
```

Open Klant kent geen unieke sleutel op het adres zelf. Twee processen die tegelijk hetzelfde adres vastleggen, zouden
het dus allebei kunnen aanmaken. Daarom zoekt en maakt de actie het adres aan onder een slot in de GZAC-database (een
PostgreSQL advisory lock per partij of betrokkene, soort en genormaliseerd adres). Dat slot geldt voor alle GZAC-instanties
die dezelfde database gebruiken. Het wordt in een processtap vastgehouden tot de transactie van die stap eindigt (tot
de volgende wachttoestand of asynchrone voortzetting in het proces), en PostgreSQL geeft het altijd vrij, ook bij een
fout of een verbroken verbinding. Een proces dat moet wachten, wacht in PostgreSQL zelf, tot 60 seconden
(`lock_timeout`, alleen tijdens het wachten). Daarna faalt de stap en probeert Operaton de job opnieuw. Wachten twee
transacties op elkaars slot (bijvoorbeeld twee processen die in één stap twee adressen in omgekeerde volgorde
vastleggen), dan beëindigt PostgreSQL er één na `deadlock_timeout` (standaard 1 seconde), die dan opnieuw wordt
geprobeerd.

Valtimo ondersteunt naast PostgreSQL ook MySQL. Op MySQL (of een andere database) geldt het slot alleen binnen één
GZAC-instantie en staat er bij de eerste aanroep een waarschuwing in de log. Draai je meerdere GZAC-instanties op
MySQL, dan blijft het opruimen hieronder de enige bescherming.

Welke weg de actie nam (bestaand adres gevonden, aangemaakt, slot binnen of buiten een transactie) staat op
DEBUG-niveau in de log: `logging.level.com.ritense.valtimoplugins.openklant.service=DEBUG` (als omgevingsvariabele
`LOGGING_LEVEL_COM_RITENSE_VALTIMOPLUGINS_OPENKLANT_SERVICE=DEBUG`).

Systemen buiten GZAC (een portaal, een formulier) vallen niet onder het slot. Maakt zo'n systeem op hetzelfde moment
hetzelfde adres aan, dan zoekt de actie na het aanmaken opnieuw, houdt zij het oudste adres en verwijdert zij het eigen,
nieuwere adres. Mislukt dat verwijderen, dan gaat het proces verder met het oudste adres en staat er een waarschuwing
in de log. Bestaande dubbele adressen worden niet opgeruimd.

Een eigen implementatie van het slot is mogelijk met een bean van het type `DigitaalAdresLock`.

## Digitaal Adres aanpassen

![Digitaal adres aanpassen](img/pas-bestaand-digitaal-adres-aan-1.png)
![Digitaal adres aanpassen](img/pas-bestaand-digitaal-adres-aan-2.png)

De enige velden die verplicht zijn:

- `resultPvName` (in deze procesvariabele wordt het resultaat opgeslagen)
- `digitaalAdresUuid` (de UUID van het Digitaal Adres dat je wilt aanpassen)

Verder is het natuurlijk logisch dat er een veld wordt megegeven met data die moet worden aangepast, maar dit is, om
flexibel te blijven, niet verplicht.

```json
{
    "activityId": "pasBestaandDigitaalAdresAan",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "update-digitaal-adres",
    "actionProperties": {
        "resultPvName": "digitaalAdres",
        "digitaalAdresUuid": "doc:/digitaalAdresUuid",
        "verstrektDoorBetrokkene": "doc:/apiRequest/updateDigitaalAdres/verstrektDoorBetrokkene",
        "verstrektDoorPartij": "doc:/partijUuid",
        "adres": "doc:/apiRequest/updateDigitaalAdres/adres",
        "soortDigitaalAdres": "doc:/apiRequest/updateDigitaalAdres/soortDigitaalAdres",
        "isStandaardAdres": "doc:/apiRequest/updateDigitaalAdres/isStandaardAdres",
        "omschrijving": "doc:/apiRequest/updateDigitaalAdres/omschrijving",
        "referentie": "doc:/apiRequest/updateDigitaalAdres/referentie",
        "verificatieDatum": "doc:/apiRequest/updateDigitaalAdres/verificatieDatum"
    },
    "processLinkType": "plugin"
}
```

## Alle klantinteracties-resources als plugin-actie

Naast de hierboven beschreven acties biedt de plugin voor elke resource van de klantinteracties-API een
generieke set acties.

Per resource zijn er vijf acties, met een vast patroon:

| Actie           | Sleutel              | Verplichte velden                        | Resultaat                             |
|-----------------|----------------------|------------------------------------------|---------------------------------------|
| Lijst ophalen   | `get-<meervoud>`     | `resultPvName`                           | JSON-array in de procesvariabele      |
| Ophalen op UUID | `get-<enkelvoud>`    | `uuid`, `resultPvName`                   | JSON-object in de procesvariabele     |
| Aanmaken        | `create-<enkelvoud>` | per resource, zie het configuratiescherm | UUID van het aangemaakte item         |
| Bijwerken       | `update-<enkelvoud>` | `uuid`, `resultPvName`                   | UUID van het bijgewerkte item         |
| Verwijderen     | `delete-<enkelvoud>` | `uuid`                                   | geen                                  |

Schrijfacties geven bewust alleen de UUID terug: de volledige response is een momentopname die veroudert
zodra de volgende actie draait. Heb je meer dan de identificatie nodig, haal het object dan op met de
bijbehorende `get`-actie.

De ondersteunde resources zijn `actor`, `actorklantcontact`, `betrokkene`, `bijlage`, `internetaak`,
`klantcontact`, `onderwerpobject`, `partij`, `partij-identificator`, `rekeningnummer` en
`vertegenwoordiging`. De endpoints `categorieen` en `categorie-relaties` worden bewust niet
ondersteund: Open Klant markeert daar elke operatie als EXPERIMENTEEL. Voor digitale adressen bestonden de lijst-,
aanmaak- en
bijwerkacties al; die zijn aangevuld met `get-digitaal-adres` en `delete-digitaal-adres`. Klantcontacten
ophalen op filters heet `search-klantcontacten`, omdat `get-contact-moments-by-*` al bestond.

`create-digitaal-adres` en `update-digitaal-adres` vallen buiten dit patroon: die bestonden al en blijven
het volledige JSON-object publiceren, zodat bestaande processen blijven werken.

### Lijstacties en paginatie

Lijstacties nemen dezelfde `queryParams`-structuur als [Digitale Adressen ophalen](#digitale-adressen-ophalen).
Welke filters zijn toegestaan verschilt per resource; zie
<a href='https://redocly.github.io/redoc/?url=https://raw.githubusercontent.com/maykinmedia/open-klant/2.16.0/src/openklant/components/klantinteracties/openapi.yaml' target='_blank'>
de Open-Klant-API-docs</a>.

Deze acties volgen standaard de paginatie en leveren alle pagina's op. Geef je zelf een `page`-parameter mee, dan
wordt exact die pagina opgehaald. Filter waar mogelijk,
of gebruik `page` en `pageSize`, om te voorkomen dat er een zeer groot resultaat in een procesvariabele belandt.

Bij meer dan 100 pagina's geeft de actie een fout (een incident in het proces), in plaats van een afgekapte lijst.
Open Klant pagineert op positie, nieuwste eerst. Wordt er tijdens het ophalen iets aangemaakt, dan schuift een
resultaat door naar de volgende pagina; de plugin houdt elk resultaat één keer over (op `uuid`). Wordt er tijdens het
ophalen iets verwijderd, dan kan een resultaat juist een pagina terugschuiven en ontbreken. Dat kan de plugin niet
zien; het geldt alleen voor de korte tijd waarin de pagina's worden opgehaald.

### Bijwerken is een PATCH

`update-*`-acties sturen alleen de velden mee die je invult; lege velden blijven ongemoeid in Open Klant.

Dat geldt voor de losse velden. Voor de samengestelde velden — objecten met eigen subvelden, zoals een
adres of een identificatie — gedraagt Open Klant zich anders. Getest tegen klantinteracties v1
(Open Klant 2.16.0):

| Actie                         | Samengesteld veld                                                              | Gedrag bij PATCH                                       |
|-------------------------------|--------------------------------------------------------------------------------|--------------------------------------------------------|
| `update-actor`                | `actorIdentificatie` (functie, e-mailadres, telefoonnummer, omschrijving, fax) | **genegeerd** — blijft ongewijzigd, zonder foutmelding |
| `update-partij`               | `partijIdentificatie` (naam of contactnaam)                                    | alleen samen met `soortPartij`; zie Partijen aanmaken  |
| `update-actor`                | `actoridentificator` (de vier `code*`/`objectId`-velden)                       | vervangen in zijn geheel; weggelaten subvelden gewist  |
| `update-bijlage`              | `bijlageidentificator`                                                         | vervangen in zijn geheel; weggelaten subvelden gewist  |
| `update-betrokkene`           | `contactnaam`, `bezoekadres`, `correspondentieadres`                           | vervangen in zijn geheel; weggelaten subvelden gewist  |
| `update-partij`               | `bezoekadres`, `correspondentieadres`                                          | vervangen in zijn geheel; weggelaten subvelden gewist  |
| `update-partij-identificator` | `partijIdentificator`                                                          | 400 als niet alle vier de subvelden zijn meegegeven    |

Vul een samengesteld veld dus altijd volledig in. De configuratieschermen van de betrokken acties
tonen hier een waarschuwing. Voor `actorIdentificatie` is er via een PATCH geen weg omheen: dat veld is
alleen bij het aanmaken te zetten. De naam van een partij regelt `update-partij` zelf (zie hieronder).

### Verwijderen kan cascaderen

`delete-*`-acties verwijderen definitief. Twee daarvan verwijderen ook onderliggende objecten:

* `delete-partij` verwijdert ook de digitale adressen en rekeningnummers van die partij.
* `delete-klantcontact` verwijdert ook de betrokkenen, onderwerpobjecten en interne taken van dat
  klantcontact; het klantcontact verdwijnt daarmee uit de contactgeschiedenis.

`delete-actor` verwijdert de koppelingen met klantcontacten, maar laat interne taken bestaan zonder
toegewezen actor. De configuratieschermen van deze drie acties waarschuwen hier expliciet voor.

### Klantcontacten aanmaken

`create-klantcontact` maakt het klantcontact, de betrokkene en het onderwerpobject in één aanroep aan
(via `maak-klantcontact`). Betrokkene en onderwerpobject zijn verplicht, omdat een klantcontact zonder
die twee niet terug te vinden is in de contactgeschiedenis. Gebruik `register-klantcontact` als je
alleen een betrokkene wilt vastleggen en geen resultaat in een procesvariabele nodig hebt.

### Partijen aanmaken

`create-partij` vereist een partij-identificator (bijvoorbeeld een BSN). `get-or-create-partij` zoekt
partijen namelijk op hun identificator op: zonder identificator is de partij later niet terug te vinden
en ontstaan er dubbele partijen.

De naam van een organisatie staat in `organisatienaam`; de naamvelden (voorletters tot en met achternaam)
gelden voor een persoon of contactpersoon. Een `organisatienaam` bij een andere soort partij geeft een fout.

Bij `update-partij` met een naam of een `soortPartij` haalt de plugin eerst de huidige partij op (één extra
verzoek). Open Klant leest de naam alleen samen met `soortPartij`, bewaart de naam per soort partij en vervangt de
hele partij-identificatie. Daarom:
- stuurt de plugin de huidige soort partij mee als je die niet invult;
- blijven naamdelen die je leeg laat zoals ze zijn: een nieuwe achternaam laat de voornaam staan. Een naamdeel
  leegmaken kan dus niet met `update-partij`;
- blijft bij een contactpersoon `werkteVoorPartij` behouden;
- gaat de naam mee als een persoon contactpersoon wordt of andersom (`werkteVoorPartij` niet: die bestaat alleen bij
  een contactpersoon);
- geeft het een fout als een persoon of contactpersoon een organisatie wordt zonder `organisatienaam`, of andersom
  zonder naamvelden. De huidige naam zou anders verloren gaan. Een partij zonder naam mag wel van soort veranderen.

Open Klant kent geen `If-Match`/`ETag` (nagekeken in de broncode van 2.16.0 tot en met 2.19.2). Past een ander systeem de naam aan tussen
het ophalen en het bijwerken (milliseconden), dan overschrijft `update-partij` die wijziging met de naamdelen die het
net had opgehaald.

`get-or-create-partij` werkt met een BSN (een persoon) of een KVK-nummer (een organisatie, met `organisatienaam`
als naam bij het aanmaken). Bij het uitvoeren moet precies één van de twee een waarde hebben. Beide mogen naar een
procesvariabele verwijzen, zodat één proceskoppeling inwoners en ondernemers bedient:

```json
"actionProperties": {
    "bsn": "pv:bsn",
    "kvkNummer": "pv:kvkNummer",
    "organisatienaam": "pv:bedrijfsnaam",
    "voornaam": "pv:voornaam",
    "achternaam": "pv:achternaam",
    "resultPvName": "partijUuid"
}
```

Een lege BSN geeft een fout; voorheen werd dan een willekeurige partij gevonden. Een KVK-nummer bestaat uit 8 cijfers.
De plugin zoekt het KVK-nummer bij elke soort partij: Open Klant houdt een KVK-nummer uniek over alle partijen en
staat het bijvoorbeeld ook toe bij een persoon (een eenmanszaak). Is er geen partij, dan wordt een organisatie
aangemaakt. Een bestaande partij wordt niet bijgewerkt. Maken twee processen tegelijk dezelfde partij aan, dan
weigert Open Klant de tweede; de plugin zoekt dan opnieuw en geeft de bestaande partij terug. Bij een andere fout
(bijvoorbeeld geen toegang) gebeurt dat niet. Vestigingen (`vestigingsnummer`) worden niet ondersteund.

### Velden die naar een ander object verwijzen

* UUID-verwijzingen (`partijUuid`, `klantcontactUuid`, ...) vul je met een enkele UUID.
* Velden die naar meerdere objecten verwijzen (`digitaleAdressen`, `rekeningnummers`,
  `toegewezenAanActoren`) accepteren een kommagescheiden lijst van UUID's.
* `bezoekadres` en `correspondentieadres` verwachten een procesvariabele met een adresobject, bijvoorbeeld
  `pv:/bezoekadres`. Ondersteunde velden: `nummeraanduidingId`, `straatnaam`, `huisnummer`,
  `huisnummertoevoeging`, `postcode`, `stad`, `adresregel1`, `adresregel2`, `adresregel3` en `land`.

### Voorbeeld: interne taak aanmaken

```json
{
    "activityId": "maakInterneTaakAan",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "create-internetaak",
    "actionProperties": {
        "resultPvName": "interneTaak",
        "gevraagdeHandeling": "Terugbellen",
        "klantcontactUuid": "pv:klantcontactUuid",
        "status": "te_verwerken",
        "toegewezenAanActoren": "pv:actorUuids",
        "toelichting": "doc:/klantcontact/inhoud"
    },
    "processLinkType": "plugin"
}
```

### Voorbeeld: partijen zoeken

```json
{
    "activityId": "zoekPartijen",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "get-partijen",
    "actionProperties": {
        "resultPvName": "partijen",
        "queryParams": "doc:/apiRequest/getPartijen/queryParams"
    },
    "processLinkType": "plugin"
}
```

## Contactgeschiedenis

Contactgeschiedenis kan op drie manieren worden opgehaald:

- Via de Open Zaak zaaknummer (UUID)
- Via BSN
- Via de Partijnummer (UUID) uit Open Klant

### Ophalen klantcontacten (contactgeschiedenis) via BSN: plugin-actie:

Voorbeeld-`[...].processlink.json`-bestand:

```json
{
    "activityId": "Activity_HaalContactgeschiedenisOpTask",
    "activityType": "bpmn:ServiceTask:start",
    "id": "80ca9599-35bc-4220-b218-4500df2f2f91",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "get-contact-moments-by-bsn",
    "actionProperties": {
        "bsn": "pv:bsn",
        "resultPvName": "contactgeschiedenis"
    },
    "processLinkType": "plugin"
}
```

### Ophalen klantcontacten via Partij UUID

Voorbeeld-`[...].processlink.json`-bestand:

```json
{
    "activityId": "Activity_HaalContactgeschiedenisOpTask",
    "activityType": "bpmn:ServiceTask:start",
    "id": "80ca9599-35bc-4220-b218-4500df2f2f91",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049e9cd",
    "pluginActionDefinitionKey": "get-contact-moments-by-partij-uuid",
    "actionProperties": {
        "partijUuid": "pv:partijUuid",
        "resultPvName": "contactgeschiedenis"
    },
    "processLinkType": "plugin"
}
```

### Ophalen klantcontacten (contactgeschiedenis) via Open-Zaaknummer (UUID): plugin-actie:

![ophalen klantcontacten configuratie](img/fetch-contactmomenten.png)

Voorbeeld `*.processlink.json`:

```json
{
    "activityId": "Activity_OphalenKlantcontacten",
    "activityType": "bpmn:ServiceTask:start",
    "pluginConfigurationId": "12023724-a4bd-431d-93c0-5ba52049",
    "pluginActionDefinitionKey": "get-contact-moments-by-case",
    "actionProperties": {
        "objectUuid": "zaak:uuid",
        "resultPvName": "klantcontacten"
    },
    "processLinkType": "plugin"
}
```

#### Ophalen klantcontacten via Open-Zaaknummer (UUID): value resolver:

Klantcontacten via Zaak UUID kunnen ook worden opgehaald via een value resolver.
Hiervoor zijn drie mogelijkheden:

- `klant:klantcontacten`: Haalt contactgeschiedenis op basis van zaak uuid, als er geen klantcontacten is, dan wordt er
  een lege lijst doorgegeven.
- `klant:klantcontactenOrNull` : Haalt contactgeschiedenis op basis van zaak uuid, als er geen klantcontacten is, dan
  wordt `null` doorgegeven.
- `klant:klantcontactenOverzicht`: dezelfde klantcontacten als platte lijst om te tonen, nieuwste eerst, ook met wie er
  contact was en wat eruit volgde.

Bij de eerste twee staat van de betrokkenen, interne taken en onderwerpobjecten alleen een verwijzing (`uuid` en `url`).
`klant:klantcontactenOverzicht` haalt die gegevens in hetzelfde verzoek op en geeft ze klaar voor gebruik door:

```json
[
    {
        "uuid": "8a4f0c1e-6d0b-4b7e-9c55-0f3c1f0f7a01",
        "nummer": "0000000012",
        "plaatsgevondenOp": "2026-12-08T13:20:00Z",
        "kanaal": "telefoon",
        "onderwerp": "Terugbelpoging",
        "inhoud": "Voicemail ingesproken",
        "indicatieContactGelukt": "false",
        "vertrouwelijk": "true",
        "actor": "Asha Miller",
        "betrokkene": "Jamie de Vries, Kantoor & Co",
        "rol": "vertegenwoordiger",
        "opgegevenAdressen": "0612345678",
        "aantalBijlagen": 0,
        "interneTaakStatus": "te_verwerken",
        "vervolgOpDatum": "2026-12-01T08:05:00Z",
        "vervolgOpOnderwerp": "Graag terugbellen"
    }
]
```

- `actor`, `betrokkene` en `opgegevenAdressen` zijn leeg als er niets bekend is. Zijn het er meer, dan staan ze achter
  elkaar.
- `interneTaakStatus` is `te_verwerken` zolang er een interne taak openstaat, daarna `verwerkt`, en `null` zonder interne
  taak. Zo is te zien of er nog moet worden teruggebeld.
- `vervolgOpDatum` en `vervolgOpOnderwerp` komen van het eerdere klantcontact bij dezelfde zaak (`wasKlantcontact`).
- Ja/nee-waarden zijn tekst (`"true"` of `"false"`), zoals bij de andere twee.
- De lijst bevat geen identificatie of adres van de betrokkene, maar wel namen en contactgegevens. Gebruik hem dus
  alleen waar je die ook toont.
- De waarde is `null` als Open Klant niet bereikbaar is. Er staat dan een waarschuwing in het log.

#### Ophalen e-mailadres en telefoonnummer van de klant bij een zaak: value resolver:

- `klant:emailadres`: het e-mailadres dat de klant het laatst voor deze zaak heeft opgegeven.
- `klant:telefoonnummer`: idem, het telefoonnummer.
- `klant:contactgegevensHistorie`: wanneer en door wie deze gegevens zijn toegevoegd of gewijzigd, nieuwste eerst.

Zo hoeft een dossier geen eigen kopie van deze gegevens te bewaren. Per soort wordt één adres gekozen, in deze volgorde:

1. het laatste adres dat de klant bij een klantcontact van deze zaak gaf (`verstrektDoorBetrokkene`);
2. het adres van de partij met het zaaknummer als `referentie`.

Alleen adressen die voor deze zaak zijn opgegeven tellen mee. Een standaardadres of een adres uit een andere zaak wordt
niet gebruikt.

De klant is de partij van het eerste klantcontact bij de zaak met rol `klant`. Heeft geen van de klantcontacten een
partij, dan telt elke betrokkene met rol `klant`. Een adres van een `vertegenwoordiger` wordt nooit gebruikt.

`klant:contactgegevensHistorie` is een platte lijst, zodat een formulier of dossiertab hem zonder code in een tabel kan
tonen, bijvoorbeeld in een Data Grid van Form.io of een tabelwidget:

```json
[
    {
        "datum": "2026-12-08T13:20:00Z",
        "omschrijving": "E-mailadres gewijzigd",
        "soort": "email",
        "adres": "nieuw@example.org",
        "kanaal": "telefoon",
        "actor": "Asha Miller"
    }
]
```

- `omschrijving` is `E-mailadres` of `Telefoonnummer`, met `toegevoegd` voor de eerste keer en daarna `gewijzigd`. Twee
  keer hetzelfde adres achter elkaar telt niet als wijziging.
- `datum`, `kanaal` en `actor` komen van het klantcontact. `actor` is leeg als er geen actor bij was, zoals bij een
  webformulier.
- Open Klant bewaart niet wanneer een adres van een partij is opgegeven. Het adres met het zaaknummer als `referentie`
  krijgt daarom de gegevens van het eerste klantcontact.
- Een klantcontact dat uit Open Klant is verwijderd, staat ook niet meer in de lijst.

De waarde is `null` als er geen adres is; bij de historie is dat een lege lijst. Is Open Klant niet bereikbaar, dan zijn
alle drie `null` en staat er een waarschuwing in het log. De waarden zijn alleen te lezen. Toon ze in een formulier
daarom in een veld dat niet wordt opgeslagen.

### Implementatie contactgeschiedenis tabblad

#### Frontend

In de frontend moet de volgende waarden toegevoegd worden:

```typescript
@NgModule({
  declarations: [AppComponent,],
  imports: [
    //...
    OpenKlantPluginModule,
  ],
  providers: [
    {
      provide: PLUGINS_TOKEN, useValue: [
        //...
        openKlantPluginSpecification,],
    },
    {
      provide: CASE_TAB_TOKEN,
      useValue: {
        "generieke-contactgeschiedenis": ContactHistoryTabComponent, // voeg deze alleen toe als je het contactgeschiedenistabblad wilt gebruiken.
      }
    }
  ],
  //...
})
```

#### Tabblad Config

Onder `config/case/[...]/case/tab/[...].case-tab.json` kan het tabblad worden gekoppeld aan het dossier

```json
{
    "changesetId": "open-klant.case-tabs.1768982327099",
    "case-definitions": [
        {
            "key": "open-klant",
            "tabs": [
                {
                    "key": "contactgeschiedenis",
                    "name": "Contactgeschiedenis",
                    "type": "custom",
                    "contentKey": "generieke-contactgeschiedenis"
                }
            ]
        }
    ]
}
```

_Zie [toevoegen van plugins](https://docs.valtimo.nl/features/plugins/plugins/custom-plugin-definition#adding-the-plugin-module-to-the-ngmodule)
en [toevoegen van case tabs](https://docs.valtimo.nl/features/case/for-developers/case-tabs) in de Valtimo docs._

#### Tabblad BPMN

Wanneer het tabblad wordt ingeladen, wordt het process met de id `contactgeschiedenis-ophalen` opgestart.
Dit process moet zelf in de configuratie gemaakt worden. Het is belangrijk dat in het process, de contactgeschiedenis in
een dossiervariabele wordt geplaatst onder: `doc:/contactgeschiedenis`.
Deze moet ook worden toegevoegd aan de dossierdefinitie:

```json
{
    "$id": "open-klant.schema",
    "type": "object",
    "title": "Open Klant",
    "$schema": "http://json-schema.org/draft-07/schema#",
    "properties": {
        "contactgeschiedenis": {
            "type": "array",
            "items": {
                "properties": {}
            },
            "default": []
        }
    },
    "additionalProperties": false
}

```

`config/case/[...]/case/bpmn/contactgeschiedenis-ophalen.bpmn` is een voorbeeld hoe de BPMN eruit kan zien.

![ophalen klantcontacten configuratie](img/contactgeschiedenis-ophalen.png)

#### Een custom theme gebruiken voor het Contactgeschiedenistabblad

Per default wordt er in `contact-history-tab.component.scss` het thema van Carbon gebruikt. Als je jouw eigen override
van dit thema wilt gebruiken, uncomment dan simpelweg de regel `@use '/my/carbon/theme/override`, en zorg dat de path
naar jouw thema wijst.

Het onderstaande codefragment is te vinden in
`openklant/src/lib/tab/contact-history/components/contact-history-tab/contact-history-tab.component.spec.ts`:

```scss
@use '@carbon/styles/scss/themes';

// Optionally use your own, custom theme:
// @use '/my/carbon/theme/override';

// See: https://docs.valtimo.nl/customizing-valtimo/front-end-customization/customizing-carbon-theme
```
