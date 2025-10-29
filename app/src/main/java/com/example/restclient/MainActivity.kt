package com.example.restclient

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.restclient.adapter.CompteAdapter
import com.example.restclient.entities.Compte
import com.example.restclient.repository.CompteRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity(), CompteAdapter.OnDeleteClickListener, CompteAdapter.OnUpdateClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CompteAdapter
    private lateinit var formatGroup: RadioGroup
    private lateinit var addBtn: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        formatGroup = findViewById(R.id.formatGroup)
        addBtn = findViewById(R.id.fabAdd)

        adapter = CompteAdapter(this, this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        formatGroup.setOnCheckedChangeListener { _, checkedId ->
            val format = if (checkedId == R.id.radioJson) "JSON" else "XML"
            loadData(format)
        }

        addBtn.setOnClickListener { showAddCompteDialog() }

        loadData("JSON")
    }

    private val currentDateFormatted: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)

    private fun showAddCompteDialog() {
        val builder = AlertDialog.Builder(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_compte, null)
        val etSolde = dialogView.findViewById<EditText>(R.id.etSolde)
        val typeGroup = dialogView.findViewById<RadioGroup>(R.id.typeGroup)

        builder.setView(dialogView)
            .setTitle("Ajouter un compte")
            .setPositiveButton("Ajouter") { _, _ ->
                val solde = etSolde.text.toString()
                val type = if (typeGroup.checkedRadioButtonId == R.id.radioCourant) "COURANT" else "EPARGNE"
                val compte = Compte(null, solde.toDouble(), type, currentDateFormatted)
                addCompte(compte)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun addCompte(compte: Compte) {
        val repo = CompteRepository("JSON")
        repo.addCompte(compte, object : Callback<Compte?> {
            override fun onResponse(call: Call<Compte?>, response: Response<Compte?>) {
                if (response.isSuccessful) {
                    showToast("Compte ajouté")
                    loadData("JSON")
                }
            }
            override fun onFailure(call: Call<Compte?>, t: Throwable) {
                showToast("Erreur lors de l'ajout: ${t.message}")
            }
        })
    }

    private fun loadData(format: String) {
        val repo = CompteRepository(format)
        repo.getAllCompte(object : Callback<MutableList<Compte?>?> {
            override fun onResponse(call: Call<MutableList<Compte?>?>, response: Response<MutableList<Compte?>?>) {
                if (response.isSuccessful) {
                    adapter.updateData(response.body() ?: mutableListOf())
                }
            }
            override fun onFailure(call: Call<MutableList<Compte?>?>, t: Throwable) {
                showToast("Erreur: ${t.message}")
            }
        })
    }

    override fun onUpdateClick(compte: Compte) { /* Même logique que Add, mais pour update */ }
    override fun onDeleteClick(compte: Compte) { /* Même logique que Delete */ }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}
