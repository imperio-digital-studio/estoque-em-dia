package br.com.imperiodigital.estoqueemdia.ui.sales

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import br.com.imperiodigital.estoqueemdia.data.PaymentMethod
import br.com.imperiodigital.estoqueemdia.data.PosRepository
import br.com.imperiodigital.estoqueemdia.data.SaleStatus
import br.com.imperiodigital.estoqueemdia.data.SaleWithItems
import br.com.imperiodigital.estoqueemdia.data.SettingsRepository
import br.com.imperiodigital.estoqueemdia.data.StoreSettings
import br.com.imperiodigital.estoqueemdia.ui.components.EmptyState
import br.com.imperiodigital.estoqueemdia.ui.components.appViewModel
import br.com.imperiodigital.estoqueemdia.ui.theme.MoneyStyle
import br.com.imperiodigital.estoqueemdia.ui.theme.actionTextColor
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTextButtonColors
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTopAppBarColors
import br.com.imperiodigital.estoqueemdia.util.formatDateTime
import br.com.imperiodigital.estoqueemdia.util.formatMoney
import br.com.imperiodigital.estoqueemdia.util.receiptNumber
import kotlinx.coroutines.launch

class SalesViewModel(private val repo: PosRepository, settingsRepo: SettingsRepository) : ViewModel() {
    val sales = repo.allSales
    val settings = settingsRepo.settings
    fun sale(id: Long) = repo.sale(id)
    fun refund(id: Long) = viewModelScope.launch { repo.refund(id) }
}

