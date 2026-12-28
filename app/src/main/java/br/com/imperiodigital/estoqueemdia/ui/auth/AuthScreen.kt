package br.com.imperiodigital.estoqueemdia.ui.auth

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.imperiodigital.estoqueemdia.EstoqueEmDiaApp
import br.com.imperiodigital.estoqueemdia.R
import br.com.imperiodigital.estoqueemdia.data.auth.Account
import br.com.imperiodigital.estoqueemdia.data.auth.AuthResult
import br.com.imperiodigital.estoqueemdia.ui.theme.Indigo
import br.com.imperiodigital.estoqueemdia.ui.theme.Creme
import br.com.imperiodigital.estoqueemdia.ui.theme.SolidSystemBars
import br.com.imperiodigital.estoqueemdia.ui.theme.solidTextFieldColors
import kotlinx.coroutines.launch

private sealed interface AuthStep {
    data object Picker : AuthStep
    data class SignIn(val accountId: String) : AuthStep
    data object SignUp : AuthStep
    data class Recover(val username: String = "") : AuthStep
    data class ShowRecoveryCode(val account: Account, val code: String, val sampleData: Boolean) : AuthStep
}

/** Offline sign-in / sign-up. Each account opens its own, separate store. */
@Composable
fun AuthScreen(app: EstoqueEmDiaApp) {
    val accounts by app.accounts.accounts.collectAsStateWithLifecycle(null)
    val list = accounts ?: return
    var step by remember { mutableStateOf<AuthStep>(AuthStep.Picker) }
    var keepSignedIn by rememberSaveable { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun enter(account: Account) {
        app.accounts.rememberedAccountId = if (keepSignedIn) account.id else null
        app.sessions.open(account)
    }

    // First launch, or the last account was deleted: go straight to sign-up.
    val current = if (list.isEmpty() && step == AuthStep.Picker) AuthStep.SignUp else step
    val back: (() -> Unit)? = if (list.isNotEmpty() && current != AuthStep.Picker) ({ step = AuthStep.Picker }) else null

    // System back returns to the account picker instead of closing the app mid-form.
    BackHandler(enabled = back != null && current !is AuthStep.ShowRecoveryCode) { back?.invoke() }

    SolidSystemBars(Indigo, Indigo)
    Surface(Modifier.fillMaxSize(), color = Indigo, contentColor = Creme) {
        Column(Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (back != null && current !is AuthStep.ShowRecoveryCode) {
                    IconButton(onClick = back) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Voltar", tint = Creme) }
                }
                Image(painterResource(R.drawable.ic_estoqueemdia_mark), null, Modifier.size(40.dp))
                Spacer(Modifier.width(10.dp))
                Text("Estoque em Dia", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 440.dp).fillMaxWidth()) {
                    when (current) {
                        AuthStep.Picker -> Picker(
                            accounts = list,
                            onPick = { step = AuthStep.SignIn(it.id) },
                            onNew = { step = AuthStep.SignUp },
                        )
                        is AuthStep.SignIn -> list.firstOrNull { it.id == current.accountId }?.let { account ->
                            SignIn(account, keepSignedIn, { keepSignedIn = it }, onForgot = { step = AuthStep.Recover(account.username) }) { password, done ->
                                scope.launch {
                                    when (val r = app.accounts.signIn(account.id, password)) {
                                        is AuthResult.Success -> enter(r.account)
                                        is AuthResult.Error -> done(r.message)
                                    }
                                }
                            }
                        }
                        AuthStep.SignUp -> SignUp(app, isFirst = list.isEmpty()) { name, user, pw, confirm, sample, done ->
                            scope.launch {
                                when (val r = app.accounts.signUp(name, user, pw, confirm)) {
                                    is AuthResult.Success -> step = AuthStep.ShowRecoveryCode(r.account, r.recoveryCode!!, sample)
                                    is AuthResult.Error -> done(r.message)
                                }
                            }
                        }
                        is AuthStep.Recover -> Recover(current.username) { user, code, pw, confirm, done ->
                            scope.launch {
                                when (val r = app.accounts.resetWithRecoveryCode(user, code, pw, confirm)) {
                                    is AuthResult.Success -> enter(r.account)
                                    is AuthResult.Error -> done(r.message)
                                }
                            }
                        }
                        is AuthStep.ShowRecoveryCode -> RecoveryCode(current.code) {
                            app.accounts.rememberedAccountId = if (keepSignedIn) current.account.id else null
                            val session = app.sessions.open(current.account)
                            // App scope: this screen leaves composition as soon as the session opens.
                            if (current.sampleData) app.appScope.launch { session.repository.seedIfEmpty() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Heading(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineMedium)
    Spacer(Modifier.height(6.dp))
    Text(subtitle, style = MaterialTheme.typography.bodyLarge)
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(color = Creme, contentColor = MaterialTheme.colorScheme.onSurface, shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) { content() }
    }
}

@Composable
private fun PrimaryButton(label: String, busy: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = !busy, modifier = Modifier.fillMaxWidth().height(56.dp), shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = Indigo, contentColor = Creme, disabledContainerColor = Indigo, disabledContentColor = Creme),
    ) {
        if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = Creme, strokeWidth = 2.dp)
        else Text(label, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ErrorText(message: String?) {
    message?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
}

@Composable
private fun Field(value: String, onChange: (String) -> Unit, label: String, password: Boolean = false, keyboard: KeyboardType = KeyboardType.Text) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        colors = solidTextFieldColors(), modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (password && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboard, imeAction = ImeAction.Next),
        trailingIcon = if (password) ({
            // Not focusable, so the keyboard's Next goes to the following field rather than this toggle.
            IconButton(onClick = { visible = !visible }, modifier = Modifier.focusProperties { canFocus = false }) {
                Icon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, if (visible) "Esconder senha" else "Mostrar senha")
            }
        }) else null,
    )
}

@Composable
private fun Avatar(name: String, size: Int = 44) {
    Surface(Modifier.size(size.dp), shape = CircleShape, color = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary) {
        Box(contentAlignment = Alignment.Center) {
            Text(name.split(" ").filter { it.firstOrNull()?.isLetterOrDigit() == true }.take(2).joinToString("") { it.first().uppercase() }, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Picker(accounts: List<Account>, onPick: (Account) -> Unit, onNew: () -> Unit) {
    Heading("Quem vai vender?", "Cada conta guarda seus próprios produtos, vendas e comprovantes.")
    Card {
        accounts.forEach { a ->
            Row(
                Modifier.fillMaxWidth().clickable { onPick(a) }.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(a.displayName)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(a.displayName, style = MaterialTheme.typography.titleMedium)
                    Text("@${a.username}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    TextButton(onClick = onNew, colors = ButtonDefaults.textButtonColors(contentColor = Creme)) {
        Icon(Icons.Rounded.PersonAdd, null); Spacer(Modifier.width(8.dp)); Text("Criar outra conta")
    }
}

@Composable
private fun KeepSignedIn(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.clickable { onChange(!checked) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked, onChange, colors = CheckboxDefaults.colors(checkedColor = Indigo))
        Text("Manter conectado neste celular")
    }
}

@Composable
private fun SignIn(
    account: Account, keepSignedIn: Boolean, onKeep: (Boolean) -> Unit, onForgot: () -> Unit,
    submit: (String, (String?) -> Unit) -> Unit,
) {
    var password by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Avatar(account.displayName, 56)
        Spacer(Modifier.width(14.dp))
        Column {
            Text("Olá, ${account.displayName.substringBefore(' ')}!", style = MaterialTheme.typography.headlineMedium)
            Text("@${account.username}", style = MaterialTheme.typography.bodyLarge)
        }
    }
    Spacer(Modifier.height(20.dp))
    Card {
        Field(password, { password = it; error = null }, "Senha", password = true)
        KeepSignedIn(keepSignedIn, onKeep)
        ErrorText(error)
        PrimaryButton("Entrar", busy) { busy = true; submit(password) { error = it; busy = false } }
    }
    TextButton(onClick = onForgot, colors = ButtonDefaults.textButtonColors(contentColor = Creme)) { Text("Esqueci minha senha") }
}

@Composable
private fun SignUp(app: EstoqueEmDiaApp, isFirst: Boolean, submit: (String, String, String, String, Boolean, (String?) -> Unit) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var sample by rememberSaveable { mutableStateOf(true) }
    var legacy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { legacy = app.accounts.hasLegacyData() }

    Heading(
        if (isFirst) "Crie sua conta" else "Nova conta",
        "Tudo fica neste celular. Não precisa de internet nem de e-mail.",
    )
    if (legacy) {
        Surface(color = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary, shape = MaterialTheme.shapes.medium) {
            Text(
                "Achamos dados de uma loja neste celular. Eles vão ficar nesta conta.",
                Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(Modifier.height(14.dp))
    }
    Card {
        Field(name, { name = it; error = null }, "Seu nome")
        Field(username, { username = it.lowercase().filter { c -> !c.isWhitespace() }; error = null }, "Nome de usuário")
        Field(password, { password = it; error = null }, "Senha", password = true)
        Field(confirm, { confirm = it; error = null }, "Confirme a senha", password = true)
        if (!legacy) {
            Row(Modifier.clickable { sample = !sample }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(sample, { sample = it }, colors = CheckboxDefaults.colors(checkedColor = Indigo))
                Text("Começar com produtos de exemplo")
            }
        }
        ErrorText(error)
        PrimaryButton("Criar conta", busy) {
            busy = true
            submit(name, username, password, confirm, sample && !legacy) { error = it; busy = false }
        }
    }
}

@Composable
private fun Recover(prefill: String, submit: (String, String, String, String, (String?) -> Unit) -> Unit) {
    var username by rememberSaveable { mutableStateOf(prefill) }
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    Heading("Redefinir senha", "Use o código de recuperação que você guardou ao criar a conta.")
    Card {
        Field(username, { username = it.lowercase().trim(); error = null }, "Nome de usuário")
        Field(code, { code = it.uppercase(); error = null }, "Código de recuperação (XXXX-XXXX-XXXX)")
        Field(password, { password = it; error = null }, "Nova senha", password = true)
        Field(confirm, { confirm = it; error = null }, "Confirme a nova senha", password = true)
        ErrorText(error)
        PrimaryButton("Redefinir e entrar", busy) { busy = true; submit(username, code, password, confirm) { error = it; busy = false } }
    }
}

@Composable
private fun RecoveryCode(code: String, onContinue: () -> Unit) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    Heading("Guarde seu código de recuperação", "É o único jeito de recuperar sua senha sem internet. Anote e guarde em lugar seguro.")
    Card {
        Text(
            code, style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
        TextButton(
            onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Código de recuperação do Estoque em Dia", code))
                copied = true
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(if (copied) "Copiado" else "Copiar código") }
        PrimaryButton("Guardei, continuar", false, onContinue)
    }
}
