package br.com.imperiodigital.estoqueemdia.data

/** Catálogo de exemplo de mercadinho brasileiro, para a frente de caixa funcionar na primeira abertura. */
object SampleData {
    private fun p(name: String, cat: String, priceCents: Long, costCents: Long, stock: Int, code: String, template: String) =
        Product(name = name, category = cat, priceCents = priceCents, costCents = costCents, stock = stock, barcode = code, templateKey = template)

    val products = listOf(
        p("Arroz branco 5 kg", "Mercearia", 2790, 2190, 24, "7890000000017", "rice_sack"),
        p("Feijão carioca 1 kg", "Mercearia", 899, 649, 36, "7890000000024", "generic_box"),
        p("Açúcar cristal 1 kg", "Mercearia", 549, 419, 40, "7890000000031", "sugar"),
        p("Café torrado e moído 500 g", "Mercearia", 1899, 1449, 18, "7890000000048", "coffee_jar"),
        p("Óleo de soja 900 ml", "Mercearia", 749, 589, 30, "7890000000055", "cooking_oil"),
        p("Leite integral 1 L", "Mercearia", 599, 459, 48, "7890000000062", "powdered_milk"),
        p("Pão francês (unidade)", "Padaria", 90, 45, 60, "7890000000079", "pandesal"),
        p("Refrigerante guaraná 2 L", "Bebidas", 899, 629, 22, "7890000000086", "softdrink_bottle"),
        p("Água mineral 500 ml", "Bebidas", 250, 110, 72, "7890000000093", "water_bottle"),
        p("Suco de caixinha 1 L", "Bebidas", 699, 489, 16, "7890000000109", "juice"),
        p("Sabonete 90 g", "Higiene e beleza", 349, 219, 4, "7890000000116", "soap_bar"),
        p("Detergente de louça 500 ml", "Limpeza e casa", 299, 189, 3, "7890000000123", "dish_soap"),
    )
}
