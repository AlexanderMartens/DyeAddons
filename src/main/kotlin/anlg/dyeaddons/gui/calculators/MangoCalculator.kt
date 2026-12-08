package anlg.dyeaddons.gui.calculators

import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.CalcContext
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.data.Parsers
import anlg.dyeaddons.gui.widgets.DropDownCalcWidget
import anlg.dyeaddons.gui.widgets.EditTextCalcWidget
import net.minecraft.network.chat.Component
import java.text.DecimalFormat

class MangoCalculator(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
) : AbstractCalculator(
    x,
    y,
    width,
    height,
    Component.literal("Mango Dye"),
    mapOf(
        "Vincent Dye Buff" to DropDownCalcWidget(x, y, width, 25, Component.literal("Vincent Dye Buff"), listOf("1x", "2x", "3x")),
        "Dye buff %" to EditTextCalcWidget(x, y, width, 25, Component.literal("Dye buff %"), Parsers.FLOAT,
            defaultValue = (ProfileStorage.lastPlayedProfile()?.getDyeBuff(Dye.MANGO) ?: 0).toString()),
        "Tree Type" to DropDownCalcWidget(x, y, width, 25, Component.literal("Tree Type"), listOf("Fig", "Mangrove", "Helix")),
        "Tree Gifts per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Tree gifts per hour"), Parsers.FLOAT),
        )
) {
    override fun getOutput(): String {
        val context = CalcContext(widgets)

        val vincent = when(context.getString("Vincent Dye Buff")) {
            "1x" -> 1f
            "2x" -> 2f
            "3x" -> 3f
            else -> 1f
        }
        val dyeBuff = context.getFloat("Dye buff %")
        val dropRate = Dye.MANGO.getDropRate(context.getString("Tree Type"))
        val giftsPerHour = context.getFloat("Tree Gifts per hour")

        if (giftsPerHour == 0f) {
            return "Invalid Input"
        }
        val result = dropRate / giftsPerHour / vincent / (1f + dyeBuff / 100f)
        return DecimalFormat("#,###.##").format(result) + " hours"
    }
}