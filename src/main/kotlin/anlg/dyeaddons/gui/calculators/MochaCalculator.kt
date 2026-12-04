package anlg.dyeaddons.gui.calculators

import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.CalcContext
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.data.Parsers
import anlg.dyeaddons.gui.widgets.DropDownCalcWidget
import anlg.dyeaddons.gui.widgets.EditTextCalcWidget
import net.minecraft.network.chat.Component
import java.text.DecimalFormat

class MochaCalculator(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
) : AbstractCalculator(
    x,
    y,
    width,
    height,
    Component.literal("Mocha Dye"),
    mapOf(
        "Vincent Dye Buff" to DropDownCalcWidget(x, y, width, 25, Component.literal("Vincent Dye Buff"), listOf("1x", "2x", "3x")),
        "Dye buff %" to EditTextCalcWidget(x, y, width, 25, Component.literal("Dye buff %"), Parsers.FLOAT,
            defaultValue = (ProfileStorage.lastPlayedProfile()?.getDyeBuff(Dye.MOCHA) ?: 0).toString()),
        "Potion Level" to DropDownCalcWidget(x, y, width, 25, Component.literal("Potion Level"), listOf("T1", "T2", "T3", "T4", "T5", "T6", "T7", "T8"), "T7"),
        "Potions per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Potions per hour"), Parsers.FLOAT),
        "Cost per three Potions" to EditTextCalcWidget(x, y, width, 25, Component.literal("Cost per three Potions"), Parsers.FLOAT))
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
        val baseChance = Dye.MOCHA.getDropRate(context.getString("Potion Level")).toFloat()
        val potionsPerHour = context.getFloat("Potions per hour")
        val cost = context.getFloat("Cost per three Potions") / 3f

        if (baseChance == 0f || potionsPerHour == 0f) {
            return "Invalid Input"
        }
        val result = baseChance / potionsPerHour / vincent / (1f + dyeBuff / 100f)
        return DecimalFormat("#,###.##").format(result) + " hours" +
                if (cost != 0f) {
                    " " + DecimalFormat("#,###.##").format(baseChance * cost / vincent) + " coins"
                } else ""
    }
}