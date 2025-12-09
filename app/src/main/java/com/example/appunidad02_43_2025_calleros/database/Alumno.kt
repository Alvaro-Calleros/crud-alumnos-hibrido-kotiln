package com.example.appunidad02_43_2025_calleros.database

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Alumno(
    var id: Int = 0,

    // ID para Firebase (String nullable)
    var firebaseId: String? = null,

    var matricula: String = "",
    var nombre: String = "",
    var domicilio: String = "",

    // Mapear "especialidad" a "carrera" para el JSON del QR
    @SerializedName("carrera")
    var especialidad: String = "",

    var foto: String = "",

    // Bandera para saber si falta subir a la nube
    var pendienteSincronizacion: Boolean = false
) : Serializable