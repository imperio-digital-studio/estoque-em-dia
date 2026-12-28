package br.com.imperiodigital.estoqueemdia.ui.products

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.imperiodigital.estoqueemdia.data.StoreSettings
import br.com.imperiodigital.estoqueemdia.ui.camera.BarcodeScannerDialog
import br.com.imperiodigital.estoqueemdia.ui.components.EmptyState
import br.com.imperiodigital.estoqueemdia.ui.components.ProductThumb
import br.com.imperiodigital.estoqueemdia.ui.components.appViewModel
import br.com.imperiodigital.estoqueemdia.ui.theme.MoneyStyle
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTopAppBarColors
import br.com.imperiodigital.estoqueemdia.util.formatMoney
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(onEdit: (Long) -> Unit, onAdd: () -> Unit) {
    val vm = appViewModel { ProductsListViewModel(it.repository, it.settings) }
    val products by vm.products.collectAsStateWithLifecycle(emptyList())
    val settings by vm.settings.collectAsStateWithLifecycle(StoreSettings())
    val scroll = TopAppBarDefaults.pinnedScrollBehavior()
    var scanning by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                colors = solidTopAppBarColors(),
                title = { Text("Produtos") },
                actions = { IconButton(onClick = { scanning = true }) { Icon(Icons.Rounded.QrCodeScanner, "Achar pelo código de barras") } },
                scrollBehavior = scroll,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAdd, icon = { Icon(Icons.Rounded.Add, null) }, text = { Text("Novo produto") },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp, pressedElevation = 0.dp, focusedElevation = 0.dp, hoveredElevation = 0.dp),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (products.isEmpty()) {
            EmptyState(Icons.Rounded.Inventory2, "Nenhum produto ainda", "Cadastre seu primeiro produto: tire uma foto e leia o código de barras.", Modifier.padding(padding))
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = 96.dp)) {
                items(products, key = { it.id }) { p ->
                    ListItem(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp).clip(MaterialTheme.shapes.medium).clickable { onEdit(p.id) },
                        headlineContent = { Text(p.name) },
                        supportingContent = {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(listOfNotNull(p.category, p.barcode).joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                            }
                        },
                        leadingContent = { ProductThumb(p, Modifier.size(56.dp), MaterialTheme.shapes.small) },
                        trailingContent = {
                            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                                Text(p.priceCents.formatMoney(settings.currencySymbol), style = MoneyStyle)
                                AssistChip(
                                    onClick = { onEdit(p.id) },
                                    label = { Text("${p.stock} em estoque") },
                                    border = null,
                                    colors = if (p.isLowStock) AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        labelColor = MaterialTheme.colorScheme.onErrorContainer,
                                    ) else AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        labelColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                )
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    )
                }
            }
        }
    }

    if (scanning) {
        BarcodeScannerDialog(
            onScanned = { code ->
                scope.launch {
                    val match = vm.find(code)
                    if (match != null) onEdit(match.id) else snackbar.showSnackbar("Nenhum produto com o código $code")
                }
            },
            onDismiss = { scanning = false },
        )
    }
}
