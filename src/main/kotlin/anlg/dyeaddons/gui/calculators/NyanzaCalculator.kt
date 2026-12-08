package anlg.dyeaddons.gui.calculators

import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.CalcContext
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.data.Parsers
import anlg.dyeaddons.gui.widgets.DropDownCalcWidget
import anlg.dyeaddons.gui.widgets.EditTextCalcWidget
import net.minecraft.network.chat.Component
import java.text.DecimalFormat

class NyanzaCalculator(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
) : AbstractCalculator(
    x,
    y,
    width,
    height,
    Component.literal("Nyanza Dye"),
    mapOf(
        "Vincent Dye Buff" to DropDownCalcWidget(x, y, width, 25, Component.literal("Vincent Dye Buff"), listOf("1x", "2x", "3x")),
        "Dye buff %" to EditTextCalcWidget(x, y, width, 25, Component.literal("Dye buff %"), Parsers.FLOAT,
            defaultValue = (ProfileStorage.lastPlayedProfile()?.getDyeBuff(Dye.NYANZA) ?: 0).toString()),
        "Commissions per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Commissions per hour"), Parsers.FLOAT))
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
        val comms = context.getFloat("Commissions per hour")

        if (comms == 0f) {
            return "Invalid Input"
        }
        val result = Dye.NYANZA.getDropRate("Commission") / comms / vincent / (1f + dyeBuff / 100f)
        return DecimalFormat("#,###.##").format(result) + " hours"
    }
}