package com.example.engine

import com.example.model.BoardState
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import kotlin.random.Random

/**
 * Deterministic / MC-capable cascade simulator featuring:
 * - BFS Queue special chain propagation with visited guard (zero infinite loops)
 * - 2-special swap combinations (including Lightning x2 doubling)
 * - Normal & Anti-Gravity refill
 * - Official Daily Mode & Modifier physics (Arcade Man, Drillin' Down, Laser Matches,
 *   The Floor Is Lava, Color Crush, Color Crystals, Special O Rama, Merge 2, Extra Moves X,
 *   Jungle Jam Leaf, Plunder Pirates Chest, Vegas Views 3x, Lights Up, Frozen Feud)
 * - Explicit Unknown refills in deterministic mode OR CRN Random refills in MC mode
 * - Range-based booster charge accounting (lower = direct blue, upper = all cleared blue)
 * - Score Rally checkpoint capping + carryover metrics
 */
data class SimulationResult(
    val finalBoard: BoardState,
    val directPoints: Int,
    val cappedCheckpointPoints: Int,
    val destroyedCount: Int,
    val cascadeWaves: Int,
    val createdSpecials: List<SpecialType>,
    val triggeredSpecials: List<SpecialType>,
    val specialChainCount: Int,
    val extraMoveCount: Int,
    val chargeBlueLower: Int,
    val chargeBlueUpper: Int,
    val opponentRedCharge: Int,
    val mushroomsTriggered: Int,
    val clearedCoords: Set<CellCoord>,
    val cascadeEstimated: Boolean,
    val isSpecialComboSwap: Boolean,
    val lavaTriggeredCols: Set<Int> = emptySet(),
    val chestChargeBonus: Int = 0,
    val thawedFrozenCount: Int = 0,
    val touchedHorizontalOnly: Boolean = false,
    val touchedVerticalOnly: Boolean = false,
    val clearedPurpleCount: Int = 0,
    val lightsUpHit: Boolean = false,
    val clearedLeafCount: Int = 0,
    val guaranteedCascadeWaves: Int = 0,
    val clearedRedCount: Int = 0,
    val clearedGreenCount: Int = 0,
    val clearedYellowCount: Int = 0,
    val includesBonusColorEnergy: Boolean = false,
    val clearedBlockersCount: Int = 0,
    val bombsOnRefillSpawned: Int = 0,
    val colorSpawnSpecialsCreated: Int = 0
)

object CascadeSimulator {
    const val MAX_CASCADE_DEPTH = 8

