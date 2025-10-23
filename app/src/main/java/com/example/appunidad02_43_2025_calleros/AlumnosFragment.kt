package com.example.appunidad02_43_2025_calleros

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.example.appunidad02_43_2025_calleros.database.Alumno
import com.example.appunidad02_43_2025_calleros.database.AlumnoDB

class AlumnosFragment : Fragment() {
    private lateinit var btnGuardar : Button
    private lateinit var btnBuscar : Button
    private lateinit var btnBorrar : Button
    private lateinit var btnLimpiar : Button

    private lateinit var txtMatricula : EditText
    private lateinit var txtNombre : EditText
    private lateinit var txtDomicilio : EditText
    private lateinit var txtEspecialidad : EditText


    private lateinit var imgFoto : ImageView

    private lateinit var db: AlumnoDB

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_alumnos, container, false)
        iniciarComponentes(view)
        eventosclic()
        return view
    }

    fun iniciarComponentes(view : View){

        btnGuardar = view.findViewById(R.id.btnGuardar)
        btnBuscar = view.findViewById(R.id.btnBuscar)
        btnBorrar = view.findViewById(R.id.btnBorrar)
        btnLimpiar = view.findViewById(R.id.btnLimpiar)

        txtNombre = view.findViewById(R.id.txtNombre)
        txtMatricula = view.findViewById(R.id.txtMatricula)
        txtDomicilio = view.findViewById(R.id.txtDomicilio)
        txtEspecialidad = view.findViewById(R.id.txtEspecialidad)
        imgFoto = view.findViewById(R.id.imgAlumno)

    }

    fun eventosclic(){
        //boton Guardar
        btnGuardar.setOnClickListener{
            if (txtMatricula.text.isEmpty() ||txtNombre.text.isEmpty() ||txtDomicilio.text.isEmpty() ||txtEspecialidad.text.isEmpty() )
            {
                Toast.makeText(requireContext(), "Faltó Información", Toast.LENGTH_SHORT).show()
            }
            else {
                val db = AlumnoDB(requireContext())
                db.openDataBase()
                val matricula = txtMatricula.text.toString()
                val nombre = txtNombre.text.toString()
                val domicilio = txtDomicilio.text.toString()
                val especialidad = txtEspecialidad.text.toString()

                // Generar el objeto alumno y asignar los datos

                val nuevoAlumno = Alumno().apply {
                    this.matricula = matricula
                    this.nombre = nombre
                    this.domicilio = domicilio
                    this.especialidad = especialidad
                }
                // insert alumno en tabla
                val id : Long = db.insertarAlumno(nuevoAlumno)
                // validar si agrego
                if (id>0)
                {
                    Toast.makeText(requireContext(), "Se agregó con exito, ID = $id", Toast.LENGTH_SHORT).show()
                }
                else
                {
                    Toast.makeText(requireContext(), "No fue posible agregar alumno", Toast.LENGTH_SHORT).show()

                }
            }
        }

        btnBuscar.setOnClickListener{
            // Validar
            if (txtMatricula.text.isEmpty()) Toast.makeText(requireContext(),
                "Falto capturar Matricula", Toast.LENGTH_SHORT
                ).show()
            else
            {
                db = AlumnoDB(requireContext())
                db.openDataBase()
                val alumno : Alumno = db.getAlumno(txtMatricula.text.toString())
                if (alumno.id!=0)
                {
                    txtNombre.setText(alumno.nombre)
                    txtDomicilio.setText(alumno.domicilio)
                    txtEspecialidad.setText(alumno.especialidad)
                }
                else{
                    Toast.makeText(requireContext(), "No se encotro al alumno", Toast.LENGTH_SHORT).show()
                }
                db.close()
            }


        }
        btnLimpiar.setOnClickListener {
            txtNombre.setText("")
            txtMatricula.setText("")
            txtDomicilio.setText("")
            txtEspecialidad.setText("")
        }

    }
}