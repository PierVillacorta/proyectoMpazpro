package cl.duoc.mpazpro.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = Sesion.token

        val peticion = if (token != null) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        val respuesta = chain.proceed(peticion)

        if (token != null && respuesta.code == 401) {
            Sesion.cerrar()
        }
        return respuesta
    }
}