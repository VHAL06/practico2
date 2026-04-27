package com.example.p2_vhal_cerm

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun Modifier.pantalla(): Modifier = this.padding(16.dp)

fun Modifier.input(): Modifier = this
    .fillMaxWidth()
    .padding(bottom = 12.dp)

fun Modifier.boton(): Modifier = this
    .fillMaxWidth()
    .padding(top = 8.dp, bottom = 8.dp)

fun Modifier.tarjeta(): Modifier = this
    .fillMaxWidth()
    .padding(vertical = 4.dp)

@Composable
fun TituloPantalla(texto: String) {
    androidx.compose.material3.Text(
        text = texto,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 16.dp)
    )
}

@Composable
fun SubTitulo(texto: String) {
    androidx.compose.material3.Text(
        text = texto,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
    )
}

@Composable
fun TextoError(mensaje: String) {
    androidx.compose.material3.Text(
        text = mensaje,
        color = MaterialTheme.colorScheme.error,
        fontSize = 12.sp,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
fun InfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(12.dp)
        ) {
            androidx.compose.material3.Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
            androidx.compose.material3.Text(
                text = value,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}