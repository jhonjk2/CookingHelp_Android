
package com.example.cookinghelp

data class Receita(
    val id: String = "",
    val nome: String = "",
    val descricao: String = "",
    val tempoPreparacao: String = "",
    val fotografiaUrl: String = "",
    val ingredientes: String = "",
    val passos: String = "",
    val utilizadorId: String = ""
)
