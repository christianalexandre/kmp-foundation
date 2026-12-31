package com.kmpfoundation.core.nativebridge

/**
 * Handle de UMA chamada nativa em andamento. Cancelá-lo não pode afetar
 * nenhuma outra chamada da mesma engine — ADR 0004.
 */
interface Cancellable {
    fun cancel()
}

/**
 * Evita uma classe por engine só para embrulhar o cancelamento: protocolo Objective-C
 * não aceita closure. No Swift: `CallHandle(onCancel: { ... })`.
 */
class CallHandle(private val onCancel: () -> Unit) : Cancellable {
    override fun cancel() {
        onCancel()
    }
}
