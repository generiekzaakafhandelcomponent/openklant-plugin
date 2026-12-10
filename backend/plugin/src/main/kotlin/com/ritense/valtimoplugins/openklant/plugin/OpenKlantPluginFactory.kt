package com.ritense.valtimoplugins.openklant.plugin

import com.ritense.plugin.PluginFactory
import com.ritense.plugin.service.PluginService
import com.ritense.valtimoplugins.openklant.client.OpenKlantClient
import com.ritense.valtimoplugins.openklant.service.OpenKlantService
import com.ritense.valtimoplugins.openklant.util.ReflectionUtil
import tools.jackson.databind.ObjectMapper

class OpenKlantPluginFactory(
    pluginService: PluginService,
    private val openKlantPluginService: OpenKlantService,
    private val openKlantClient: OpenKlantClient,
    private val reflectionUtil: ReflectionUtil,
    private val objectMapper: ObjectMapper,
) : PluginFactory<OpenKlantPlugin>(pluginService) {
    override fun create() =
        OpenKlantPlugin(
            openKlantPluginService = openKlantPluginService,
            openKlantClient = openKlantClient,
            reflectionUtil = reflectionUtil,
            objectMapper = objectMapper,
        )
}
