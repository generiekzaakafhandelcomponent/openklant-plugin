package com.ritense.valtimoplugins.openklant.model

import com.ritense.valtimoplugins.openklant.dto.DigitaalAdresResponse
import com.ritense.valtimoplugins.openklant.dto.ExpandedKlantcontact

/**
 * Where the klant can be reached about one zaak, and how that changed. Only adressen given for this zaak count, so an
 * adres from another zaak or process never shows up here.
 *
 * @property historie newest first
 */
data class Contactgegevens(
    val historie: List<ContactgegevensWijziging>,
) {
    /** The latest e-mailadres; null when the klant gave none for this zaak. */
    val emailadres: String?
        get() = latest(SoortDigitaalAdres.EMAIL)

    /** The latest telefoonnummer; null when the klant gave none for this zaak. */
    val telefoonnummer: String?
        get() = latest(SoortDigitaalAdres.TELEFOONNUMMER)

    private fun latest(soort: SoortDigitaalAdres): String? = historie.firstOrNull { it.soort == soort.value }?.adres

    companion object {
        private val OMSCHRIJVINGEN =
            mapOf(SoortDigitaalAdres.EMAIL to "E-mailadres", SoortDigitaalAdres.TELEFOONNUMMER to "Telefoonnummer")

        /**
         * The same adres given twice in a row is not a wijziging, so only the first time counts.
         *
         * @param opgegevenAdressen every adres the klant gave for this zaak, newest first
         */
        fun of(opgegevenAdressen: List<OpgegevenAdres>): Contactgegevens {
            val klantcontacten = opgegevenAdressen.map { it.klantcontact.uuid }.distinct()

            return Contactgegevens(
                OMSCHRIJVINGEN
                    .flatMap { (soort, omschrijving) ->
                        val adressen = opgegevenAdressen.filter { it.adres.soortDigitaalAdres == soort }
                        val wijzigingen =
                            adressen.filterIndexed { index, opgegeven ->
                                val previous = adressen.getOrNull(index + 1)
                                !opgegeven.adres.adres.equals(previous?.adres?.adres, ignoreCase = true)
                            }
                        wijzigingen.mapIndexed { index, opgegeven ->
                            val actie = if (index == wijzigingen.lastIndex) "toegevoegd" else "gewijzigd"
                            opgegeven to opgegeven.toWijziging("$omschrijving $actie")
                        }
                    }.sortedBy { (opgegeven, _) -> klantcontacten.indexOf(opgegeven.klantcontact.uuid) }
                    .map { (_, wijziging) -> wijziging },
            )
        }
    }
}

/** An adres with the klantcontact at which the klant gave it. */
data class OpgegevenAdres(
    val adres: DigitaalAdresResponse,
    val klantcontact: ExpandedKlantcontact,
) {
    internal fun toWijziging(omschrijving: String) =
        ContactgegevensWijziging(
            datum = klantcontact.plaatsgevondenOp,
            omschrijving = omschrijving,
            soort = adres.soortDigitaalAdres.value,
            adres = adres.adres,
            kanaal = klantcontact.kanaal,
            actor = klantcontact.hadBetrokkenActoren.orEmpty().joinToString { it.naam },
        )
}

/**
 * One line of the historie, flat so that a form or case tab can show it in a table without any code.
 *
 * @property actor who recorded it; empty when no actor was involved, such as with a webformulier
 */
data class ContactgegevensWijziging(
    val datum: String?,
    val omschrijving: String,
    val soort: String,
    val adres: String,
    val kanaal: String?,
    val actor: String,
)
