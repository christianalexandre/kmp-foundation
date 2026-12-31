package com.kmpfoundation.core.ui.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Raiz de toda tela. A identidade visual do app entra aqui, e em nenhum outro lugar. */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}
