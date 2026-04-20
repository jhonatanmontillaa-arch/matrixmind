package com.example.matrixmind

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.matrixmind.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance()

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnRegister.setOnClickListener {
            registerUser()
        }

        binding.tvGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registerUser() {
        val username = binding.etUsername.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        if (username.isEmpty()) {
            binding.tilUsername.error = "Ingresa un nombre de usuario"
            return
        }
        if (email.isEmpty()) {
            binding.tilEmail.error = "Ingresa tu email"
            return
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Ingresa una contraseña"
            return
        }
        if (password.length < 6) {
            binding.tilPassword.error = "Mínimo 6 caracteres"
            return
        }
        if (password != confirmPassword) {
            binding.tilConfirmPassword.error = "Las contraseñas no coinciden"
            return
        }

        binding.tilUsername.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        setLoading(true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val userId = result.user?.uid ?: run {
                    setLoading(false)
                    return@addOnSuccessListener
                }
                saveUserToRealtimeDB(userId, username, email)
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun saveUserToRealtimeDB(userId: String, username: String, email: String) {
        val user = mapOf(
            "username" to username,
            "email" to email,
            "level" to 1,
            "xp" to 0,
            "createdAt" to System.currentTimeMillis()
        )

        db.reference.child("users").child(userId)
            .setValue(user)
            .addOnSuccessListener {
                setLoading(false)
                val intent = Intent(this@RegisterActivity, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .addOnFailureListener { e ->
                setLoading(false)
                Toast.makeText(this@RegisterActivity, e.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnRegister.isEnabled = !isLoading
        binding.btnRegister.text = if (isLoading) "Creando cuenta..."
        else getString(R.string.btn_register)
    }
}