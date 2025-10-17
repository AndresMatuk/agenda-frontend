package com.example.agendaapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import android.graphics.Color

class MainActivity : AppCompatActivity() {

    private lateinit var fecha: EditText
    private lateinit var asunto: EditText
    private lateinit var actividad: EditText
    private lateinit var btnAgregar: Button
    private lateinit var btnConsultar: Button
    private lateinit var tabla: TableLayout

    private val url = "http://10.0.2.2:3000"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fecha = findViewById(R.id.txtFecha)
        asunto = findViewById(R.id.txtAsunto)
        actividad = findViewById(R.id.txtActividad)
        btnAgregar = findViewById(R.id.btnAgregar)
        btnConsultar = findViewById(R.id.btnConsultar)
        tabla = findViewById(R.id.tableResultados)

        btnAgregar.setOnClickListener { agregar() }
        btnConsultar.setOnClickListener { consultar() }
    }

    private fun agregar() {
        if (fecha.text.isBlank() || asunto.text.isBlank() || actividad.text.isBlank()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val request = object : StringRequest(
            Request.Method.POST, "$url/agregar",
            { response ->
                Toast.makeText(this, response, Toast.LENGTH_LONG).show()
            },
            { error ->
                val networkResponse = error.networkResponse
                val errorMsg = if (networkResponse != null) {
                    "Error HTTP ${networkResponse.statusCode}: ${String(networkResponse.data)}"
                } else {
                    "Error de conexión: ${error.localizedMessage ?: "Desconocido"}"
                }
                Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
            }

        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["fecha"] = fecha.text.toString()
                params["asunto"] = asunto.text.toString()
                params["actividad"] = actividad.text.toString()
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun consultar() {
        val request = JsonArrayRequest(
            Request.Method.GET, "$url/consultar", null,
            { response ->
                if (tabla.childCount > 1) {
                    tabla.removeViews(1, tabla.childCount - 1)
                }

                for (i in 0 until response.length()) {
                    val obj: JSONObject = response.getJSONObject(i)

                    val fila = TableRow(this)
                    fila.setPadding(8, 8, 8, 8)

                    val colFecha = TextView(this)
                    colFecha.text = obj.getString("fecha")
                    colFecha.setPadding(8, 8, 8, 8)

                    val colAsunto = TextView(this)
                    colAsunto.text = obj.getString("asunto")
                    colAsunto.setPadding(8, 8, 8, 8)

                    fila.addView(colFecha)
                    fila.addView(colAsunto)

                    if (i % 2 == 0)
                        fila.setBackgroundColor(Color.parseColor("#F9FAFB")) // gris muy claro
                    else
                        fila.setBackgroundColor(Color.parseColor("#FFFFFF")) // blanco

                    fila.setOnClickListener {
                        mostrarModalDetalle(obj)
                    }

                    tabla.addView(fila)
                }
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        )
        Volley.newRequestQueue(this).add(request)
    }

    private fun mostrarModalDetalle(obj: JSONObject) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Detalles de la Actividad")
        builder.setMessage(
            """
            🆔 ID: ${obj.getInt("id_agenda")}
            📅 Fecha: ${obj.getString("fecha")}
            📝 Asunto: ${obj.getString("asunto")}
            💡 Actividad: ${obj.getString("actividad")}
            """.trimIndent()
        )
        builder.setPositiveButton("Cerrar", null)
        builder.show()
    }
}
