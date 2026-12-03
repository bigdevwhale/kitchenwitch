package app.kitchenwitch.domain

/**
 * What the witch's kitchen won't touch: allergies, a diet, or plain dislike. An entry is either a preset
 * ("#nuts") or a word the witch typed in ("кинза"). Presets find their products by word starts in either
 * language ([stems], ё written as е); [except] are phrases cut from a line first («мускатный орех» is not a nut).
 */
class TabooRule(val id: String, val ru: String, val en: String, val stems: List<String>, val except: List<String> = emptyList()) {
    val name get() = tr(ru, en)
    internal val find = words(stems)
    internal val skip = except.takeIf { it.isNotEmpty() }?.let { Regex(it.joinToString("|"), RegexOption.IGNORE_CASE) }
}

private fun words(stems: List<String>) = Regex("(?<!\\p{L})(" + stems.joinToString("|") { Regex.escape(it) } + ")", RegexOption.IGNORE_CASE)

object Taboo {
    private val fish = listOf("рыб", "лосос", "семг", "форел", "треск", "тунец", "тунц", "сельд", "селедк", "скумбри", "анчоус", "сардин", "кревет", "мидии", "мидий",
        "кальмар", "краб", "омар", "устриц", "гребешк", "икр", "fish", "salmon", "trout", "cod", "tuna", "herring", "mackerel", "anchov", "sardine", "prawn", "shrimp",
        "mussel", "squid", "crab", "lobster", "oyster", "scallop", "clam", "caviar", "roe")
    private val fishExcept = listOf("кабачков\\p{L}* икр\\p{L}*", "баклажан\\p{L}* икр\\p{L}*", "грибн\\p{L}* икр\\p{L}*")
    private val meat = listOf("мяс", "говя", "свин", "баран", "ягнят", "ягнен", "телят", "кур", "цыпл", "индей", "индюш", "утк", "утин", "гус", "кроли", "бекон",
        "ветчин", "колбас", "сосис", "сардел", "фарш", "окорок", "грудинк", "сало", "печень", "печени", "фрикадел", "желатин", "холодец", "meat", "beef", "pork",
        "lamb", "mutton", "veal", "chicken", "turkey", "duck", "goose", "rabbit", "bacon", "ham", "sausage", "mince", "gelatin", "lard", "liver", "chorizo",
        "prosciutto", "pancetta", "salami", "steak")
    private val meatExcept = listOf("куркум\\p{L}*", "кураг\\p{L}*", "густ\\p{L}*", "печень[ея]\\p{L}*", "печений")
    private val pork = listOf("свин", "бекон", "сало", "ветчин", "окорок", "pork", "bacon", "ham", "lard", "pancetta", "prosciutto", "chorizo")

