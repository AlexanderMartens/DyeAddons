package anlg.dyeaddons.gui.calculators

import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.CalcContext
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.data.Parsers
import anlg.dyeaddons.gui.widgets.CheckboxCalcWidget
import anlg.dyeaddons.gui.widgets.DropDownCalcWidget
import anlg.dyeaddons.gui.widgets.EditTextCalcWidget
import anlg.dyeaddons.utils.RngMeter
import net.minecraft.network.chat.Component
import java.text.DecimalFormat

class FrostbittenCalculator(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
) : AbstractCalculator(
    x,
    y,
    width,
    height,
    Component.literal("Frostbitten Dye"),
    mapOf(
        "Vincent Dye Buff" to DropDownCalcWidget(x, y, width, 25, Component.literal("Vincent Dye Buff"), listOf("1x", "2x", "3x")),
        "Dye buff %" to EditTextCalcWidget(x, y, width, 25, Component.literal("Dye buff %"), Parsers.FLOAT,
            defaultValue = (ProfileStorage.lastPlayedProfile()?.getDyeBuff(Dye.FROSTBITTEN) ?: 0).toString()),
        "Lapis Corpses per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Lapis Corpses per hour"), Parsers.FLOAT),
        "Umber/Tungsten Corpses per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Umber/Tungsten Corpses per hour"), Parsers.FLOAT),
        "Vanguard Corpses per hour" to EditTextCalcWidget(x, y, width, 25, Component.literal("Vanguard Corpses per hour"), Parsers.FLOAT),
        "Full Meter" to CheckboxCalcWidget(x, y, width, 25, Component.literal("Full Meter")),
        "Pity Attribute" to EditTextCalcWidget(x, y, width, 25, Component.literal("Pity Attribute"), Parsers.INT,
            defaultValue = ProfileStorage.lastPlayedProfile()?.dyeModifiers["Pity Level"]?.toString() ?: ""),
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
        val lapisPerHour = context.getFloat("Lapis Corpses per hour")
        val umbTunPerHour = context.getFloat("Umber/Tungsten Corpses per hour")
        val vanguardPerHour = context.getFloat("Vanguard Corpses per hour")
        val fullMeter = context.getBoolean("Full Meter")
        val pityShard = context.getInt("Pity Attribute")
        val milestone = ProfileStorage.lastPlayedProfile()?.dyeData[Dye.FROSTBITTEN]?.statistics["Frozen Corpse Milestone"]?.asInt() ?: 0
        val hotmPerk = ProfileStorage.lastPlayedProfile()?.dyeData[Dye.FROSTBITTEN]?.statistics["Gifts from the Departed Perk"]?.asInt() ?: 0

        if (lapisPerHour == 0f && umbTunPerHour == 0f && vanguardPerHour == 0f) {
            return "Invalid Input"
        }

        var extraItems = 0.0f
        extraItems += hotmPerk / 500.0f
        if (milestone >= 3) extraItems += 0.1f
        if (milestone >= 6) extraItems += 0.1f

        val result = if (fullMeter) {
            RngMeter.FROZEN_CORPSE.maxMeter /
                    (lapisPerHour * 500f + umbTunPerHour * 2500f + vanguardPerHour * 25000f) /
                    (1f + pityShard / 100f)
        } else {
            1 / ((4.5f + extraItems) * lapisPerHour / Dye.FROSTBITTEN.getDropRate("Lapis") +
                    (5.5f + extraItems) * umbTunPerHour / Dye.FROSTBITTEN.getDropRate("Umber/Tungsten") +
                    (7.5f + extraItems) * vanguardPerHour / Dye.FROSTBITTEN.getDropRate("Vanguard")) / vincent / (1f + dyeBuff / 100f)
        }
        return DecimalFormat("#,###.##").format(result) + " hours"
    }
}