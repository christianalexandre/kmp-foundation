package com.kmpfoundation.core.ui.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kmpfoundation.core.ui.designsystem.theme.AppSpacing

/** Moldura de um destino: fundo, insets e cabeçalho. Sem [onBack], não há cabeçalho. */
@Composable
fun AppScreen(
    title: String,
    onBack: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        // Os insets são consumidos aqui: a nav bar do UIKit fica escondida, e as
        // duas plataformas desenham de borda a borda.
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            if (onBack != null) {
                Header(title = title, onBack = onBack)
            }
            Column(modifier = Modifier.fillMaxSize().padding(AppSpacing.lg)) {
                content()
            }
        }
    }
}

@Composable
private fun Header(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(HEADER_HEIGHT),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onBack) { Text("Voltar") }
        Text(text = title, style = MaterialTheme.typography.titleLarge)
    }
}

private val HEADER_HEIGHT = 56.dp
