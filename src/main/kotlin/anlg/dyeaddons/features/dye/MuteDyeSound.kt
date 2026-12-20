package anlg.dyeaddons.features.dye

import anlg.dyeaddons.DyeAddons.Companion.mc
import anlg.dyeaddons.events.EventBus
import anlg.dyeaddons.events.models.ChatEvent
import anlg.dyeaddons.events.models.ServerTickEvent
import anlg.dyeaddons.events.models.SoundPlayEvent
import anlg.dyeaddons.settings.categories.Dyes
import anlg.dyeaddons.utils.SkyblockUtils

object MuteDyeSound {

    private val DYE_PATTERN = Regex("""WOW! (?:\[[^]]+]\s)?(?<player>[A-Za-z0-9_]+) found (?:a|an) (?<dye>[A-Za-z ]+ Dye)(?: #[\d,]+)?!""")
    private val LOOTSHARE_DYE_PATTERN = Regex("""SUPER WOW! (?:\[[^]]+]\s)?(?<player>[A-Za-z0-9_]+) lootshared (?:a|an) (?<dye>[A-Za-z ]+ Dye)(?: #[\d,]+)?!""")

    private const val TICK_WINDOW = 100

    private var tickCounter = 0
    private var heardSoundAtTick = -1000

    fun init() {
        EventBus.subscribe(ChatEvent::class, ::onChat)
        EventBus.subscribe(SoundPlayEvent::class, ::onSound)
        EventBus.subscribe(ServerTickEvent::class, ::onServerTick)
    }

    private fun onChat(event: ChatEvent) {
        if (!SkyblockUtils.isInSkyblock()) return

        val match = DYE_PATTERN.matchEntire(event.unformattedText.trim()) ?:
        LOOTSHARE_DYE_PATTERN.matchEntire(event.unformattedText.trim()) ?: return

        if (match.groups["player"]?.value != mc.player?.name?.string) return

        heardSoundAtTick = tickCounter
    }

    private fun onSound(event: SoundPlayEvent) {
        if (!SkyblockUtils.isInSkyblock() || !Dyes.muteDyeSound) return
        if (tickCounter > heardSoundAtTick + TICK_WINDOW) return

        if (event.name == "block.note_block.pling") event.isCanceled = true
    }

    private fun onServerTick(event: ServerTickEvent) {
        tickCounter = event.tick
    }
}