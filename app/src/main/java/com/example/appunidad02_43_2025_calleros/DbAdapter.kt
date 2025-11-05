package com.example.appunidad02_43_2025_calleros

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.appunidad02_43_2025_calleros.database.Alumno

class DbAdapter(
    private var listaAlumno: ArrayList<Alumno>,
    private val contexto: Context
) : RecyclerView.Adapter<DbAdapter.ViewHolder>(), View.OnClickListener {

    private val inflater: LayoutInflater = LayoutInflater.from(contexto)
    private var listener: View.OnClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = inflater.inflate(R.layout.alumno_item, parent, false)
        view.setOnClickListener(this)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val alumno = listaAlumno[position]
        holder.txtMatricula.text = alumno.matricula
        holder.txtNombre.text = alumno.nombre
        holder.txtCarrera.text = alumno.especialidad
        holder.txtDomicilio.text = alumno.domicilio

        // Carga segura de imagen con Glide
        if (!alumno.foto.isNullOrEmpty()) {
            Glide.with(contexto)
                .load(alumno.foto) // Puede ser una URI o un path
                .placeholder(R.drawable.alumno) // Imagen por defecto mientras carga
                .error(R.drawable.alumno) // Imagen si hay error
                .into(holder.idImagen)
        } else {
            holder.idImagen.setImageResource(R.drawable.alumno)
        }
    }

    override fun getItemCount(): Int = listaAlumno.size

    override fun onClick(v: View?) {
        listener?.onClick(v)
    }

    fun actualizarLista(lista: ArrayList<Alumno>) {
        listaAlumno = lista
        notifyDataSetChanged()
    }

    fun setOnClickListener(listener: View.OnClickListener) {
        this.listener = listener
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombre)
        val txtMatricula: TextView = itemView.findViewById(R.id.txtMatricula)
        val txtCarrera: TextView = itemView.findViewById(R.id.txtCarrera)
        val txtDomicilio: TextView = itemView.findViewById(R.id.txtDomicilio)
        val idImagen: ImageView = itemView.findViewById(R.id.imgAlumno)
    }
}
