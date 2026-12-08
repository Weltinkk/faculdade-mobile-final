package com.unaerp.mobileparcial.ui.componentes

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.unaerp.mobileparcial.R
import com.unaerp.mobileparcial.model.GrupoMuscular
import com.unaerp.mobileparcial.ui.theme.cor

@Composable
fun IconeGrupo(grupo: GrupoMuscular, modifier: Modifier = Modifier, tamanho: Dp = 40.dp) {
    Icon(
        painter = painterResource(R.drawable.ic_fitness_center),
        contentDescription = null,
        tint = grupo.cor(),
        modifier = modifier.size(tamanho)
    )
}
