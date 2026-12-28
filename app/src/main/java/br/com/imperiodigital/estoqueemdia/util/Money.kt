package br.com.imperiodigital.estoqueemdia.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

private val ptBr = Locale("pt", "BR")
private val amountFormat = DecimalFormat("#,##0.00", DecimalFormatSymbols(ptBr))

/** 123456 -> "R$ 1.234,56" (símbolo configurável, padrão real). */
fun Long.formatMoney(symbol: String): String {
    val sign = if (this < 0) "-" else ""
    return "$sign$symbol ${amountFormat.format(abs(this) / 100.0)}"
}

/** Aceita "1.234,56", "1234,56" e "1234.56"; null quando não é número. */
fun String.parseMoneyToCents(): Long? {
    val clean = trim().removePrefix("R$").trim().replace(" ", "")
    if (clean.isEmpty()) return null
    val normalized = if (clean.contains(",")) clean.replace(".", "").replace(",", ".") else clean
    return normalized.toBigDecimalOrNull()?.let { (it.toDouble() * 100).roundToLong() }
}

fun Long.centsToInput(): String = if (this == 0L) "" else (this / 100.0).let {
    if (this % 100 == 0L) (this / 100).toString() else "%.2f".format(ptBr, it)
}

fun Long.formatDateTime(): String =
    SimpleDateFormat("dd/MM/yyyy 'às' HH:mm", ptBr).format(Date(this))

fun receiptNumber(id: Long, createdAt: Long): String =
    "ED-" + SimpleDateFormat("yyMMdd", Locale.US).format(Date(createdAt)) + "-" + id.toString().padStart(5, '0')
