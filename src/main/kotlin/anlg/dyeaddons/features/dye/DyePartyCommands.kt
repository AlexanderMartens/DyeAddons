package anlg.dyeaddons.features.dye

import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.events.EventBus
import anlg.dyeaddons.events.models.PartyCommandEvent
import anlg.dyeaddons.settings.categories.Dyes
import anlg.dyeaddons.utils.ChatUtils
import anlg.dyeaddons.utils.SkyblockUtils
import anlg.dyeaddons.utils.StringUtils

object DyePartyCommands {

    fun init() {
        EventBus.subscribe(PartyCommandEvent::class, ::onPartyCommand)
    }

    private fun onPartyCommand(event: PartyCommandEvent) {
        if (!SkyblockUtils.onHypixel || !Dyes.partyCommandToggle) return

        if (event.command in listOf("rngrating", "rating")) {
            ChatUtils.sendPartyMessage(getRngRatingResponse(event.arguments))
            return
        }

        if (event.command in listOf("luck", "dyeluck")) {
            ChatUtils.sendPartyMessage(getDyeLuckResponse(event.arguments))
            return
        }

        if (event.arguments.isEmpty()) return
        val dye = Dye.entries.firstOrNull { "${it.name} Dye".startsWith(event.arguments, true) } ?: return

        val response = when (event.command) {
            "since" -> getSinceResponse(dye)
            "progress" -> getProgressResponse(dye)
            "dropped" -> getDroppedResponse(dye)
            else -> return
        }

        ChatUtils.sendPartyMessage(response)
    }

    private fun getSinceResponse(dye: Dye): String {
        val dyeData = ProfileStorage.lastPlayedProfile()?.dyeData[dye]
        val progress = dyeData?.progress ?: 0.0
        val lastDyeProgress = dyeData?.dyesDropped?.maxOfOrNull { it.progress }
        val sinceLast = progress - (lastDyeProgress ?: 0.0)

        return "Progress since last $dye Dye: ${StringUtils.formatProgress(sinceLast)}"
    }

    private fun getProgressResponse(dye: Dye): String {
        val dyeData = ProfileStorage.lastPlayedProfile()?.dyeData[dye]
        val progress = dyeData?.progress ?: 0.0
        val dropped = dyeData?.dropped ?: 0

        return "$dye Dye progress: ${StringUtils.formatProgress(progress)}, $dropped dropped"
    }

    private fun getDroppedResponse(dye: Dye): String {
        val dyeData = ProfileStorage.lastPlayedProfile()?.dyeData[dye]
        val dropped = dyeData?.dropped ?: 0

        return "$dye Dyes dropped: $dropped"
    }

    private fun getRngRatingResponse(arguments: String): String {
        val unweightedRating = "%.1f".format(RngRating.getUnweightedRating())
        val weightedRating = "%.1f".format(RngRating.getWeightedRating())

        return when (arguments.lowercase()) {
            "weighted" -> "Weighted RNG Rating: $weightedRating"
            "unweighted" -> "Unweighted RNG Rating: $unweightedRating"
            else -> "Unweighted RNG Rating: $unweightedRating, Weighted RNG Rating: $weightedRating"
        }
    }

    private fun getDyeLuckResponse(arguments: String): String {
        val weighted = arguments != "unweighted"
        val luckiest = RngRating.luckiestDye(weighted) ?: return ""
        val unluckiest = RngRating.unluckiestDye(weighted) ?: return ""

        return "Luckiest dye (${if (weighted) "weighted" else "unweighted"}): " +
                "${luckiest.first} (${if (luckiest.second > 0.0) "+" else ""}${"%.1f".format(luckiest.second)}), " +
                "Unluckiest dye (${if (weighted) "weighted" else "unweighted"}): " +
                "${unluckiest.first} (${if (unluckiest.second > 0.0) "+" else ""}${"%.1f".format(unluckiest.second)})"
    }
}