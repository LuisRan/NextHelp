package com.zeedatik.nexthelp

import java.net.URI
import java.net.URISyntaxException

/** Longitud máxima de una pregunta enviada al asistente. */
internal const val MAX_QUESTION_LENGTH = 500

internal sealed interface EndpointResult {
    data class Valid(val url: String) : EndpointResult
    data class Invalid(val reason: String) : EndpointResult
}

/**
 * Valida la URL base escrita por el usuario y construye el endpoint
 * `POST /v1/assistant/answer`. Solo acepta http o https con un host.
 */
internal fun buildEndpoint(base: String): EndpointResult {
    val root = base.trim().trimEnd('/')
    if (root.isEmpty()) return EndpointResult.Invalid("Escribe la URL base de la API.")
    if (root.any { it.isWhitespace() }) return EndpointResult.Invalid("La URL no debe contener espacios.")
    val uri = try {
        URI(root)
    } catch (failure: URISyntaxException) {
        return EndpointResult.Invalid("La URL no es válida. Ejemplo: https://mi-servidor.com")
    }
    val scheme = uri.scheme?.lowercase()
    if (scheme != "http" && scheme != "https") {
        return EndpointResult.Invalid("La URL debe empezar con http:// o https://")
    }
    if (uri.host.isNullOrBlank()) return EndpointResult.Invalid("Falta el servidor en la URL.")
    val endpoint = if (root.endsWith("/v1")) "$root/assistant/answer" else "$root/v1/assistant/answer"
    return EndpointResult.Valid(endpoint)
}

/** Mensaje en español, con acción sugerida, para un código HTTP de error. */
internal fun friendlyHttpError(code: Int): String = when (code) {
    400 -> "La API no entendió la pregunta (HTTP 400). Intenta reformularla."
    401, 403 -> "La API rechazó el token (HTTP $code). Revisa que sea correcto y siga vigente."
    404 -> "No se encontró /v1/assistant/answer en esa URL (HTTP 404). Revisa la dirección."
    429 -> "Demasiadas solicitudes (HTTP 429). Espera un momento e inténtalo de nuevo."
    in 500..599 -> "El servidor de la API falló (HTTP $code). Inténtalo más tarde."
    else -> "La API respondió con un error inesperado (HTTP $code)."
}

/** Mensaje en español para un fallo de red; reconoce el bloqueo de http sin cifrar de Android. */
internal fun friendlyNetworkError(message: String?): String = when {
    message?.contains("Cleartext", ignoreCase = true) == true ->
        "Android bloquea conexiones http sin cifrar. Usa una URL https://."
    message.isNullOrBlank() -> "No se pudo conectar con la API. Revisa tu conexión."
    else -> "No se pudo conectar con la API: $message"
}
