package com.example.appunidad02_43_2025_calleros

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.appunidad02_43_2025_calleros.database.Alumno
import com.google.gson.Gson
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.google.zxing.BarcodeFormat


class AcercaFragment : Fragment() {

    private lateinit var tvMatricula: TextView
    private lateinit var tvNombre: TextView
    private lateinit var tvEspecialidad: TextView
    private lateinit var tvDomicilio: TextView
    private lateinit var ivCodigoQr: ImageView
    private lateinit var ivPerfil: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_acerca, container, false)

        iniciarComponentes(view)

        cargarMisDatos()

        return view
    }

    private fun iniciarComponentes(view: View) {
        tvMatricula = view.findViewById(R.id.tvMatricula)
        tvNombre = view.findViewById(R.id.tvNombre)
        tvEspecialidad = view.findViewById(R.id.tvEspecialidad)
        tvDomicilio = view.findViewById(R.id.tvDomicilio)
        ivCodigoQr = view.findViewById(R.id.ivCodigoQr)
        ivPerfil = view.findViewById(R.id.ivPerfil)
    }

    private fun cargarMisDatos() {
        try {
            val miAlumno = Alumno().apply {
                matricula = "2024030359"
                nombre = "Alvaro Calleros Sanchez"
                especialidad = "Ing. Tecnologias e Innovacion"
                domicilio = "Real Del valle coto 13"
                foto = "https://res.cloudinary.com/db184l998/image/upload/v1765306482/alvaro_nhdn3m.png"
            }

            tvMatricula.text = "Matrícula: ${miAlumno.matricula}"
            tvNombre.text = "Nombre: ${miAlumno.nombre}"
            tvEspecialidad.text = "Especialidad: ${miAlumno.especialidad}"
            tvDomicilio.text = "Domicilio: ${miAlumno.domicilio}"

            val gson = Gson()
            val jsonString = gson.toJson(miAlumno)

            val barcodeEncoder = BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(jsonString, BarcodeFormat.QR_CODE, 600, 600)

            ivCodigoQr.setImageBitmap(bitmap)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error generando QR", Toast.LENGTH_SHORT).show()
        }
    }
}