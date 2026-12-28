package br.com.imperiodigital.estoqueemdia.ui.register

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.imperiodigital.estoqueemdia.data.CartLine
import br.com.imperiodigital.estoqueemdia.data.PaymentMethod
import br.com.imperiodigital.estoqueemdia.data.Product
import br.com.imperiodigital.estoqueemdia.ui.camera.BarcodeScannerDialog
import br.com.imperiodigital.estoqueemdia.ui.components.EmptyState
import br.com.imperiodigital.estoqueemdia.ui.components.ProductThumb
import br.com.imperiodigital.estoqueemdia.ui.components.appViewModel
import br.com.imperiodigital.estoqueemdia.ui.theme.MoneyStyle
import br.com.imperiodigital.estoqueemdia.ui.theme.SolidFilterChip
import br.com.imperiodigital.estoqueemdia.ui.theme.SolidSystemBars
import br.com.imperiodigital.estoqueemdia.ui.theme.actionTextColor
import br.com.imperiodigital.estoqueemdia.ui.theme.solidButtonColors
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTextButtonColors
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTextFieldColors
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTonalIconButtonColors
import br.com.imperiodigital.estoqueemdia.util.formatMoney
import br.com.imperiodigital.estoqueemdia.util.parseMoneyToCents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(wide: Boolean, onCheckedOut: (Long) -> Unit) {
    val vm = appViewModel { RegisterViewModel(it.repository, it.settings) }
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var scanning by remember { mutableStateOf(false) }
    var showCart by remember { mutableStateOf(false) }
    var showCheckout by remember { mutableStateOf(false) }
    val cur = state.settings.currencySymbol

    LaunchedEffect(Unit) { vm.events.collect { snackbar.showSnackbar(it) } }

    Box(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1.6f).fillMaxHeight()) {
                CatalogHeader(state, vm, onScan = { scanning = true })
                ProductGrid(
                    state = state,
                    onTap = vm::add,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = if (wide) 16.dp else 96.dp),
                )
            }
            if (wide) {
                Surface(
                    Modifier.weight(1f).fillMaxHeight(),
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Column(Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLow) {
                            CartPanel(state, vm, onCharge = { showCheckout = true })
                        }
                    }
                }
            }
        }

        if (!wide) {
            AnimatedVisibility(
                visible = state.lines.isNotEmpty(),
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                CartBar(state.itemCount, state.totals.totalCents.formatMoney(cur), onClick = { showCart = true })
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = if (wide) 0.dp else 80.dp))
    }

    if (showCart && !wide) {
        ModalBottomSheet(containerColor = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 0.dp, onDismissRequest = { showCart = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            SolidSystemBars(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.surfaceContainerLow)
            CartPanel(state, vm, onCharge = { showCart = false; showCheckout = true })
        }
    }
    if (showCheckout) {
        CheckoutSheet(
            totalCents = state.totals.totalCents,
            currency = cur,
            onDismiss = { showCheckout = false },
            onConfirm = { method, tendered, customer ->
                showCheckout = false
                vm.checkout(method, tendered, customer, onCheckedOut)
            },
        )
    }
    if (scanning) {
        BarcodeScannerDialog(onScanned = vm::onBarcode, onDismiss = { scanning = false }, continuous = true, hint = "Leia os produtos para pôr no carrinho")
    }
}

