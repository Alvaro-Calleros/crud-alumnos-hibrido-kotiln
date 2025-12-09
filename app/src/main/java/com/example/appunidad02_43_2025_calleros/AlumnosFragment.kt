package com.example.appunidad02_43_2025_calleros

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.appunidad02_43_2025_calleros.database.Alumno
import com.example.appunidad02_43_2025_calleros.database.AlumnoDB
import android.net.ConnectivityManager
import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference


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

    private lateinit var txtFoto : TextView
    private lateinit var databaseRef: DatabaseReference

    companion object {
        private const val PICK_IMAGE_REQUEST = 1
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_alumnos, container, false)
        iniciarComponentes(view)
        eventosclic()
        databaseRef = FirebaseDatabase.getInstance().getReference("alumnos")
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
        txtFoto = view.findViewById(R.id.txtFoto)
        imgFoto = view.findViewById(R.id.imgAlumno)

        AlumnoFromListFragment()
    }
    fun AlumnoFromListFragment() {
        val alumnoLista = arguments?.getSerializable("miAlumno") as? Alumno


        alumnoLista?.let {
            Toast.makeText(requireContext(), alumnoLista.nombre.toString(), Toast.LENGTH_SHORT).show()
            txtMatricula.setText(alumnoLista.matricula)
            txtNombre.setText(alumnoLista.nombre)
            txtDomicilio.setText(alumnoLista.domicilio)
            txtEspecialidad.setText(alumnoLista.especialidad)
            txtFoto.setText(alumnoLista.foto.toString())    

            Glide.with(requireContext())
                .load(alumnoLista.foto)
                .error(R.drawable.alumno)
                .apply(RequestOptions().override(100, 100))
                .into(imgFoto)
            imgFoto.tag = alumnoLista.foto
            txtFoto.setText(imgFoto.tag?.toString())

        }
    }
    fun eventosclic(){
        btnGuardar.setOnClickListener {
            if (txtMatricula.text.isEmpty() || txtNombre.text.isEmpty() || txtDomicilio.text.isEmpty() || txtEspecialidad.text.isEmpty()) {
                Toast.makeText(requireContext(), "Faltó Información", Toast.LENGTH_SHORT).show()
            } else {
                val db = AlumnoDB(requireContext())
                db.openDataBase()
                val matricula = txtMatricula.text.toString()
                val nombre = txtNombre.text.toString()
                val domicilio = txtDomicilio.text.toString()
                val especialidad = txtEspecialidad.text.toString()
                val foto = imgFoto.tag?.toString() ?: ""
                txtFoto.text = foto

                // Validar si existe localmente
                val alumnoExistente: Alumno = db.getAlumno(matricula)

                val dataAlumno = Alumno().apply {
                    this.matricula = matricula
                    this.nombre = nombre
                    this.domicilio = domicilio
                    this.especialidad = especialidad
                    this.foto = foto
                    if (alumnoExistente.id != 0) {
                        this.id = alumnoExistente.id
                        this.firebaseId = alumnoExistente.firebaseId
                    }
                }

                if (isNetworkAvailable()) {
                    // SI HAY INTERNET -> Subir a Firebase
                    if (dataAlumno.firebaseId.isNullOrEmpty()) {
                        dataAlumno.firebaseId = databaseRef.push().key
                    }

                    dataAlumno.pendienteSincronizacion = false // Ya se va a subir

                    // Guardar en Nube
                    dataAlumno.firebaseId?.let { key ->
                        databaseRef.child(key).setValue(dataAlumno)
                            .addOnSuccessListener {
                                Toast.makeText(requireContext(), "Sincronizado con Firebase", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(requireContext(), "Error en nube, guardado local", Toast.LENGTH_SHORT).show()

                            }
                    }
                } else {
                    // SI NO HAY INTERNET -> Guardar solo local marcado como pendiente
                    dataAlumno.pendienteSincronizacion = true
                    Toast.makeText(requireContext(), "Sin internet: Guardado local (Pendiente)", Toast.LENGTH_SHORT).show()
                }


                // GUARDADO EN SQLITE
                if (alumnoExistente.id != 0) {
                    val builder = AlertDialog.Builder(requireContext())
                    builder.setTitle("CRUD Alumnos")
                    builder.setMessage("El alumno ya existe ¿Deseas Actualizar datos?")
                    builder.setPositiveButton("Aceptar") { dialog, which ->
                        val id = db.actualizarAlumno(dataAlumno, alumnoExistente.id)
                        if (id > 0) Toast.makeText(requireContext(), "Actualizado Local ID = $id", Toast.LENGTH_SHORT).show()
                    }
                    builder.setNegativeButton("Cancelar") { _, _ -> }
                    builder.show()
                } else {
                    val id = db.insertarAlumno(dataAlumno)
                    if (id > 0) Toast.makeText(requireContext(), "Insertado Local ID = $id", Toast.LENGTH_SHORT).show()
                    else Toast.makeText(requireContext(), "Error al insertar local", Toast.LENGTH_SHORT).show()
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
                val alumno: Alumno = db.getAlumno(txtMatricula.text.toString())
                if (alumno.id != 0) {
                    txtNombre.setText(alumno.nombre)
                    txtDomicilio.setText(alumno.domicilio)
                    txtEspecialidad.setText(alumno.especialidad)

                    Glide.with(requireContext()).load(Uri.parse(alumno.foto)).apply(RequestOptions().override(100,100)).into(imgFoto)

                    imgFoto.tag = alumno.foto
                    txtFoto.text = imgFoto.tag?.toString()

                } else {
                    Toast.makeText(
                        requireContext(),
                        "No se encotro al alumno",
                        Toast.LENGTH_SHORT
                    ).show()

                }
                db.close()
            }



        }
        btnBorrar.setOnClickListener {
            if (txtMatricula.text.isEmpty()) {
                Toast.makeText(requireContext(), "Faltó capturar Matricula", Toast.LENGTH_SHORT).show()
            } else {
                val builder = AlertDialog.Builder(requireContext())
                builder.setTitle("CRUD Alumnos")
                builder.setMessage("¿Deseas Eliminar datos del Alumno permanentemente?")

                builder.setPositiveButton("Aceptar") { _, _ ->
                    db = AlumnoDB(requireContext())
                    db.openDataBase()

                    // 1. Buscamos al alumno para obtener su ID de Firebase
                    val alumno: Alumno = db.getAlumno(txtMatricula.text.toString())

                    if (alumno.id != 0) {

                        if (!alumno.firebaseId.isNullOrEmpty()) {
                            if (isNetworkAvailable()) {
                                // Caso A: Hay internet -> Borramos directo de Firebase
                                databaseRef.child(alumno.firebaseId!!).removeValue()
                                    .addOnSuccessListener {
                                        Toast.makeText(requireContext(), "Eliminado de Firebase", Toast.LENGTH_SHORT).show()
                                    }
                            } else {
                                // Caso B: NO hay internet -> Lo agendamos para borrar luego
                                agregarBorradoPendiente(alumno.firebaseId!!)
                                Toast.makeText(requireContext(), "Sin red. Se borrará de la nube al reconectar.", Toast.LENGTH_LONG).show()
                            }
                        }

                        val id: Int = db.borrarAlumno(alumno.id)
                        if (id > 0) {
                            Toast.makeText(requireContext(), "Se Borró Localmente", Toast.LENGTH_SHORT).show()
                            btnLimpiar.performClick() // Limpiamos los campos visualmente
                        } else {
                            Toast.makeText(requireContext(), "No fue posible borrar localmente", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(requireContext(), "Alumno no encontrado", Toast.LENGTH_SHORT).show()
                    }
                    // db.close() // opcional (testear)
                }
                builder.setNegativeButton("Cancelar") { _, _ -> }
                builder.show()
            }
        }
        imgFoto.setOnClickListener(View.OnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        })
        btnLimpiar.setOnClickListener {
            txtNombre.setText("")
            txtMatricula.setText("")
            txtDomicilio.setText("")
            txtEspecialidad.setText("")
            txtFoto.setText("")

            imgFoto.setImageResource(R.drawable.alumno)
            imgFoto.tag = null

        }

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            val uri: Uri? = data.data
            imgFoto.setImageURI(uri)
            imgFoto.tag = uri.toString()
            txtFoto.text = imgFoto.tag?.toString()
        }
    }

    override fun onResume() {
        super.onResume()
        //  cuando se abre el fragment, si hay internet, intentamos subir lo pendiente
        if (isNetworkAvailable()) {
            sincronizarDatosPendientes()
            sincronizarBorradosPendientes()
        }
    }

    private fun sincronizarDatosPendientes() {
        val db = AlumnoDB(requireContext())
        db.openDataBase()

        val todos = db.leerTodos() // Leemos todos para buscar los "sucios"

        for (alumno in todos) {
            if (alumno.pendienteSincronizacion) {
                // Si le falta ID de nube, se lo generamos
                if (alumno.firebaseId.isNullOrEmpty()) {
                    alumno.firebaseId = databaseRef.push().key
                }

                // Subimos a Firebase
                alumno.firebaseId?.let { key ->
                    databaseRef.child(key).setValue(alumno)
                        .addOnSuccessListener {
                            // Éxito: Ya no está pendiente
                            alumno.pendienteSincronizacion = false
                            db.actualizarAlumno(alumno, alumno.id)
                            Toast.makeText(requireContext(), "Sincronización automática completada", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            // pendiente
                        }
                }
            }
        }
    }

    private fun sincronizarBorradosPendientes() {
        val prefs = requireContext().getSharedPreferences("pendientes_borrar", Context.MODE_PRIVATE)
        val setIds = prefs.getStringSet("ids", HashSet())?.toMutableSet() ?: return

        if (setIds.isNotEmpty()) {
            val iterator = setIds.iterator()
            while (iterator.hasNext()) {
                val idBorrar = iterator.next()

                // Intentamos borrar de Firebase
                databaseRef.child(idBorrar).removeValue()
                    .addOnSuccessListener {
                        // Si se borra de la nube, lo quitamos de la lista local
                        val currentSet = prefs.getStringSet("ids", HashSet())?.toMutableSet() ?: mutableSetOf()
                        currentSet.remove(idBorrar)
                        prefs.edit().putStringSet("ids", currentSet).apply()
                        Toast.makeText(requireContext(), "Borrado pendiente sincronizado", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
    // funcion auxiliar para verificar conexion
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetworkInfo = connectivityManager.activeNetworkInfo
        return activeNetworkInfo != null && activeNetworkInfo.isConnected
    }

    // funcion para guardar IDs pendientes de borrar (Offline)
    private fun agregarBorradoPendiente(idFirebase: String) {
        val prefs = requireContext().getSharedPreferences("pendientes_borrar", Context.MODE_PRIVATE)
        val setIds = prefs.getStringSet("ids", HashSet())?.toMutableSet() ?: mutableSetOf()

        setIds.add(idFirebase) // agrega el ID a la lista

        prefs.edit().putStringSet("ids", setIds).apply()
    }
}