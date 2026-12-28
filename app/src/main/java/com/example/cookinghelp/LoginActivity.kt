package com.example.cookinghelp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var autenticacao: FirebaseAuth

    private lateinit var edtEmail: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnEntrar: Button
    private lateinit var btnCriarConta: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Inicializar Firebase Authentication
        autenticacao = FirebaseAuth.getInstance()

        // Associar os componentes do XML
        edtEmail = findViewById(R.id.edtEmail)
        edtPassword = findViewById(R.id.edtPassword)
        btnEntrar = findViewById(R.id.btnEntrar)
        btnCriarConta = findViewById(R.id.btnCriarConta)

        // Botão para iniciar sessão
        btnEntrar.setOnClickListener {
            entrar()
        }

        // Botão para criar conta
        btnCriarConta.setOnClickListener {
            criarConta()
        }
    }

    private fun entrar() {
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show()
            return
        }

        autenticacao.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { tarefa ->
                if (tarefa.isSuccessful) {
                    Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        tarefa.exception?.localizedMessage ?: "Erro ao iniciar sessão.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun criarConta() {
        val email = edtEmail.text.toString().trim()
        val password = edtPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "A palavra-passe deve ter pelo menos 6 caracteres.", Toast.LENGTH_LONG).show()
            return
        }

        autenticacao.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { tarefa ->
                if (tarefa.isSuccessful) {
                    Toast.makeText(this, "Conta criada com sucesso!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        this,
                        tarefa.exception?.localizedMessage ?: "Erro ao criar conta.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}
