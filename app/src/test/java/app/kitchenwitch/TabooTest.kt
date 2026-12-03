package app.kitchenwitch

import app.kitchenwitch.domain.Taboo
import org.junit.Assert.assertEquals
import org.junit.Test

class TabooTest {
    private fun hit(line: String, entry: String) = Taboo.holds(line, entry)

    @Test fun presetsFindTheirProducts() {
        listOf("100 г грецких орехов" to "#nuts", "a handful of pine nuts" to "#nuts", "100 г сливочного масла" to "#dairy", "200 g soured cream" to "#dairy",
            "250 г муки" to "#gluten", "2 ст. л. соевого соуса" to "#gluten", "3 желтка" to "#eggs", "200 г креветок" to "#fish", "600 г куриного бедра" to "#veg",
            "1 л бульона" to "#veg", "200 г свиного фарша" to "#pork", "100 мл белого вина" to "#alcohol", "2 ст. л. мёда" to "#sugar", "тахини" to "#sesame",
            "150 г шёлкового тофу" to "#soy").forEach { (l, e) -> assertEquals("$l / $e", true, hit(l, e)) }
    }

    @Test fun lookalikesAreLeftAlone() {
        listOf("щепотка мускатного ореха" to "#nuts", "a pinch of nutmeg" to "#nuts", "200 мл кокосового молока" to "#dairy", "100 г рисовой муки" to "#gluten",
            "1 eggplant" to "#eggs", "полкочана белокочанной капусты" to "#eggs", "кабачковая икра" to "#fish", "1 ч. л. куркумы" to "#veg", "густая сметана" to "#veg",
            "a nylon stocking" to "#veg", "1 л овощного бульона" to "#veg", "1 ст. л. хересного уксуса" to "#alcohol", "1 tbsp red wine vinegar" to "#alcohol",
            "виноград" to "#alcohol", "300 г фасоли" to "#soy").forEach { (l, e) -> assertEquals("$l / $e", false, hit(l, e)) }
    }

    @Test fun ownWordsForgiveEndings() {
        assertEquals(true, hit("пучок кинзы", "кинза"))
        assertEquals(false, hit("корица", "кинза"))
        assertEquals(listOf("#nuts", "кинза"), Taboo.broken(listOf("горсть орехов", "пучок кинзы", "соль"), setOf("кинза", "#nuts", "#fish")))
    }
}
