package anlg.dyeaddons.gui.calculators

import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.CalcContext
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.data.Parsers
import anlg.dyeaddons.gui.widgets.CheckboxCalcWidget
import anlg.dyeaddons.gui.widgets.DropDownCalcWidget
import anlg.dyeaddons.gui.widgets.EditTextCalcWidget
import net.minecraft.network.chat.Component
import java.text.DecimalFormat

class TentacleCalculator(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
) : AbstractCalculator(
    x,
    y,
    width,
    height,
    Component.literal("Tentacle Dye"),
    mapOf(
        "Vincent Dye Buff" to DropDownCalcWidget(x, y, width, 25, Component.literal("Vincent Dye Buff"), listOf("1x", "2x", "3x")),
        "Dye buff %" to EditTextCalcWidget(x, y, width, 25, Component.literal("Dye buff %"), Parsers.FLOAT,
            defaultValue = (ProfileStorage.lastPlayedProfile()?.getDyeBuff(Dye.TENTACLE) ?: 0).toString()),
        "Kuudra Tier" to DropDownCalcWidget(x, y, width, 25, Component.literal("Kuudra Tier"), listOf("Basic", "Hot", "Burning", "Fiery", "Infernal")),
        "Runs per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Runs per hour"), Parsers.FLOAT),
        "Kismet" to CheckboxCalcWidget(x, y, width, 25, Component.literal("Kismet")))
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
        val baseChance = Dye.TENTACLE.getDropRate(context.getString("Kuudra Tier"))
        val runsPerHour = context.getFloat("Runs per hour")
        val kismet = context.getBoolean("Kismet")

        if (baseChance == 0.0 || runsPerHour == 0f) {
            return "Invalid Input"
        }
        val result = baseChance / runsPerHour / vincent / (if (kismet) 2f else 1f) / (1f + dyeBuff / 100f)
        return DecimalFormat("#,###.##").format(result) + " hours"
    }
}