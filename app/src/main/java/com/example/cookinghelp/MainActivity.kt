package com.example.cookinghelp
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import android.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerReceitas: RecyclerView
    private val db = FirebaseFirestore.getInstance()

    // Receber o resultado da segunda Activity
    private val adicionarReceitaLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->

            if (resultado.resultCode == RESULT_OK) {

                val mensagem = resultado.data?.getStringExtra("resposta")

                if (mensagem != null) {
                    Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                }

                carregarReceitas()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Configurar a lista de receitas
        recyclerReceitas = findViewById(R.id.recyclerReceitas)
        recyclerReceitas.layoutManager = LinearLayoutManager(this)

        carregarReceitas()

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

        // bt para adicionar uma nova receita
        val btnAdicionarReceita = findViewById<Button>(R.id.btnAdicionarReceita)

        btnAdicionarReceita.setOnClickListener {

            val intent = Intent(this, AdicionarReceitaActivity::class.java)

            // Enviar dados para a segunda Activity
            intent.putExtra("origem", "MainActivity")
            intent.putExtra("titulo", "Adicionar uma nova receita")

            adicionarReceitaLauncher.launch(intent)
        }
    }

    // carregar as receitas do Firestore
    private fun carregarReceitas() {

        db.collection("receitas").get().addOnSuccessListener { resultado ->
                val listaReceitas = resultado.documents.mapNotNull { documento ->

            documento.toObject(Receita::class.java)?.copy(
                id = documento.id
            )
                    }

            recyclerReceitas.adapter = ReceitaAdapter(listaReceitas) { receita ->
                confirmarExclusao(receita)
                }
            }
            .addOnFailureListener { erro ->Toast.makeText(this,"Erro ao carregar receitas: ${erro.message}",Toast.LENGTH_LONG).show()
            }

    }

    private fun confirmarExclusao(receita: Receita) {

        AlertDialog.Builder(this)
            .setTitle("Excluir receita")
            .setMessage("Tens a certeza de que desejas excluir ${receita.nome}?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Excluir") { _, _ ->

                val utilizadorAtual = FirebaseAuth.getInstance().currentUser

                if (utilizadorAtual == null ||
                    utilizadorAtual.uid != receita.utilizadorId
                ) {
                    Toast.makeText(
                        this,
                        "Não tens permissão para excluir esta receita.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@setPositiveButton
                }

                db.collection("receitas")
                    .document(receita.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(
                            this,
                            "Receita excluída com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        carregarReceitas()
                    }
                    .addOnFailureListener { erro ->
                        Toast.makeText(
                            this,
                            "Erro ao excluir: ${erro.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .show()
    }

}

