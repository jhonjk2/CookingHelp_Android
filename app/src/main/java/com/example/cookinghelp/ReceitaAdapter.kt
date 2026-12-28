package com.example.cookinghelp

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ReceitaAdapter(
    private val listaReceitas: List<Receita>,
    private val aoExcluir: (Receita) -> Unit
) : RecyclerView.Adapter<ReceitaAdapter.ReceitaViewHolder>() {

    class ReceitaViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgReceita = itemView.findViewById<ImageView>(R.id.imgReceitaCartao)
        val txtNome = itemView.findViewById<TextView>(R.id.txtNomeReceita)
        val txtDescricao = itemView.findViewById<TextView>(R.id.txtDescricaoReceita)
        val txtTempo = itemView.findViewById<TextView>(R.id.txtTempoReceita)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ReceitaViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receita, parent, false)

        return ReceitaViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ReceitaViewHolder,
        position: Int
    ) {
        val receita = listaReceitas[position]

        holder.txtNome.text = receita.nome
        holder.txtDescricao.text = receita.descricao
        holder.txtTempo.text = "${receita.tempoPreparacao} minutos"

        Glide.with(holder.itemView.context)
            .load(receita.fotografiaUrl)
            .into(holder.imgReceita)

        // Abre os detalhes quando o utilizador toca no card
        holder.itemView.setOnClickListener {

            val janela = LayoutInflater.from(holder.itemView.context)
                .inflate(R.layout.dialog_detalhes_receita, null)

            val imgDetalhe = janela.findViewById<ImageView>(R.id.imgDetalheReceita)
            val txtNomeDetalhe = janela.findViewById<TextView>(R.id.txtDetalheNome)
            val txtDescricaoDetalhe = janela.findViewById<TextView>(R.id.txtDetalheDescricao)
            val txtTempoDetalhe = janela.findViewById<TextView>(R.id.txtDetalheTempo)
            val txtIngredientes = janela.findViewById<TextView>(R.id.txtDetalheIngredientes)
            val txtPassos = janela.findViewById<TextView>(R.id.txtDetalhePassos)

            Glide.with(holder.itemView.context)
                .load(receita.fotografiaUrl)
                .into(imgDetalhe)

            txtNomeDetalhe.text = receita.nome
            txtDescricaoDetalhe.text = receita.descricao
            txtTempoDetalhe.text = "Tempo de preparação: ${receita.tempoPreparacao} minutos"
            txtIngredientes.text = receita.ingredientes
            txtPassos.text = receita.passos

            AlertDialog.Builder(holder.itemView.context)
                .setView(janela)
                .setNegativeButton("Excluir") { _, _ ->
                    aoExcluir(receita)
                }
                .setPositiveButton("Fechar", null)
                .show()
        }
    }

    override fun getItemCount(): Int {
        return listaReceitas.size
    }
}