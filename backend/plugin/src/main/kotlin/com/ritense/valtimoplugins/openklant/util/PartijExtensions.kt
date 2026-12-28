package com.ritense.valtimoplugins.openklant.util

import com.ritense.valtimoplugins.openklant.dto.Partij

/**
 * A partij has a name as soon as one part of it is filled in. Parts that may be empty, such as the
 * voorvoegselAchternaam, do not count against that.
 */
fun Partij?.hasName(): Boolean {
    val identificatie = this?.partijIdentificatie ?: return false
    val naamdelen =
        identificatie.contactnaam
            ?.let { listOf(it.voorletters, it.voornaam, it.voorvoegselAchternaam, it.achternaam) }
            .orEmpty()
    return !identificatie.naam.isNullOrBlank() || naamdelen.any { !it.isNullOrBlank() }
}