    /**
     * Simulates a single swap from [board].
     * If [refillRng] is null, refilled cells are marked [CellContent.Unknown] (honest deterministic path).
     * If [refillRng] is provided (Common Random Numbers in Monte Carlo), refilled cells and Lightning
     * strikes are sampled from [refillWeights] / uniform active palette.
     */
    fun simulateSwap(
        board: BoardState,
        pair: SwapPair,
        mode: GameMode,
        params: EventParameters,
        maxCascadeDepth: Int = MAX_CASCADE_DEPTH,
        refillRng: Random? = null,
        refillWeights: Map<PieceColor, Double>? = null,
        crnRefillProvider: ((wave: Int, col: Int, slotFromEdge: Int, palette: List<PieceColor>, weights: Map<PieceColor, Double>?) -> PieceColor)? = null,
        strategyProfile: StrategyProfile? = null,
        deadlineNanos: Long = Long.MAX_VALUE,
        thawRemovesPiece: Boolean = false
    ): SimulationResult {
        val strategy = strategyProfile ?: StrategyProfileResolver.resolve(mode, params)
        val originalA = board.cellAt(pair.a)
        val originalB = board.cellAt(pair.b)
        val isCombo = (originalA is CellContent.SpecialPiece && originalA.type.isCombinableSpecial) &&
            (originalB is CellContent.SpecialPiece && originalB.type.isCombinableSpecial)

        val swappedBoard = board.swapped(pair)
        val activeSpecialTrigger = if (isCombo) setOf(pair.a, pair.b) else emptySet()

        // Track cumulative metrics across cascade waves
        var curBoard = swappedBoard
        var totalPointsAcc = 0.0
        var totalDestroyed = 0
        var waves = 0
        var guaranteedWaves = 0
        var extraMoves = 0
        var chargeLower = 0
        var chargeUpper = 0
        var opponentRed = 0
        var mushrooms = 0
        var specialChains = 0
        var estimated = false
        val createdSpecials = mutableListOf<SpecialType>()
        val triggeredSpecials = mutableListOf<SpecialType>()
        val initialCleared = mutableSetOf<CellCoord>()
        val pendingAutoExplode = mutableSetOf<CellCoord>()

        val lavaHits = params.floorIsLavaHits.toMutableMap()
        val lavaTriggeredCols = mutableSetOf<Int>()
        var chestBonusTotal = 0
        var thawedCount = 0
        var blockerHits = 0
        var purpleCleared = 0
        var redCleared = 0
        var greenCleared = 0
        var yellowCleared = 0
        var includesBonusColorEnergy = false
        var leafCleared = 0
        var lightsUpHit = false
        var firstWaveHasH = false
        var firstWaveHasV = false
        var bombsOnRefillCount = 0
        var colorSpawnSpecialsCount = 0

        val preferredSpawns = setOf(pair.a, pair.b)
        val bombRadius = if (PermanentMutation.BOMBS_BIGGER_BLAST in params.activeMutations) 2 else 1
        val bombsOnRefillActive = PermanentMutation.BOMBS_ON_REFILL in params.activeMutations
        val colorSpawnSpecialActive = PermanentMutation.COLOR_SPAWN_SPECIAL in params.activeMutations
        val autoExplodeNewSpecials = strategy.autoExplodeSpecials
        val colorCrystalsActive = ModifierId.COLOR_CRYSTALS in strategy.effectiveModifiers ||
            strategy.effectiveModeId == "color_crystals"
        val hasDeterministicMode = refillRng == null && crnRefillProvider == null

        val cascadeLimit = maxCascadeDepth.coerceIn(1, MAX_CASCADE_DEPTH)
        var firstWave = true
        while (waves < cascadeLimit && System.nanoTime() < deadlineNanos) {
            val matches = MatchDetector.detect(
                board = curBoard,
                squareMatchEnabled = strategy.squareMatchEnabled,
                preferredSpawnCells = if (firstWave) preferredSpawns else emptySet(),
                extraMoveMinMatch = strategy.extraMoveMinMatch,
                merge2Enabled = strategy.merge2Enabled
            )
            val comboActive = firstWave && isCombo
            val hasAutoExplode = pendingAutoExplode.isNotEmpty()
            if (matches.isEmpty() && !comboActive && !hasAutoExplode) break
            val waveStartsFullyKnown = hasDeterministicMode && curBoard.unknownCount() == 0 && !estimated

            waves++
            if (waveStartsFullyKnown) guaranteedWaves++
            val waveSeedToClear = mutableSetOf<CellCoord>()
            val spawns = mutableMapOf<CellCoord, CellContent.SpecialPiece>()

            if (hasAutoExplode) {
                waveSeedToClear.addAll(pendingAutoExplode)
                pendingAutoExplode.clear()
            }

            var directBlueThisWave = 0
            var directRedThisWave = 0
            var waveGrantsExtraMove = false
            val waveLavaCols = mutableSetOf<Int>()
            val pendingBlockerHits = mutableSetOf<CellCoord>()
            val thawedThisWave = mutableSetOf<CellCoord>()
            for (group in matches) {
                waveSeedToClear.addAll(group.cells)
                if (group.grantsExtraMove) waveGrantsExtraMove = true
                if (firstWave) {
                    if (group.isHorizontalRun) firstWaveHasH = true
                    if (group.isVerticalRun) firstWaveHasV = true
                }

                val isStandardFiller = group.color in strategy.effectiveFillerColors ||
                    (strategy.sharedEnergyRed && group.color == PieceColor.RED)
                val isBonusEnergy = !isStandardFiller &&
                    PermanentMutation.COLOR_BONUS_ENERGY in params.activeMutations
                if (isBonusEnergy) includesBonusColorEnergy = true
                if ((isStandardFiller || isBonusEnergy) && firstWave) directBlueThisWave += group.cells.size
                if (strategy.redAlertActive && group.color == PieceColor.RED && firstWave) {
                    directRedThisWave += group.cells.size
                }

                val spawnType = group.spawnSpecial
                if (spawnType != null) {
                    val finalType = if (strategy.lightningStrike) SpecialType.LIGHTNING else spawnType
                    spawns[group.spawnCoord] = CellContent.SpecialPiece(
                        type = finalType,
                        baseColor = group.color
                    )
                    createdSpecials += finalType
                } else if (strategy.specialORama) {
                    val fallbackType = if (strategy.lightningStrike) {
                        SpecialType.LIGHTNING
                    } else if (group.isVerticalRun && !group.isHorizontalRun) {
                        SpecialType.ARROW_V
                    } else {
                        SpecialType.ARROW_H
                    }
                    spawns[group.spawnCoord] = CellContent.SpecialPiece(
                        type = fallbackType,
                        baseColor = group.color
                    )
                    createdSpecials += fallbackType
                } else if (colorSpawnSpecialActive && firstWave) {
                    val targetColorMatches = group.color in params.energizedColors ||
                        group.color == params.hotColor ||
                        group.color == PieceColor.YELLOW ||
                        group.color == PieceColor.PURPLE
                    if (targetColorMatches) {
                        val mutType = if (strategy.lightningStrike) {
                            SpecialType.LIGHTNING
                        } else if (group.isVerticalRun && !group.isHorizontalRun) {
                            SpecialType.ARROW_V
                        } else {
                            SpecialType.ARROW_H
                        }
                        spawns[group.spawnCoord] = CellContent.SpecialPiece(
                            type = mutType,
                            baseColor = group.color
                        )
                        createdSpecials += mutType
                        colorSpawnSpecialsCount++
                    }
                }

                // Arcade Man OR Permanent mutation line blasts on match orientation
                if ((strategy.arcadeLineBlast || PermanentMutation.HORIZONTAL_ROW_BLAST in params.activeMutations) && group.isHorizontalRun) {
                    val row = group.spawnCoord.row
                    for (c in 0 until curBoard.cols) waveSeedToClear.add(CellCoord(row, c))
                }
                if ((strategy.arcadeLineBlast || PermanentMutation.VERTICAL_COL_BLAST in params.activeMutations) && group.isVerticalRun) {
                    val col = group.spawnCoord.col
                    for (r in 0 until curBoard.rows) waveSeedToClear.add(CellCoord(r, col))
                }

                // Drillin' Down: match clears everything in fall direction in the same column
                if (strategy.drillDownBlast) {
                    for (cellCoord in group.cells) {
                        if (strategy.antiGravity) {
                            for (rr in 0 until cellCoord.row) {
                                waveSeedToClear.add(CellCoord(rr, cellCoord.col))
                            }
                        } else {
                            for (rr in (cellCoord.row + 1) until curBoard.rows) {
                                waveSeedToClear.add(CellCoord(rr, cellCoord.col))
                            }
                        }
                    }
                }

                // Laser Matches: blast outwards in match direction up to next same-color tile
                if (strategy.laserMatchBlast) {
                    if (group.isHorizontalRun) {
                        val rowsTouched = group.cells.groupBy { it.row }
                        for ((r, rowCells) in rowsTouched) {
                            if (rowCells.size >= 2) {
                                val minC = rowCells.minOf { it.col }
                                val maxC = rowCells.maxOf { it.col }
                                for (c in (minC - 1) downTo 0) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                                for (c in (maxC + 1) until curBoard.cols) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                            }
                        }
                    }
                    if (group.isVerticalRun) {
                        val colsTouched = group.cells.groupBy { it.col }
                        for ((c, colCells) in colsTouched) {
                            if (colCells.size >= 2) {
                                val minR = colCells.minOf { it.row }
                                val maxR = colCells.maxOf { it.row }
                                for (r in (minR - 1) downTo 0) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                                for (r in (maxR + 1) until curBoard.rows) {
                                    val tc = CellCoord(r, c)
                                    waveSeedToClear.add(tc)
                                    if (curBoard.colorOf(tc) == group.color) break
                                }
                            }
                        }
                    }
                }

                // Color Crush: non-energy match blasts all pieces of the same color on board
                val isCrushFillerColor = group.color in strategy.effectiveFillerColors ||
                    (strategy.sharedEnergyRed && group.color == PieceColor.RED)
                if (strategy.colorCrushNonEnergy && !isCrushFillerColor) {
                    for (r in 0 until curBoard.rows) {
                        for (c in 0 until curBoard.cols) {
                            val tc = CellCoord(r, c)
                            if (curBoard.colorOf(tc) == group.color) {
                                waveSeedToClear.add(tc)
                            }
                        }
                    }
                }

                // The Floor Is Lava: 2nd hit on the same column explodes the entire column
                if (strategy.floorIsLavaEnabled) {
                    val touchedCols = group.cells.map { it.col }.toSet()
                    for (col in touchedCols) {
                        val prior = lavaHits[col] ?: if (params.activeTargetColumn == col) 1 else 0
                        if (prior >= 1) {
                            for (r in 0 until curBoard.rows) waveSeedToClear.add(CellCoord(r, col))
                            lavaHits[col] = 0
                            lavaTriggeredCols += col
                            waveLavaCols += col
                        } else {
                            lavaHits[col] = 1
                        }
                    }
                }

                // Thaw frozen neighbors or mark covered/counter blockers adjacent to a match
                val adjacentBlockerHitCoordsForWave = mutableSetOf<CellCoord>()
                for (cellCoord in group.cells) {
                    val r0 = cellCoord.row
                    val c0 = cellCoord.col
                    for (d in 0 until 4) {
                        val nr = r0 + D_ROW[d]
                        val nc = c0 + D_COL[d]
                        if (curBoard.inBounds(nr, nc)) {
                            val nbCoord = CellCoord(nr, nc)
                            val nb = curBoard.cellAt(nr, nc)
                            val blocker = when (nb) {
                                is CellContent.ColorPiece -> nb.blocker
                                is CellContent.SpecialPiece -> nb.blocker
                                else -> null
                            }
                            if (blocker != null) {
                                if (blocker.frozen) {
                                    if (thawRemovesPiece) {
                                        if (waveSeedToClear.add(nbCoord) && thawedThisWave.add(nbCoord)) {
                                            thawedCount++
                                        }
                                    } else {
                                        adjacentBlockerHitCoordsForWave += nbCoord
                                    }
                                }
                                if (blocker.covered || (blocker.counter != null && blocker.counter > 0)) {
                                    adjacentBlockerHitCoordsForWave += nbCoord
                                }
                            }
                        }
                    }
                }
                if (adjacentBlockerHitCoordsForWave.isNotEmpty()) {
                    // Defer to post-BFS blocker resolution via pendingBlockerHits
                    for (bc in adjacentBlockerHitCoordsForWave) {
                        pendingBlockerHits += bc
                    }
                }
            }
            // Match Masters grants at most 1 extra move per swap turn (no unrealistic stacking)
            if (extraMoves == 0 && waveGrantsExtraMove) extraMoves = 1

            if (comboActive) {
                waveSeedToClear.addAll(activeSpecialTrigger)
                val spA = originalA.type
                val spB = originalB.type
                triggeredSpecials.add(spA)
                triggeredSpecials.add(spB)
                val isDoubleLightning = spA == SpecialType.LIGHTNING && spB == SpecialType.LIGHTNING
                expandComboEffects(
                    board = curBoard,
                    pair = pair,
                    spA = spA,
                    spB = spB,
                    bombRadius = bombRadius,
                    isDoubleLightning = isDoubleLightning,
                    outToClear = waveSeedToClear,
                    rng = refillRng,
                    colorCrystalsActive = colorCrystalsActive
                )
                if (isDoubleLightning || spA == SpecialType.LIGHTNING || spB == SpecialType.LIGHTNING ||
                    spA == SpecialType.FIREWORK || spB == SpecialType.FIREWORK
                ) {
                    if (hasDeterministicMode) estimated = true
                }
            }

            // BFS Queue propagation for any specials caught in waveSeedToClear (anti-loop!)
            val allToClear = mutableSetOf<CellCoord>()
            val visitedSpecials = mutableSetOf<CellCoord>()
            if (comboActive) visitedSpecials.addAll(activeSpecialTrigger)
            val queue = ArrayDeque<CellCoord>()
            for (coord in waveSeedToClear) {
                if (allToClear.add(coord)) queue.add(coord)
            }

            val waveTriggeredSpecials = mutableListOf<SpecialType>()
            if (comboActive) {
                waveTriggeredSpecials.add(originalA.type)
                waveTriggeredSpecials.add(originalB.type)
            }
            while (queue.isNotEmpty()) {
                val coord = queue.removeFirst()
                val cell = curBoard.cellAt(coord)
                if (cell is CellContent.SpecialPiece && !cell.blocker.isImmovable && coord !in visitedSpecials) {
                    visitedSpecials.add(coord)
                    triggeredSpecials += cell.type
                    waveTriggeredSpecials += cell.type
                    specialChains++
                    if (cell.type == SpecialType.MUSHROOM) mushrooms++
                    val expanded = expandSingleSpecial(
                        board = curBoard,
                        coord = coord,
                        type = cell.type,
                        bombRadius = bombRadius,
                        rng = refillRng,
                        colorCrystalsActive = colorCrystalsActive
                    )
                    if (cell.type == SpecialType.LIGHTNING && hasDeterministicMode) {
                        estimated = true
                    }
                    for (target in expanded) {
                        if (allToClear.add(target)) queue.add(target)
                    }
                }
            }

            // Resolve frozen (thaw-only default), covered, locked, & counter blockers hit by blasts or matches
            val mushroomMult = params.activeMushroomMultiplier.coerceAtLeast(1f)
            val preservedBlockerUpdates = mutableMapOf<CellCoord, CellContent>()
            var blockerBonusPoints = 0.0
            val blockerCandidates = (allToClear + pendingBlockerHits).toList()
            for (coord in blockerCandidates) {
                val cell = curBoard.cellAt(coord)
                val blocker = when (cell) {
                    is CellContent.ColorPiece -> cell.blocker
                    is CellContent.SpecialPiece -> cell.blocker
                    else -> null
                } ?: continue
                if (blocker.isNone) continue
                val inDirectOrBlastClear = coord in allToClear
                val colMult = params.columnMultipliers[coord.col] ?: 1f

                var nextFrozen = blocker.frozen
                var nextCovered = blocker.covered
                var nextLocked = blocker.locked
                var nextCounter = blocker.counter
                var preserveTile = false

                if (nextFrozen) {
                    nextFrozen = false
                    if (thawedThisWave.add(coord)) thawedCount++
                    if (!thawRemovesPiece) {
                        preserveTile = true
                        blockerBonusPoints += 2.0 * colMult * mushroomMult
                    }
                }
                if (nextCovered) {
                    nextCovered = false
                    preserveTile = true
                    blockerHits++
                    blockerBonusPoints += 2.0 * colMult * mushroomMult
                }
                if (nextLocked && inDirectOrBlastClear) {
                    nextLocked = false
                    preserveTile = true
                    blockerHits++
                    blockerBonusPoints += 2.0 * colMult * mushroomMult
                }
                val curCnt = nextCounter
                if (curCnt != null && curCnt > 0) {
                    val decremented = (curCnt - 1).takeIf { it > 0 }
                    nextCounter = decremented
                    blockerHits++
                    if (decremented != null) {
                        preserveTile = true
                        blockerBonusPoints += 2.0 * colMult * mushroomMult
                    } else {
                        if (!inDirectOrBlastClear) preserveTile = true
                        blockerBonusPoints += 3.0 * colMult * mushroomMult
                    }
                }

                if (preserveTile) {
                    allToClear.remove(coord)
                    spawns.remove(coord)
                    val nextBlocker = blocker.copy(
                        frozen = nextFrozen,
                        covered = nextCovered,
                        locked = nextLocked,
                        counter = nextCounter
                    )
                    preservedBlockerUpdates[coord] = when (cell) {
                        is CellContent.ColorPiece -> cell.copy(blocker = nextBlocker)
                        is CellContent.SpecialPiece -> cell.copy(blocker = nextBlocker)
                        else -> cell
                    }
                }
            }

            if (firstWave) {
                initialCleared.addAll(allToClear)
            }

            // Compute wave points & charge upper bound
            var waveBlue = 0
            var waveGuaranteedBlue = 0
            var waveRed = 0
            var wavePoints = blockerBonusPoints
            var nonEmptyCleared = 0
            var scoredSum = 0.0
            var scoredCount = 0
            val mutationExtra = if (PermanentMutation.COLOR_EXTRA_VALUE in params.activeMutations) 2 else 0
            for (coord in allToClear) {
                val cell = curBoard.cellAt(coord)
                if (cell == CellContent.Empty || cell == CellContent.Unknown) continue
                nonEmptyCleared++
                val color = curBoard.colorOf(coord)
                val colMult = params.columnMultipliers[coord.col] ?: 1f
                val vegasMult = if (strategy.vegasViewsEnabled && coord in params.highlightedSpots) 3.0 else 1.0
                val lightsMult = if (strategy.lightsUpEnabled && params.activeTargetColumn == coord.col) {
                    lightsUpHit = true
                    1.5
                } else {
                    1.0
                }
                if (color != null) {
                    when (color) {
                        PieceColor.PURPLE -> purpleCleared++
                        PieceColor.RED -> redCleared++
                        PieceColor.GREEN -> greenCleared++
                        PieceColor.YELLOW -> yellowCleared++
                        else -> Unit
                    }
                    val baseVal = params.scoreValueFor(color) + mutationExtra
                    val pts = baseVal * colMult * mushroomMult * vegasMult * lightsMult
                    wavePoints += pts
                    scoredSum += pts
                    scoredCount++
                    val isStandardFiller = color in strategy.effectiveFillerColors ||
                        (strategy.sharedEnergyRed && color == PieceColor.RED)
                    val isBonusEnergy = !isStandardFiller &&
                        PermanentMutation.COLOR_BONUS_ENERGY in params.activeMutations
                    if (isBonusEnergy) includesBonusColorEnergy = true
                    if (isStandardFiller || isBonusEnergy) {
                        waveBlue++
                        waveGuaranteedBlue++
                    }
                    if (strategy.redAlertActive && color == PieceColor.RED) waveRed++
                } else if (cell is CellContent.SpecialPiece) {
                    val baseSpecialPts = when (cell.type) {
                        SpecialType.LEAF -> {
                            leafCleared++
                            (strategy.jungleJamLeafValue ?: 3).toDouble()
                        }
                        SpecialType.CHEST -> {
                            val chestPts = strategy.blunderOrChestChargeValue
                            if (chestPts != null) {
                                chestBonusTotal += chestPts
                                chargeLower += chestPts
                                waveBlue += chestPts
                            }
                            3.0
                        }
                        else -> 2.0
                    }
                    val pts = baseSpecialPts * colMult * mushroomMult * vegasMult * lightsMult
                    wavePoints += pts
                    scoredSum += pts
                    scoredCount++
                }
            }
            if (comboActive) wavePoints += 6.0 * mushroomMult
            if (waveLavaCols.isNotEmpty()) wavePoints += waveLavaCols.size * 6.0

            // On wave 1 with fully known deterministic board, guaranteed filler clears include special chains
            if (firstWave) {
                chargeLower += if (waveStartsFullyKnown) {
                    maxOf(waveGuaranteedBlue, directBlueThisWave)
                } else {
                    directBlueThisWave
                }
            }

            // Apply deterministic Lightning expected bonus on ANY wave where Lightning triggers (weighted by remaining board tiles)
            if (hasDeterministicMode) {
                val lightningCount = waveTriggeredSpecials.count { it == SpecialType.LIGHTNING }
                if (lightningCount > 0) {
                    val validBoardTiles = curBoard.cells.count { it !is CellContent.Empty && it !is CellContent.Unknown }
                    val otherSpecials = waveTriggeredSpecials.count { it != SpecialType.LIGHTNING }
                    val hasArrow = waveTriggeredSpecials.any { it == SpecialType.ARROW_H || it == SpecialType.ARROW_V }
                    val hasBomb = waveTriggeredSpecials.any { it == SpecialType.BOMB }
                    val hasCrosshair = waveTriggeredSpecials.any { it == SpecialType.CROSSHAIR || it == SpecialType.ZAPPER }
                    val hasFirework = waveTriggeredSpecials.any { it == SpecialType.FIREWORK }
                    val expectedTargets = when {
                        comboActive && lightningCount >= 2 -> minOf(26, validBoardTiles)
                        comboActive && hasCrosshair -> minOf(nonEmptyCleared + 20, validBoardTiles)
                        comboActive && hasArrow -> minOf(nonEmptyCleared + 18, validBoardTiles)
                        comboActive && hasFirework -> minOf(nonEmptyCleared + 28, validBoardTiles)
                        comboActive && hasBomb -> minOf(nonEmptyCleared + 16, validBoardTiles)
                        otherSpecials > 0 -> minOf(nonEmptyCleared + 10 * lightningCount, validBoardTiles)
                        else -> minOf(13 * lightningCount, validBoardTiles)
                    }
                    val estExtra = (expectedTargets - nonEmptyCleared).coerceAtLeast(0)
                    var remCount = 0
                    var remValSum = 0.0
                    var remFiller = 0
                    var remRed = 0
                    for (r in 0 until curBoard.rows) {
                        val colCount = curBoard.cols
                        for (c in 0 until colCount) {
                            val tc = CellCoord(r, c)
                            if (tc in allToClear) continue
                            val cell = curBoard.cellAt(r, c)
                            if (cell == CellContent.Empty || cell == CellContent.Unknown) continue
                            remCount++
                            val colMult = params.columnMultipliers[c] ?: 1f
                            val color = curBoard.colorOf(tc)
                            if (color != null) {
                                remValSum += (params.scoreValueFor(color) + mutationExtra) * colMult * mushroomMult
                                val isStd = color in strategy.effectiveFillerColors ||
                                    (strategy.sharedEnergyRed && color == PieceColor.RED)
                                val isBonus = !isStd && PermanentMutation.COLOR_BONUS_ENERGY in params.activeMutations
                                if (isStd || isBonus) remFiller++
                                if (color == PieceColor.RED) remRed++
                            } else {
                                remValSum += 2.0 * colMult * mushroomMult
                            }
                        }
                    }
                    val avgVal = when {
                        remCount > 0 -> remValSum / remCount
                        scoredCount > 0 -> scoredSum / scoredCount
                        else -> avgBoardTileValue(curBoard, params, mutationExtra, mushroomMult)
                    }
                    wavePoints += estExtra * avgVal
                    totalDestroyed += estExtra
                    if (remCount > 0 && estExtra > 0) {
                        val estFiller = kotlin.math.round((estExtra.toDouble() * remFiller) / remCount).toInt().coerceIn(0, remFiller)
                        val estRed = kotlin.math.round((estExtra.toDouble() * remRed) / remCount).toInt().coerceIn(0, remRed)
                        waveBlue += estFiller
                        redCleared += estRed
                        if (strategy.redAlertActive) waveRed += estRed
                    }
                    estimated = true
                }
            }

            chargeUpper += if (firstWave) maxOf(waveBlue, directBlueThisWave) else waveBlue
            opponentRed += if (firstWave) maxOf(waveRed, directRedThisWave) else waveRed
            totalPointsAcc += wavePoints
            totalDestroyed += nonEmptyCleared

            // Track Chest positions before gravity for Plunder Pirates drop-to-edge bonus
            val chestDropRow = if (strategy.antiGravity) 0 else curBoard.rows - 1
            val prevChestBottomCols = if (strategy.blunderOrChestChargeValue != null) {
                (0 until curBoard.cols).filter { c ->
                    val cell = curBoard.cellAt(chestDropRow, c)
                    cell is CellContent.SpecialPiece && cell.type == SpecialType.CHEST
                }.toSet()
            } else emptySet()

            // Clear & spawn new specials, then apply gravity (tracking spawned coordinates exactly)
            val clearedCells = curBoard.cells.toMutableList()
            for ((coord, updatedCell) in preservedBlockerUpdates) {
                clearedCells[curBoard.indexOf(coord.row, coord.col)] = updatedCell
            }
            for (coord in allToClear) {
                val idx = curBoard.indexOf(coord.row, coord.col)
                clearedCells[idx] = spawns[coord] ?: CellContent.Empty
            }
            val trackSpawnCoords = autoExplodeNewSpecials && spawns.isNotEmpty() && waves < cascadeLimit
            val postGravitySpawnCoords = if (trackSpawnCoords) mutableSetOf<CellCoord>() else null
            val gravityOutcome = applyGravityAndRefill(
                board = curBoard.copy(cells = clearedCells),
                antiGravity = strategy.antiGravity,
                refillRng = refillRng,
                refillWeights = refillWeights,
                wave = waves,
                crnRefillProvider = crnRefillProvider,
                trackedCoords = if (trackSpawnCoords) spawns.keys else emptySet(),
                outTrackedCoords = postGravitySpawnCoords,
                bombsOnRefill = bombsOnRefillActive,
                boardSignature = curBoard.signature()
            )
            curBoard = gravityOutcome.first
            bombsOnRefillCount += gravityOutcome.second
            if (bombsOnRefillActive && gravityOutcome.third > 0 && hasDeterministicMode) {
                estimated = true
            }

            // Plunder Pirates: Chest reaching bottom/top edge grants +5 PvP / +3 Solo-Party-Showdown-Rumble charge
            val chestVal = strategy.blunderOrChestChargeValue
            if (chestVal != null) {
                for (c in 0 until curBoard.cols) {
                    if (c !in prevChestBottomCols) {
                        val edgeCell = curBoard.cellAt(chestDropRow, c)
                        if (edgeCell is CellContent.SpecialPiece && edgeCell.type == SpecialType.CHEST) {
                            chestBonusTotal += chestVal
                            chargeLower += chestVal
                            chargeUpper += chestVal
                        }
                    }
                }
            }

            // Queue ONLY newly spawned specials (by tracked post-gravity coordinates) to auto-explode
            if (postGravitySpawnCoords != null && postGravitySpawnCoords.isNotEmpty()) {
                for (coord in postGravitySpawnCoords) {
                    if (curBoard.cellAt(coord) is CellContent.SpecialPiece) {
                        pendingAutoExplode.add(coord)
                    }
                }
            }

            if (hasDeterministicMode && curBoard.unknownCount() > board.unknownCount()) {
                estimated = true
            }
            firstWave = false
        }

        // Enforce official Score Rally cap: points beyond next checkpoint are wasted!
        val totalPoints = kotlin.math.round(totalPointsAcc).toInt()
        val cappedPoints = if (strategy.capsScoreAtCheckpoint) {
            val gap = params.nextCheckpointGap()
            if (gap != null) minOf(totalPoints, gap) else totalPoints
        } else {
            totalPoints
        }

        return SimulationResult(
            finalBoard = curBoard,
            directPoints = totalPoints,
            cappedCheckpointPoints = cappedPoints,
            destroyedCount = totalDestroyed,
            cascadeWaves = waves,
            createdSpecials = createdSpecials,
            triggeredSpecials = triggeredSpecials,
            specialChainCount = specialChains,
            extraMoveCount = extraMoves,
            chargeBlueLower = chargeLower,
            chargeBlueUpper = chargeUpper,
            opponentRedCharge = opponentRed,
            mushroomsTriggered = mushrooms,
            clearedCoords = initialCleared,
            cascadeEstimated = estimated,
            isSpecialComboSwap = isCombo,
            lavaTriggeredCols = lavaTriggeredCols,
            chestChargeBonus = chestBonusTotal,
            thawedFrozenCount = thawedCount,
            touchedHorizontalOnly = firstWaveHasH && !firstWaveHasV,
            touchedVerticalOnly = firstWaveHasV && !firstWaveHasH,
            clearedPurpleCount = purpleCleared,
            lightsUpHit = lightsUpHit,
            clearedLeafCount = leafCleared,
            guaranteedCascadeWaves = guaranteedWaves,
            clearedRedCount = redCleared,
            clearedGreenCount = greenCleared,
            clearedYellowCount = yellowCleared,
            includesBonusColorEnergy = includesBonusColorEnergy,
            clearedBlockersCount = blockerHits,
            bombsOnRefillSpawned = bombsOnRefillCount,
            colorSpawnSpecialsCreated = colorSpawnSpecialsCount
        )
    }

