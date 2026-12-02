package com.ritense.valtimoplugins.openklant.util

import tools.jackson.core.JsonParser
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.ValueDeserializer

class StringToBooleanDeserializer : ValueDeserializer<Boolean?>() {
    override fun deserialize(
        parser: JsonParser,
        context: DeserializationContext,
    ): Boolean? =
        when (parser.valueAsString?.trim()?.lowercase()) {
            "true" -> true
            "false" -> false
            "", "null", null -> null
            else -> null
        }
}
