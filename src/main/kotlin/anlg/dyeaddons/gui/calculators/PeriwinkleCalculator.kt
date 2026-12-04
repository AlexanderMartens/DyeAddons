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

class PeriwinkleCalculator(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
) : AbstractCalculator(
    x,
    y,
    width,
    height,
    Component.literal("Periwinkle Dye"),
    mapOf(
        "Vincent Dye Buff" to DropDownCalcWidget(x, y, width, 25, Component.literal("Vincent Dye Buff"), listOf("1x", "2x", "3x")),
        "Dye buff %" to EditTextCalcWidget(x, y, width, 25, Component.literal("Dye buff %"), Parsers.FLOAT,
            defaultValue = (ProfileStorage.lastPlayedProfile()?.getDyeBuff(Dye.PERIWINKLE) ?: 0).toString()),
        "Mob Level" to EditTextCalcWidget(x, y, width, 25, Component.literal("Mob Level"), Parsers.INT),
        "Kills per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Kills per hour"), Parsers.FLOAT),
        "Only Runic" to CheckboxCalcWidget(x, y, width, 25, Component.literal("Only Runic")),
        "Magic Find" to EditTextCalcWidget(x, y, width, 25, Component.literal("Magic Find"), Parsers.FLOAT,
            defaultValue = ProfileStorage.lastPlayedProfile()?.dyeData[Dye.PERIWINKLE]?.statistics["Magic Find"]?.asFloat()?.toString() ?: "")),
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
        val baseChance = when(context.getInt("Mob Level")) {
            in 1..49 -> Dye.PERIWINKLE.getDropRate("T1").toFloat()
            in 50..99 -> Dye.PERIWINKLE.getDropRate("T2").toFloat()
            in 100..149 -> Dye.PERIWINKLE.getDropRate("T3").toFloat()
            in 150..199 -> Dye.PERIWINKLE.getDropRate("T4").toFloat()
            in 200..Int.MAX_VALUE -> Dye.PERIWINKLE.getDropRate("T5").toFloat()
            else -> 0f
        }
        val onlyRunic = context.getBoolean("Only Runic")
        val killsPerHour = context.getFloat("Kills per hour") / if (onlyRunic) 1f else 200f
        val magicFind = context.getFloat("Magic Find")

        if (killsPerHour == 0f || baseChance == 0f) {
            return "Invalid Input"
        }
        val result = baseChance / killsPerHour / (1 + magicFind / 100) / vincent / (1f + dyeBuff / 100f)
        return DecimalFormat("#,###.##").format(result) + " hours"
    }
}