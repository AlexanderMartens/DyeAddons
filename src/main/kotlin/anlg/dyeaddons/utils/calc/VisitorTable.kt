package anlg.dyeaddons.utils.calc

import anlg.dyeaddons.data.Dye

enum class Visitor (val baseChance : Double){
    UNCOMMON(Dye.BRASS.getDropRate("Uncommon")),
    RARE(Dye.BRASS.getDropRate("Rare")),
    LEGENDARY(Dye.BRASS.getDropRate("Legendary")),
    MYTHIC(Dye.BRASS.getDropRate("Mythic")),
    SPECIAL(Dye.BRASS.getDropRate("Special"))
}

data class VisitorItem (
    val rarity : Visitor,
    var weight : Float
)

class VisitorTable(bloomingBusiness: Boolean,
                   fancyVisit : Int = 0,
                   brassTalisman : Int = 0,
                   val charmedVisitors : Visitor? = null) {

    private val rareMultiplier = 1f * (1f + fancyVisit / 100f) * (1f + brassTalisman / 25f) * if (bloomingBusiness) 1.2f else 1f
    private val table = listOf(
        VisitorItem(Visitor.UNCOMMON, 50f),
        VisitorItem(Visitor.RARE, 15f),
        VisitorItem(Visitor.LEGENDARY, 3f),
        VisitorItem(Visitor.MYTHIC, 0.3f)
    )

    init {
        table.forEach { visitor ->
            visitor.weight *= (if (visitor.rarity >= Visitor.RARE) rareMultiplier else 1f)
        }
    }

    private fun totalWeight() : Float {
        return table.sumOf { it.weight.toDouble() }.toFloat()
    }

    fun getAverageDropChance() : Float {
        return totalWeight() / table.sumOf { visitor ->
            (visitor.weight /
                    visitor.rarity.baseChance *
                    (if (charmedVisitors != null && visitor.rarity >= charmedVisitors) (1.0 + Dye.BRASS.getDropRate("Charm")) / 2.0 else 1.0)
                    )
        }.toFloat()
    }
}