    private val D_ROW = intArrayOf(-1, 1, 0, 0)
    private val D_COL = intArrayOf(0, 0, -1, 1)

    private fun avgBoardTileValue(
        board: BoardState,
        params: EventParameters,
        mutationExtra: Int,
        mushroomMult: Float
    ): Double {
        var sum = 0.0
        var count = 0
        for (c in 0 until board.cols) {
            val colMult = params.columnMultipliers[c] ?: 1f
            for (r in 0 until board.rows) {
                val col = board.colorOf(CellCoord(r, c)) ?: continue
                sum += (params.scoreValueFor(col) + mutationExtra) * colMult * mushroomMult
                count++
            }
        }
        return if (count > 0) sum / count else 1.0
    }

    private fun validTargetCoords(
        board: BoardState,
        exclude: Set<CellCoord> = emptySet()
    ): List<CellCoord> = buildList {
        for (r in 0 until board.rows) {
            for (c in 0 until board.cols) {
                val coord = CellCoord(r, c)
                if (coord in exclude) continue
                val cell = board.cellAt(r, c)
                if (cell is CellContent.ColorPiece || cell is CellContent.SpecialPiece) {
                    add(coord)
                }
            }
        }
    }

    private fun expandSingleSpecial(
        board: BoardState,
        coord: CellCoord,
        type: SpecialType,
        bombRadius: Int,
        rng: Random?,
        colorCrystalsActive: Boolean = false
    ): List<CellCoord> {
        val out = mutableListOf<CellCoord>()
        when (type) {
            SpecialType.ARROW_H -> {
                for (c in 0 until board.cols) out += CellCoord(coord.row, c)
            }
            SpecialType.ARROW_V -> {
                for (r in 0 until board.rows) out += CellCoord(r, coord.col)
            }
            SpecialType.BOMB -> {
                for (r in (coord.row - bombRadius)..(coord.row + bombRadius)) {
                    for (c in (coord.col - bombRadius)..(coord.col + bombRadius)) {
                        if (board.inBounds(r, c)) out += CellCoord(r, c)
                    }
                }
            }
            SpecialType.LIGHTNING -> {
                if (rng != null) {
                    val candidates = validTargetCoords(board, exclude = setOf(coord)).shuffled(rng)
                    out.addAll(candidates.take(minOf(13, candidates.size)))
                }
            }
            SpecialType.CROSSHAIR, SpecialType.ZAPPER -> {
                for (c in 0 until board.cols) out += CellCoord(coord.row, c)
                for (r in 0 until board.rows) out += CellCoord(r, coord.col)
            }
            SpecialType.CRYSTAL -> {
                val baseColor = board.colorOf(coord)
                if (colorCrystalsActive && baseColor != null) {
                    for (r in 0 until board.rows) {
                        for (c in 0 until board.cols) {
                            val tc = CellCoord(r, c)
                            if (board.colorOf(tc) == baseColor) out += tc
                        }
                    }
                } else {
                    val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                    for ((dr, dc) in dirs) {
                        val nr = coord.row + dr
                        val nc = coord.col + dc
                        if (board.inBounds(nr, nc)) out += CellCoord(nr, nc)
                    }
                }
            }
            SpecialType.MUSHROOM, SpecialType.FIREWORK -> {
                val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
                for ((dr, dc) in dirs) {
                    val nr = coord.row + dr
                    val nc = coord.col + dc
                    if (board.inBounds(nr, nc)) out += CellCoord(nr, nc)
                }
            }
            else -> Unit
        }
        return out
    }