    val presets = listOf(
        TabooRule("nuts", "Орехи", "Nuts", listOf("орех", "грецк", "миндал", "фундук", "кешью", "фисташ", "пекан", "арахис", "кедров", "макадам", "пралине", "нутелл",
            "nut", "nuts", "walnut", "almond", "hazelnut", "cashew", "pistachio", "pecan", "peanut", "pine nut", "macadamia", "praline", "marzipan", "марципан"),
            listOf("мускатн\\p{L}* орех\\p{L}*", "орех\\p{L}* мускатн\\p{L}*", "nutmeg", "butternut", "coconut")),
        TabooRule("dairy", "Молочное", "Dairy", listOf("молок", "молоч", "сливк", "сливоч", "сметан", "творог", "творож", "сыр", "кефир", "йогурт", "ряженк", "простокваш",
            "брынз", "моцарел", "пармезан", "рикотт", "маскарпоне", "фет", "сулугуни", "гхи", "топлен", "сгущ", "milk", "cream", "butter", "cheese", "yogurt", "yoghurt",
            "kefir", "ghee", "curd", "mozzarella", "parmesan", "ricotta", "mascarpone", "feta", "halloumi", "crème", "creme"),
            listOf("кокосов\\p{L}* (молок|сливк)\\p{L}*", "(молок|сливк)\\p{L}* кокосов\\p{L}*", "арахисов\\p{L}* (масл|паст)\\p{L}*", "какао[- ]масл\\p{L}*",
                "coconut (milk|cream)", "peanut butter", "butternut", "cocoa butter", "cream of tartar", "сыр(ой|ого|ому|ая|ую|ые|ых|ыми|ом|ое)(?!\\p{L})")),
        TabooRule("gluten", "Глютен", "Gluten", listOf("мук", "хлеб", "батон", "багет", "лаваш", "лепешк", "макарон", "спагетт", "вермишел", "лапш", "лазань", "манк",
            "булгур", "кускус", "перлов", "ячмен", "ячнев", "рж", "пшениц", "пшеничн", "овсян", "овес", "сухар", "панировк", "тест", "пиво", "пива", "соевый соус",
            "соевого соуса", "flour", "bread", "baguette", "pasta", "spaghetti", "noodle", "vermicelli", "wheat", "barley", "rye", "semolina", "couscous", "bulgur",
            "печенье", "печенья", "савоярди", "oat", "breadcrumb", "pastry", "dough", "tortilla", "beer", "soy sauce", "biscuit"),
            listOf("(рисов|кукурузн|гречнев|миндальн|нутов|кокосов)\\p{L}* мук\\p{L}*", "мук\\p{L}* (рисов|кукурузн|гречнев|миндальн|нутов|кокосов)\\p{L}*",
                "(рисов|гречнев|фунчоз)\\p{L}* лапш\\p{L}*", "(rice|corn|buckwheat|almond|chickpea|coconut) (flour|noodles?)", "gluten[- ]free", "без глютена")),
        TabooRule("eggs", "Яйца", "Eggs", listOf("яйц", "яиц", "яичн", "желтк", "желток", "белк", "белок", "майонез", "безе", "egg", "eggs", "yolk", "mayonnaise", "meringue"),
            listOf("eggplant", "белокочан\\p{L}*","белок\\p{L}* (растит|соев)\\p{L}*")),
        TabooRule("fish", "Рыба и морепродукты", "Fish and seafood", fish + listOf("рыбн", "fish sauce", "dashi", "даши", "nori", "нори"), fishExcept),
        TabooRule("veg", "Мясо и рыба", "Meat and fish", meat + fish + listOf("бульон", "stock", "broth"),
            meatExcept + fishExcept + listOf("(овощн|грибн)\\p{L}* бульон\\p{L}*", "бульон\\p{L}* (овощн|грибн)\\p{L}*", "(vegetable|veg|mushroom) (stock|broth)", "stocking")),
        TabooRule("pork", "Свинина", "Pork", pork, meatExcept),
        TabooRule("alcohol", "Алкоголь", "Alcohol", listOf("вин", "коньяк", "ром", "водк", "пив", "ликер", "бренди", "херес", "портвейн", "сидр", "саке", "мирин",
            "виски", "граппа", "кальвадос", "wine", "brandy", "rum", "vodka", "beer", "ale", "liqueur", "sherry", "cider", "sake", "mirin", "whisky", "whiskey",
            "cognac", "calvados", "grappa", "marsala", "port wine"),
            listOf("(винн|яблочн|сидров)\\p{L}* уксус\\p{L}*", "уксус\\p{L}* (винн|яблочн)\\p{L}*", "(wine|cider|sherry) vinegar", "хересн\\p{L}* уксус\\p{L}*", "винегр\\p{L}*", "ромашк\\p{L}*", "роман\\p{L}*",
                "ромб\\p{L}*", "виноград\\p{L}*","винтаж\\p{L}*", "aleppo")),
        TabooRule("sugar", "Сахар", "Sugar", listOf("сахар", "сироп", "мед", "варень", "джем", "сгущ", "паток", "карамел", "шоколад", "конфитюр", "повидл",
            "sugar", "syrup", "honey", "jam", "molasses", "treacle", "condensed milk", "caramel", "chocolate"),
            listOf("без сахара", "sugar[- ]free", "медленн\\p{L}*", "медн\\p{L}*", "медвеж\\p{L}*")),
        TabooRule("sesame", "Кунжут", "Sesame", listOf("кунжут", "тахин", "халв", "sesame", "tahini", "halva")),
        TabooRule("soy", "Соя", "Soy", listOf("соя", "сои", "сою", "соев", "тофу", "мисо", "эдамам", "soy", "soya", "tofu", "miso", "edamame", "tempeh")),
    )
    val byId = presets.associateBy { it.id }

    fun label(entry: String) = if (entry.startsWith("#")) byId[entry.drop(1)]?.name ?: entry.drop(1) else entry

    /** Presets first, in their own order, then the witch's own words. */
    fun sorted(entries: Set<String>) = presets.map { "#" + it.id }.filter { it in entries } + entries.filter { !it.startsWith("#") }.sorted()

    private val own = HashMap<String, Regex>()
    /** A typed word: its stem, so endings are forgiven («кинза» finds «пучок кинзы»), at the start of a word. */
    private fun ownRule(word: String): Regex = synchronized(own) { own.getOrPut(word) {
        val w = norm(word).trim(); val stem = if (w.length > 4) w.dropLast(1) else w
        words(listOf(stem))
    } }

    private fun norm(s: String) = s.lowercase().replace('ё', 'е')

    /** Does an ingredient line hold this entry? */
    fun holds(line: String, entry: String): Boolean {
        val l = norm(line)
        if (!entry.startsWith("#")) return entry.isNotBlank() && ownRule(entry).containsMatchIn(l)
        val r = byId[entry.drop(1)] ?: return false
        val cut = r.skip?.replace(l, " ") ?: l
        return r.find.containsMatchIn(cut)
    }

    /** The entries an ingredient line breaks. */
    fun of(line: String, entries: Set<String>): List<String> = if (entries.isEmpty()) emptyList() else entries.filter { holds(line, it) }

    /** Every entry a dish breaks, by its ingredient lines; empty when the dish is allowed. */
    fun broken(ingredients: List<String>, entries: Set<String>): List<String> =
        if (entries.isEmpty()) emptyList() else sorted(entries).filter { e -> ingredients.any { holds(it, e) } }
}
