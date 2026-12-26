package com.ritense.valtimoplugins.openklant.model

import com.ritense.valtimoplugins.openklant.dto.Actor
import com.ritense.valtimoplugins.openklant.dto.Betrokkene
import com.ritense.valtimoplugins.openklant.dto.DigitaalAdresResponse
import com.ritense.valtimoplugins.openklant.dto.ExpandedKlantcontact
import com.ritense.valtimoplugins.openklant.dto.InterneTaakStatus
import com.ritense.valtimoplugins.openklant.dto.ObjectReference
import com.ritense.valtimoplugins.openklant.dto.UuidAndUrlReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.UUID

class KlantcontactOverzichtTest {
    @Test
    fun `should tell who recorded it, with whom it was and what was given`() {
        val overzicht =
            KlantcontactOverzicht
                .of(
                    listOf(
                        klantcontact(
                            actor = "Asha Miller",
                            bijlagen = 2,
                            betrokkenen =
                                listOf(
                                    betrokkene(
                                        naam = "Jamie de Vries",
                                        organisatienaam = "Kantoor & Co",
                                        rol = Betrokkene.Rol.VERTEGENWOORDIGER,
                                        adressen = listOf("0612345678", "jamie@example.org"),
                                    ),
                                ),
                        ),
                    ),
                ).single()

        assertEquals("Asha Miller", overzicht.actor)
        assertEquals("Jamie de Vries, Kantoor & Co", overzicht.betrokkene)
        assertEquals("vertegenwoordiger", overzicht.rol)
        assertEquals("0612345678, jamie@example.org", overzicht.opgegevenAdressen)
        assertEquals(2, overzicht.aantalBijlagen)
    }

    @Test
    fun `should leave out what is unknown`() {
        val overzicht =
            KlantcontactOverzicht
                .of(listOf(klantcontact(betrokkenen = listOf(betrokkene(naam = " ", organisatienaam = "")))))
                .single()

        assertEquals("", overzicht.actor)
        assertEquals("", overzicht.betrokkene)
        assertEquals("klant", overzicht.rol)
        assertEquals("", overzicht.opgegevenAdressen)
        assertNull(overzicht.interneTaakStatus)
        assertNull(overzicht.vervolgOpDatum)
    }

    @Test
    fun `should not repeat an organisatie that has the same name as the betrokkene`() {
        val overzicht =
            KlantcontactOverzicht
                .of(listOf(klantcontact(betrokkenen = listOf(betrokkene("Bakkerij", "Bakkerij")))))
                .single()

        assertEquals("Bakkerij", overzicht.betrokkene)
    }

    @Test
    fun `should be te_verwerken as long as one interne taak is open`() {
        val open = listOf(InterneTaakStatus.VERWERKT, InterneTaakStatus.TE_VERWERKEN)
        val done = listOf(InterneTaakStatus.VERWERKT)

        val overzicht = KlantcontactOverzicht.of(listOf(klantcontact(taken = open), klantcontact(taken = done)))

        assertEquals(listOf("te_verwerken", "verwerkt"), overzicht.map { it.interneTaakStatus })
    }

    @Test
    fun `should point to the earlier klantcontact it follows up on`() {
        val eerder = klantcontact(plaatsgevondenOp = "2026-12-01T08:05:00Z", onderwerp = "Graag terugbellen")
        val poging = klantcontact(plaatsgevondenOp = "2026-12-02T09:00:00Z", vervolgOp = eerder.uuid)
        val onbekend = klantcontact(plaatsgevondenOp = "2026-12-03T09:00:00Z", vervolgOp = UUID.randomUUID())

        val overzicht = KlantcontactOverzicht.of(listOf(onbekend, poging, eerder))

        assertEquals(listOf(null, "2026-12-01T08:05:00Z", null), overzicht.map { it.vervolgOpDatum })
        assertEquals(listOf(null, "Graag terugbellen", null), overzicht.map { it.vervolgOpOnderwerp })
    }

    @Test
    fun `should be newest first, and by nummer when they took place at the same time`() {
        val overzicht =
            KlantcontactOverzicht.of(
                listOf(
                    klantcontact(nummer = "0000000001", plaatsgevondenOp = "2026-12-08T13:20:00Z"),
                    klantcontact(nummer = "0000000002", plaatsgevondenOp = "2026-12-08T14:20:00+01:00"),
                    klantcontact(nummer = "0000000003", plaatsgevondenOp = "2026-12-09T09:00:00Z"),
                    klantcontact(nummer = "0000000004", plaatsgevondenOp = null),
                ),
            )

        assertEquals(
            listOf("0000000003", "0000000002", "0000000001", "0000000004"),
            overzicht.map { it.nummer },
        )
    }

    private fun klantcontact(
        nummer: String = "0000000001",
        plaatsgevondenOp: String? = "2026-12-08T13:20:00Z",
        onderwerp: String = "Vraag",
        actor: String? = null,
        bijlagen: Int = 0,
        betrokkenen: List<ExpandedKlantcontact.ExpandedBetrokkene> = emptyList(),
        taken: List<InterneTaakStatus> = emptyList(),
        vervolgOp: UUID? = null,
    ) = ExpandedKlantcontact(
        uuid = UUID.randomUUID(),
        url = URL,
        nummer = nummer,
        plaatsgevondenOp = plaatsgevondenOp,
        onderwerp = onderwerp,
        hadBetrokkenActoren =
            listOfNotNull(actor).map { Actor(UUID.randomUUID(), URL, it, Actor.SoortActor.MEDEWERKER) },
        omvatteBijlagen = List(bijlagen) { ObjectReference(UUID.randomUUID(), URL) },
        expand =
            ExpandedKlantcontact.Expand(
                hadBetrokkenen = betrokkenen,
                leiddeTotInterneTaken = taken.map { ExpandedKlantcontact.ExpandedInterneTaak(it) },
                // The first one is the zaak, which has no earlier klantcontact
                gingOverOnderwerpobjecten =
                    listOf(
                        ExpandedKlantcontact.ExpandedOnderwerpobject(),
                        ExpandedKlantcontact.ExpandedOnderwerpobject(vervolgOp?.let { UuidAndUrlReference(it, URL) }),
                    ),
            ),
    )

    private fun betrokkene(
        naam: String,
        organisatienaam: String,
        rol: Betrokkene.Rol = Betrokkene.Rol.KLANT,
        adressen: List<String> = emptyList(),
    ) = ExpandedKlantcontact.ExpandedBetrokkene(
        uuid = UUID.randomUUID(),
        url = URL,
        rol = rol,
        volledigeNaam = naam,
        organisatienaam = organisatienaam,
        expand =
            ExpandedKlantcontact.BetrokkeneExpand(
                adressen.map {
                    DigitaalAdresResponse(UUID.randomUUID(), URL, null, null, it, SoortDigitaalAdres.OVERIG)
                },
            ),
    )

    private companion object {
        const val URL = "https://example.com"
    }
}
