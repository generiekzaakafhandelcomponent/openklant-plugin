package com.ritense.valtimoplugins.openklant.model

import com.ritense.valtimoplugins.openklant.model.KlantcontactQueryParamNames.HADBETROKKENE__WASPARTIJ__PARTIJIDENTIFICATOR__OBJECTID
import com.ritense.valtimoplugins.openklant.model.KlantcontactQueryParamNames.HADBETROKKENE__WASPARTIJ__UUID
import com.ritense.valtimoplugins.openklant.model.KlantcontactQueryParamNames.ONDERWERPOBJECT__ONDERWERPOBJECTIDENTIFICATORCODEOBJECTTYPE
import com.ritense.valtimoplugins.openklant.model.KlantcontactQueryParamNames.ONDERWERPOBJECT__ONDERWERPOBJECTIDENTIFICATOROBJECTID

// TODO: Organize KlantcontactQueries in the same way as DigitaalAdresQueries
data class KlantcontactQuery(
    val objectTypeId: String? = null,
    val objectUuid: String? = null,
    val bsn: String? = null,
    val partijUuid: String? = null,
) {
    /** The filled-in fields as Open Klant filters, in a fixed order; blank fields are left out. */
    fun toOpenKlantQuery(): OpenKlantQuery {
        val queryParams =
            mapOf(
                ONDERWERPOBJECT__ONDERWERPOBJECTIDENTIFICATORCODEOBJECTTYPE.value to objectTypeId,
                HADBETROKKENE__WASPARTIJ__PARTIJIDENTIFICATOR__OBJECTID.value to bsn,
                ONDERWERPOBJECT__ONDERWERPOBJECTIDENTIFICATOROBJECTID.value to objectUuid,
                HADBETROKKENE__WASPARTIJ__UUID.value to partijUuid,
            )
                .filterValues { !it.isNullOrBlank() }
                .mapValues { (_, value) -> value.orEmpty() }
                .toMutableMap()

        return OpenKlantQuery(queryParams)
    }
}
