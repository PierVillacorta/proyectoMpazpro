package cl.duoc.mpazpro.ui.navigation

import android.net.Uri
import cl.duoc.mpazpro.data.model.Asignatura
import cl.duoc.mpazpro.data.model.Rol
import cl.duoc.mpazpro.data.remote.dto.UsuarioDto

object Rutas {
    const val LOGIN = "login"
    const val ESTUDIANTE = "estudiante/{usuarioId}"
    const val DOCENTE = "docente/{usuarioId}"
    const val UTP = "utp/{usuarioId}"
    const val CREAR_OBJETIVO = "crear-objetivo/{usuarioId}"
    const val UNIDAD = "unidad/{usuarioId}/{asignatura}/{unidad}"
    const val PRUEBA = "prueba/{usuarioId}/{asignatura}/{unidad}"
    const val RESULTADO = "resultado/{usuarioId}/{asignatura}/{unidad}/{intento}"

    const val REGISTRO = "registro"

    const val FORMULARIO = "formulario/{tipo}"

    const val ACTIVIDADES = "actividades/{usuarioId}/{asignatura}/{unidad}"

    val PUBLICAS = setOf(LOGIN, REGISTRO, FORMULARIO)

    fun rolRequerido(ruta: String): Rol? = when (ruta) {
        ESTUDIANTE, UNIDAD, ACTIVIDADES, PRUEBA, RESULTADO -> Rol.ESTUDIANTE
        DOCENTE, CREAR_OBJETIVO -> Rol.DOCENTE
        UTP -> Rol.UTP
        else -> null
    }

    fun inicioDe(usuario: UsuarioDto): String = when (usuario.rol) {
        Rol.ESTUDIANTE -> estudiante(usuario.id)
        Rol.DOCENTE -> docente(usuario.id)
        Rol.UTP -> utp(usuario.id)
    }

    fun actividades(usuarioId: Int, asignatura: Asignatura, unidad: String) =
        "actividades/$usuarioId/${asignatura.name}/${Uri.encode(unidad)}"

    fun formulario(tipo: String) = "formulario/$tipo"

    fun estudiante(id: Int) = "estudiante/$id"
    fun docente(id: Int) = "docente/$id"
    fun utp(id: Int) = "utp/$id"
    fun crearObjetivo(id: Int) = "crear-objetivo/$id"

    fun unidad(usuarioId: Int, asignatura: Asignatura, unidad: String) =
        "unidad/$usuarioId/${asignatura.name}/${Uri.encode(unidad)}"

    fun prueba(usuarioId: Int, asignatura: Asignatura, unidad: String) =
        "prueba/$usuarioId/${asignatura.name}/${Uri.encode(unidad)}"

    fun resultado(usuarioId: Int, asignatura: Asignatura, unidad: String, intento: Int) =
        "resultado/$usuarioId/${asignatura.name}/${Uri.encode(unidad)}/$intento"
}