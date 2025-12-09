package com.example.appunidad02_43_2025_calleros

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import com.example.appunidad02_43_2025_calleros.database.Alumno
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class InicioFragment : Fragment() {

    // 1. Declaración de variables
    private lateinit var btnEscanear: Button

    // 2. Launcher del Escáner
    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            procesarYRedireccionar(result.contents)
        } else {
            Toast.makeText(requireContext(), "Escaneo cancelado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_inicio, container, false)
        iniciarComponentes(view)
        eventosClic()
        return view
    }

    private fun iniciarComponentes(view: View) {
        btnEscanear = view.findViewById(R.id.btnEscanearQr)
    }

    private fun eventosClic() {
        btnEscanear.setOnClickListener {
            val options = ScanOptions()
            options.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            options.setPrompt("Escanea el QR del Alumno")
            options.setCameraId(0)
            options.setBeepEnabled(true)
            options.setOrientationLocked(true) // Recuerda que forzamos portrait en Manifest

            barcodeLauncher.launch(options)
        }
    }

    private fun procesarYRedireccionar(jsonString: String) {
        try {
            val gson = Gson()
            val alumnoEscaneado = gson.fromJson(jsonString, Alumno::class.java)

            // Validamos mínimamente
            if (!alumnoEscaneado.matricula.isNullOrEmpty()) {

                // PREPARAMOS LA NAVEGACIÓN HACIA ALUMNOSFRAGMENT
                val fragmentAlumnos = AlumnosFragment()

                // Empaquetamos el objeto igual que lo haces en ListaFragment
                val bundle = Bundle().apply {
                    putSerializable("miAlumno", alumnoEscaneado)
                }
                fragmentAlumnos.arguments = bundle

                // Opcional: Actualizar visualmente el menú inferior (BottomNav) para que se ilumine "Alumnos"
                val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.btnNavegador)
                bottomNav.menu.findItem(R.id.btnAlumnos).isChecked = true

                // Ejecutamos la transacción (Cambio de pantalla)
                parentFragmentManager.beginTransaction()
                    .replace(R.id.frmContenedor, fragmentAlumnos)
                    .addToBackStack(null)
                    .commit()

                Toast.makeText(requireContext(), "QR Leído. Redireccionando...", Toast.LENGTH_SHORT).show()

            } else {
                Toast.makeText(requireContext(), "QR inválido", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error al procesar QR", Toast.LENGTH_SHORT).show()
        }
    }
}