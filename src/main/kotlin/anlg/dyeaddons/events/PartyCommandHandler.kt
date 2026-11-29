package anlg.dyeaddons.events

import anlg.dyeaddons.events.models.ChatEvent
import anlg.dyeaddons.events.models.PartyCommandEvent
import anlg.dyeaddons.utils.SkyblockUtils

object PartyCommandHandler {

    private val PARTY_COMMAND_PATTERN = Regex("""Party > (?:\[[^]]+]\s)?(?<player>[A-Za-z0-9_]+): !(?<command>[A-Za-z_]+) ?(?<arguments>.+)?""")

    fun init() {
        EventBus.subscribe(ChatEvent::class, ::onChat)
    }

    private fun onChat(event: ChatEvent) {
        if (!SkyblockUtils.onHypixel) return

        val match = PARTY_COMMAND_PATTERN.matchEntire(event.unformattedText.trim()) ?: return

        val target = match.groups["player"]?.value ?: return
        val command = match.groups["command"]?.value ?: return
        val arguments = match.groups["arguments"]?.value ?: ""

        EventBus.publish(PartyCommandEvent(
            target,
            command,
            arguments,
        ))
    }
}