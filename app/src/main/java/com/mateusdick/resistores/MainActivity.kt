package com.mateusdick.resistores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                TelaCalculadora()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaCalculadora() {
    var cincoFaixas by rememberSaveable { mutableStateOf(false) }
    var d1 by rememberSaveable { mutableStateOf(CorResistor.AMARELO) }
    var d2 by rememberSaveable { mutableStateOf(CorResistor.VIOLETA) }
    var d3 by rememberSaveable { mutableStateOf(CorResistor.PRETO) }
    var mult by rememberSaveable { mutableStateOf(CorResistor.VERMELHO) }
    var tol by rememberSaveable { mutableStateOf(CorResistor.DOURADO) }

    val digitos = if (cincoFaixas) listOf(d1, d2, d3) else listOf(d1, d2)
    val faixas = digitos + mult + tol
    val ohms = CalculadoraResistor.calcular(digitos, mult)
    val (minimo, maximo) = CalculadoraResistor.faixa(ohms, tol)

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "Calculadora de Resistores",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !cincoFaixas,
                    onClick = { cincoFaixas = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) { Text("4 faixas") }
                SegmentedButton(
                    selected = cincoFaixas,
                    onClick = { cincoFaixas = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) { Text("5 faixas") }
            }

            DesenhoResistor(faixas)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        "${CalculadoraResistor.formatar(ohms)}  ±${tol.tolerancia}%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Entre ${CalculadoraResistor.formatar(minimo)} e ${CalculadoraResistor.formatar(maximo)}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            SeletorFaixa("1ª faixa: 1º dígito", CorResistor.coresDigito, d1) { d1 = it }
            SeletorFaixa("2ª faixa: 2º dígito", CorResistor.coresDigito, d2) { d2 = it }
            if (cincoFaixas) {
                SeletorFaixa("3ª faixa: 3º dígito", CorResistor.coresDigito, d3) { d3 = it }
            }
            SeletorFaixa("Multiplicador", CorResistor.coresMultiplicador, mult) { mult = it }
            SeletorFaixa("Tolerância", CorResistor.coresTolerancia, tol) { tol = it }
        }
    }
}

@Composable
fun DesenhoResistor(faixas: List<CorResistor>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // fio da esquerda
        Box(Modifier.weight(1f).height(4.dp).background(Color.Gray))
        // corpo do resistor
        Row(
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFE8D3A9))
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            faixas.forEachIndexed { i, cor ->
                // a última faixa (tolerância) fica mais afastada, como no componente real
                if (i == faixas.lastIndex) Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .width(14.dp)
                        .fillMaxHeight()
                        .background(Color(cor.argb)),
                )
                if (i < faixas.lastIndex - 1) Spacer(Modifier.width(10.dp))
            }
        }
        // fio da direita
        Box(Modifier.weight(1f).height(4.dp).background(Color.Gray))
    }
}

@Composable
fun SeletorFaixa(
    titulo: String,
    opcoes: List<CorResistor>,
    selecionada: CorResistor,
    aoSelecionar: (CorResistor) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "$titulo: ${selecionada.nome}",
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            opcoes.forEach { cor ->
                val marcada = cor == selecionada
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(cor.argb))
                        .border(
                            width = if (marcada) 4.dp else 1.dp,
                            color = if (marcada) MaterialTheme.colorScheme.primary else Color.DarkGray,
                            shape = CircleShape,
                        )
                        .clickable { aoSelecionar(cor) }
                        .semantics { contentDescription = cor.nome },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTela() {
    MaterialTheme { TelaCalculadora() }
}
