package com.ritense.valtimoplugins.openklant.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.util.UUID

/** A klantcontact with its betrokkenen and the digitale adressen they gave, as Open Klant returns it with 'expand'. */
data class ExpandedKlantcontact(
    @JsonProperty("uuid")
    override val uuid: UUID,
    @JsonProperty("url")
    override val url: String,
    @JsonProperty("plaatsgevondenOp")
    val plaatsgevondenOp: String? = null,
    @JsonProperty("kanaal")
    val kanaal: String? = null,
    @JsonProperty("hadBetrokkenActoren")
    val hadBetrokkenActoren: List<Actor>? = null,
    @JsonProperty("_expand")
    val expand: Expand? = null,
) : Referable {
    data class Expand(
        @JsonProperty("hadBetrokkenen")
        val hadBetrokkenen: List<ExpandedBetrokkene>? = null,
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
        @JsonProperty("_expand")
        val expand: BetrokkeneExpand? = null,
    ) : Referable

    data class BetrokkeneExpand(
        @JsonProperty("digitaleAdressen")
        val digitaleAdressen: List<DigitaalAdresResponse>? = null,
    )
}