@Composable
private fun CatalogHeader(state: RegisterState, vm: RegisterViewModel, onScan: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        Surface(color = colors.primary, contentColor = colors.onPrimary) {
            Column(Modifier.windowInsetsPadding(WindowInsets.statusBars).padding(top = 12.dp)) {
                Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Frente de caixa", style = MaterialTheme.typography.labelLarge)
                        Text(state.settings.storeName, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    FilledTonalIconButton(
                        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer),
                        onClick = onScan, modifier = Modifier.size(52.dp),
                    ) { Icon(Icons.Rounded.QrCodeScanner, "Ler código de barras") }
                }
                OutlinedTextField(
                    colors = solidTextFieldColors(),
                    value = state.query,
                    onValueChange = vm::setQuery,
                    placeholder = { Text("Buscar por nome ou código de barras") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) IconButton(onClick = { vm.setQuery("") }) { Icon(Icons.Rounded.Close, "Limpar busca") }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SolidFilterChip(selected = state.selectedCategory == null, onClick = { vm.selectCategory(null) }, label = { Text("Todos") }) }
            items(state.categories) { c ->
                SolidFilterChip(selected = state.selectedCategory == c, onClick = { vm.selectCategory(if (state.selectedCategory == c) null else c) }, label = { Text(c) })
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ProductGrid(state: RegisterState, onTap: (Product) -> Unit, contentPadding: PaddingValues) {
    if (state.products.isEmpty()) {
        EmptyState(Icons.Rounded.Search, "Nada por aqui", if (state.query.isBlank()) "Cadastre produtos na aba Produtos." else "Nenhum produto com \"${state.query}\".")
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(state.products, key = { it.id }) { p ->
            ProductCard(p, state.qtyOf(p.id), state.settings.currencySymbol, onClick = { onTap(p) })
        }
    }
}

@Composable
private fun ProductCard(p: Product, inCart: Int, currency: String, onClick: () -> Unit) {
    val out = p.stock <= 0
    val colors = MaterialTheme.colorScheme
    val selected = inCart > 0 && !out
    val foreground = if (selected) colors.onPrimaryContainer else colors.onSurface
    Card(
        onClick = onClick,
        enabled = !out,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) colors.primaryContainer else colors.surfaceContainerLowest,
            contentColor = foreground,
            disabledContainerColor = colors.surfaceContainerHighest,
            disabledContentColor = colors.onSurfaceVariant,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp, focusedElevation = 0.dp, hoveredElevation = 0.dp, draggedElevation = 0.dp, disabledElevation = 0.dp),
    ) {
        Box {
            ProductThumb(p, Modifier.fillMaxWidth().aspectRatio(1.35f).padding(8.dp))
            if (inCart > 0) {
                Badge(Modifier.align(Alignment.TopEnd).padding(14.dp), containerColor = colors.tertiaryContainer, contentColor = colors.onTertiaryContainer) {
                    Text("×$inCart", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                }
            }
        }
        Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
            Text(p.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(p.priceCents.formatMoney(currency), style = MoneyStyle, color = if (selected) foreground else actionTextColor, modifier = Modifier.weight(1f))
                Text(
                    if (out) "Acabou" else if (p.isLowStock) "Baixo: ${p.stock}" else "restam ${p.stock}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) foreground else if (p.isLowStock) colors.error else colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CartBar(count: Int, total: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().padding(16.dp),
    ) {
        Row(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ShoppingBasket, null)
            Spacer(Modifier.width(12.dp))
            Text("$count item${if (count == 1) "" else "s"}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(total, style = MaterialTheme.typography.titleMedium.merge(MoneyStyle))
        }
    }
}

@Composable
private fun CartPanel(state: RegisterState, vm: RegisterViewModel, onCharge: () -> Unit, modifier: Modifier = Modifier) {
    val cur = state.settings.currencySymbol
    Column(modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Venda atual", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (state.lines.isNotEmpty()) TextButton(colors = solidTextButtonColors(), onClick = vm::clear) {
                Icon(Icons.Rounded.DeleteSweep, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Limpar")
            }
        }
        if (state.lines.isEmpty()) {
            Box(Modifier.weight(1f, fill = false).height(240.dp)) {
                EmptyState(Icons.Rounded.ShoppingBasket, "O carrinho está vazio", "Toque num produto ou leia um código de barras para começar a venda.")
            }
        } else {
            LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(state.lines, key = { it.product.id }) { CartRow(it, cur, vm) }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp))
        Text("Desconto", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
            listOf(0, 5, 10, 20).forEach { d ->
                SolidFilterChip(selected = state.discountPercent == d, onClick = { vm.setDiscount(d) }, label = { Text(if (d == 0) "Nenhum" else "$d%") })
            }
        }
        TotalRow("Subtotal", state.totals.subtotalCents.formatMoney(cur))
        if (state.totals.discountCents > 0) TotalRow("Desconto", "-" + state.totals.discountCents.formatMoney(cur))
        if (state.settings.taxRatePercent > 0f) TotalRow(
            if (state.settings.taxInclusive) "Imposto ${state.settings.taxRatePercent.clean()}% (incluído)" else "Imposto ${state.settings.taxRatePercent.clean()}%",
            state.totals.taxCents.formatMoney(cur),
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Total", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Text(state.totals.totalCents.formatMoney(cur), style = MaterialTheme.typography.headlineSmall.merge(MoneyStyle), color = actionTextColor)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            colors = solidButtonColors(),
            onClick = onCharge,
            enabled = state.lines.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.medium,
        ) { Text("Receber ${state.totals.totalCents.formatMoney(cur)}", style = MaterialTheme.typography.titleMedium) }
    }
}

private fun Float.clean() = if (this % 1f == 0f) toInt().toString() else toString()

@Composable
private fun TotalRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MoneyStyle)
    }
}

