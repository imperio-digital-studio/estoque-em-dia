package br.com.imperiodigital.estoqueemdia.data

import androidx.annotation.DrawableRes
import br.com.imperiodigital.estoqueemdia.R
import java.text.Normalizer
import java.util.Locale

data class ProductTemplate(
    val key: String,
    val label: String,
    val category: String,
    @DrawableRes val res: Int,
    val keywords: List<String>,
)

/** Small, offline illustrations; keys are persisted, so keep them stable. */
object ProductTemplates {
    val all: List<ProductTemplate> = listOf(
        ProductTemplate("coffee_cup", "Café quente", "Bebidas", R.drawable.tpl_coffee_cup, listOf("kape", "coffee", "brewed coffee", "kapeng barako", "cafe", "cafezinho", "cafe coado")),
        ProductTemplate("coffee_sachet", "Café solúvel sachê", "Bebidas", R.drawable.tpl_coffee_sachet, listOf("3 in 1", "3in1", "instant coffee", "kape sachet", "cafe soluvel", "sache de cafe")),
        ProductTemplate("tea_cup", "Chá quente", "Bebidas", R.drawable.tpl_tea_cup, listOf("tea", "hot tea", "tsaa")),
        ProductTemplate("hot_chocolate", "Chocolate quente", "Bebidas", R.drawable.tpl_hot_chocolate, listOf("hot chocolate", "hot choco", "tsokolate", "cocoa")),
        ProductTemplate("softdrink_can", "Refrigerante lata", "Bebidas", R.drawable.tpl_softdrink_can, listOf("softdrink can", "soda can", "soft drinks lata", "refrigerante", "refri lata", "guarana lata")),
        ProductTemplate("softdrink_bottle", "Refrigerante garrafa", "Bebidas", R.drawable.tpl_softdrink_bottle, listOf("softdrink bottle", "soda bottle", "softdrinks", "soft drinks", "refrigerante garrafa", "refri 2 litros", "guarana")),
        ProductTemplate("juice", "Suco de fruta", "Bebidas", R.drawable.tpl_juice, listOf("juice", "fruit juice", "orange juice", "inumin", "suco", "suco de caixinha")),
        ProductTemplate("iced_tea", "Chá gelado", "Bebidas", R.drawable.tpl_iced_tea, listOf("iced tea", "ice tea", "lemon tea", "cha gelado")),
        ProductTemplate("water_bottle", "Água mineral garrafa", "Bebidas", R.drawable.tpl_water_bottle, listOf("water", "bottled water", "mineral water", "tubig", "agua mineral", "agua garrafa")),
        ProductTemplate("milk_tea", "Chá com leite", "Bebidas", R.drawable.tpl_milk_tea, listOf("milk tea", "milktea", "boba", "pearl tea")),
        ProductTemplate("mango_shake", "Ouro shake", "Bebidas", R.drawable.tpl_mango_shake, listOf("mango shake", "shake", "mangga shake", "fruit shake")),
        ProductTemplate("buko_juice", "Água de coco", "Bebidas", R.drawable.tpl_buko_juice, listOf("buko juice", "coconut juice", "buko water", "agua de coco")),
        ProductTemplate("iced_coffee", "Café gelado", "Bebidas", R.drawable.tpl_iced_coffee, listOf("iced coffee", "ice coffee", "cold coffee", "iced kape")),
        ProductTemplate("beer_bottle", "Cerveja garrafa", "Bebidas", R.drawable.tpl_beer_bottle, listOf("beer", "beer bottle", "serbesa", "bir", "cerveja", "long neck")),
        ProductTemplate("gin_bottle", "Gin garrafa", "Bebidas", R.drawable.tpl_gin_bottle, listOf("gin", "gin bottle", "alak", "liquor")),
        ProductTemplate("pandesal", "Pão francês", "Padaria", R.drawable.tpl_pandesal, listOf("pandesal", "pan de sal", "tinapay", "bread roll", "pao frances", "paozinho", "pao de sal")),
        ProductTemplate("ensaymada", "Pão doce com queijo", "Padaria", R.drawable.tpl_ensaymada, listOf("ensaymada", "cheese bun")),
        ProductTemplate("loaf_bread", "Pão de forma", "Padaria", R.drawable.tpl_loaf_bread, listOf("loaf bread", "sliced bread", "loaf", "tasty", "pao de forma")),
        ProductTemplate("cake_slice", "Fatia de bolo", "Padaria", R.drawable.tpl_cake_slice, listOf("cake slice", "cake", "keyk", "bolo")),
        ProductTemplate("cupcake", "Cupcake", "Padaria", R.drawable.tpl_cupcake, listOf("cupcake", "muffin")),
        ProductTemplate("donut", "Rosquinha", "Padaria", R.drawable.tpl_donut, listOf("donut", "doughnut", "rosquinha", "donuts")),
        ProductTemplate("croissant", "Croissant", "Padaria", R.drawable.tpl_croissant, listOf("croissant")),
        ProductTemplate("cookies", "Biscoitos", "Padaria", R.drawable.tpl_cookies, listOf("cookie", "cookies", "galletas", "biscoito", "bolacha")),
        ProductTemplate("hopia", "Pastelzinho doce", "Padaria", R.drawable.tpl_hopia, listOf("hopia", "mung bean pastry")),
        ProductTemplate("pie", "Torta", "Padaria", R.drawable.tpl_pie, listOf("pie", "buko pie", "egg pie")),
        ProductTemplate("ube_cheese_roll", "Pão roxo com queijo", "Padaria", R.drawable.tpl_ube_cheese_roll, listOf("ube cheese roll", "ube roll", "ube bread")),
        ProductTemplate("cheese_bread", "Pão de queijo", "Padaria", R.drawable.tpl_cheese_bread, listOf("cheese bread", "cheese roll", "pao de queijo")),
        ProductTemplate("spanish_bread", "Pão doce", "Padaria", R.drawable.tpl_spanish_bread, listOf("spanish bread")),
        ProductTemplate("rice_plate", "Prato de arroz", "Refeições", R.drawable.tpl_rice_plate, listOf("rice plate", "steamed rice", "kanin", "rice meal")),
        ProductTemplate("adobo", "Arroz com frango", "Refeições", R.drawable.tpl_adobo, listOf("adobo", "chicken adobo", "pork adobo", "adobong manok")),
        ProductTemplate("silog_plate", "Prato feito", "Refeições", R.drawable.tpl_silog_plate, listOf("silog", "tapsilog", "tocilog", "longsilog", "bangsilog")),
        ProductTemplate("pancit", "Macarrão oriental", "Refeições", R.drawable.tpl_pancit, listOf("pancit", "pansit", "pancit canton", "bihon")),
        ProductTemplate("noodle_bowl", "Tigela de macarrão", "Refeições", R.drawable.tpl_noodle_bowl, listOf("noodle bowl", "mami", "noodle soup", "ramen")),
        ProductTemplate("sopas", "Sopa de macarrão", "Refeições", R.drawable.tpl_sopas, listOf("sopas", "macaroni soup")),
        ProductTemplate("lugaw", "Canja de galinha", "Refeições", R.drawable.tpl_lugaw, listOf("lugaw", "arroz caldo", "goto", "porridge")),
        ProductTemplate("barbecue_stick", "Espetinho", "Refeições", R.drawable.tpl_barbecue_stick, listOf("barbecue", "bbq", "ihaw", "inihaw", "barbekyu")),
        ProductTemplate("fried_chicken", "Frango frito", "Refeições", R.drawable.tpl_fried_chicken, listOf("fried chicken", "pritong manok")),
        ProductTemplate("siopao", "Pãozinho no vapor", "Refeições", R.drawable.tpl_siopao, listOf("siopao", "steamed bun")),
        ProductTemplate("siomai", "Bolinho oriental", "Refeições", R.drawable.tpl_siomai, listOf("siomai", "shumai", "dumpling")),
        ProductTemplate("burger", "Hambúrguer", "Refeições", R.drawable.tpl_burger, listOf("burger", "hamburger", "cheeseburger", "hamburguer", "lanche")),
        ProductTemplate("hotdog", "Cachorro-quente", "Refeições", R.drawable.tpl_hotdog, listOf("hotdog sandwich", "hotdog bun", "hot dog sandwich", "cachorro quente", "hot dog")),
        ProductTemplate("sandwich", "Sanduíche", "Refeições", R.drawable.tpl_sandwich, listOf("sandwich", "ham sandwich", "egg sandwich", "sanduiche", "misto quente")),
        ProductTemplate("pizza_slice", "Fatia de pizza", "Refeições", R.drawable.tpl_pizza_slice, listOf("pizza", "pizza slice", "pizza")),
        ProductTemplate("spaghetti", "Espaguete", "Refeições", R.drawable.tpl_spaghetti, listOf("spaghetti", "pasta", "ispageti")),
        ProductTemplate("fries", "Batata frita", "Refeições", R.drawable.tpl_fries, listOf("fries", "french fries", "potato fries", "batata frita")),
        ProductTemplate("fried_rice", "Arroz frito", "Refeições", R.drawable.tpl_fried_rice, listOf("fried rice", "sinangag", "yang chow")),
        ProductTemplate("pork_bbq_rice", "Arroz com churrasco", "Refeições", R.drawable.tpl_pork_bbq_rice, listOf("barbecue rice", "bbq rice")),
        ProductTemplate("chicken_curry", "Frango ao curry", "Refeições", R.drawable.tpl_chicken_curry, listOf("chicken curry", "curry", "kare")),
        ProductTemplate("puto", "Bolinho de arroz", "Doces", R.drawable.tpl_puto, listOf("puto", "steamed rice cake")),
        ProductTemplate("kutsinta", "Doce de arroz", "Doces", R.drawable.tpl_kutsinta, listOf("kutsinta", "cuchinta")),
        ProductTemplate("bibingka", "Bolo de arroz", "Doces", R.drawable.tpl_bibingka, listOf("bibingka", "rice cake")),
        ProductTemplate("turon", "Banana frita doce", "Doces", R.drawable.tpl_turon, listOf("turon", "banana spring roll")),
        ProductTemplate("banana_cue", "Banana caramelada", "Doces", R.drawable.tpl_banana_cue, listOf("banana cue", "bananacue", "banana q")),
        ProductTemplate("halo_halo", "Sobremesa gelada", "Doces", R.drawable.tpl_halo_halo, listOf("halo halo", "halohalo")),
        ProductTemplate("ice_cream", "Sorvete casquinha", "Doces", R.drawable.tpl_ice_cream, listOf("ice cream", "sorbetes", "cone", "sorvete")),
        ProductTemplate("ice_candy", "Geladinho", "Doces", R.drawable.tpl_ice_candy, listOf("ice candy", "icecandy", "geladinho", "sacole")),
        ProductTemplate("leche_flan", "Pudim de leite", "Doces", R.drawable.tpl_leche_flan, listOf("leche flan", "flan", "custard", "pudim")),
        ProductTemplate("buko_pandan", "Doce de coco", "Doces", R.drawable.tpl_buko_pandan, listOf("buko pandan", "pandan dessert")),
        ProductTemplate("chips_bag", "Salgadinho pacote", "Salgadinhos", R.drawable.tpl_chips_bag, listOf("chips", "potato chips", "chips bag", "tsitsirya", "salgadinho", "chips")),
        ProductTemplate("banana_chips", "Banana chips", "Salgadinhos", R.drawable.tpl_banana_chips, listOf("banana chips", "saging chips")),
        ProductTemplate("chicharon", "Torresmo pacote", "Salgadinhos", R.drawable.tpl_chicharon, listOf("chicharon", "chicharron", "pork rinds")),
        ProductTemplate("peanuts", "Amendoim", "Salgadinhos", R.drawable.tpl_peanuts, listOf("peanuts", "mani", "nuts", "amendoim")),
        ProductTemplate("crackers", "Bolacha salgada", "Salgadinhos", R.drawable.tpl_crackers, listOf("crackers", "salt crackers")),
        ProductTemplate("candy", "Bala", "Salgadinhos", R.drawable.tpl_candy, listOf("candy", "sweets", "kendi", "bala", "doce")),
        ProductTemplate("chocolate_bar", "Barra de chocolate", "Salgadinhos", R.drawable.tpl_chocolate_bar, listOf("chocolate bar", "chocolate", "tsokolate bar", "chocolate", "barra de chocolate")),
        ProductTemplate("biscuits_pack", "Pacote de bolacha", "Salgadinhos", R.drawable.tpl_biscuits_pack, listOf("biscuits", "biscuit pack", "biskwit", "bolacha", "biscoito pacote")),
        ProductTemplate("popcorn", "Pipoca", "Salgadinhos", R.drawable.tpl_popcorn, listOf("popcorn", "pipoca")),
        ProductTemplate("rice_sack", "Saco de arroz", "Mercearia", R.drawable.tpl_rice_sack, listOf("rice sack", "rice grain", "bigas", "sako", "arroz", "saco de arroz")),
        ProductTemplate("sardines_can", "Sardinha lata", "Mercearia", R.drawable.tpl_sardines_can, listOf("sardines", "sardinas", "canned sardines", "sardinha")),
        ProductTemplate("corned_beef_can", "Carne enlatada", "Mercearia", R.drawable.tpl_corned_beef_can, listOf("corned beef", "cornedbeef", "karne norte")),
        ProductTemplate("instant_noodles", "Macarrão instantâneo", "Mercearia", R.drawable.tpl_instant_noodles, listOf("instant noodles", "instant pancit canton", "noodles pack", "miojo", "macarrao instantaneo")),
        ProductTemplate("eggs_tray", "Cartela de ovos", "Mercearia", R.drawable.tpl_eggs_tray, listOf("eggs", "egg", "itlog", "eggs tray", "ovos", "cartela de ovos", "duzia de ovos")),
        ProductTemplate("cooking_oil", "Óleo de cozinha", "Mercearia", R.drawable.tpl_cooking_oil, listOf("cooking oil", "oil", "mantika", "oleo", "oleo de soja")),
        ProductTemplate("soy_sauce", "Molho de soja", "Mercearia", R.drawable.tpl_soy_sauce, listOf("soy sauce", "toyo")),
        ProductTemplate("vinegar", "Vinagre", "Mercearia", R.drawable.tpl_vinegar, listOf("vinegar", "suka", "vinagre")),
        ProductTemplate("sugar", "Açúcar", "Mercearia", R.drawable.tpl_sugar, listOf("sugar", "asukal", "acucar")),
        ProductTemplate("salt", "Sal", "Mercearia", R.drawable.tpl_salt, listOf("salt", "asin", "sal")),
        ProductTemplate("coffee_jar", "Pote de café", "Mercearia", R.drawable.tpl_coffee_jar, listOf("coffee jar", "coffee beans", "kape garapon", "cafe", "po de cafe")),
        ProductTemplate("powdered_milk", "Leite em pó", "Mercearia", R.drawable.tpl_powdered_milk, listOf("powdered milk", "milk powder", "gatas powder", "leite em po")),
        ProductTemplate("condensed_milk", "Leite condensado", "Mercearia", R.drawable.tpl_condensed_milk, listOf("condensed milk", "kondensada", "evaporated milk", "evap", "leite condensado")),
        ProductTemplate("bread_spread", "Pasta para pão", "Mercearia", R.drawable.tpl_bread_spread, listOf("bread spread", "peanut butter", "jam", "palaman")),
        ProductTemplate("banana", "Banana", "Hortifrúti", R.drawable.tpl_banana, listOf("banana", "saging", "banana")),
        ProductTemplate("mango", "Ouro", "Hortifrúti", R.drawable.tpl_mango, listOf("mango", "mangga", "manga")),
        ProductTemplate("tomato", "Tomate", "Hortifrúti", R.drawable.tpl_tomato, listOf("tomato", "kamatis", "tomate")),
        ProductTemplate("onion", "Cebola", "Hortifrúti", R.drawable.tpl_onion, listOf("onion", "sibuyas", "cebola")),
        ProductTemplate("garlic", "Alho", "Hortifrúti", R.drawable.tpl_garlic, listOf("garlic", "bawang", "alho")),
        ProductTemplate("potato", "Batata", "Hortifrúti", R.drawable.tpl_potato, listOf("potato", "patatas", "batata")),
        ProductTemplate("vegetables_bundle", "Maço de verduras", "Hortifrúti", R.drawable.tpl_vegetables_bundle, listOf("vegetables", "gulay", "pechay", "kangkong", "talbos", "verdura", "cheiro verde", "alface")),
        ProductTemplate("calamansi", "Limãozinho", "Hortifrúti", R.drawable.tpl_calamansi, listOf("calamansi", "kalamansi", "lime")),
        ProductTemplate("coconut", "Coco", "Hortifrúti", R.drawable.tpl_coconut, listOf("coconut", "buko", "niyog", "coco")),
        ProductTemplate("pork", "Corte de porco", "Carnes e peixes", R.drawable.tpl_pork, listOf("pork", "baboy", "liempo", "kasim", "karne baboy", "carne de porco", "pernil")),
        ProductTemplate("chicken", "Frango", "Carnes e peixes", R.drawable.tpl_chicken, listOf("chicken", "manok", "whole chicken", "frango", "frango inteiro")),
        ProductTemplate("fish", "Peixe", "Carnes e peixes", R.drawable.tpl_fish, listOf("fish", "isda", "bangus", "tilapia", "galunggong", "peixe", "tilapia")),
        ProductTemplate("shrimp", "Camarão", "Carnes e peixes", R.drawable.tpl_shrimp, listOf("shrimp", "hipon", "prawn", "camarao")),
        ProductTemplate("hotdog_pack", "Salsicha pacote", "Carnes e peixes", R.drawable.tpl_hotdog_pack, listOf("hotdog pack", "hotdogs", "hot dog", "frankfurter", "salsicha")),
        ProductTemplate("ice_bag", "Saco de gelo", "Congelados", R.drawable.tpl_ice_bag, listOf("ice", "yelo", "ice tube", "tube ice", "ice bag", "gelo", "saco de gelo")),
        ProductTemplate("frozen_goods", "Congelados", "Congelados", R.drawable.tpl_frozen_goods, listOf("frozen goods", "frozen food", "frozen")),
        ProductTemplate("detergent_sachet", "Sabão em pó sachê", "Limpeza e casa", R.drawable.tpl_detergent_sachet, listOf("detergent", "detergent sachet", "sabon panlaba", "powder detergent", "sabao em po")),
        ProductTemplate("dish_soap", "Detergente de louça", "Limpeza e casa", R.drawable.tpl_dish_soap, listOf("dish soap", "dishwashing liquid", "sabon panghugas", "detergente")),
        ProductTemplate("bleach", "Água sanitária", "Limpeza e casa", R.drawable.tpl_bleach, listOf("bleach", "chlorine", "pampaputi", "agua sanitaria", "candida")),
        ProductTemplate("tissue_roll", "Papel higiênico", "Limpeza e casa", R.drawable.tpl_tissue_roll, listOf("tissue", "toilet paper", "tissue roll", "papel higienico")),
        ProductTemplate("candle", "Vela", "Limpeza e casa", R.drawable.tpl_candle, listOf("candle", "kandila", "vela")),
        ProductTemplate("matches", "Fósforos", "Limpeza e casa", R.drawable.tpl_matches, listOf("matches", "matchbox", "posporo", "fosforo", "caixa de fosforo")),
        ProductTemplate("battery", "Pilha", "Limpeza e casa", R.drawable.tpl_battery, listOf("battery", "batteries", "baterya", "pilha")),
        ProductTemplate("light_bulb", "Lâmpada", "Limpeza e casa", R.drawable.tpl_light_bulb, listOf("light bulb", "bulb", "bombilya", "ilaw", "lampada")),
        ProductTemplate("lpg_tank", "Botijão de gás", "Limpeza e casa", R.drawable.tpl_lpg_tank, listOf("lpg", "lpg tank", "gas tank", "gasul", "gas", "botijao")),
        ProductTemplate("shampoo_sachet", "Shampoo sachê", "Higiene e beleza", R.drawable.tpl_shampoo_sachet, listOf("shampoo", "shampoo sachet", "siyampu", "shampoo", "xampu")),
        ProductTemplate("soap_bar", "Sabonete", "Higiene e beleza", R.drawable.tpl_soap_bar, listOf("soap", "soap bar", "sabon", "sabong panligo", "sabonete")),
        ProductTemplate("toothpaste", "Creme dental", "Higiene e beleza", R.drawable.tpl_toothpaste, listOf("toothpaste", "paste", "tooth paste", "creme dental", "pasta de dente")),
        ProductTemplate("toothbrush", "Escova de dente", "Higiene e beleza", R.drawable.tpl_toothbrush, listOf("toothbrush", "tooth brush", "sipilyo", "escova de dente")),
        ProductTemplate("deodorant", "Desodorante", "Higiene e beleza", R.drawable.tpl_deodorant, listOf("deodorant", "deo", "roll on", "desodorante")),
        ProductTemplate("diapers", "Fraldas", "Higiene e beleza", R.drawable.tpl_diapers, listOf("diapers", "diaper", "lampin", "fralda")),
        ProductTemplate("sanitary_pads", "Absorvente", "Higiene e beleza", R.drawable.tpl_sanitary_pads, listOf("sanitary pads", "pads", "napkin", "menstrual pads", "absorvente")),
        ProductTemplate("rubbing_alcohol", "Álcool", "Higiene e beleza", R.drawable.tpl_rubbing_alcohol, listOf("rubbing alcohol", "isopropyl", "ethyl alcohol", "alcohol bottle", "alcool")),
        ProductTemplate("notebook", "Caderno", "Papelaria", R.drawable.tpl_notebook, listOf("notebook", "kwaderno", "school notebook", "caderno")),
        ProductTemplate("pen", "Caneta", "Papelaria", R.drawable.tpl_pen, listOf("pen", "ballpen", "ballpoint", "caneta")),
        ProductTemplate("pad_paper", "Bloco de papel", "Papelaria", R.drawable.tpl_pad_paper, listOf("pad paper", "paper", "sulat", "intermediate pad")),
        ProductTemplate("envelope", "Envelope", "Papelaria", R.drawable.tpl_envelope, listOf("envelope", "sobre")),
        ProductTemplate("phone_load", "Recarga de celular", "Serviços", R.drawable.tpl_phone_load, listOf("load", "e load", "eload", "phone load", "prepaid load", "regular load", "recarga")),
        ProductTemplate("ewallet", "Pix", "Serviços", R.drawable.tpl_ewallet, listOf("pix", "carteira digital", "e wallet", "ewallet", "wallet", "pix", "carteira digital")),
        ProductTemplate("printing", "Xerox / impressão", "Serviços", R.drawable.tpl_printing, listOf("photocopy", "print", "printing", "xerox", "document", "xerox", "impressao", "copia")),
        ProductTemplate("water_gallon", "Galão de água", "Serviços", R.drawable.tpl_water_gallon, listOf("water refill", "refill gallon", "water gallon", "tubig refill", "galao de agua", "agua galao")),
        ProductTemplate("medicine_tablets", "Comprimidos", "Farmácia", R.drawable.tpl_medicine_tablets, listOf("medicine", "tablet", "tablets", "gamot", "paracetamol", "remedio", "comprimido")),
        ProductTemplate("vitamins", "Vitaminas", "Farmácia", R.drawable.tpl_vitamins, listOf("vitamins", "vitamin", "supplement", "vitamina")),
        ProductTemplate("bandage", "Curativo", "Farmácia", R.drawable.tpl_bandage, listOf("bandage", "band aid", "bandaid", "plaster", "curativo", "band aid")),
        ProductTemplate("generic_box", "Produto genérico", "Geral", R.drawable.tpl_generic_box, listOf("item", "box", "generic", "product", "produkto")),
    )

