package cl.duoc.mpazpro.data.remote

import cl.duoc.mpazpro.data.remote.dto.ErrorApi
import java.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.HttpException

sealed interface ApiResult<out T> {
    data class Exito<T>(val datos: T) : ApiResult<T>
    data class Fallo(val mensaje: String, val codigo: Int? = null) : ApiResult<Nothing>
}

private val jsonError = Json { ignoreUnknownKeys = true }

suspend fun <T> llamarApi(bloque: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Exito(bloque())
    } catch (e: HttpException) {
        ApiResult.Fallo(mensajeDe(e), e.code())
    } catch (e: IOException) {
        ApiResult.Fallo("No se pudo conectar con el servidor. Revisa tu conexión.")
    } catch (e: SerializationException) {
        ApiResult.Fallo("El servidor respondió algo inesperado.")
    }

private fun mensajeDe(e: HttpException): String {
    val cuerpo = runCatching {
        e.response()?.errorBody()?.string()?.let { jsonError.decodeFromString<ErrorApi>(it) }
    }.getOrNull()

    val delServidor = cuerpo?.message?.takeIf { it.isNotBlank() }
        ?: cuerpo?.detail?.takeIf { it.isNotBlank() }

    return when (e.code()) {
        400 -> "Revisa los datos ingresados"
        401 -> delServidor ?: "Tu sesión no es válida"
        403 -> "No tienes permiso para realizar esta acción"
        404 -> delServidor ?: "No se encontró lo que buscas"
        409 -> delServidor ?: "La operación no se pudo completar"
        in 500..599 -> "El servidor tuvo un problema. Intenta más tarde"
        else -> delServidor ?: "Error inesperado (${e.code()})"
    }
}