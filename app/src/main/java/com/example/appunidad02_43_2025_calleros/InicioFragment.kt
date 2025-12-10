package com.example.appunidad02_43_2025_calleros

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.appunidad02_43_2025_calleros.database.Alumno
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class InicioFragment : Fragment() {

    private lateinit var btnEscanear: Button

    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            procesarDatosYConfirmar(result.contents)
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
            options.setOrientationLocked(true)
            barcodeLauncher.launch(options)
        }
    }

    private fun procesarDatosYConfirmar(jsonString: String) {
        try {
            val gson = Gson()
            val alumnoEscaneado = gson.fromJson(jsonString, Alumno::class.java)

            if (!alumnoEscaneado.matricula.isNullOrEmpty()) {
                mostrarDialogoConfirmacion(alumnoEscaneado)
            } else {
                Toast.makeText(requireContext(), "El QR no contiene datos válidos", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error al leer el formato del QR", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mostrarDialogoConfirmacion(alumno: Alumno) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Validar Datos Escaneados")

        val mensaje = """
            Matrícula: ${alumno.matricula}
            Nombre: ${alumno.nombre}
            Carrera: ${alumno.especialidad}
            Domicilio: ${alumno.domicilio}
            
            ¿Deseas cargar estos datos?
        """.trimIndent()

        builder.setMessage(mensaje)

        builder.setPositiveButton("Validar y Cargar") { dialog, _ ->
            redireccionarAFormulario(alumno)
            dialog.dismiss()
        }

        builder.setNegativeButton("Cancelar") { dialog, _ ->
            Toast.makeText(requireContext(), "Operación cancelada", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.show()
    }

    private fun redireccionarAFormulario(alumno: Alumno) {
        val fragmentAlumnos = AlumnosFragment()

        val bundle = Bundle().apply {
            putSerializable("miAlumno", alumno)
        }
        fragmentAlumnos.arguments = bundle

        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.btnNavegador)
        bottomNav.menu.findItem(R.id.btnAlumnos).isChecked = true

        parentFragmentManager.beginTransaction()
            .replace(R.id.frmContenedor, fragmentAlumnos)
            .addToBackStack(null)
            .commit()

        Toast.makeText(requireContext(), "Datos cargados en formulario", Toast.LENGTH_SHORT).show()
    }
}