private fun PaymentMethod.icon() = when (this) {
    PaymentMethod.CASH -> Icons.Rounded.Payments
    PaymentMethod.CARD -> Icons.Rounded.CreditCard
    PaymentMethod.EWALLET -> Icons.Rounded.PhoneAndroid
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(onOpen: (Long) -> Unit) {
    val vm = appViewModel { SalesViewModel(it.repository, it.settings) }
    val sales by vm.sales.collectAsStateWithLifecycle(emptyList())
    val settings by vm.settings.collectAsStateWithLifecycle(StoreSettings())
    val scroll = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = { TopAppBar(colors = solidTopAppBarColors(), title = { Text("Vendas") }, scrollBehavior = scroll) },
    ) { padding ->
        if (sales.isEmpty()) {
            EmptyState(Icons.Rounded.ReceiptLong, "Nenhuma venda ainda", "As vendas concluídas e seus comprovantes aparecem aqui.", Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = 16.dp)) {
            items(sales, key = { it.id }) { s ->
                val refunded = s.status == SaleStatus.REFUNDED
                ListItem(
                    modifier = Modifier.clickable { onOpen(s.id) },
                    leadingContent = {
                        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.secondaryContainer) {
                            Icon(s.paymentMethod.icon(), null, Modifier.padding(10.dp))
                        }
                    },
                    headlineContent = { Text(receiptNumber(s.id, s.createdAt)) },
                    supportingContent = { Text(listOfNotNull(s.createdAt.formatDateTime(), s.customerName).joinToString(" · ")) },
                    trailingContent = {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                s.totalCents.formatMoney(settings.currencySymbol), style = MoneyStyle,
                                textDecoration = if (refunded) TextDecoration.LineThrough else null,
                            )
                            if (refunded) Text("Cancelada", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(saleId: Long, onBack: () -> Unit) {
    val vm = appViewModel { SalesViewModel(it.repository, it.settings) }
    val sale by remember(saleId) { vm.sale(saleId) }.collectAsStateWithLifecycle(null)
    val settings by vm.settings.collectAsStateWithLifecycle(StoreSettings())
    val context = LocalContext.current
    var confirmRefund by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = solidTopAppBarColors(),
                title = { Text("Comprovante") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Voltar") } },
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) { padding ->
        val s = sale ?: return@Scaffold
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ReceiptPaper(s, settings)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(
                    onClick = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Comprovante ${receiptNumber(s.sale.id, s.sale.createdAt)}")
                            putExtra(Intent.EXTRA_TEXT, receiptText(s, settings))
                        }
                        context.startActivity(Intent.createChooser(send, "Compartilhar comprovante"))
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                ) { Icon(Icons.Rounded.Share, null, Modifier.size(18.dp)); Spacer(Modifier.size(8.dp)); Text("Compartilhar") }
                if (s.sale.status == SaleStatus.COMPLETED) {
                    OutlinedButton(
                        onClick = { confirmRefund = true },
                        modifier = Modifier.weight(1f).height(52.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    ) { Icon(Icons.Rounded.Undo, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error); Spacer(Modifier.size(8.dp)); Text("Cancelar venda", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }

    if (confirmRefund) {
        AlertDialog(
            onDismissRequest = { confirmRefund = false },
            title = { Text("Cancelar esta venda?") },
            text = { Text("A venda fica marcada como cancelada e todos os itens voltam para o estoque.") },
            confirmButton = { TextButton(colors = solidTextButtonColors(), onClick = { vm.refund(saleId); confirmRefund = false }) { Text("Cancelar venda") } },
            dismissButton = { TextButton(colors = solidTextButtonColors(), onClick = { confirmRefund = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun ReceiptPaper(s: SaleWithItems, settings: StoreSettings) {
    val cur = settings.currencySymbol
    Surface(
        Modifier.widthIn(max = 420.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 0.dp,
    ) {
        Column(Modifier.padding(24.dp)) {
            Text(settings.storeName, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Text(
                receiptNumber(s.sale.id, s.sale.createdAt) + "\n" + s.sale.createdAt.formatDateTime(),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
            if (s.sale.status == SaleStatus.REFUNDED) {
                Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small) {
                        Text("VENDA CANCELADA", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                }
            }
            Dashed()
            s.items.forEach { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                        Text("${item.quantity} × ${item.unitPriceCents.formatMoney(cur)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(item.lineTotalCents.formatMoney(cur), style = MoneyStyle)
                }
            }
            Dashed()
            Line("Subtotal", s.sale.subtotalCents.formatMoney(cur))
            if (s.sale.discountCents > 0) Line("Desconto", "-" + s.sale.discountCents.formatMoney(cur))
            if (s.sale.taxCents > 0) Line(if (settings.taxInclusive) "Imposto (já incluído)" else "Imposto", s.sale.taxCents.formatMoney(cur))
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Text("TOTAL", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(s.sale.totalCents.formatMoney(cur), style = MaterialTheme.typography.titleLarge.merge(MoneyStyle), color = actionTextColor)
            }
            Line("Pago · ${s.sale.paymentMethod.label}", s.sale.tenderedCents.formatMoney(cur))
            if (s.sale.paymentMethod == PaymentMethod.CASH) Line("Troco", s.sale.changeCents.formatMoney(cur))
            s.sale.customerName?.let { Line("Cliente", it) }
            Dashed()
            Text(settings.receiptFooter, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Line(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MoneyStyle)
    }
}

@Composable
private fun Dashed() {
    HorizontalDivider(Modifier.padding(vertical = 14.dp), color = MaterialTheme.colorScheme.outlineVariant)
}

private fun receiptText(s: SaleWithItems, st: StoreSettings): String = buildString {
    val cur = st.currencySymbol
    appendLine(st.storeName)
    appendLine(receiptNumber(s.sale.id, s.sale.createdAt))
    appendLine(s.sale.createdAt.formatDateTime())
    appendLine("--------------------------------")
    s.items.forEach { appendLine("${it.quantity} x ${it.name}  ${it.lineTotalCents.formatMoney(cur)}") }
    appendLine("--------------------------------")
    appendLine("Subtotal: ${s.sale.subtotalCents.formatMoney(cur)}")
    if (s.sale.discountCents > 0) appendLine("Desconto: -${s.sale.discountCents.formatMoney(cur)}")
    if (s.sale.taxCents > 0) appendLine((if (st.taxInclusive) "Imposto (incluído): " else "Imposto: ") + s.sale.taxCents.formatMoney(cur))
    appendLine("TOTAL: ${s.sale.totalCents.formatMoney(cur)}")
    appendLine("Pago (${s.sale.paymentMethod.label}): ${s.sale.tenderedCents.formatMoney(cur)}")
    if (s.sale.paymentMethod == PaymentMethod.CASH) appendLine("Troco: ${s.sale.changeCents.formatMoney(cur)}")
    if (s.sale.status == SaleStatus.REFUNDED) appendLine("** VENDA CANCELADA **")
    appendLine()
    append(st.receiptFooter)
}
