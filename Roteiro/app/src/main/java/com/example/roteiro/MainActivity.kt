package com.exemplo.catalogocompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

// Rota simples sem dados
@Serializable
object RotaListagem

// TODO 1: Adicionada a anotação @Serializable para o compilador reconhecer como rota
@Serializable
data class RotaDetalhes(val produtoId: Int)

@Composable
fun TelaDeListagem(onIrParaDetalhes: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Catálogo de Eletrônicos", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { onIrParaDetalhes(101) }, modifier = Modifier.fillMaxWidth(0.8f)) {
            Text("Ver Notebook Gamer (ID: 101)")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = { onIrParaDetalhes(202) }, modifier = Modifier.fillMaxWidth(0.8f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))) {
            Text("Ver Smartphone Premium (ID: 202)")
        }
    }
}

@Composable
fun ConfiguracaoNavegacao() {
    val controlador = rememberNavController()
    NavHost(navController = controlador, startDestination = RotaListagem) {
        composable<RotaListagem> {
            TelaDeListagem(
                onIrParaDetalhes = { idSelecionado ->
                    // TODO 2: Navegando para a rota de detalhes passando o ID selecionado
                    controlador.navigate(RotaDetalhes(idSelecionado))
                }
            )
        }
        composable<RotaDetalhes> { entradaPilha ->
            // TODO 3: Substituído pela extensão .toRoute<RotaDetalhes>() para ler os argumentos reais
            val argumentos = entradaPilha.toRoute<RotaDetalhes>()
            TelaDeDetalhes(
                idDoProduto = argumentos.produtoId,
                onVoltarTela = {
                    // TODO 4: Comando para remover a tela atual e voltar
                    controlador.popBackStack()
                }
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ConfiguracaoNavegacao()
                }
            }
        }
    }
}

@Composable
fun TelaDeDetalhes(idDoProduto: Int, onVoltarTela: () -> Unit) {
    var textoQuantidade by remember { mutableStateOf("") }
    var mensagemConfirmacao by remember { mutableStateOf("") }
    var ehErro by remember { mutableStateOf(false) } // Estado extra para controlar a cor do texto de aviso

    val nomeProduto = if (idDoProduto == 101) "Notebook Gamer" else "Smartphone Premium"

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Button(onClick = onVoltarTela) { Text("← Voltar") }
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Nome: $nomeProduto", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(text = "Código (ID): $idDoProduto", color = Color(0xFF64748B))
        Spacer(modifier = Modifier.height(30.dp))
        OutlinedTextField(
            value = textoQuantidade,
            onValueChange = { textoQuantidade = it },
            label = { Text("Digite a quantidade desejada") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                // TODO 5: Refatorado com toIntOrNull() e validação condicional if/else
                val qtdConvertida = textoQuantidade.toIntOrNull()

                if (qtdConvertida != null && qtdConvertida > 0) {
                    mensagemConfirmacao = "Pedido de $qtdConvertida unidade(s) enviado com sucesso!"
                    ehErro = false
                } else {
                    mensagemConfirmacao = "Por favor, digite uma quantidade válida (número maior que zero)."
                    ehErro = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Confirmar Compra") }
        Spacer(modifier = Modifier.height(20.dp))
        if (mensagemConfirmacao.isNotEmpty()) {
            Text(
                text = mensagemConfirmacao,
                color = if (ehErro) Color.Red else Color(0xFF059669) // Vermelho se erro, Verde se sucesso
            )
        }
    }
}
