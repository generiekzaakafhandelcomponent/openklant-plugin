package com.ritense.valtimoplugins.openklant.service

/**
 * Lets only one process at a time look up and create the same digitaal adres or actor. Open Klant has no unique
 * constraint on either, so two processes that look one up at the same moment would otherwise both create it.
 */
interface DigitaalAdresLock {
    fun <T> withLock(
        key: String,
        block: () -> T,
    ): T
}
