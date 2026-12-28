package br.com.imperiodigital.estoqueemdia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.flowOf
import br.com.imperiodigital.estoqueemdia.ui.auth.AuthScreen
import br.com.imperiodigital.estoqueemdia.ui.components.SessionScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.imperiodigital.estoqueemdia.data.StoreSettings
import br.com.imperiodigital.estoqueemdia.ui.EstoqueEmDiaRoot
import br.com.imperiodigital.estoqueemdia.ui.onboarding.OnboardingScreen
import br.com.imperiodigital.estoqueemdia.ui.theme.EstoqueEmDiaTheme
import br.com.imperiodigital.estoqueemdia.ui.theme.SolidSystemBars

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val app = application as EstoqueEmDiaApp
        setContent {
            val ready by app.ready.collectAsStateWithLifecycle()
            val session by app.sessions.session.collectAsStateWithLifecycle()
            val settings by remember(session) { session?.settings?.settings ?: flowOf(null) }
                .collectAsStateWithLifecycle<StoreSettings?>(null)
            val dark = when (settings?.themeMode) {
                "claro" -> false
                "escuro" -> true
                else -> isSystemInDarkTheme()
            }
            EstoqueEmDiaTheme(darkTheme = dark, dynamicColor = settings?.dynamicColor ?: false) {
                val active = session
                val loaded = settings
                when {
                    !ready || (active != null && loaded == null) -> {
                        SolidSystemBars(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary)
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primary) {}
                    }
                    active == null -> AuthScreen(app)
                    !loaded!!.onboardingDone -> OnboardingScreen(loaded, active.settings)
                    // key() rebuilds navigation per account; SessionScope isolates its ViewModels.
                    else -> key(active.account.id) { SessionScope(active) { EstoqueEmDiaRoot() } }
                }
            }
        }
    }
}
