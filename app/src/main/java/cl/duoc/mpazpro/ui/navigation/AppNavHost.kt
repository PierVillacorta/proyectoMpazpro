package cl.duoc.mpazpro.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.mpazpro.data.local.AppDatabase
import cl.duoc.mpazpro.data.local.enums.Asignatura
import cl.duoc.mpazpro.data.remote.Sesion
import cl.duoc.mpazpro.ui.docente.DocenteHomeScreen
import cl.duoc.mpazpro.ui.estudiante.*
import cl.duoc.mpazpro.ui.formularios.FormularioFuturoScreen
import cl.duoc.mpazpro.ui.login.LoginScreen
import cl.duoc.mpazpro.ui.login.RegistroScreen
import cl.duoc.mpazpro.ui.utp.UtpHomeScreen

@Composable
fun AppNavHost(db: AppDatabase) {
    val navController = rememberNavController()

    // ---------- Guardia de navegación ----------
    val usuario by Sesion.usuario.collectAsState()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    LaunchedEffect(usuario, rutaActual) {
        val ruta = rutaActual ?: return@LaunchedEffect
        if (ruta in Rutas.PUBLICAS) return@LaunchedEffect

        val u = usuario
        if (u == null) {
            navController.navigate(Rutas.LOGIN) { popUpTo(0) { inclusive = true } }
        } else if (Rutas.rolRequerido(ruta) != u.rol) {
            navController.navigate(Rutas.inicioDe(u)) { popUpTo(0) { inclusive = true } }
        }
    }

    val argUsuario = listOf(navArgument("usuarioId") { type = NavType.IntType })
    val argUnidad = argUsuario + listOf(
        navArgument("asignatura") { type = NavType.StringType },
        navArgument("unidad") { type = NavType.StringType }
    )
    val argResultado = argUnidad + listOf(
        navArgument("intento") { type = NavType.IntType }
    )

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                    fadeIn(tween(300))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) +
                    fadeOut(tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                    fadeIn(tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) +
                    fadeOut(tween(300))
        }
    ) {

        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginExitoso = { u ->
                    navController.navigate(Rutas.inicioDe(u)) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onRegistro = { navController.navigate(Rutas.REGISTRO) },
                onOlvido = { navController.navigate(Rutas.formulario("recuperar")) }
            )
        }

        composable(Rutas.REGISTRO) {
            RegistroScreen(onBack = { navController.popBackStack() })
        }

        composable(
            Rutas.FORMULARIO,
            arguments = listOf(navArgument("tipo") { type = NavType.StringType })
        ) { entry ->
            FormularioFuturoScreen(
                tipo = entry.arguments!!.getString("tipo")!!,
                onBack = { navController.popBackStack() }
            )
        }

        // ---------- ESTUDIANTE ----------
        composable(Rutas.ESTUDIANTE, arguments = argUsuario) { entry ->
            val usuarioId = entry.arguments!!.getInt("usuarioId")
            EstudianteHomeScreen(
                onUnidadClick = { asignatura, unidad ->
                    navController.navigate(Rutas.unidad(usuarioId, asignatura, unidad))
                },
                onLogout = { Sesion.cerrar() }
            )
        }

        composable(Rutas.ACTIVIDADES, arguments = argUnidad) { entry ->
            val args = entry.arguments!!
            ActividadesScreen(
                db = db,
                usuarioId = args.getInt("usuarioId"),
                asignatura = Asignatura.valueOf(args.getString("asignatura")!!),
                unidad = args.getString("unidad")!!,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Rutas.UNIDAD, arguments = argUnidad) { entry ->
            val args = entry.arguments!!
            val usuarioId = args.getInt("usuarioId")
            val asignatura = Asignatura.valueOf(args.getString("asignatura")!!)
            val unidad = args.getString("unidad")!!
            UnidadScreen(
                db = db,
                usuarioId = usuarioId,
                asignatura = asignatura,
                unidad = unidad,
                onBack = { navController.popBackStack() },
                onRendirPrueba = {
                    navController.navigate(Rutas.prueba(usuarioId, asignatura, unidad))
                },
                onActividades = {
                    navController.navigate(Rutas.actividades(usuarioId, asignatura, unidad))
                }
            )
        }

        composable(Rutas.PRUEBA, arguments = argUnidad) { entry ->
            val args = entry.arguments!!
            val usuarioId = args.getInt("usuarioId")
            val asignatura = Asignatura.valueOf(args.getString("asignatura")!!)
            val unidad = args.getString("unidad")!!
            PruebaScreen(
                db = db,
                usuarioId = usuarioId,
                asignatura = asignatura,
                unidad = unidad,
                onBack = { navController.popBackStack() },
                onTerminada = { intento ->
                    navController.navigate(Rutas.resultado(usuarioId, asignatura, unidad, intento)) {
                        popUpTo(Rutas.PRUEBA) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.RESULTADO, arguments = argResultado) { entry ->
            val args = entry.arguments!!
            ResultadoScreen(
                db = db,
                usuarioId = args.getInt("usuarioId"),
                asignatura = Asignatura.valueOf(args.getString("asignatura")!!),
                unidad = args.getString("unidad")!!,
                intento = args.getInt("intento"),
                onVolver = { navController.popBackStack() }
            )
        }

        // ---------- DOCENTE Y UTP (se migran en 8C y 8D) ----------
        composable(Rutas.DOCENTE, arguments = argUsuario) { entry ->
            DocenteHomeScreen(
                db = db,
                usuarioId = entry.arguments!!.getInt("usuarioId"),
                onLogout = { Sesion.cerrar() },
                onFormulario = { tipo -> navController.navigate(Rutas.formulario(tipo)) }
            )
        }
        composable(Rutas.UTP, arguments = argUsuario) { entry ->
            UtpHomeScreen(
                db = db,
                usuarioId = entry.arguments!!.getInt("usuarioId"),
                onLogout = { Sesion.cerrar() },
                onFormulario = { tipo -> navController.navigate(Rutas.formulario(tipo)) }
            )
        }
    }
}