package com.example.appunidad02_43_2025_calleros

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appunidad02_43_2025_calleros.database.Alumno
import com.example.appunidad02_43_2025_calleros.database.AlumnoDB
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ListaFragment : Fragment() {

    private lateinit var btnAgregarAlumno: FloatingActionButton
    private lateinit var adapter: DbAdapter
    private lateinit var rcvLista: RecyclerView
    private lateinit var listaAlumno: ArrayList<Alumno>
    private lateinit var srv: SearchView
    private lateinit var db: AlumnoDB

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_lista, container, false)
        initComponent(view)
        eventClick()
        return view
    }

    private fun initComponent(view: View) {
        btnAgregarAlumno = view.findViewById(R.id.btnAgregarAlumno)
        srv = view.findViewById(R.id.srvAlumnos)
        rcvLista = view.findViewById(R.id.recId)

        listaAlumno = ArrayList()
        db = AlumnoDB(requireContext())

        rcvLista.layoutManager = LinearLayoutManager(requireContext())
        adapter = DbAdapter(listaAlumno, requireContext())
        rcvLista.adapter = adapter

        cargarAlumnos()
    }

    private fun eventClick() {
        btnAgregarAlumno.setOnClickListener {
            cambiarFragment(AlumnosFragment())
            true
        }

        adapter.setOnClickListener (View.OnClickListener{
            val pos : Int = rcvLista.getChildLayoutPosition(it)
            val alumno : Alumno = adapter.getAlumno(pos)

            val bundle = Bundle().apply {
                putSerializable("miAlumno", alumno)
            }

            val AlumnoFragment = AlumnosFragment()
            AlumnoFragment.arguments = bundle
            val bottom = requireActivity().findViewById<BottomNavigationView>(R.id.btnNavegador)
            bottom.menu.findItem(R.id.btnAlumnos).isChecked = true
            parentFragmentManager.beginTransaction().replace(R.id.frmContenedor,
                AlumnoFragment).addToBackStack(null).commit()
        })

        srv.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter.filter(newText)
                return true
            }
        })
    }
    fun getItem(position : Int): Alumno {
        return listaAlumno[position]
    }
    private fun cargarAlumnos() {
        try {
            db.openDataBase()
            val alumnosDB = db.leerTodos()
            db.close()

            listaAlumno.clear()
            listaAlumno.addAll(alumnosDB)
            adapter.actualizarLista(listaAlumno)

            Toast.makeText(requireContext(), "Lista actualizada (${listaAlumno.size})", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error al cargar alumnos: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun cambiarFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.frmContenedor, fragment)
            .addToBackStack(null)
            .commit()
    }
}
