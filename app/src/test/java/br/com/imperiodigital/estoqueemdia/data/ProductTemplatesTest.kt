package br.com.imperiodigital.estoqueemdia.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductTemplatesTest {
    @Test
    fun nomesDeMercadinhoAchamSuasImagens() {
        mapOf(
            "cafe" to "coffee_cup",
            "pao frances" to "pandesal",
            "ovos" to "eggs_tray",
            "arroz" to "rice_sack",
            "sabonete" to "soap_bar",
            "gelo" to "ice_bag",
            "recarga" to "phone_load",
            "pix" to "ewallet",
            "guarana" to "softdrink_bottle",
            "miojo" to "instant_noodles",
        ).forEach { (name, key) ->
            assertEquals(name, key, ProductTemplates.suggest(name).firstOrNull()?.key)
        }
    }

    @Test
    fun frasesEspecificasVencemIngredientes() {
        mapOf(
            "Banana Chips 50g" to "banana_chips",
            "Café gelado 500 ml" to "iced_coffee",
            "Galão de água 20 L" to "water_gallon",
            "Salsicha pacote 1 kg" to "hotdog_pack",
            "Shampoo sachê" to "shampoo_sachet",
            "Pão de queijo" to "cheese_bread",
        ).forEach { (name, key) ->
            assertEquals(name, key, ProductTemplates.strongSuggestion(name)?.key)
        }
    }

    @Test
    fun acentoEPontuacaoNaoEscondem() {
        assertEquals("coffee_cup", ProductTemplates.strongSuggestion("CAFÉ")?.key)
        assertEquals("sugar", ProductTemplates.strongSuggestion("Açúcar cristal")?.key)
        assertEquals("phone_load", ProductTemplates.strongSuggestion("Recarga R$ 20")?.key)
    }

    @Test
    fun errosDeDigitacaoSugeremSemEscolherSozinho() {
        mapOf("saboneti" to "soap_bar", "detergntee" to "dish_soap", "caf" to "coffee_cup")
            .forEach { (name, key) ->
                assertEquals(name, key, ProductTemplates.suggest(name).firstOrNull()?.key)
                assertNull(name, ProductTemplates.strongSuggestion(name))
            }
    }

    @Test
    fun vazioESemRelacaoNaoEscolhemImagemQualquer() {
        assertTrue(ProductTemplates.suggest("   ").isEmpty())
        assertTrue(ProductTemplates.suggest("desconhecido xyz").isEmpty())
        assertNull(ProductTemplates.strongSuggestion("desconhecido xyz"))
        assertNull(ProductTemplates.byKey(null))
        assertNull(ProductTemplates.byKey("missing_template"))
    }

    @Test
    fun produtosDeExemploTemImagemCerta() {
        SampleData.products.forEach { product ->
            val template = ProductTemplates.byKey(product.templateKey)
            assertEquals(product.name, product.category, template?.category)
        }
        assertFalse(SampleData.products.isEmpty())
    }
}
