package anlg.dyeaddons.features.dye

import anlg.dyeaddons.DyeAddons.Companion.mc
import anlg.dyeaddons.config.ConfigManager
import anlg.dyeaddons.data.ColorCodes.*
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.events.EventBus
import anlg.dyeaddons.events.models.ChatEvent
import anlg.dyeaddons.settings.categories.Dyes
import anlg.dyeaddons.utils.ChatUtils
import anlg.dyeaddons.utils.SkyblockUtils
import java.text.DecimalFormat
import kotlin.collections.get

object ShopDyeMessage {

    private val DARK_PURPLE_PATTERN = Regex("""\[NPC] Sirius: The highest bidder was (?<player>[A-Za-z0-9_]+) with a bid of (?<price>[\d,]+) Coins! \(Dark Purple Dye\)""")
    private val DYE_PURCHASE_PATTERN = Regex("""You (?:bought|claimed) (?<dye>[A-Za-z ]+ Dye)!""")

    private val purchasedDyes = listOf(Dye.BINGO_BLUE, Dye.CHOCOLATE, Dye.DARK_PURPLE, Dye.PURE_WHITE, Dye.PURE_BLACK)

    private var price: Int? = null

    private val flavorTexts = listOf(
        "An absurdly high",
        "A luxurious",
        "An astronomical",
        "An absurd",
        "An insanely expensive",
        "A very pricey",
        "An extravagant",
        "An extremely steep",
    )

    fun init() {
        EventBus.subscribe(ChatEvent::class, ::onChat)
    }

    private fun onChat(event: ChatEvent) {
        if (!SkyblockUtils.isInSkyblock() || !Dyes.dyeMessageOnShopDyesToggle) return

        DARK_PURPLE_PATTERN.matchEntire(event.unformattedText.trim())?.let { matchResult ->
            val player = matchResult.groups["player"]?.value
            if (player != mc.player?.name?.string) return
            price = matchResult.groups["price"]?.value?.replace(",","")?.toIntOrNull()
        }

        DYE_PURCHASE_PATTERN.matchEntire(event.unformattedText.trim())?.let { matchResult ->
            val dye = Dye.fromValue(matchResult.groups["dye"]?.value ?: return) ?: return
            if (dye !in purchasedDyes) return

            EventBus.runNextTick { sendDyeMessage(dye) }
        }
    }

    private fun sendDyeMessage(dye: Dye) {
        val rank = ConfigManager.data.players[mc.player?.uuid]?.playerRankText
        val name = mc.player?.name?.string
        val an = if (dye.name.getOrNull(0)?.lowercaseChar() in setOf('a', 'e', 'i', 'o', 'u')) {
            "an"
        } else {
            "a"
        }
        val flavorText = flavorTexts.random()
        val priceText = when(dye) {
            Dye.BINGO_BLUE -> "${GOLD}500 Bingo Points"
            Dye.CHOCOLATE -> "${GOLD}40,000,000,000 Chocolate"
            Dye.DARK_PURPLE -> "${GOLD}${DecimalFormat("#,###").format(price ?: 0)} Coins"
            Dye.PURE_WHITE -> "${AQUA}250,000 Bits"
            Dye.PURE_BLACK -> "${AQUA}250,000 Bits"
            else -> return
        }

        ChatUtils.addLocalChatMessage("§d§lWOW! $rank$name§f §6purchased $an ${dye.colorCode}$dye Dye§6!")
        ChatUtils.addLocalChatMessage("${GRAY}$flavorText $priceText${GRAY}!")
        ChatUtils.addLocalChatMessage("${YELLOW}This is a custom dye message from DyeAddons! You can disable this feature in /dyeaddons config.")
    }
}