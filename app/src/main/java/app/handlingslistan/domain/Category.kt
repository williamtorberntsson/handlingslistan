package app.handlingslistan.domain

import androidx.annotation.StringRes
import app.handlingslistan.R

/**
 * Item types. The declaration order is the order used by "Sort by type",
 * roughly following the way you walk through a typical grocery store.
 *
 * Keywords ([en] + [sv]) are used for automatic categorisation.
 * The Swedish words, plus [svSuggestions], are the built-in suggestions in the add-item screen.
 */
enum class Category(
    val emoji: String,
    @StringRes val label: Int,
    val en: List<String>,
    val sv: List<String>,
    val svSuggestions: List<String> = emptyList(),
) {
    FRUIT(
        "🍎", R.string.cat_fruit,
        en = listOf(
            "apple", "banana", "orange", "lemon", "lime", "pear", "grape", "grapes", "strawberry",
            "strawberries", "blueberry", "blueberries", "raspberry", "raspberries", "cherry", "cherries",
            "mango", "pineapple", "kiwi", "melon", "watermelon", "peach", "plum", "nectarine", "avocado",
            "clementine", "mandarin", "grapefruit", "pomegranate", "fig", "dates", "apricot", "fruit",
            "berries", "passion fruit", "papaya",
        ),
        sv = listOf(
            "äpple", "banan", "apelsin", "citron", "lime", "päron", "vindruvor", "druvor", "jordgubbar",
            "jordgubbe", "blåbär", "hallon", "körsbär", "mango", "ananas", "kiwi", "melon", "vattenmelon",
            "persika", "plommon", "nektarin", "avokado", "clementin", "klementin", "mandarin", "grapefrukt",
            "granatäpple", "fikon", "dadlar", "aprikos", "frukt", "bär", "lingon", "passionsfrukt", "papaya",
        ),
        svSuggestions = listOf("röda vindruvor", "gröna vindruvor", "päron", "citroner", "limefrukter", "apelsiner", "bananer", "äpplen", "avokador", "mango", "nektariner"),
    ),
    VEGETABLES(
        "🥦", R.string.cat_vegetables,
        en = listOf(
            "tomato", "cucumber", "lettuce", "salad", "carrot", "potato", "onion", "red onion", "garlic",
            "broccoli", "cauliflower", "bell pepper", "peppers", "spinach", "kale", "cabbage", "zucchini",
            "courgette", "eggplant", "aubergine", "mushroom", "mushrooms", "corn", "celery", "leek",
            "beetroot", "radish", "asparagus", "green beans", "peas", "sweet potato", "ginger", "chili",
            "basil", "parsley", "dill", "coriander", "cilantro", "chives", "mint", "vegetables",
            "arugula", "rocket", "squash", "pumpkin", "fennel", "parsnip", "shallot", "spring onion",
        ),
        sv = listOf(
            "tomat", "gurka", "sallad", "isbergssallad", "morot", "morötter", "potatis", "lök", "rödlök",
            "gul lök", "vitlök", "broccoli", "blomkål", "paprika", "spenat", "grönkål", "kål", "vitkål",
            "zucchini", "aubergine", "svamp", "champinjoner", "champinjon", "majs", "selleri", "purjolök",
            "rödbetor", "rödbeta", "rädisor", "sparris", "haricots verts", "ärtor", "sötpotatis",
            "ingefära", "chili", "basilika", "persilja", "dill", "koriander", "gräslök", "mynta",
            "grönsaker", "ruccola", "pumpa", "fänkål", "palsternacka", "schalottenlök", "salladslök",
        ),
        svSuggestions = listOf("körsbärstomater", "kvisttomater", "babyspenat", "sockerärtor", "rotselleri", "kålrot", "färskpotatis", "bakpotatis", "majskolvar", "romansallad", "rödkål", "brysselkål", "isbergssallad", "gurka", "morötter", "tomater", "färsk koriander", "färsk basilika"),
    ),
    BREAD(
        "🍞", R.string.cat_bread,
        en = listOf(
            "bread", "baguette", "rolls", "buns", "bagel", "tortilla", "tortillas", "pita", "croissant",
            "crispbread", "toast", "loaf", "sourdough", "wraps", "naan", "ciabatta", "english muffins",
        ),
        sv = listOf(
            "bröd", "limpa", "baguette", "frallor", "fralla", "bullar", "bulle", "knäckebröd", "tunnbröd",
            "rostbröd", "tortillabröd", "pitabröd", "croissant", "kanelbullar", "surdegsbröd",
            "hamburgerbröd", "korvbröd", "skorpor", "tekakor", "ciabatta", "wraps", "polarbröd",
        ),
        svSuggestions = listOf("rågbröd", "fullkornsbröd", "formbröd", "tortillabröd", "naanbröd", "hamburgerbröd", "korvbröd", "knäckebröd", "tunnbröd", "baguette"),
    ),
    MEAT(
        "🥩", R.string.cat_meat,
        en = listOf(
            "meat", "beef", "steak", "pork", "chicken", "turkey", "ham", "bacon", "sausage", "sausages",
            "mince", "ground beef", "minced meat", "lamb", "salami", "chorizo", "meatballs", "ribs",
            "prosciutto", "veal", "duck", "hot dogs", "pepperoni", "roast beef", "chicken breast",
        ),
        sv = listOf(
            "kött", "nötkött", "biff", "fläsk", "fläskfilé", "fläskkarré", "kyckling", "kycklingfilé",
            "kalkon", "skinka", "bacon", "korv", "falukorv", "prinskorv", "köttfärs", "färs", "blandfärs",
            "nötfärs", "lamm", "salami", "chorizo", "köttbullar", "revben", "kassler", "entrecote",
            "ryggbiff", "oxfilé", "högrev", "kalv", "anka", "kotlett", "fläskkotlett", "pålägg",
            "leverpastej", "kycklinglårfilé",
        ),
        svSuggestions = listOf("fläskytterfilé", "kycklingklubbor", "hel kyckling", "kycklinglårfilé", "grillkorv", "kokt skinka", "rökt skinka", "kalkonpålägg", "bacon", "nötfärs", "fläskfärs", "högrevsfärs", "pulled pork", "lammfärs"),
    ),
    FISH(
        "🐟", R.string.cat_fish,
        en = listOf(
            "fish", "salmon", "tuna", "cod", "shrimp", "shrimps", "prawns", "mussels", "crab", "lobster",
            "herring", "mackerel", "trout", "haddock", "pollock", "sardines", "anchovies", "seafood",
            "fish sticks", "fish fingers",
        ),
        sv = listOf(
            "fisk", "lax", "laxfilé", "tonfisk", "torsk", "torskfilé", "räkor", "musslor", "krabba",
            "hummer", "sill", "makrill", "öring", "sej", "kolja", "sardiner", "ansjovis", "kaviar",
            "fiskpinnar", "skaldjur", "kräftor", "gravlax", "rökt lax",
        ),
        svSuggestions = listOf("fiskbullar", "räkor i lake", "skalade räkor", "rökt lax", "torskrygg", "sillfilé", "musslor", "fiskgratäng"),
    ),
    DAIRY(
        "🥛", R.string.cat_dairy,
        en = listOf(
            "milk", "cream", "butter", "yoghurt", "yogurt", "sour cream", "creme fraiche", "quark", "kefir",
            "margarine", "whipping cream", "buttermilk", "oat milk", "custard",
        ),
        sv = listOf(
            "mjölk", "grädde", "vispgrädde", "matlagningsgrädde", "smör", "yoghurt", "gräddfil",
            "crème fraiche", "creme fraiche", "filmjölk", "fil", "kvarg", "kefir", "margarin", "bregott",
            "keso", "mellanmjölk", "standardmjölk", "lättmjölk", "havremjölk", "havredryck", "vaniljsås",
            "vaniljkräm", "kesella", "turkisk yoghurt",
        ),
        svSuggestions = listOf("grekisk yoghurt", "vaniljyoghurt", "laktosfri mjölk", "kaffegrädde", "lätt crème fraiche", "smetana", "gräddfil", "filmjölk", "matlagningsgrädde", "havregrädde", "mellanmjölk", "standardmjölk", "lättmjölk", "smör"),
    ),
    CHEESE(
        "🧀", R.string.cat_cheese,
        en = listOf(
            "cheese", "cheddar", "mozzarella", "parmesan", "feta", "brie", "camembert", "gouda",
            "halloumi", "ricotta", "mascarpone", "cream cheese", "cottage cheese", "blue cheese",
        ),
        sv = listOf(
            "ost", "hushållsost", "prästost", "herrgårdsost", "västerbottensost", "mozzarella", "parmesan",
            "fetaost", "brie", "halloumi", "ricotta", "mascarpone", "färskost", "philadelphia",
            "riven ost", "grevé", "cheddar", "getost", "mjukost",
        ),
        svSuggestions = listOf("cheddarost", "brieost", "halloumi", "riven ost", "västerbottensost", "mozzarella", "parmesan", "fetaost", "färskost", "hushållsost"),
    ),
    EGGS(
        "🥚", R.string.cat_eggs,
        en = listOf("egg", "eggs"),
        sv = listOf("ägg"),
        svSuggestions = listOf("ägg 12-pack", "ägg 6-pack"),
    ),
    FROZEN(
        "❄️", R.string.cat_frozen,
        en = listOf(
            "frozen", "ice cream", "frozen pizza", "popsicle", "frozen berries", "frozen vegetables",
            "french fries", "fries",
        ),
        sv = listOf(
            "fryst", "frysta", "glass", "glasspinne", "isglass", "frysta grönsaker", "frysta bär",
            "fryspizza", "pommes", "pommes frites",
        ),
        svSuggestions = listOf("frysta hallon", "frysta blåbär", "fryst spenat", "frysta ärtor", "frysta grönsaker", "fryspizza", "vaniljglass", "glass", "pommes frites", "fiskpinnar"),
    ),
    PASTA_RICE(
        "🍝", R.string.cat_pasta_rice,
        en = listOf(
            "pasta", "spaghetti", "penne", "macaroni", "lasagne", "lasagna", "noodles", "rice",
            "couscous", "quinoa", "bulgur", "lentils", "fusilli", "tagliatelle", "ramen", "gnocchi",
            "tortellini",
        ),
        sv = listOf(
            "pasta", "spagetti", "spaghetti", "makaroner", "penne", "lasagneplattor", "nudlar", "ris",
            "jasminris", "basmatiris", "couscous", "quinoa", "bulgur", "linser", "matvete", "gnocchi",
            "tortellini",
        ),
        svSuggestions = listOf("tagliatelle", "fusilli", "risnudlar", "äggnudlar", "arborioris", "fullkornspasta", "jasminris", "basmatiris", "matvete", "couscous", "röda linser"),
    ),
    BAKING(
        "🌾", R.string.cat_baking,
        en = listOf(
            "flour", "sugar", "baking powder", "yeast", "baking soda", "vanilla sugar", "cocoa",
            "icing sugar", "powdered sugar", "brown sugar", "cornstarch", "syrup", "chocolate chips",
            "almond flour",
        ),
        sv = listOf(
            "mjöl", "vetemjöl", "socker", "strösocker", "florsocker", "farinsocker", "bakpulver", "jäst",
            "bikarbonat", "vaniljsocker", "kakao", "potatismjöl", "majsstärkelse", "sirap", "rågmjöl",
            "dinkelmjöl", "grahamsmjöl", "pärlsocker", "mandelmassa", "kokosflingor",
        ),
        svSuggestions = listOf("kakaopulver", "torrjäst", "vaniljstång", "mandelmjöl", "havremjöl", "vetemjöl", "strösocker", "florsocker", "bakpulver", "vaniljsocker", "potatismjöl"),
    ),
    CANNED(
        "🥫", R.string.cat_canned,
        en = listOf(
            "canned", "beans", "chickpeas", "kidney beans", "black beans", "crushed tomatoes",
            "tomato paste", "coconut milk", "soup", "canned tomatoes",
        ),
        sv = listOf(
            "krossade tomater", "tomatpuré", "bönor", "kikärtor", "kidneybönor", "svarta bönor",
            "kokosmjölk", "soppa", "konserv", "passerade tomater", "vita bönor",
        ),
        svSuggestions = listOf("krossade tomater", "passerade tomater", "kokosmjölk", "kikärtor", "kidneybönor", "svarta bönor", "vita bönor", "majs på burk", "tonfisk på burk", "tomatpuré"),
    ),
    JARS(
        "🫙", R.string.cat_jars,
        en = listOf(
            "jam", "honey", "peanut butter", "pickles", "olives", "mayonnaise", "mayo", "ketchup",
            "mustard", "pesto", "salsa", "sauce", "soy sauce", "dressing", "vinegar", "nutella", "tahini",
            "hummus", "sriracha", "bbq sauce", "applesauce", "curry paste", "relish", "capers", "marmalade",
        ),
        sv = listOf(
            "sylt", "marmelad", "honung", "jordnötssmör", "saltgurka", "inlagd gurka", "oliver",
            "majonnäs", "majonäs", "ketchup", "senap", "pesto", "salsa", "sås", "soja", "sojasås",
            "dressing", "vinäger", "ättika", "nutella", "tahini", "hummus", "sriracha", "äppelmos",
            "sambal oelek", "currypasta", "kapris", "bostongurka", "lingonsylt", "chutney", "aioli",
        ),
        svSuggestions = listOf("gurkmajonnäs", "tacosås", "pastasås", "hoisinsås", "sweet chili sås", "remoulad", "mango chutney", "lingonsylt", "jordgubbssylt", "äppelmos", "honung", "senap", "ketchup", "majonnäs", "sojasås", "oliver", "pesto", "salsa"),
    ),
    SPICES(
        "🧂", R.string.cat_spices,
        en = listOf(
            "salt", "pepper", "black pepper", "oil", "olive oil", "cinnamon", "paprika powder", "oregano",
            "cumin", "curry", "thyme", "rosemary", "nutmeg", "cardamom", "spice", "spices", "bay leaves",
            "chili flakes", "vanilla", "stock", "bouillon", "stock cubes", "turmeric", "cloves",
        ),
        sv = listOf(
            "salt", "peppar", "svartpeppar", "olja", "olivolja", "rapsolja", "kanel", "oregano",
            "spiskummin", "curry", "timjan", "rosmarin", "muskot", "kardemumma", "kryddor", "lagerblad",
            "chiliflakes", "vanilj", "buljong", "buljongtärningar", "fond", "kryddpeppar",
            "paprikapulver", "gurkmeja", "nejlika",
        ),
        svSuggestions = listOf("flingsalt", "vitpeppar", "chilipulver", "tacokrydda", "grillkrydda", "vitlökspulver", "svartpeppar", "olivolja", "rapsolja", "kanel", "oregano", "buljongtärningar", "hönsbuljong", "grönsaksbuljong"),
    ),
    SNACKS(
        "🍫", R.string.cat_snacks,
        en = listOf(
            "chips", "crisps", "chocolate", "candy", "sweets", "cookies", "biscuits", "popcorn", "nuts",
            "almonds", "peanuts", "cashews", "crackers", "chewing gum", "gum", "pretzels", "raisins",
            "dried fruit", "cake", "muffins",
        ),
        sv = listOf(
            "chips", "choklad", "godis", "lösgodis", "kakor", "kex", "popcorn", "nötter", "mandlar",
            "jordnötter", "cashewnötter", "salta pinnar", "tuggummi", "russin", "ostbågar", "chokladkaka",
            "dipp", "dippmix", "lakrits", "kaka", "mandel",
        ),
        svSuggestions = listOf("mörk choklad", "mjölkchoklad", "digestivekex", "riskakor", "lösgodis", "chips", "popcorn", "nötter", "cashewnötter", "salta pinnar"),
    ),
    BREAKFAST(
        "🥣", R.string.cat_breakfast,
        en = listOf("cereal", "muesli", "granola", "oats", "oatmeal", "porridge", "cornflakes"),
        sv = listOf("flingor", "müsli", "musli", "granola", "havregryn", "gröt", "cornflakes", "frukostflingor"),
        svSuggestions = listOf("havrefras", "rostad müsli", "havregryn", "cornflakes", "granola"),
    ),
    DRINKS(
        "🧃", R.string.cat_drinks,
        en = listOf(
            "water", "juice", "soda", "cola", "lemonade", "sparkling water", "mineral water", "soft drink",
            "energy drink", "smoothie", "iced tea", "coke", "pepsi", "fanta", "sprite", "orange juice",
        ),
        sv = listOf(
            "vatten", "juice", "läsk", "cola", "saft", "kolsyrat vatten", "mineralvatten", "ramlösa",
            "loka", "energidryck", "smoothie", "festis", "apelsinjuice", "julmust", "must",
            "sockerdricka", "trocadero", "fanta", "sprite", "pepsi",
        ),
        svSuggestions = listOf("äppeljuice", "apelsinjuice", "kolsyrat vatten", "kokosvatten", "läsk", "julmust", "saft", "mineralvatten", "energidryck"),
    ),
    COFFEE_TEA(
        "☕", R.string.cat_coffee_tea,
        en = listOf(
            "coffee", "tea", "espresso", "coffee beans", "instant coffee", "green tea", "coffee filters",
            "tea bags",
        ),
        sv = listOf(
            "kaffe", "te", "bryggkaffe", "espresso", "kaffebönor", "snabbkaffe", "grönt te", "kaffefilter",
            "chai", "oboy", "tepåsar",
        ),
        svSuggestions = listOf("bryggkaffe", "kaffebönor", "snabbkaffe", "tepåsar", "grönt te", "kaffefilter", "espresso"),
    ),
    ALCOHOL(
        "🍷", R.string.cat_alcohol,
        en = listOf(
            "beer", "wine", "red wine", "white wine", "cider", "vodka", "whiskey", "whisky", "gin", "rum",
            "champagne", "prosecco", "liquor",
        ),
        sv = listOf(
            "öl", "vin", "rödvin", "vitvin", "rosévin", "cider", "vodka", "whisky", "gin", "champagne",
            "cava", "prosecco", "snaps", "starköl", "lättöl", "folköl", "bubbel",
        ),
        svSuggestions = listOf("lättöl", "alkoholfri öl", "rödvin", "vitvin", "cider"),
    ),
    HOUSEHOLD(
        "🧻", R.string.cat_household,
        en = listOf(
            "toilet paper", "paper towels", "kitchen roll", "dish soap", "detergent", "laundry detergent",
            "dishwasher tablets", "trash bags", "garbage bags", "bin bags", "aluminium foil",
            "aluminum foil", "foil", "plastic wrap", "cling film", "sponges", "sponge", "batteries",
            "light bulb", "candles", "napkins", "cleaner", "bleach", "freezer bags", "baking paper",
            "fabric softener", "tissues", "matches",
        ),
        sv = listOf(
            "toapapper", "toalettpapper", "hushållspapper", "diskmedel", "tvättmedel", "maskindiskmedel",
            "diskmaskinstabletter", "soppåsar", "sopsäckar", "aluminiumfolie", "folie", "plastfolie",
            "gladpack", "disksvamp", "svampar", "batterier", "glödlampa", "ljus", "servetter",
            "rengöringsmedel", "allrengöring", "klorin", "fryspåsar", "bakplåtspapper", "sköljmedel",
            "näsdukar", "papper", "tändstickor", "diskborste", "wettex", "trasa",
        ),
        svSuggestions = listOf("maskindisktabletter", "diskmedel", "tvättmedel", "sköljmedel", "toalettpapper", "hushållspapper", "soppåsar", "fryspåsar", "bakplåtspapper", "aluminiumfolie", "plastfolie", "disksvamp", "batterier", "servetter", "värmeljus"),
    ),
    HYGIENE(
        "🧴", R.string.cat_hygiene,
        en = listOf(
            "shampoo", "conditioner", "soap", "toothpaste", "toothbrush", "deodorant", "razor", "razors",
            "shaving cream", "lotion", "sunscreen", "tampons", "pads", "cotton pads", "cotton swabs",
            "floss", "mouthwash", "shower gel", "body wash", "hand soap", "lip balm", "makeup",
        ),
        sv = listOf(
            "schampo", "balsam", "tvål", "handtvål", "tandkräm", "tandborste", "deodorant", "deo",
            "rakhyvel", "rakblad", "raklödder", "hudkräm", "solkräm", "tamponger", "bindor", "trosskydd",
            "bomullspads", "tops", "tandtråd", "munskölj", "duschtvål", "duschcreme", "cerat", "smink",
            "hårspray",
        ),
        svSuggestions = listOf("schampo", "balsam", "tandkräm", "tandborste", "deodorant", "duschtvål", "handtvål", "rakblad", "solkräm", "tops", "bomullspads", "tandtråd"),
    ),
    BABY(
        "🍼", R.string.cat_baby,
        en = listOf("diapers", "nappies", "baby food", "wipes", "wet wipes", "formula"),
        sv = listOf("blöjor", "välling", "barnmat", "våtservetter", "ersättning", "nappar"),
        svSuggestions = listOf("blöjor", "våtservetter", "välling", "barnmat"),
    ),
    PETS(
        "🐾", R.string.cat_pets,
        en = listOf("dog food", "cat food", "cat litter", "kitty litter", "pet food", "dog treats"),
        sv = listOf("hundmat", "kattmat", "kattsand", "djurmat", "hundgodis", "kattgodis", "fågelfrön"),
        svSuggestions = listOf("hundmat", "kattmat", "kattsand", "hundgodis"),
    ),
    PHARMACY(
        "💊", R.string.cat_pharmacy,
        en = listOf(
            "medicine", "painkillers", "ibuprofen", "paracetamol", "vitamins", "band-aids", "plasters",
            "bandages", "allergy tablets", "cough syrup",
        ),
        sv = listOf(
            "medicin", "värktabletter", "alvedon", "ipren", "vitaminer", "plåster",
            "huvudvärkstabletter", "hostmedicin", "nässpray", "treo",
        ),
        svSuggestions = listOf("värktabletter", "alvedon", "ipren", "plåster", "vitaminer", "nässpray"),
    ),
    OTHER("🛒", R.string.cat_other, en = emptyList(), sv = emptyList());

    companion object {
        fun fromKey(key: String?): Category = entries.firstOrNull { it.name == key } ?: OTHER
    }
}
