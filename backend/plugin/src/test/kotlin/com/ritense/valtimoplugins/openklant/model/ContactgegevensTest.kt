package com.ritense.valtimoplugins.openklant.model

import com.ritense.valtimoplugins.openklant.dto.Actor
import com.ritense.valtimoplugins.openklant.dto.DigitaalAdresResponse
import com.ritense.valtimoplugins.openklant.dto.ExpandedKlantcontact
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

class ContactgegevensTest {
    private val ingediend = klantcontact("2026-12-01T08:05:00Z", kanaal = "webformulier")
    private val gesprek = klantcontact("2026-12-08T13:20:00Z", kanaal = "telefoon", actor = "Asha Miller")
    private val laatsteGesprek = klantcontact("2026-12-10T09:00:00Z", kanaal = "telefoon", actor = "Sam Bakker")

    @Test
    fun `should use the latest adres of each soort`() {
        val contactgegevens =
            Contactgegevens.of(
                listOf(
                    telefoonnummer("0687654321", gesprek),
                    telefoonnummer("0612345678", ingediend),
                    email("klant@example.org", ingediend),
                ),
            )

        assertEquals("klant@example.org", contactgegevens.emailadres)
        assertEquals("0687654321", contactgegevens.telefoonnummer)
    }

    @Test
    fun `should be empty when there is only an overig adres`() {
        val contactgegevens = Contactgegevens.of(listOf(opgegeven("@jan", SoortDigitaalAdres.OVERIG, ingediend)))

        assertNull(contactgegevens.emailadres)
        assertNull(contactgegevens.telefoonnummer)
        assertTrue(contactgegevens.historie.isEmpty())
    }

    @Test
    fun `historie should tell what was added and changed, newest first`() {
        val historie =
            Contactgegevens
                .of(
                    listOf(
                        telefoonnummer("0687654321", gesprek),
                        email("nieuw@example.org", gesprek),
                        telefoonnummer("0612345678", ingediend),
                        email("oud@example.org", ingediend),
                    ),
                ).historie

        assertEquals(
            listOf(
                "E-mailadres gewijzigd: nieuw@example.org",
                "Telefoonnummer gewijzigd: 0687654321",
                "E-mailadres toegevoegd: oud@example.org",
                "Telefoonnummer toegevoegd: 0612345678",
            ),
            historie.map { "${it.omschrijving}: ${it.adres}" },
        )
    }

    @Test
    fun `historie should tell when, how and by whom`() {
        val historie =
            Contactgegevens
                .of(listOf(email("nieuw@example.org", gesprek), email("oud@example.org", ingediend)))
                .historie

        assertEquals(
            ContactgegevensWijziging(
                datum = "2026-12-08T13:20:00Z",
                omschrijving = "E-mailadres gewijzigd",
                soort = "email",
                adres = "nieuw@example.org",
                kanaal = "telefoon",
                actor = "Asha Miller",
            ),
            historie.first(),
        )
        assertEquals("", historie.last().actor)
    }

    @Test
    fun `historie should count the same adres given twice in a row once, at the first time`() {
        val historie =
            Contactgegevens
                .of(
                    listOf(
                        email("Klant@example.org", laatsteGesprek),
                        email("klant@example.org", gesprek),
                        email("oud@example.org", ingediend),
                    ),
                ).historie

        assertEquals(listOf("klant@example.org", "oud@example.org"), historie.map { it.adres })
        assertEquals("Asha Miller", historie.first().actor)
    }

    @Test
    fun `historie should keep an adres that the klant returns to`() {
        val historie =
            Contactgegevens
                .of(
                    listOf(
                        telefoonnummer("0612345678", laatsteGesprek),
                        telefoonnummer("0687654321", gesprek),
                        telefoonnummer("0612345678", ingediend),
                    ),
                ).historie

        assertEquals(listOf("0612345678", "0687654321", "0612345678"), historie.map { it.adres })
    }

    private fun email(
        adres: String,
        klantcontact: ExpandedKlantcontact,
    ) = opgegeven(adres, SoortDigitaalAdres.EMAIL, klantcontact)

    private fun telefoonnummer(
        adres: String,
        klantcontact: ExpandedKlantcontact,
    ) = opgegeven(adres, SoortDigitaalAdres.TELEFOONNUMMER, klantcontact)

    private fun opgegeven(
        adres: String,
        soort: SoortDigitaalAdres,
        klantcontact: ExpandedKlantcontact,
    ) = OpgegevenAdres(
        adres =
            DigitaalAdresResponse(
                uuid = UUID.randomUUID(),
                url = "https://example.com",
                adres = adres,
                soortDigitaalAdres = soort,
            ),
        klantcontact = klantcontact,
    )

    private fun klantcontact(
        plaatsgevondenOp: String,
        kanaal: String,
        actor: String? = null,
    ) = ExpandedKlantcontact(
        uuid = UUID.randomUUID(),
        url = "https://example.com",
        plaatsgevondenOp = plaatsgevondenOp,
        kanaal = kanaal,
        hadBetrokkenActoren =
            listOfNotNull(actor).map {
                Actor(
                    uuid = UUID.randomUUID(),
                    url = "https://example.com",
                    naam = it,
                    soortActor = Actor.SoortActor.MEDEWERKER,
                )
            },
    )
}
