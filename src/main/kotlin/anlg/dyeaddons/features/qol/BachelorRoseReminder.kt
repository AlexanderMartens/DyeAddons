package anlg.dyeaddons.features.qol

import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.ColorCodes.RED
import anlg.dyeaddons.events.EventBus
import anlg.dyeaddons.events.models.ChatEvent
import anlg.dyeaddons.events.models.ClientTickEvent
import anlg.dyeaddons.gui.overlay.AnnouncementOverlay
import anlg.dyeaddons.settings.categories.QOL
import anlg.dyeaddons.utils.ChatUtils
import anlg.dyeaddons.utils.SkyblockUtils
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvents
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

object BachelorRoseReminder {

    private val BACHELOR_PATTERN = Regex("""[A-Za-z .]+ accepts your rose and is delighted to visit your Garden soon\.""")

    private var announcementTime = 0L

    private const val REPEAT_TICKS = 100
    private var tickCounter = 0

    fun init() {
        EventBus.subscribe(ChatEvent::class, ::onChat)
        EventBus.subscribe(ClientTickEvent::class, ::onTick)
    }

    private fun onChat(event: ChatEvent) {
        if (!SkyblockUtils.isInSkyblock() || !SkyblockUtils.hypixelMain) return

        BACHELOR_PATTERN.matchEntire(event.unformattedText.trim()) ?: return

        ProfileStorage.lastPlayedProfile()?.lastBachelorRose = System.currentTimeMillis()
    }

    private fun onTick(@Suppress("UNUSED_PARAMETER") event: ClientTickEvent) {
        if (!SkyblockUtils.isInSkyblock() && (!QOL.offlineVisitorsOutsideSkyblock || !SkyblockUtils.hypixelMain)) return
        tickCounter++
        if (tickCounter < REPEAT_TICKS) return
        tickCounter = 0

        val bachelorRoseTime = ProfileStorage.lastPlayedProfile()?.lastBachelorRose ?: return

        val today = LocalDate.now(ZoneOffset.UTC)
        val announcementDate = Instant.ofEpochMilli(announcementTime).atZone(ZoneOffset.UTC).toLocalDate()
        val bachelorRoseDate = Instant.ofEpochMilli(bachelorRoseTime).atZone(ZoneOffset.UTC).toLocalDate()

        if (today != announcementDate && today != bachelorRoseDate && QOL.bachelorRoseReminder) {
            AnnouncementOverlay.queueAnnouncement(
                Component.literal("${RED}Bachelor's Rose Ready"),
                60,
                SoundEvents.EXPERIENCE_ORB_PICKUP)
            ChatUtils.addLocalChatMessage("Bachelor's Rose ready!", true)
            announcementTime = System.currentTimeMillis()
        }
    }
}