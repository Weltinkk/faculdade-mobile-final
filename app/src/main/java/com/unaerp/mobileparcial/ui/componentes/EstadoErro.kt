package com.unaerp.mobileparcial.ui.componentes

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.unaerp.mobileparcial.R
import com.unaerp.mobileparcial.ui.theme.TreinoTheme

@Composable
fun EstadoErro(
    @StringRes mensagem: Int,
    onAcao: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes textoBotao: Int = R.string.tentar_novamente
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
        )
        Text(
            text = stringResource(mensagem),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(onClick = onAcao) {
            Text(stringResource(textoBotao))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EstadoErroPreview() {
    TreinoTheme {
        EstadoErro(mensagem = R.string.erro_carregar_exercicios, onAcao = {})
    }
}