@Composable
private fun CartRow(line: CartLine, cur: String, vm: RegisterViewModel) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        ProductThumb(line.product, Modifier.size(48.dp), MaterialTheme.shapes.small)
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(line.product.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(line.totalCents.formatMoney(cur), style = MoneyStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        FilledTonalIconButton(colors = solidTonalIconButtonColors(), onClick = { vm.decrement(line.product) }, modifier = Modifier.size(34.dp)) { Icon(Icons.Rounded.Remove, "Diminuir") }
        Text("${line.quantity}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        FilledTonalIconButton(colors = solidTonalIconButtonColors(), onClick = { vm.add(line.product) }, modifier = Modifier.size(34.dp)) { Icon(Icons.Rounded.Add, "Aumentar") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckoutSheet(totalCents: Long, currency: String, onDismiss: () -> Unit, onConfirm: (PaymentMethod, Long, String) -> Unit) {
    var method by rememberSaveable { mutableStateOf(PaymentMethod.CASH) }
    var tenderedText by rememberSaveable { mutableStateOf("") }
    var customer by rememberSaveable { mutableStateOf("") }
    val tendered = tenderedText.parseMoneyToCents() ?: 0L
    val enough = method != PaymentMethod.CASH || tendered >= totalCents

    ModalBottomSheet(containerColor = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 0.dp, onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        SolidSystemBars(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.surfaceContainerLow)
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column {
                Text("Valor a receber", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(totalCents.formatMoney(currency), style = MaterialTheme.typography.displaySmall.merge(MoneyStyle), color = actionTextColor)
            }
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                PaymentMethod.entries.forEachIndexed { i, m ->
                    SegmentedButton(
                        selected = method == m,
                        onClick = { method = m },
                        shape = SegmentedButtonDefaults.itemShape(i, PaymentMethod.entries.size),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            activeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) { Text(m.label) }
                }
            }
            if (method == PaymentMethod.CASH) {
                OutlinedTextField(
                    colors = solidTextFieldColors(),
                    value = tenderedText,
                    onValueChange = { tenderedText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text("Dinheiro recebido") },
                    prefix = { Text(currency) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickCash(totalCents)) { c ->
                        SolidFilterChip(
                            selected = tendered == c,
                            onClick = { tenderedText = (c / 100).toString() + if (c % 100 != 0L) ".%02d".format(c % 100) else "" },
                            label = { Text(if (c == totalCents) "Exato" else c.formatMoney(currency)) },
                        )
                    }
                }
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = MaterialTheme.shapes.medium) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Troco", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text(
                            if (enough) (tendered - totalCents).formatMoney(currency) else "—",
                            style = MaterialTheme.typography.headlineSmall.merge(MoneyStyle),
                        )
                    }
                }
            }
            OutlinedTextField(
                colors = solidTextFieldColors(),
                value = customer, onValueChange = { customer = it },
                label = { Text("Nome do cliente (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            Button(
                colors = solidButtonColors(),
                onClick = { onConfirm(method, tendered, customer) },
                enabled = enough,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium,
            ) { Text("Concluir venda", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

/** Exact amount plus the next common bill denominations above it. */
private fun quickCash(total: Long): List<Long> {
    val bills = listOf(2, 5, 10, 20, 50, 100, 200).map { it * 100L }
    val rounded = bills.mapNotNull { b -> ((total + b - 1) / b * b).takeIf { it > total } }
    return (listOf(total) + rounded).distinct().sorted().take(5)
}
