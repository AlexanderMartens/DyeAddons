package anlg.dyeaddons.features.dye

import anlg.dyeaddons.config.Gamemode
import anlg.dyeaddons.config.ProfileStorage
import anlg.dyeaddons.data.Dye

object RngRating {

    // Weights calculated using various factors related to the difficulty of the dye. Information can be found in this sheet:
    //https://docs.google.com/spreadsheets/d/1VZWnF7uaprWGSuLFrmj5kHGRhZSDln_67JGZqVDwpT0
    private val normalWeights = mapOf(
        Dye.AQUAMARINE to 48.6,
        Dye.ARCHFIEND to 3.4,
        Dye.BONE to 17.2,
        Dye.BRASS to 77.3,
        Dye.BRICK_RED to 133.6,
        Dye.BYZANTIUM to 715.3,
        Dye.CARMINE to 60.0,
        Dye.CELADON to 31.4,
        Dye.CELESTE to 143.5,
        Dye.CYCLAMEN to 32.8,
        Dye.DARK_PURPLE to 46.8,
        Dye.DUNG to 70.3,
        Dye.EMERALD to 92.0,
        Dye.FLAME to 715.3,
        Dye.FOSSIL to 24.6,
        Dye.FROSTBITTEN to 22.1,
        Dye.HOLLY to 0.5,
        Dye.ICEBERG to 79.7,
        Dye.JADE to 112.8,
        Dye.LIVID to 75.1,
        Dye.MANGO to 193.6,
        Dye.MATCHA to 49.1,
        Dye.MIDNIGHT to 77.4,
        Dye.MOCHA to 44.5,
        Dye.MYTHOLOGICAL to 288.3,
        Dye.NADESHIKO to 6.0,
        Dye.NECRON to 93.1,
        Dye.NYANZA to 352.6,
        Dye.PEARLESCENT to 77.8,
        Dye.PELT to 30.6,
        Dye.PERIWINKLE to 192.3,
        Dye.SANGRIA to 285.8,
        Dye.SECRET to 553.4,
        Dye.TENTACLE to 197.9,
        Dye.TREASURE to 191.0,
        Dye.WILD_STRAWBERRY to 137.7,
    )

    private val ironmanWeights = mapOf(
        Dye.AQUAMARINE to 48.6,
        Dye.ARCHFIEND to 42.1,
        Dye.BONE to 17.2,
        Dye.BRASS to 77.9,
        Dye.BRICK_RED to 143.3,
        Dye.BYZANTIUM to 735.7,
        Dye.CARMINE to 60.0,
        Dye.CELADON to 31.4,
        Dye.CELESTE to 153.3,
        Dye.CYCLAMEN to 32.8,
        Dye.DARK_PURPLE to 46.8,
        Dye.DUNG to 87.4,
        Dye.EMERALD to 92.0,
        Dye.FLAME to 787.9,
        Dye.FOSSIL to 87.0,
        Dye.FROSTBITTEN to 122.7,
        Dye.HOLLY to 14.9,
        Dye.ICEBERG to 79.7,
        Dye.JADE to 132.1,
        Dye.LIVID to 116.3,
        Dye.MANGO to 193.6,
        Dye.MATCHA to 56.9,
        Dye.MIDNIGHT to 111.6,
        Dye.MOCHA to 45.7,
        Dye.MYTHOLOGICAL to 288.3,
        Dye.NADESHIKO to 43.0,
        Dye.NECRON to 112.7,
        Dye.NYANZA to 352.6,
        Dye.PEARLESCENT to 82.0,
        Dye.PELT to 29.2,
        Dye.PERIWINKLE to 192.3,
        Dye.SANGRIA to 285.8,
        Dye.SECRET to 553.4,
        Dye.TENTACLE to 395.8,
        Dye.TREASURE to 191.0,
        Dye.WILD_STRAWBERRY to 137.7,
    )

    /**
     * Gets unweighted Rng Rating for the current profile. Returns 0 if no profile found.
     */
    fun getUnweightedRating(): Double {
        val profile = ProfileStorage.lastPlayedProfile() ?: return 0.0
        return profile.dyeData.entries.filter { it.key in normalWeights.keys }
            .sumOf { it.value.dropped - it.value.progress } * 100.0
    }

    /**
     * Gets weighted Rng Rating for the current profile. Weights are averaged to be 100.
     * Uses normal profile weights if bingo or stranded.
     */
    fun getWeightedRating(): Double {
        val profile = ProfileStorage.lastPlayedProfile() ?: return 0.0
        val gamemode = profile.gamemode ?: Gamemode.NORMAL

        val weights = if (gamemode == Gamemode.IRONMAN) ironmanWeights else normalWeights
        val weightsMultiplier = weights.size / weights.values.sum() * 100.0

        return profile.dyeData.entries.filter { it.key in weights.keys }
            .sumOf { (it.value.dropped - it.value.progress) * (weights[it.key] ?: 0.0) } * weightsMultiplier
    }

    /**
     * Gets luckiest dye and how much rating it has. The dye that gives the most points to rng rating.
     * @param weighted If the dye should be weighted
     */
    fun luckiestDye(weighted: Boolean): Pair<Dye, Double>? {
        val profile = ProfileStorage.lastPlayedProfile() ?: return null
        val gamemode = profile.gamemode ?: Gamemode.NORMAL

        return if (weighted) {
            val weights = if (gamemode == Gamemode.IRONMAN) ironmanWeights else normalWeights
            val weightsMultiplier = weights.size / weights.values.sum() * 100.0

            val dye = profile.dyeData.entries.filter { it.key in weights.keys }
                .maxBy { (it.value.dropped - it.value.progress) * (weights[it.key] ?: 0.0) }

            Pair(dye.key, (dye.value.dropped - dye.value.progress) * (weights[dye.key] ?: 0.0) * weightsMultiplier)
        } else {
            val dye = profile.dyeData.entries.filter { it.key in normalWeights.keys }
                .maxBy { (it.value.dropped - it.value.progress) }

            Pair(dye.key, (dye.value.dropped - dye.value.progress) * 100.0)
        }
    }

    /**
     * Gets unluckiest dye and how much rating it has. The dye that gives the least points to rng rating.
     * @param weighted If the dye should be weighted
     */
    fun unluckiestDye(weighted: Boolean): Pair<Dye, Double>? {
        val profile = ProfileStorage.lastPlayedProfile() ?: return null
        val gamemode = profile.gamemode ?: Gamemode.NORMAL

        return if (weighted) {
            val weights = if (gamemode == Gamemode.IRONMAN) ironmanWeights else normalWeights
            val weightsMultiplier = weights.size / weights.values.sum() * 100.0

            val dye = profile.dyeData.entries.filter { it.key in weights.keys }
                .minBy { (it.value.dropped - it.value.progress) * (weights[it.key] ?: 0.0) }

            Pair(dye.key, (dye.value.dropped - dye.value.progress) * (weights[dye.key] ?: 0.0) * weightsMultiplier)
        } else {
            val dye = profile.dyeData.entries.filter { it.key in normalWeights.keys }
                .minBy { (it.value.dropped - it.value.progress) }

            Pair(dye.key, (dye.value.dropped - dye.value.progress) * 100.0)
        }
    }

}