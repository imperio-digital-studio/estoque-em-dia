package br.com.imperiodigital.estoqueemdia.ui.settings

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.imperiodigital.estoqueemdia.BuildConfig
import br.com.imperiodigital.estoqueemdia.data.SettingsRepository
import br.com.imperiodigital.estoqueemdia.data.StoreSettings
import br.com.imperiodigital.estoqueemdia.ui.components.ApoiarCard
import br.com.imperiodigital.estoqueemdia.ui.components.LogoImperioDigital
import br.com.imperiodigital.estoqueemdia.ui.components.appViewModel
import br.com.imperiodigital.estoqueemdia.ui.theme.actionTextColor
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTextFieldColors
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTopAppBarColors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(private val repo: SettingsRepository) : ViewModel() {
    suspend fun load() = repo.settings.first()
    fun save(s: StoreSettings) = viewModelScope.launch { repo.update(s) }
    fun replayIntro() = viewModelScope.launch { repo.setOnboardingDone(false) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val vm = appViewModel { SettingsViewModel(it.settings) }
    var s by remember { mutableStateOf<StoreSettings?>(null) }
    var taxText by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.load().let { s = it; taxText = it.taxRatePercent.toString().removeSuffix(".0") } }
    val scroll = TopAppBarDefaults.pinnedScrollBehavior()

    // Every edit persists immediately; there is no save button to forget.
    fun update(next: StoreSettings) { s = next; vm.save(next) }

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = { TopAppBar(colors = solidTopAppBarColors(), title = { Text("Ajustes") }, scrollBehavior = scroll) },
    ) { padding ->
        val cur = s ?: return@Scaffold
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AccountSection()
            Section("Loja") {
                OutlinedTextField(colors = solidTextFieldColors(), value = cur.storeName, onValueChange = { update(cur.copy(storeName = it)) }, label = { Text("Nome da loja") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(colors = solidTextFieldColors(), value = cur.currencySymbol, onValueChange = { update(cur.copy(currencySymbol = it.take(4))) }, label = { Text("Símbolo da moeda") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(colors = solidTextFieldColors(), value = cur.receiptFooter, onValueChange = { update(cur.copy(receiptFooter = it)) }, label = { Text("Mensagem no fim do comprovante") }, modifier = Modifier.fillMaxWidth())
            }
            Section("Imposto") {
                OutlinedTextField(
                    colors = solidTextFieldColors(),
                    value = taxText,
                    onValueChange = { v -> taxText = v.filter { c -> c.isDigit() || c == '.' }; taxText.toFloatOrNull()?.let { update(cur.copy(taxRatePercent = it.coerceIn(0f, 100f))) } },
                    label = { Text("Alíquota do imposto") }, suffix = { Text("%") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(),
                )
                ToggleRow("Preços já com imposto", "O imposto já faz parte do preço da prateleira", cur.taxInclusive) { update(cur.copy(taxInclusive = it)) }
            }
            Section("Aparência") {
                Text("Tema do app", style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("automatico" to "Automático", "claro" to "Claro", "escuro" to "Escuro").forEach { (mode, label) ->
                        androidx.compose.material3.FilterChip(
                            selected = cur.themeMode == mode,
                            onClick = { update(cur.copy(themeMode = mode)) },
                            label = { Text(label) },
                        )
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    ToggleRow("Cores do papel de parede", "Tons do papel de parede com as cores do app", cur.dynamicColor) { update(cur.copy(dynamicColor = it)) }
                }
            }
            ApoiarCard()
            Section("Sobre") {
                Row(
                    Modifier.fillMaxWidth().clickable { vm.replayIntro() }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Ver a apresentação de novo", style = MaterialTheme.typography.bodyLarge)
                        Text("Um passeio rápido pelas ferramentas da sua loja", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = actionTextColor)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Versão", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(
                        "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Compilação", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text(BuildConfig.GIT_SHA, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            LogoImperioDigital()
            Text(
                "Estoque em Dia, da Império Digital 👑 — controle de estoque e frente de caixa grátis, sem internet. Seus dados ficam só neste celular.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = actionTextColor)
            content()
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onChange)
    }
}