    private val byKey = all.associateBy { it.key }
    private val aliases = all.associate { template ->
        template.key to (listOf(template.key.replace('_', ' '), template.label) + template.keywords)
            .map(::normalize).distinct()
    }

    fun byKey(key: String?): ProductTemplate? = byKey[key]

    /** Whole phrases rank first, followed by partial words and small spelling errors. */
    fun suggest(name: String): List<ProductTemplate> = ranked(name).map { it.first }

    /** Only a whole keyword/phrase can automatically select an image in a new form. */
    fun strongSuggestion(name: String): ProductTemplate? =
        ranked(name).firstOrNull()?.takeIf { it.second >= 100 }?.first

    private fun ranked(name: String): List<Pair<ProductTemplate, Int>> {
        val query = normalize(name)
        if (query.isBlank()) return emptyList()
        val words = query.split(' ')
        return all.map { template ->
            template to aliases.getValue(template.key).maxOf { alias -> score(query, words, alias) }
        }.filter { it.second > 0 }
            .sortedWith(compareByDescending<Pair<ProductTemplate, Int>> { it.second }.thenBy { it.first.label })
    }

    private fun score(query: String, words: List<String>, alias: String): Int {
        if (query == alias) return 200 + alias.length.coerceAtMost(60)
        // Boundaries keep e.g. "tea" from matching "steak" or "pen" from matching "open".
        if (" $query ".contains(" $alias ")) return 100 + alias.length.coerceAtMost(60)
        val aliasWords = alias.split(' ')
        val scores = aliasWords.map { candidate ->
            words.maxOf { word ->
                when {
                    word == candidate -> 85
                    word.length >= 3 && candidate.startsWith(word) -> 65
                    word.length >= 4 && candidate.length >= 4 &&
                        editDistance(word, candidate) <= if (candidate.length >= 8) 2 else 1 -> 55
                    else -> 0
                }
            }
        }
        return if (scores.all { it > 0 }) scores.average().toInt() else 0
    }

    private fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), " ").trim()

    private fun editDistance(a: String, b: String): Int {
        if (kotlin.math.abs(a.length - b.length) > 2) return 3
        var previous = IntArray(b.length + 1) { it }
        for (i in a.indices) {
            val next = IntArray(b.length + 1)
            next[0] = i + 1
            for (j in b.indices) {
                next[j + 1] = minOf(next[j] + 1, previous[j + 1] + 1, previous[j] + if (a[i] == b[j]) 0 else 1)
            }
            previous = next
        }
        return previous[b.length]
    }
}
