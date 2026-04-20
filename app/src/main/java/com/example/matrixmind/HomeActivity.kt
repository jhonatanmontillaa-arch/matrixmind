package com.example.matrixmind

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.matrixmind.databinding.ActivityHomeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeActivity : AppCompatActivity() {

    //Parcial
    private lateinit var adapter: EntradaAdapter
    private val listaEntradas = mutableListOf<EntradaMental>()

    private lateinit var binding: ActivityHomeBinding
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadCrowImage()
        loadUserData()
        setupListeners()

        //Parcial
        adapter = EntradaAdapter(listaEntradas)
        binding.recyclerEntradas.layoutManager = LinearLayoutManager(this)
        binding.recyclerEntradas.adapter = adapter

        cargarEntradas()
    }

    //Parcial
    private fun cargarEntradas() {
        val uid = auth.currentUser?.uid ?: return

        db.reference.child("usuarios")
            .child(uid)
            .child("entradas")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    listaEntradas.clear()

                    for (dato in snapshot.children) {
                        val entrada = dato.getValue(EntradaMental::class.java)
                        entrada?.let { listaEntradas.add(it) }
                    }

                    adapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }
    private fun loadCrowImage() {
        Glide.with(this)
            .load(R.drawable.ic_crow_logo)
            .placeholder(R.drawable.ic_crow_logo)
            .error(R.drawable.ic_crow_logo)
            .into(binding.ivCrow)
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return

        db.reference.child("users").child(userId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val username = snapshot.child("username")
                        .getValue(String::class.java) ?: "aprendiz"
                    val level = snapshot.child("level")
                        .getValue(Int::class.java) ?: 1
                    val xp = snapshot.child("xp")
                        .getValue(Int::class.java) ?: 0

                    binding.tvGreeting.text = "Hola, $username"
                    binding.tvLevel.text = "Nivel $level"
                    binding.tvXp.text = "$xp / 100"
                    binding.progressXp.progress = xp
                }

                override fun onCancelled(error: DatabaseError) {
                    binding.tvGreeting.text = "Hola, aprendiz"
                }
            })
    }

    private fun setupListeners() {
        binding.btnPlay.setOnClickListener {
            // startActivity(Intent(this, GameActivity::class.java))
        }

        //Parcial
        binding.btnAgregarEntrada.setOnClickListener {
            guardarEntrada("Prueba", "Esto es una entrada")
        }

        //binding.cardCrow.setOnClickListener {
            // startActivity(Intent(this, CrowActivity::class.java))
        //}

        //binding.cardColorTest.setOnClickListener {
            // startActivity(Intent(this, ColorTestActivity::class.java))
        //}

        //binding.cardTutorial.setOnClickListener {
            // startActivity(Intent(this, TutorialActivity::class.java))
        //}

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }
    }

    //Parcial
    private fun guardarEntrada(titulo: String, contenido: String) {
        val uid = auth.currentUser?.uid ?: return

        val entrada = EntradaMental(titulo, contenido)

        db.reference.child("usuarios")
            .child(uid)
            .child("entradas")
            .push()
            .setValue(entrada)
    }
}