    private fun expandComboEffects(
        board: BoardState,
        pair: SwapPair,
        spA: SpecialType,
        spB: SpecialType,
        bombRadius: Int,
        isDoubleLightning: Boolean,
        outToClear: MutableSet<CellCoord>,
        rng: Random?,
        colorCrystalsActive: Boolean = false
    ) {
        val center = pair.b
        val comboOriginSet = setOf(pair.a, pair.b)
        if (isDoubleLightning) {
            if (rng != null) {
                val valid = validTargetCoords(board, exclude = comboOriginSet).shuffled(rng)
                outToClear.addAll(valid.take(minOf(26, valid.size)))
            }
            return
        }
        val spAIsArrow = spA == SpecialType.ARROW_H || spA == SpecialType.ARROW_V
        val spBIsArrow = spB == SpecialType.ARROW_H || spB == SpecialType.ARROW_V
        if (spAIsArrow && spBIsArrow) {
            // Any two Arrows (H+H, V+V, H+V) always clear a full row + column cross
            outToClear.addAll(expandSingleSpecial(board, center, SpecialType.CROSSHAIR, bombRadius, rng, colorCrystalsActive))
            return
        }
        if (spA == SpecialType.BOMB && spB == SpecialType.BOMB) {
            // Double Bomb clears an expanded 5x5 blast (or 7x7 with BOMBS_BIGGER_BLAST)
            outToClear.addAll(expandSingleSpecial(board, center, SpecialType.BOMB, bombRadius + 1, rng, colorCrystalsActive))
            return
        }
        val arrowAndBomb = (spA == SpecialType.BOMB && spBIsArrow) ||
            (spB == SpecialType.BOMB && spAIsArrow)
        if (arrowAndBomb) {
            for (dr in -1..1) {
                val rr = center.row + dr
                if (rr in 0 until board.rows) for (c in 0 until board.cols) outToClear += CellCoord(rr, c)
            }
            for (dc in -1..1) {
                val cc = center.col + dc
                if (cc in 0 until board.cols) for (r in 0 until board.rows) outToClear += CellCoord(r, cc)
            }
            return
        }
        val hasLightning = spA == SpecialType.LIGHTNING || spB == SpecialType.LIGHTNING
        val other = if (spA == SpecialType.LIGHTNING) spB else spA
        if (hasLightning && (other == SpecialType.ARROW_H || other == SpecialType.ARROW_V)) {
            outToClear.addAll(expandSingleSpecial(board, center, SpecialType.CROSSHAIR, bombRadius, rng, colorCrystalsActive))
            if (rng != null) {
                val targets = validTargetCoords(board, exclude = outToClear).shuffled(rng).take(4)
                for (t in targets) {
                    val arrowType = if (rng.nextBoolean()) SpecialType.ARROW_H else SpecialType.ARROW_V
                    outToClear.addAll(expandSingleSpecial(board, t, arrowType, bombRadius, rng, colorCrystalsActive))
                }
            }
            return
        }
        if (hasLightning && other == SpecialType.BOMB) {
            outToClear.addAll(expandSingleSpecial(board, center, SpecialType.BOMB, bombRadius, rng, colorCrystalsActive))
            if (rng != null) {
                val targets = validTargetCoords(board, exclude = outToClear).shuffled(rng).take(3)
                for (t in targets) {
                    outToClear.addAll(expandSingleSpecial(board, t, SpecialType.BOMB, bombRadius, rng, colorCrystalsActive))
                }
            }
            return
        }
        if (spA == SpecialType.CRYSTAL && spB == SpecialType.CRYSTAL) {
            // Double Crystal clears the entire board
            for (r in 0 until board.rows) {
                for (c in 0 until board.cols) {
                    outToClear += CellCoord(r, c)
                }
            }
            return
        }
        val hasCrystal = spA == SpecialType.CRYSTAL || spB == SpecialType.CRYSTAL
        if (hasCrystal && colorCrystalsActive) {
            val otherCrystal = if (spA == SpecialType.CRYSTAL) spB else spA
            // On swappedBoard, original spA moved to pair.b and original spB moved to pair.a
            val crystalColor = if (spB == SpecialType.CRYSTAL) {
                board.colorOf(pair.b) ?: board.colorOf(pair.a)
            } else {
                board.colorOf(pair.a) ?: board.colorOf(pair.b)
            }
            if (crystalColor != null) {
                val matchingCoords = mutableListOf<CellCoord>()
                for (r in 0 until board.rows) {
                    for (c in 0 until board.cols) {
                        val tc = CellCoord(r, c)
                        if (board.colorOf(tc) == crystalColor) {
                            outToClear += tc
                            matchingCoords += tc
                        }
                    }
                }
                if (otherCrystal == SpecialType.LIGHTNING) {
                    if (rng != null && matchingCoords.isNotEmpty()) {
                        val maxLightningStrikes = minOf(18, matchingCoords.size * 3)
                        val candidates = validTargetCoords(board, exclude = outToClear).shuffled(rng)
                        outToClear.addAll(candidates.take(minOf(maxLightningStrikes, candidates.size)))
                    }
                } else if (otherCrystal != SpecialType.CRYSTAL) {
                    for (tc in matchingCoords) {
                        outToClear.addAll(expandSingleSpecial(board, tc, otherCrystal, bombRadius, rng, colorCrystalsActive))
                    }
                }
            }
            return
        }
        val hasCrosshair = spA == SpecialType.CROSSHAIR || spB == SpecialType.CROSSHAIR ||
            spA == SpecialType.ZAPPER || spB == SpecialType.ZAPPER
        val hasFirework = spA == SpecialType.FIREWORK || spB == SpecialType.FIREWORK
        val otherCross = if (spA == SpecialType.CROSSHAIR || spA == SpecialType.ZAPPER) spB else spA
        val otherFw = if (spA == SpecialType.FIREWORK) spB else spA
        if (hasCrosshair && spA != SpecialType.CRYSTAL && spB != SpecialType.CRYSTAL && spA != SpecialType.LIGHTNING && spB != SpecialType.LIGHTNING && !hasFirework) {
            if (otherCross == SpecialType.BOMB || otherCross == SpecialType.CROSSHAIR || otherCross == SpecialType.ZAPPER ||
                otherCross == SpecialType.ARROW_H || otherCross == SpecialType.ARROW_V
            ) {
                for (dr in -1..1) {
                    val rr = center.row + dr
                    if (rr in 0 until board.rows) for (c in 0 until board.cols) outToClear += CellCoord(rr, c)
                }
                for (dc in -1..1) {
                    val cc = center.col + dc
                    if (cc in 0 until board.cols) for (r in 0 until board.rows) outToClear += CellCoord(r, cc)
                }
                if (otherCross == SpecialType.BOMB) {
                    outToClear.addAll(expandSingleSpecial(board, center, SpecialType.BOMB, bombRadius + 1, rng, colorCrystalsActive))
                }
                return
            }
        }
        if (hasLightning && (other == SpecialType.CROSSHAIR || other == SpecialType.ZAPPER)) {
            outToClear.addAll(expandSingleSpecial(board, center, SpecialType.CROSSHAIR, bombRadius, rng, colorCrystalsActive))
            if (rng != null) {
                val targets = validTargetCoords(board, exclude = outToClear).shuffled(rng).take(3)
                for (t in targets) {
                    outToClear.addAll(expandSingleSpecial(board, t, SpecialType.CROSSHAIR, bombRadius, rng, colorCrystalsActive))
                }
            }
            return
        }
        if (hasFirework && spA != SpecialType.CRYSTAL && spB != SpecialType.CRYSTAL) {
            if (spA == SpecialType.FIREWORK && spB == SpecialType.FIREWORK) {
                outToClear.addAll(expandSingleSpecial(board, center, SpecialType.BOMB, 1, rng, colorCrystalsActive))
                if (rng != null) {
                    val targets = validTargetCoords(board, exclude = outToClear).shuffled(rng).take(3)
                    outToClear.addAll(targets)
                }
                return
            }
            if (otherFw == SpecialType.LIGHTNING) {
                if (rng != null) {
                    val targets = validTargetCoords(board, exclude = outToClear).shuffled(rng).take(4)
                    for (t in targets) {
                        outToClear.addAll(expandSingleSpecial(board, t, SpecialType.BOMB, 1, rng, colorCrystalsActive))
                    }
                }
                return
            }
            // FIREWORK + ARROW/BOMB/CROSSHAIR: primary blast + 2 random tile strikes
            outToClear.addAll(expandSingleSpecial(board, center, otherFw, bombRadius, rng, colorCrystalsActive))
            if (rng != null) {
                val targets = validTargetCoords(board, exclude = outToClear).shuffled(rng).take(2)
                for (t in targets) {
                    outToClear += t
                }
            }
            return
        }
        outToClear.addAll(expandSingleSpecial(board, center, spA, bombRadius, rng, colorCrystalsActive))
        outToClear.addAll(expandSingleSpecial(board, center, spB, bombRadius, rng, colorCrystalsActive))
    }

