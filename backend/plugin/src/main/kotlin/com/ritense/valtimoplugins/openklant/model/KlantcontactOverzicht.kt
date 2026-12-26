package com.ritense.valtimoplugins.openklant.model

import com.ritense.valtimoplugins.openklant.dto.ExpandedKlantcontact
import com.ritense.valtimoplugins.openklant.dto.InterneTaakStatus.TE_VERWERKEN
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

/**
 * One klantcontact, flat so that a form or case tab can show it without any code. It only holds what is meant to be
 * shown, so no identifiers of the partij and no address of the betrokkene.
 *
 * @property actor who recorded it; empty when no actor was involved, such as with a webformulier
 * @property betrokkene name and organisatie of whom the contact was with; empty when unknown
 * @property rol 'klant' or 'vertegenwoordiger'
 * @property opgegevenAdressen the e-mailadres and telefoonnummer that the betrokkene gave at this klantcontact
 * @property interneTaakStatus 'te_verwerken' while an interne taak is open, otherwise 'verwerkt'; null without one
 * @property vervolgOpDatum when the earlier klantcontact that this one follows up on took place
 */
data class KlantcontactOverzicht(
    val uuid: String,
    val nummer: String?,
    val plaatsgevondenOp: String?,
    val kanaal: String?,
    val onderwerp: String?,
    val inhoud: String?,
    val indicatieContactGelukt: Boolean?,
    val vertrouwelijk: Boolean?,
    val actor: String,
    val betrokkene: String,
    val rol: String,
    val opgegevenAdressen: String,
    val aantalBijlagen: Int,
    val interneTaakStatus: String?,
    val vervolgOpDatum: String?,
    val vervolgOpOnderwerp: String?,
) {
    companion object {
        private val NEWEST_FIRST =
            compareByDescending<ExpandedKlantcontact> { it.moment() }.thenByDescending { it.nummer.orEmpty() }

        fun of(klantcontacten: List<ExpandedKlantcontact>): List<KlantcontactOverzicht> {
            val byUuid = klantcontacten.associateBy { it.uuid }
            return klantcontacten.sortedWith(NEWEST_FIRST).map { of(it, byUuid) }
        }

        private fun of(
            klantcontact: ExpandedKlantcontact,
            byUuid: Map<UUID, ExpandedKlantcontact>,
        ): KlantcontactOverzicht {
            val betrokkenen = klantcontact.expand?.hadBetrokkenen.orEmpty()
            val interneTaken =
                klantcontact.expand
                    ?.leiddeTotInterneTaken
                    .orEmpty()
                    .mapNotNull { it.status }
            val vervolgOp =
                klantcontact.expand
                    ?.gingOverOnderwerpobjecten
                    .orEmpty()
                    .firstNotNullOfOrNull { byUuid[it.wasKlantcontact?.uuid] }

            return KlantcontactOverzicht(
                uuid = klantcontact.uuid.toString(),
                nummer = klantcontact.nummer,
                plaatsgevondenOp = klantcontact.plaatsgevondenOp,
                kanaal = klantcontact.kanaal,
                onderwerp = klantcontact.onderwerp,
                inhoud = klantcontact.inhoud,
                indicatieContactGelukt = klantcontact.indicatieContactGelukt,
                vertrouwelijk = klantcontact.vertrouwelijk,
                actor = klantcontact.hadBetrokkenActoren.orEmpty().joinToString { it.naam },
                betrokkene = betrokkenen.map { it.naam() }.filled("; "),
                rol = betrokkenen.map { it.rol.value }.filled(", "),
                opgegevenAdressen =
                    betrokkenen
                        .flatMap { it.expand?.digitaleAdressen.orEmpty() }
                        .map { it.adres }
                        .filled(", "),
                aantalBijlagen = klantcontact.omvatteBijlagen.orEmpty().size,
                interneTaakStatus = (interneTaken.find { it == TE_VERWERKEN } ?: interneTaken.firstOrNull())?.value,
                vervolgOpDatum = vervolgOp?.plaatsgevondenOp,
                vervolgOpOnderwerp = vervolgOp?.onderwerp,
            )
        }

        private fun ExpandedKlantcontact.moment(): Instant? =
            plaatsgevondenOp?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() }

        private fun ExpandedKlantcontact.ExpandedBetrokkene.naam(): String =
            listOf(volledigeNaam.orEmpty(), organisatienaam.orEmpty()).filled(", ")

        private fun List<String>.filled(separator: String): String =
            map { it.trim() }.filter { it.isNotEmpty() }.distinct().joinToString(separator)
    }
}
