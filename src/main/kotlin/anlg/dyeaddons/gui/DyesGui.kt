package anlg.dyeaddons.gui

import anlg.dyeaddons.DyeAddons
import anlg.dyeaddons.DyeAddons.Companion.mc
import anlg.dyeaddons.config.ConfigManager
import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.ColorCodes.*
import anlg.dyeaddons.data.Dye
import anlg.dyeaddons.features.dye.RngRating
import anlg.dyeaddons.gui.widgets.*
import anlg.dyeaddons.utils.SkyblockUtils
import anlg.dyeaddons.utils.extensions.openScreen
import anlg.dyeaddons.utils.extensions.renderElement
import anlg.dyeaddons.utils.extensions.withScale
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.util.FormattedCharSequence
import java.awt.Color
import kotlin.math.max
import kotlin.math.sign


class DyesScreen(
    private val parent: Screen? = null,
) : Screen(Component.literal("Dye Addons")) {

    private val dyeData = ProfileStorage.currentProfile()?.dyeData ?: ProfileStorage.lastPlayedProfile()?.dyeData
    private val dyes = dyeData?.keys ?: Dye.entries

    private var scrollOffset = 0

    private var numCols = 4
    private var numRows = 5
    private var sort = ""
    private var filterObtained = ""
    private var filterSecondary = ""

    private var dyePanels = dyes.map { dye ->
        DyePanel(
            dye,
            dyeData?.get(dye)?.dropped ?: 0,
            dyeData?.get(dye)?.progress ?: 0.0,
            1,
            1,
            1,
            1,
            Component.literal("$dye")
        )
    }
    private var filteredPanels = dyePanels

    private val sortButton = CycleButton(
        1,
        1,
        1,
        1,
        Component.literal("Sort Button"),
        sorts = listOf("A-Z", "Z-A", "# ↓", "# ↑", "% ↓", "% ↑"),
        currentIndex = when(ConfigManager.data.config.compendiumSort) {
            "A-Z" -> 0
            "Z-A" -> 1
            "# ↓" -> 2
            "# ↑" -> 3
            "% ↓" -> 4
            "% ↑" -> 5
            else -> 0
        }
    )

    private val filterObtainedButton = CycleButton(
        1,
        1,
        1,
        1,
        Component.literal("Filter Button"),
        sorts = listOf("Show All",
            "Obtained Dyes",
            "Unobtained Dyes"),
        currentIndex = when(ConfigManager.data.config.compendiumObtainedFilter) {
            "Show All" -> 0
            "Obtained Dyes" -> 1
            "Unobtained Dyes" -> 2
            else -> 0
        }
    )

    private val filterSecondaryButton = CycleButton(
        1,
        1,
        1,
        1,
        Component.literal("Filter Button"),
        sorts = listOf("Show All",
            "Hide Raffle Dyes",
            "Hide Shop Dyes",
            "Hide Shop and Raffle"),
        currentIndex = when(ConfigManager.data.config.compendiumSecondaryFilter) {
            "Show All" -> 0
            "Hide Raffle Dyes" -> 1
            "Hide Shop Dyes" -> 2
            "Hide Shop and Raffle" -> 3
            else -> 0
        }
    )

    private val progressButton = CycleButton(
        1,
        1,
        1,
        1,
        Component.literal("Progress Button"),
        sorts = listOf("Total Progress", "Progress since Last Drop", "Chance since last drop", "Chance to get at least X dyes"),
        currentIndex = when(ConfigManager.data.config.progressType) {
            ProgressType.TOTAL -> 0
            ProgressType.SINCE_LAST -> 1
            ProgressType.CHANCE_SINCE_LAST -> 2
            ProgressType.AT_LEAST_X_DYES -> 3
        }
    )

    private val meterButton = CheckboxButton(
        1,
        1,
        1,
        1,
        Component.literal("Use Meter"),
        default = ConfigManager.data.config.meterProgressBar,
        hoverMessage = listOf(Component.literal("Replaces progress bar with rng meter progress").visualOrderText)
    )

    private val configButton = ActionButton(
        1,
        1,
        1,
        1,
        Component.literal("Config"),
        onClick = { mc.openScreen(ResourcefulConfigScreen.getFactory("dyeaddons").apply(null)) }
    )

    private val rngRatingButton = ActionButton(
        1,
        1,
        1,
        1,
        rngRatingButtonText(),
        onClick = { ConfigManager.data.config.rngRatingType = if (ConfigManager.data.config.rngRatingType == "unweighted") "weighted" else "unweighted"
            message = rngRatingButtonText()
            hoverMessage = rngRatingButtonHoverText() },
        hasBackground = false,
        hoverMessage = rngRatingButtonHoverText(),
        textScale = 2f,
        )

    override fun init() {
        super.init()
        for (panel in filteredPanels) {
            addWidget(panel)
        }
        addRenderableWidget(sortButton)
        addRenderableWidget(filterObtainedButton)
        addRenderableWidget(filterSecondaryButton)
        addRenderableWidget(progressButton)
        addRenderableWidget(meterButton)
        addRenderableWidget(configButton)
        addRenderableWidget(rngRatingButton)
    }

    private var maxScrollOffset = (dyes.size + numCols - 1) / numCols - numRows

    override fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {

        val basePanelWidth = 160
        val basePanelHeight = 65

        numCols = ((width * 0.8) / basePanelWidth).toInt().coerceAtLeast(1)
        numRows = ((height * 0.8) / basePanelHeight).toInt().coerceAtLeast(1)

        // Sort Dyes
        sort = sortButton.value
        dyePanels = when (sort) {
            "A-Z" -> dyePanels.sortedBy { it.dye }
            "Z-A" -> dyePanels.sortedByDescending { it.dye }
            "# ↓" -> dyePanels.sortedBy { it.dye }.sortedByDescending { it.dyesDropped }
            "# ↑" -> dyePanels.sortedBy { it.dye }.sortedBy { it.dyesDropped }
            "% ↓" -> dyePanels.sortedBy { it.dye }.sortedByDescending { it.progress }
            "% ↑" -> dyePanels.sortedBy { it.dye }.sortedBy { it.progress }
            else -> dyePanels
        }

        ConfigManager.data.config.compendiumSort = sort

        // Filter Dyes
        filterObtained = filterObtainedButton.value
        filteredPanels = when (filterObtained) {
            "Show All" -> dyePanels
            "Obtained Dyes" -> dyePanels.filter { it.dyesDropped > 0 }
            "Unobtained Dyes" -> dyePanels.filter { it.dyesDropped == 0 }
            else -> dyePanels
        }

        ConfigManager.data.config.compendiumObtainedFilter = filterObtained

        filterSecondary = filterSecondaryButton.value
        filteredPanels = when (filterSecondary) {
            "Show All" -> filteredPanels
            "Hide Raffle Dyes" -> filteredPanels.filter { it.dye !in listOf(Dye.PURE_BLUE, Dye.PURE_YELLOW) }
            "Hide Shop Dyes" -> filteredPanels.filter { it.dye !in listOf(Dye.BINGO_BLUE, Dye.CHOCOLATE, Dye.PURE_BLACK, Dye.PURE_WHITE) }
            "Hide Shop and Raffle" -> filteredPanels.filter { it.dye !in listOf(Dye.BINGO_BLUE, Dye.CHOCOLATE, Dye.PURE_BLACK, Dye.PURE_WHITE, Dye.PURE_BLUE, Dye.PURE_YELLOW) }
            else -> filteredPanels
        }

        ConfigManager.data.config.compendiumSecondaryFilter = filterSecondary

        maxScrollOffset = (filteredPanels.size + numCols - 1) / numCols - numRows
        val maxScroll = max(0, maxScrollOffset)
        scrollOffset = scrollOffset.coerceIn(0, maxScroll)

        // Set progress type
        ConfigManager.data.config.progressType = when (progressButton.value) {
            "Total Progress" -> ProgressType.TOTAL
            "Progress since Last Drop" -> ProgressType.SINCE_LAST
            "Chance since last drop" -> ProgressType.CHANCE_SINCE_LAST
            "Chance to get at least X dyes" -> ProgressType.AT_LEAST_X_DYES
            else -> ProgressType.TOTAL
        }

        ConfigManager.data.config.meterProgressBar = meterButton.selected

        val textRenderer = mc.font

        val panelX = (width * 0.1).toInt()
        val panelY = (height * 0.1).toInt()
        val panelWidth = (width * 0.8).toInt()
        val panelHeight = (height * 0.8).toInt()

        // Draw background
        context.fill(
            0,
            0,
            width,
            height,
            Color(0, 0, 0, 125).rgb
        )

        // Version in bottom right
        val versionText = "v" + DyeAddons.rawVersion
        context.text(
            textRenderer,
            versionText,
            width - textRenderer.width(versionText) - 5,
            height - textRenderer.lineHeight - 5,
            Color(255, 255, 255, 155).rgb
        )

        // Draw Title
        val ign = mc.player?.name?.string
        val profileName = if (!SkyblockUtils.profileName.isEmpty()) {
            SkyblockUtils.profileName
        } else {
           ProfileStorage.lastPlayedProfileName()
        }
        val gamemodeIcon = ProfileStorage.lastPlayedProfile()?.gamemode?.icon ?: ""
        context.withScale(
            width / 2,
            panelY,
            2.0f
        ) {
            context.centeredText(
                textRenderer,
                if (profileName != null) "Dyes on $ign - $profileName $gamemodeIcon" else "",
                0,
                -textRenderer.lineHeight,
            Color(255, 255, 255, 255).rgb
            )
        }

        // Draw Panel
        context.fill(
            panelX,
            panelY,
            panelX + panelWidth + 4,
            panelY + panelHeight,
            Color(25, 25, 25, 200).rgb
        )

        for ((index, panel) in filteredPanels.withIndex()) {
            panel.setSize(
                panelWidth / numCols,
                panelHeight / numRows
            )
            panel.setPosition(
                panelX + panelWidth * (index % numCols) / numCols,
                panelY + panelHeight * (index / numCols - scrollOffset) / numRows
            )
        }
        for (panel in dyePanels.filter { it !in filteredPanels}) {
            panel.setSize(0, 0)
        }

        context.enableScissor(
            panelX,
            panelY,
            panelX + panelWidth,
            panelY + panelHeight,
        )
        filteredPanels.forEach { panel ->
            panel.renderElement(context, mouseX, mouseY, delta)
        }
        context.disableScissor()

        // Draw scroll bar
        if (maxScrollOffset > 0) {
            context.fill(
                panelX + panelWidth,
                panelY + (panelHeight * (scrollOffset / (maxScrollOffset + numRows).toFloat())).toInt(),
                panelX + panelWidth + 4,
                panelY + panelHeight - (panelHeight * ((maxScrollOffset - scrollOffset)  / (maxScrollOffset + numRows).toFloat())).toInt(),
                Color(155, 155, 155, 200).rgb,
            )
        }

        // Sort Button
        sortButton.width = 50
        sortButton.height = 25
        sortButton.x = panelX + panelWidth + 4 - sortButton.width
        sortButton.y = panelY + panelHeight

        // Filter Buttons
        filterObtainedButton.width = textRenderer.width(filterObtainedButton.sortText) + 15
        filterObtainedButton.height = 25
        filterObtainedButton.x = panelX
        filterObtainedButton.y = panelY + panelHeight

        filterSecondaryButton.width = textRenderer.width(filterSecondaryButton.sortText) + 15
        filterSecondaryButton.height = 25
        filterSecondaryButton.x = filterObtainedButton.x + filterObtainedButton.width
        filterSecondaryButton.y = panelY + panelHeight

        // Progress Button
        progressButton.width = textRenderer.width(progressButton.sortText) + 15
        progressButton.height = 25
        progressButton.x = sortButton.x - progressButton.width
        progressButton.y = panelY + panelHeight

        // Meter Button
        meterButton.width = textRenderer.width(meterButton.message) + 30
        meterButton.height = 25
        meterButton.x = progressButton.x - meterButton.width
        meterButton.y = panelY + panelHeight

        // Config Button
        configButton.width = 50
        configButton.height = 25
        configButton.x = width - 50
        configButton.y = 0

        // Rng Rating
        rngRatingButton.width = (textRenderer.width(rngRatingButton.message) * rngRatingButton.textScale).toInt()
        rngRatingButton.height = 25
        rngRatingButton.x = panelX + panelWidth / 2 - rngRatingButton.width / 2
        rngRatingButton.y = panelY + panelHeight

        super.extractRenderState(context, mouseX, mouseY, delta)
    }

    override fun mouseScrolled(x: Double, y: Double, scrollX: Double, scrollY: Double): Boolean {

        val maxScroll = max(0, maxScrollOffset)

        scrollOffset -= sign(scrollY).toInt()

        scrollOffset = scrollOffset.coerceIn(0, maxScroll)

        return super.mouseScrolled(x, y, scrollX, scrollY)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (event.x in (width * 0.1)..(width * 0.9) && event.y in (height * 0.1)..(height * 0.9)) {
            filteredPanels.forEach { panel ->
                if (panel.isHovered) {
                    panel.onClick(event, doubleClick)
                }
            }
            return super.mouseClicked(event, doubleClick)
        }
        this.children().forEach { child ->
            when (child) {
                is CycleButton -> {
                    if (child.isHovered) {
                        child.onClick(event, doubleClick)
                    }
                }
                is ActionButton -> {
                    if (child.isHovered) {
                        child.onClick(event, doubleClick)
                    }
                }
                is CheckboxButton -> {
                    if (child.isHovered) {
                        child.onClick(event, doubleClick)
                    }
                }
            }
        }
        return false
    }

    override fun isPauseScreen(): Boolean {
        return false
    }

    override fun onClose() {
        minecraft.openScreen(parent)
    }

    private fun rngRatingButtonText(): Component {
        val ratingType = ConfigManager.data.config.rngRatingType
        val rngRating = if (ratingType == "unweighted") RngRating.getUnweightedRating() else RngRating.getWeightedRating()

        return Component.literal("${when (rngRating) {
                    in Double.NEGATIVE_INFINITY..<-100.0 -> RED
                    in -100.0..100.0 -> YELLOW
                    else -> "$GREEN" 
                }}" +
                "${if (rngRating > 0.0) "+" else ""}${"%.1f".format(rngRating)}")
    }

    private fun rngRatingButtonHoverText(): List<FormattedCharSequence> {
        val ratingType = ConfigManager.data.config.rngRatingType
        val luckiest = RngRating.luckiestDye(ratingType != "unweighted") ?: return emptyList()
        val unluckiest = RngRating.unluckiestDye(ratingType != "unweighted") ?: return emptyList()

        val luckiestNumber = "${when (luckiest.second) {
            in Double.NEGATIVE_INFINITY..<-10.0 -> RED
            in -10.0..10.0 -> YELLOW
            else -> "$GREEN"
        }}" + "${if (luckiest.second > 0.0) "+" else ""}${"%.1f".format(luckiest.second)}"
        val unluckiestNumber = "${when (unluckiest.second) {
            in Double.NEGATIVE_INFINITY..<-10.0 -> RED
            in -10.0..10.0 -> YELLOW
            else -> "$GREEN"
        }}" + "${if (unluckiest.second > 0.0) "+" else ""}${"%.1f".format(unluckiest.second)}"

        return listOf(Component.literal("This is your Rng Rating (${if (ratingType == "unweighted") "Unweighted" else "Weighted"})").visualOrderText)
            .plus(when (ratingType) {
            "unweighted" -> listOf(Component.literal("Each dye you get adds +100. Every 1% progress is -1").visualOrderText,
                Component.literal("Luckiest dye: ${luckiest.first.colorCode}${luckiest.first} $luckiestNumber").visualOrderText,
                Component.literal("Unluckiest dye: ${unluckiest.first.colorCode}${unluckiest.first} $unluckiestNumber").visualOrderText,
                Component.literal("").visualOrderText,
                Component.literal("${YELLOW}Click to show weighted Rng Rating!").visualOrderText)
            else -> listOf(Component.literal("Each dye you get adds +100. Every 1% progress is -1").visualOrderText,
                Component.literal("Dyes are weighted by their difficulty and averaged to 100").visualOrderText,
                Component.literal("Luckiest dye: ${luckiest.first.colorCode}${luckiest.first} $luckiestNumber").visualOrderText,
                Component.literal("Unluckiest dye: ${unluckiest.first.colorCode}${unluckiest.first} $unluckiestNumber").visualOrderText,
                Component.literal("").visualOrderText,
                Component.literal("${YELLOW}Click to show unweighted Rng Rating!").visualOrderText)
        })
    }
}