    private fun isImmovableCell(cell: CellContent): Boolean = when (cell) {
        is CellContent.ColorPiece -> cell.blocker.isImmovable
        is CellContent.SpecialPiece -> cell.blocker.isImmovable
        else -> false
    }

    private fun applyGravityAndRefill(
        board: BoardState,
        antiGravity: Boolean,
        refillRng: Random?,
        refillWeights: Map<PieceColor, Double>?,
        wave: Int,
        crnRefillProvider: ((wave: Int, col: Int, slotFromEdge: Int, palette: List<PieceColor>, weights: Map<PieceColor, Double>?) -> PieceColor)?,
        trackedCoords: Set<CellCoord> = emptySet(),
        outTrackedCoords: MutableSet<CellCoord>? = null,
        bombsOnRefill: Boolean = false,
        boardSignature: Long = 0L
    ): Triple<BoardState, Int, Int> {
        val out = MutableList<CellContent>(board.rows * board.cols) { CellContent.Empty }
        val palette = board.activePalette.ifEmpty { PieceColor.PALETTE_6 }
        var bombsSpawned = 0
        var totalRefillSlots = 0
        for (c in 0 until board.cols) {
            var hasImmovable = false
            for (r in 0 until board.rows) {
                if (isImmovableCell(board.cellAt(r, c))) {
                    hasImmovable = true
                    break
                }
            }
            if (!hasImmovable) {
                val kept = mutableListOf<Pair<CellContent, Boolean>>()
                if (!antiGravity) {
                    for (r in board.rows - 1 downTo 0) {
                        val cell = board.cellAt(r, c)
                        if (cell != CellContent.Empty) {
                            val isTracked = trackedCoords.isNotEmpty() && CellCoord(r, c) in trackedCoords
                            kept.add(cell to isTracked)
                        }
                    }
                    var writeR = board.rows - 1
                    for ((cell, isTracked) in kept) {
                        out[board.indexOf(writeR, c)] = cell
                        if (isTracked) outTrackedCoords?.add(CellCoord(writeR, c))
                        writeR--
                    }
                    var slot = 0
                    while (writeR >= 0) {
                        totalRefillSlots++
                        val spawned = refillCell(palette, refillRng, refillWeights, wave, c, slot, crnRefillProvider, bombsOnRefill, boardSignature)
                        if (spawned is CellContent.SpecialPiece && spawned.type == SpecialType.BOMB) bombsSpawned++
                        out[board.indexOf(writeR, c)] = spawned
                        writeR--
                        slot++
                    }
                } else {
                    for (r in 0 until board.rows) {
                        val cell = board.cellAt(r, c)
                        if (cell != CellContent.Empty) {
                            val isTracked = trackedCoords.isNotEmpty() && CellCoord(r, c) in trackedCoords
                            kept.add(cell to isTracked)
                        }
                    }
                    var writeR = 0
                    for ((cell, isTracked) in kept) {
                        out[board.indexOf(writeR, c)] = cell
                        if (isTracked) outTrackedCoords?.add(CellCoord(writeR, c))
                        writeR++
                    }
                    var slot = 0
                    while (writeR < board.rows) {
                        totalRefillSlots++
                        val spawned = refillCell(palette, refillRng, refillWeights, wave, c, slot, crnRefillProvider, bombsOnRefill, boardSignature)
                        if (spawned is CellContent.SpecialPiece && spawned.type == SpecialType.BOMB) bombsSpawned++
                        out[board.indexOf(writeR, c)] = spawned
                        writeR++
                        slot++
                    }
                }
            } else {
                // Pin immovable blockers (frozen/locked/covered) and compact strictly within each movable segment
                var slot = 0
                if (!antiGravity) {
                    var segBottom = board.rows - 1
                    while (segBottom >= 0) {
                        val cellAtBottom = board.cellAt(segBottom, c)
                        if (isImmovableCell(cellAtBottom)) {
                            out[board.indexOf(segBottom, c)] = cellAtBottom
                            if (trackedCoords.isNotEmpty() && CellCoord(segBottom, c) in trackedCoords) {
                                outTrackedCoords?.add(CellCoord(segBottom, c))
                            }
                            segBottom--
                            continue
                        }
                        var segTop = segBottom
                        while (segTop > 0 && !isImmovableCell(board.cellAt(segTop - 1, c))) {
                            segTop--
                        }
                        val kept = mutableListOf<Pair<CellContent, Boolean>>()
                        for (r in segBottom downTo segTop) {
                            val cell = board.cellAt(r, c)
                            if (cell != CellContent.Empty) {
                                val isTracked = trackedCoords.isNotEmpty() && CellCoord(r, c) in trackedCoords
                                kept.add(cell to isTracked)
                            }
                        }
                        var writeR = segBottom
                        for ((cell, isTracked) in kept) {
                            out[board.indexOf(writeR, c)] = cell
                            if (isTracked) outTrackedCoords?.add(CellCoord(writeR, c))
                            writeR--
                        }
                        // Only the top segment connected to the refill edge receives falling refills
                        if (segTop == 0) {
                            while (writeR >= 0) {
                                totalRefillSlots++
                                val spawned = refillCell(palette, refillRng, refillWeights, wave, c, slot, crnRefillProvider, bombsOnRefill, boardSignature)
                                if (spawned is CellContent.SpecialPiece && spawned.type == SpecialType.BOMB) bombsSpawned++
                                out[board.indexOf(writeR, c)] = spawned
                                writeR--
                                slot++
                            }
                        }
                        segBottom = segTop - 1
                    }
                } else {
                    var segTop = 0
                    while (segTop < board.rows) {
                        val cellAtTop = board.cellAt(segTop, c)
                        if (isImmovableCell(cellAtTop)) {
                            out[board.indexOf(segTop, c)] = cellAtTop
                            if (trackedCoords.isNotEmpty() && CellCoord(segTop, c) in trackedCoords) {
                                outTrackedCoords?.add(CellCoord(segTop, c))
                            }
                            segTop++
                            continue
                        }
                        var segBottom = segTop
                        while (segBottom < board.rows - 1 && !isImmovableCell(board.cellAt(segBottom + 1, c))) {
                            segBottom++
                        }
                        val kept = mutableListOf<Pair<CellContent, Boolean>>()
                        for (r in segTop..segBottom) {
                            val cell = board.cellAt(r, c)
                            if (cell != CellContent.Empty) {
                                val isTracked = trackedCoords.isNotEmpty() && CellCoord(r, c) in trackedCoords
                                kept.add(cell to isTracked)
                            }
                        }
                        var writeR = segTop
                        for ((cell, isTracked) in kept) {
                            out[board.indexOf(writeR, c)] = cell
                            if (isTracked) outTrackedCoords?.add(CellCoord(writeR, c))
                            writeR++
                        }
                        // Only the bottom segment connected to the anti-gravity refill edge receives refills
                        if (segBottom == board.rows - 1) {
                            while (writeR < board.rows) {
                                totalRefillSlots++
                                val spawned = refillCell(palette, refillRng, refillWeights, wave, c, slot, crnRefillProvider, bombsOnRefill, boardSignature)
                                if (spawned is CellContent.SpecialPiece && spawned.type == SpecialType.BOMB) bombsSpawned++
                                out[board.indexOf(writeR, c)] = spawned
                                writeR++
                                slot++
                            }
                        }
                        segTop = segBottom + 1
                    }
                }
            }
        }
        return Triple(board.copy(cells = out), bombsSpawned, totalRefillSlots)
    }

