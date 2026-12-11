package anlg.dyeaddons.features.dye

import anlg.dyeaddons.DyeAddons
import anlg.dyeaddons.config.DyeMultiplier
import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.ColorCodes
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.events.EventBus
import anlg.dyeaddons.events.models.ChatEvent
import anlg.dyeaddons.events.models.ChatModifyEvent
import anlg.dyeaddons.settings.categories.Dyes
import anlg.dyeaddons.utils.RngMeter
import anlg.dyeaddons.utils.SkyblockUtils
import net.minecraft.network.chat.Component
import java.math.RoundingMode

object RealDyeOddsMessage {

    private val DYE_PATTERN = Regex("""WOW! (?:\[[^]]+]\s)?(?<player>[A-Za-z0-9_]+) found (?:a|an) (?<dye>[A-Za-z ]+ Dye)(?: #[\d,]+)?!""")
    private val LOOTSHARE_DYE_PATTERN = Regex("""SUPER WOW! (?:\[[^]]+]\s)?(?<player>[A-Za-z0-9_]+) lootshared (?:a|an) (?<dye>[A-Za-z ]+ Dye)(?: #[\d,]+)?!""")
    private val DYE_ODDS_PATTERN = Regex("""(?<flavorText>[a-zA-z ]+) 1/(?<odds>[\d.kM]+) \([\d.]+%\) chance!(?: \(\+(?<magicFind>[\d.]+)(?<magicFindSymbol>.)(?<magicFindType> Magic Find|)\))?""")

    private var currentDye: Dye? = null
    var fullMeterDye = false

    fun init() {
        EventBus.subscribe(ChatEvent::class, ::onChat)
        EventBus.subscribe(ChatModifyEvent::class, ::onModifyChat)
    }

    private fun onChat(event: ChatEvent) {
        if (!SkyblockUtils.isInSkyblock()) return

        val match = DYE_PATTERN.matchEntire(event.unformattedText.trim()) ?:
        LOOTSHARE_DYE_PATTERN.matchEntire(event.unformattedText.trim()) ?: return

        if (match.groups["player"]?.value != DyeAddons.mc.player?.name?.string) return

        currentDye = Dye.fromValue(match.groups["dye"]?.value ?: "")
    }

    private fun onModifyChat(event: ChatModifyEvent) {
        if (!SkyblockUtils.isInSkyblock() || !Dyes.realDyeOddsMessageToggle) return
        val dye = currentDye ?: return

        val match = DYE_ODDS_PATTERN.matchEntire(event.unformattedText.trim()) ?: return

        val flavorText = match.groups["flavorText"]?.value ?: return
        val odds = parseOdds(match.groups["odds"]?.value) ?: return
        val magicFind = match.groups["magicFind"]?.value?.toFloatOrNull()
        val magicFindSymbol = match.groups["magicFindSymbol"]?.value
        val magicFindType = match.groups["magicFindType"]?.value

        val stats = ProfileStorage.lastPlayedProfile() ?: return
        val dyeMultipliers = mutableListOf<DyeMultiplier>()
        if (RngMeter.entries.any { it.dye == dye })
            dyeMultipliers.add(DyeMultiplier.METER)

        if (dye !in listOf(Dye.SANGRIA, Dye.CELADON)) { // Rift dyes
            dyeMultipliers.add(DyeMultiplier.MIRACLE_CHANCE)
            dyeMultipliers.add(DyeMultiplier.BUCKET_OF_DYE)
            dyeMultipliers.add(DyeMultiplier.FOUR_LEAF_CLOVER)
        }

        val newOdds = if (fullMeterDye) 1f else odds / stats.getDyeMultiplier(dye, *dyeMultipliers.toTypedArray()) /
                (1f + (magicFind ?: 0f) / 100f) // Uses real magic find/overbloom instead of one found in stats

        val oddsText = "${ColorCodes.GREEN}1${ColorCodes.DARK_GRAY}/${ColorCodes.GREEN}" + when (newOdds) {
            in Double.MIN_VALUE..<1.0 -> {
                "1"
            }
            in 1.0..<1_000.0 -> {
                if (newOdds % 1.0 == 0.0) {
                    "${newOdds.toInt()}"
                } else {
                    "%.1f".format(newOdds.toBigDecimal().setScale(1, RoundingMode.HALF_UP))
                }
            }
            in 1_000.0..<1_000_000.0 -> {
                if (newOdds / 1_000.0 % 1.0 == 0.0) {
                    "${(newOdds / 1_000.0).toInt()}k"
                } else {
                    "${"%.1f".format((newOdds / 1_000.0).toBigDecimal().setScale(1, RoundingMode.HALF_UP))}k"
                }
            }
            in 1_000_000.0..<1_000_000_000.0 -> {
                if (newOdds / 1_000_000.0 % 1.0 == 0.0) {
                    "${(newOdds / 1_000_000.0).toInt()}M"
                } else {
                    "${"%.1f".format((newOdds / 1_000_000.0).toBigDecimal().setScale(1, RoundingMode.HALF_UP))}M"
                }            }
            in 1_000_000_000.0..<1_000_000_000_000.0 -> {
                if (newOdds / 1_000_000_000.0 % 1.0 == 0.0) {
                    "${(newOdds / 1_000_000_000.0).toInt()}B"
                } else {
                    "${"%.1f".format((newOdds / 1_000_000_000.0).toBigDecimal().setScale(1, RoundingMode.HALF_UP))}B"
                }            }
            else -> ""
        } + " ${ColorCodes.DARK_GRAY}(${"%.7f".format((1.0 / newOdds * 100.0)
            .coerceAtMost(100.0)).trimEnd('0').trimEnd('.', ',')}%)"

        val magicFindText = when (magicFindType) {
            " Magic Find" -> " ${ColorCodes.AQUA}(+${magicFind?.toInt()}$magicFindSymbol Magic Find)"
            "" -> " ${ColorCodes.YELLOW}(+${"%.2f".format(magicFind).trimEnd('0').trimEnd('.')}$magicFindSymbol)"
            else -> ""
        }

        currentDye = null
        fullMeterDye = false
        //DyeAddons.debug("Flavor text: $flavorText, odds: $odds, new odds: $newOdds, magicFind: $magicFind, magicFindSymbol: $magicFindSymbol, magicFindType: $magicFindType")
        event.modifiedMessage = Component.literal("${ColorCodes.GRAY}$flavorText $oddsText ${ColorCodes.GRAY}chance!$magicFindText")
    }

    private fun parseOdds(odds: String?): Float? {
        if (odds.isNullOrEmpty()) return null
        val cleaned = odds.trim().uppercase()

        val (numberPart, multiplier) = when {
            cleaned.endsWith("K") -> cleaned.dropLast(1) to 1_000
            cleaned.endsWith("M") -> cleaned.dropLast(1) to 1_000_000
            cleaned.endsWith("B") -> cleaned.dropLast(1) to 1_000_000_000
            else -> cleaned to 1
        }

        val baseValue = numberPart.trim().toFloatOrNull() ?: return null
        return baseValue * multiplier
    }
}