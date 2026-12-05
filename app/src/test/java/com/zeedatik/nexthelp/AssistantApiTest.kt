package com.zeedatik.nexthelp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssistantApiTest {
    @Test
    fun validBaseGetsTheAnswerPath() {
        assertEquals(
            EndpointResult.Valid("https://api.ejemplo.com/v1/assistant/answer"),
            buildEndpoint("  https://api.ejemplo.com/  ")
        )
    }

    @Test
    fun baseEndingInV1IsNotDuplicated() {
        assertEquals(
            EndpointResult.Valid("http://10.0.2.2:8000/v1/assistant/answer"),
            buildEndpoint("http://10.0.2.2:8000/v1")
        )
    }

    @Test
    fun emptyOrBlankBaseIsRejected() {
        assertTrue(buildEndpoint("   ") is EndpointResult.Invalid)
    }

    @Test
    fun missingSchemeIsRejected() {
        assertTrue(buildEndpoint("api.ejemplo.com") is EndpointResult.Invalid)
    }

    @Test
    fun unsupportedSchemeIsRejected() {
        assertTrue(buildEndpoint("ftp://api.ejemplo.com") is EndpointResult.Invalid)
    }

    @Test
    fun missingHostIsRejected() {
        assertTrue(buildEndpoint("https://") is EndpointResult.Invalid)
    }

    @Test
    fun spacesInsideTheUrlAreRejected() {
        assertTrue(buildEndpoint("https://api ejemplo.com") is EndpointResult.Invalid)
    }

    @Test
    fun httpErrorsHaveActionableMessages() {
        assertTrue(friendlyHttpError(401).contains("token"))
        assertTrue(friendlyHttpError(403).contains("token"))
        assertTrue(friendlyHttpError(404).contains("/v1/assistant/answer"))
        assertTrue(friendlyHttpError(429).contains("Espera"))
        assertTrue(friendlyHttpError(503).contains("más tarde"))
        assertTrue(friendlyHttpError(418).contains("418"))
    }

    @Test
    fun cleartextFailureSuggestsHttps() {
        assertTrue(friendlyNetworkError("Cleartext HTTP traffic to x not permitted").contains("https"))
        assertTrue(friendlyNetworkError(null).contains("conexión"))
        assertTrue(friendlyNetworkError("timeout").contains("timeout"))
    }
}
