package anlg.dyeaddons.features.dye

import anlg.dyeaddons.events.EventBus
import anlg.dyeaddons.events.models.ChatEvent
import anlg.dyeaddons.settings.categories.Dyes
import anlg.dyeaddons.utils.SkyblockUtils
import net.minecraft.client.Minecraft

object PhoenixPetClip {

    private val PHOENIX_PATTERN = Regex("""Wow! (?:\[[^]]+]\s)?([A-Za-z0-9_]+) found a Phoenix pet!""")

    fun init() {
        EventBus.subscribe(ChatEvent::class, ::onChat)
    }

    private fun onChat(event: ChatEvent) {
        if (!Dyes.medalClipPhoenix || !SkyblockUtils.isInSkyblock()) return

        val match = PHOENIX_PATTERN.matchEntire(event.unformattedText.trim()) ?: return

        val player = match.groups.get(1)?.value ?: return
        if (player != Minecraft.getInstance().player?.name?.string) return

        MedalIntegration.saveClip(50, "Phoenix Pet Drop")
    }
}