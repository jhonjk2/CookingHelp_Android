package com.example.cookinghelp
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class AdicionarReceitaActivity : AppCompatActivity() {

    private var imagemSelecionada: Uri? = null
    private val db = FirebaseFirestore.getInstance()
    private var estaGuardando = false

    private val selecionarImagem =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->

            if (uri != null) {
                imagemSelecionada = uri

                val imgReceita = findViewById<ImageView>(R.id.imgReceita)
                imgReceita.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_adicionar_receita)

        // Receber os dados enviados pela MainActivity
        val origem = intent.getStringExtra("origem")
        val titulo = intent.getStringExtra("titulo")

        // Confirmar a origem da navegação
        if (origem != "MainActivity") {
            Toast.makeText(
                this,
                "Origem da navegação inválida.",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        // Utilizar o título recebido
        title = titulo ?: "Adicionar Receita"

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val edtNomeReceita = findViewById<EditText>(R.id.edtNomeReceita)
        val edtDescricaoReceita = findViewById<EditText>(R.id.edtDescricaoReceita)
        val edtTempoPreparacao = findViewById<EditText>(R.id.edtTempoPreparacao)
        val edtIngredientes = findViewById<EditText>(R.id.edtIngredientes)
        val edtPassos = findViewById<EditText>(R.id.edtPassos)

        val btnEscolherImagem = findViewById<Button>(R.id.btnEscolherImagem)
        val btnGuardarReceita = findViewById<Button>(R.id.btnGuardarReceita)

        btnEscolherImagem.setOnClickListener {
            selecionarImagem.launch("image/*")
        }

        btnGuardarReceita.setOnClickListener {

            if (estaGuardando) {
                return@setOnClickListener
            }

            val nome = edtNomeReceita.text.toString().trim()
            val descricao = edtDescricaoReceita.text.toString().trim()
            val tempo = edtTempoPreparacao.text.toString().trim()
            val ingredientes = edtIngredientes.text.toString().trim()
            val passos = edtPassos.text.toString().trim()

            if (nome.isEmpty() || descricao.isEmpty() ||
                tempo.isEmpty() || ingredientes.isEmpty() || passos.isEmpty()
            ) {
                Toast.makeText( this, "Preencha todos os campos.",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val imagem = imagemSelecionada

            if (imagem == null) {
                Toast.makeText(this,"Escolha uma foto.",Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val utilizadorId = FirebaseAuth.getInstance().currentUser?.uid

            if (utilizadorId == null) {
                Toast.makeText(this,"Utilizador não autenticado.",Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            estaGuardando = true
            btnGuardarReceita.isEnabled = false

            CloudinaryUploader.uploadImage(this, imagem) { imageUrl, error ->

                if (imageUrl != null) {

                    val receita = hashMapOf(
                        "nome" to nome,
                        "descricao" to descricao,
                        "tempoPreparacao" to tempo,
                        "ingredientes" to ingredientes,
                        "passos" to passos,
                        "fotografiaUrl" to imageUrl,
                        "utilizadorId" to utilizadorId,
                        "dataCriacao" to FieldValue.serverTimestamp()
                    )

                    db.collection("receitas")
                        .add(receita)
                        .addOnSuccessListener {
                            Toast.makeText(this,"Receita enviada com sucesso!",Toast.LENGTH_LONG).show()

                            // devolver uma resposta à MainActivity
                            val resultado = intent.apply {
                                putExtra( "resposta","Receita guardada com sucesso!")
                            }

                            setResult(RESULT_OK, resultado)
                            finish()
                        }
                        .addOnFailureListener { erro ->

                            estaGuardando = false
                            btnGuardarReceita.isEnabled = true

                            Toast.makeText(this,"Erro ao guardar receita: ${erro.message}",Toast.LENGTH_LONG).show()
                        }

                } else {
                    estaGuardando = false
                    btnGuardarReceita.isEnabled = true

                    Toast.makeText(this,error ?: "Não foi possível enviar a fotografia.",Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