    private fun shouldSpawnBombOnRefill(
        bombsOnRefill: Boolean,
        rng: Random?,
        wave: Int,
        col: Int,
        slot: Int,
        boardSignature: Long,
        hasCrn: Boolean
    ): Boolean {
        if (!bombsOnRefill) return false
        if (rng != null) {
            return rng.nextDouble() < 0.08
        }
        if (hasCrn) {
            var z = boardSignature xor
                (wave.toLong() * -0x61c8864680b583ebL) xor
                (col.toLong() * -0x40a7b892e31b1a47L) xor
                (slot.toLong() * -0x6b2fb644ecceee15L)
            z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
            z = z xor (z ushr 27)
            val u = ((z ushr 11) and 0x1FFFFFFFFFFFFFL).toDouble() / (1L shl 53).toDouble()
            return u < 0.08
        }
        return false
    }

    private fun refillCell(
        palette: List<PieceColor>,
        rng: Random?,
        weights: Map<PieceColor, Double>?,
        wave: Int,
        col: Int,
        slot: Int,
        crnRefillProvider: ((wave: Int, col: Int, slotFromEdge: Int, palette: List<PieceColor>, weights: Map<PieceColor, Double>?) -> PieceColor)?,
        bombsOnRefill: Boolean = false,
        boardSignature: Long = 0L
    ): CellContent {
        if (crnRefillProvider != null) {
            val c = crnRefillProvider(wave, col, slot, palette, weights)
            if (shouldSpawnBombOnRefill(bombsOnRefill, rng, wave, col, slot, boardSignature, hasCrn = true)) {
                return CellContent.SpecialPiece(SpecialType.BOMB, baseColor = c)
            }
            return CellContent.ColorPiece(c)
        }
        if (rng == null) return CellContent.Unknown
        val chosenColor = if (weights.isNullOrEmpty()) {
            palette[rng.nextInt(palette.size)]
        } else {
            val total = palette.sumOf { (weights[it] ?: 1.0).coerceAtLeast(0.05) }
            var pick = rng.nextDouble() * total
            var pickedColor = palette.last()
            for (color in palette) {
                pick -= (weights[color] ?: 1.0).coerceAtLeast(0.05)
                if (pick <= 0.0) {
                    pickedColor = color
                    break
                }
            }
            pickedColor
        }
        if (shouldSpawnBombOnRefill(bombsOnRefill, rng, wave, col, slot, boardSignature, hasCrn = false)) {
            return CellContent.SpecialPiece(SpecialType.BOMB, baseColor = chosenColor)
        }
        return CellContent.ColorPiece(chosenColor)
    }
}
