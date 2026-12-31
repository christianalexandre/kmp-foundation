package com.kmpfoundation.androidapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kmpfoundation.nav.NavigationPolicy
import com.kmpfoundation.nav.Route
import com.kmpfoundation.nav.RouteCodec
import com.kmpfoundation.ui.RouteContent

/**
 * Hospeda **um** destino Compose; a pilha é a de Activities (ADR 0007). A rota vem no
 * `Intent`, e é por isso que a navegação sobrevive à morte de processo.
 */
class HostActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val graph = (application as KmpFoundationApplication).graph
        // Intent de versão antiga do app, ou deeplink malformado: cai no início em
        // vez de crashar. Quem decide o fallback é o comum, não a casca.
        val route = RouteCodec.decodeOrNull(intent.getStringExtra(EXTRA_ROUTE))
            ?: NavigationPolicy.start

        setContent {
            RouteContent(
                route = route,
                graph = graph,
                onNavigate = ::navigate,
                // A raiz da task não tem para onde voltar — e, por decisão de
                // produto, é a única tela sem cabeçalho. Quem sabe se é raiz é a
                // casca, porque a pilha é dela (ADR 0007).
                onBack = if (isTaskRoot) null else ::finish,
            )
        }
    }

    /** A rota chega decidida pela [NavigationPolicy]; aqui só se escolhe **como** apresentar. */
    private fun navigate(to: Route) {
        val intent = if (to.isNative) {
            DeviceDetailActivity.newIntent(this, to)
        } else {
            newIntent(this, to)
        }
        startActivity(intent)
    }

    companion object {
        const val EXTRA_ROUTE = "route"

        fun newIntent(context: Context, route: Route): Intent =
            Intent(context, HostActivity::class.java)
                .putExtra(EXTRA_ROUTE, RouteCodec.encode(route))
    }
}
