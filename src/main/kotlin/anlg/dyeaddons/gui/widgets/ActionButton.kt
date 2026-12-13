package anlg.dyeaddons.gui.widgets

import anlg.dyeaddons.DyeAddons.Companion.mc
import anlg.dyeaddons.utils.InputUtils
import anlg.dyeaddons.utils.extensions.withScale
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.util.FormattedCharSequence
import java.awt.Color

class ActionButton(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
    message: Component,
    val padding : Int = 2,
    val onClick: ActionButton.() -> Unit,
    val hasBackground: Boolean = true,
    var hoverMessage: List<FormattedCharSequence>? = null,
    var textScale: Float = 1f,
) : AbstractWidget(
    x,
    y,
    width,
    height,
    message
) {

    override fun extractWidgetRenderState(
        context: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        a: Float
    ) {
        val textRenderer = mc.font
        // Widget Background
        if (hasBackground) {
            context.fill(
                x,
                y,
                x + width,
                y + height,
                Color(25, 25, 25, 200).rgb
            )

            context.fill(
                x + padding,
                y + padding,
                x + width - padding,
                y + height - padding,
                if (isHovered()) {
                    Color(166, 166, 166, 100).rgb
                } else {
                    Color(133, 133, 133, 100).rgb
                }
            )
        }

        context.withScale(x + width / 2, (y + height / 2 - textRenderer.lineHeight / 2 * textScale).toInt(), textScale) {
            context.centeredText(
                textRenderer,
                message.string,
                0,
                0,
                Color(255, 255, 255, 255).rgb
            )
        }

        if (hoverMessage != null && isHovered) {
            context.setTooltipForNextFrame(hoverMessage!!, mouseX, mouseY)
        }
    }

    override fun onClick(event: MouseButtonEvent, doubleClick: Boolean) {
        super.onClick(event, doubleClick)
        if (!InputUtils.isLeftMouseButton(event.button())) return
        onClick()
    }

    override fun updateWidgetNarration(output: NarrationElementOutput) {}
}