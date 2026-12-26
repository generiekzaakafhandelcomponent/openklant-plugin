package com.ritense.valtimoplugins.openklant.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.util.UUID

/** A klantcontact with everything that hangs on it, as Open Klant returns it with 'expand'. */
data class ExpandedKlantcontact(
    @JsonProperty("uuid")
    override val uuid: UUID,
    @JsonProperty("url")
    override val url: String,
    @JsonProperty("nummer")
    val nummer: String? = null,
    @JsonProperty("plaatsgevondenOp")
    val plaatsgevondenOp: String? = null,
    @JsonProperty("kanaal")
    val kanaal: String? = null,
    @JsonProperty("onderwerp")
    val onderwerp: String? = null,
    @JsonProperty("inhoud")
    val inhoud: String? = null,
    @JsonProperty("indicatieContactGelukt")
    val indicatieContactGelukt: Boolean? = null,
    @JsonProperty("vertrouwelijk")
    val vertrouwelijk: Boolean? = null,
    @JsonProperty("hadBetrokkenActoren")
    val hadBetrokkenActoren: List<Actor>? = null,
    @JsonProperty("omvatteBijlagen")
    val omvatteBijlagen: List<ObjectReference>? = null,
    @JsonProperty("_expand")
    val expand: Expand? = null,
) : Referable {
    data class Expand(
        @JsonProperty("hadBetrokkenen")
        val hadBetrokkenen: List<ExpandedBetrokkene>? = null,
        @JsonProperty("leiddeTotInterneTaken")
        val leiddeTotInterneTaken: List<ExpandedInterneTaak>? = null,
        @JsonProperty("gingOverOnderwerpobjecten")
        val gingOverOnderwerpobjecten: List<ExpandedOnderwerpobject>? = null,
    )

    data class ExpandedBetrokkene(
        @JsonProperty("uuid")
        override val uuid: UUID,
        @JsonProperty("url")
        override val url: String,
        @JsonProperty("wasPartij")
        val wasPartij: UuidAndUrlReference? = null,
        @JsonProperty("rol")
        val rol: Betrokkene.Rol,
        @JsonProperty("volledigeNaam")
        val volledigeNaam: String? = null,
        @JsonProperty("organisatienaam")
        val organisatienaam: String? = null,
        @JsonProperty("_expand")
        val expand: BetrokkeneExpand? = null,
    ) : Referable

    data class ExpandedInterneTaak(
        @JsonProperty("status")
        val status: InterneTaakStatus? = null,
    )

    data class ExpandedOnderwerpobject(
        @JsonProperty("wasKlantcontact")
        val wasKlantcontact: UuidAndUrlReference? = null,
    )

    data class BetrokkeneExpand(
        @JsonProperty("digitaleAdressen")
        val digitaleAdressen: List<DigitaalAdresResponse>? = null,
    )
}
