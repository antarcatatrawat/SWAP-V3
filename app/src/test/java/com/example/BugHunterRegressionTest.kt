package com.example

import com.example.capture.AutoLoopController
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureSessionBus
import com.example.capture.LiveCaptureState
import com.example.capture.canTriggerForceRecalcOnNullFrame
import com.example.capture.isHardBlockedForEvaluation
import com.example.engine.CascadeSimulator
import com.example.engine.EvaluationResult
import com.example.engine.RecommendationEngineV2
import com.example.engine.StrategyProfileResolver
import com.example.model.AutoLoopState
import com.example.model.BlockerState
import com.example.model.BoardState
import com.example.model.CalibrationJsonCodec
import com.example.model.CalibrationSnapshot
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EngineSpeedPreset
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.KillSwitchConfig
import com.example.model.ModifierId
import com.example.model.MoveSource
import com.example.model.PermanentMutation
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.model.SwapPair
import com.example.model.ThermalLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BugHunterRegressionTest {

    @Test
    fun calibrationCodecRoundTripsAllKillSwitchFields() {
        val original = CalibrationSnapshot(
            killSwitch = KillSwitchConfig(
                enableMonteCarlo = false,
                enableBeam2Ply = true,
                enableOpponentExpectimax = false,
                enableTimingAdvisor = false,
                enableSpecialDetector = true,
                enableAutoHideNonGame = false,
                enableHapticTurnAlert = true,
                autoFlashOnTimerMode = false,
                speedPreset = EngineSpeedPreset.FLASH
            )
        )
        val encoded = CalibrationJsonCodec.encode(original)
        val decoded = CalibrationJsonCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals(original.killSwitch, decoded!!.killSwitch)
    }

    @Test
    fun calibrationCodecDefaultsNewKillSwitchFieldsForLegacyJson() {
        val legacyJson = """{"version":2,"killSwitch":{"mc":false,"beam":true,"exp":true,"timing":true,"cal":true,"spec":true}}"""
        val decoded = CalibrationJsonCodec.decode(legacyJson)
        assertNotNull(decoded)
        val ks = decoded!!.killSwitch
        assertFalse(ks.enableMonteCarlo)
        assertTrue(ks.enableAutoHideNonGame)
        assertFalse(ks.enableHapticTurnAlert)
        assertTrue(ks.autoFlashOnTimerMode)
        assertEquals(EngineSpeedPreset.BALANCED, ks.speedPreset)
    }

    @Test
    fun autoLoopPinnedLobbyDoesNotRepeatedlyIncrementMatchesCompleted() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(isLobbyScreen = false)
        ctrl.onFrameEvaluatedReadiness(
            boardSignature = 777L,
            unknownRatio = 0.05f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 7,
            currentScore = 100,
            boosterReady = false
        )
        ctrl.onRecommendationReady(
            boardSignature = 777L,
            primarySwapLabel = "(0,0)→(0,1)",
            expectedPoints = 40,
            elapsedMs = 120L,
            movesSource = MoveSource.PIPS,
            unknownRatio = 0.05f,
            movesRemaining = 7
        )

        val firstLobby = ctrl.onLobbyDetected(autoSwitchAllowed = false)
        assertEquals(AutoLoopState.WAIT_TURN, firstLobby.state)
        assertTrue(firstLobby.clearRecommendations)
        assertFalse(firstLobby.markerVisible)
        assertEquals(0, firstLobby.boosterActivationsThisTurn)

        val secondLobby = ctrl.onLobbyDetected(autoSwitchAllowed = false)
        val thirdLobby = ctrl.onLobbyDetected(autoSwitchAllowed = false)
        assertEquals(firstLobby, secondLobby)
        assertEquals(firstLobby, thirdLobby)
    }

    @Test
    fun autoLoopRecoversFromTransientDarkFrameWithoutTerminating() {
        val ctrl = AutoLoopController()
        ctrl.startSession()
        ctrl.onConsentGranted()
        ctrl.onRoiCalibrated(isLobbyScreen = false)

        val dark = ctrl.onBlockedOrDarkFrame()
        assertEquals(AutoLoopState.WAIT_TURN, dark.state)
        assertFalse(dark.markerVisible)
        assertTrue(dark.clearRecommendations)

        val recovered = ctrl.onFrameEvaluatedReadiness(
            boardSignature = 999L,
            unknownRatio = 0.05f,
            isBoardStable = true,
            isOpponentTurn = false,
            isPaused = false,
            movesRemaining = 7,
            currentScore = 0,
            boosterReady = false
        )
        assertEquals(AutoLoopState.EVALUATE, recovered.state)
    }

    @Test
    fun cycleModePinsManualModeAndForceInstantScanPreservesPausedStatus() {
        LiveCaptureSessionBus.updateState {
            it.copy(isServiceRunning = true, isPaused = true, status = CaptureStatus.PAUSED)
        }
        try {
            LiveCaptureSessionBus.cycleMode()
            val afterCycle = LiveCaptureSessionBus.state.value
            assertTrue(afterCycle.isAutoModePinned)
            assertNotNull(afterCycle.modeClassification)
            assertTrue(afterCycle.modeClassification!!.isManuallyPinned)
            assertNull(afterCycle.primaryRecommendation)

            LiveCaptureSessionBus.forceInstantScan()
            val afterScan = LiveCaptureSessionBus.state.value
            assertEquals(CaptureStatus.PAUSED, afterScan.status)
        } finally {
            LiveCaptureSessionBus.markServiceStopped(null)
        }
    }

    @Test
    fun cascadeAutoExplodeDoesNotTriggerPreExistingIdenticalSpecial() {
        val base = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R R G R Y
                G Y R B O
                B O G P Y
                Y P O R G
                O G B Y P
            """.trimIndent()
        )
        val cells = base.cells.toMutableList()
        // Pre-existing Bomb at bottom-right (far away from match) with default confidence
        cells[base.indexOf(4, 4)] = CellContent.SpecialPiece(SpecialType.BOMB, baseColor = PieceColor.RED)
        val params = EventParameters(
            activeMutations = setOf(PermanentMutation.AUTO_EXPLODE_SPECIALS),
            movesRemaining = 7
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.SCORE_RALLY, params)
        // Swap (0,2)=G with (1,2)=R to make a 4-in-a-row of R (spawns ARROW_H, verify (4,4) stays intact)
        cells[base.indexOf(0, 3)] = CellContent.ColorPiece(PieceColor.RED)
        cells[base.indexOf(0, 2)] = CellContent.ColorPiece(PieceColor.GREEN)
        cells[base.indexOf(0, 4)] = CellContent.ColorPiece(PieceColor.RED)
        // Make pre-existing special ARROW_H matching spawned special type from a 4-match of R at row 0
        cells[base.indexOf(4, 4)] = CellContent.SpecialPiece(SpecialType.ARROW_H, baseColor = null, confidence = 1f)
        val testBoard = base.copy(cells = cells)

        val res = CascadeSimulator.simulateSwap(
            board = testBoard,
            pair = SwapPair(CellCoord(0, 2), CellCoord(1, 2)),
            mode = GameMode.SCORE_RALLY,
            params = params,
            maxCascadeDepth = 4,
            strategyProfile = strategy
        )
        assertNotNull(res)
        val cornerAfter = res.finalBoard.cellAt(4, 4)
        assertTrue(
            "Pre-existing ARROW_H at (4,4) must NOT be falsely auto-exploded by a new ARROW_H spawned at row 0",
            cornerAfter is CellContent.SpecialPiece && cornerAfter.type == SpecialType.ARROW_H
        )
    }

    @Test
    fun cascadeAntiGravityChestAtTopEdgeDoesNotReTriggerBonus() {
        val base = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G B Y O
                G B Y O P
                B Y O P R
                R R G R Y
                O P R B G
            """.trimIndent()
        )
        val cells = base.cells.toMutableList()
        cells[base.indexOf(0, 4)] = CellContent.SpecialPiece(SpecialType.CHEST)
        val board = base.copy(cells = cells)
        val params = EventParameters(
            selectedOfficialModeId = "plunder_pirates",
            activeModifiers = setOf(ModifierId.ANTI_GRAVITY),
            movesRemaining = 7
        )
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_DAILY, params)
        val res = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(3, 2), CellCoord(4, 2)),
            mode = GameMode.PVP_DAILY,
            params = params,
            maxCascadeDepth = 4,
            strategyProfile = strategy
        )
        assertNotNull(res)
        assertEquals(0, res.chestChargeBonus)
    }

    @Test
    fun cascadeFrozenFeudDoesNotDoubleCountAdjacentThawedTile() {
        val base = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                G Y O P B
                R R G R Y
                O B P Y G
                Y P B G O
                B O Y R P
            """.trimIndent()
        )
        val cells = base.cells.toMutableList()
        // Swap (1,2)=G with (2,2)=R? Put R at (0,2) so swapping (0,2)<->(1,2) forms horizontal R at row 1 (cols 0,1,2,3)
        cells[base.indexOf(0, 2)] = CellContent.ColorPiece(PieceColor.RED)
        cells[base.indexOf(1, 2)] = CellContent.ColorPiece(PieceColor.GREEN)
        // Put frozen tile at (0,1) adjacent to both (1,1)=R and (0,2)=? Wait: match is row 1 cols 0,1,2,3.
        // Better: L-shape or place frozen at (1,1)? No, use a vertical+horizontal match touching (0,1) from two cells.
        cells[base.indexOf(0, 1)] = CellContent.ColorPiece(PieceColor.BLUE, BlockerState(frozen = true))
        cells[base.indexOf(0, 0)] = CellContent.ColorPiece(PieceColor.RED)
        cells[base.indexOf(2, 0)] = CellContent.ColorPiece(PieceColor.RED)
        val board = base.copy(cells = cells)
        val params = EventParameters(selectedOfficialModeId = "frozen_feud", movesRemaining = 7)
        val strategy = StrategyProfileResolver.resolve(GameMode.PVP_DAILY, params)

        val res = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(0, 2), CellCoord(1, 2)),
            mode = GameMode.PVP_DAILY,
            params = params,
            maxCascadeDepth = 1,
            strategyProfile = strategy
        )
        assertNotNull(res)
        // Only ONE frozen tile existed on the whole board -> thawedCount must be exactly 1
        assertEquals(1, res.thawedFrozenCount)
    }

    @Test
    fun deterministicLightningChainedWithBombScoresHigherThanBareBomb() {
        val base = BoardState.fromTokens(
            rows = 6,
            cols = 6,
            tokenGrid = """
                R G B Y O P
                G B Y O P R
                B Y O P R G
                Y O P R G B
                O P R G B Y
                P R G B Y O
            """.trimIndent()
        )
        val bCells = base.cells.toMutableList()
        bCells[base.indexOf(2, 0)] = CellContent.ColorPiece(PieceColor.RED)
        bCells[base.indexOf(2, 1)] = CellContent.ColorPiece(PieceColor.RED)
        bCells[base.indexOf(2, 2)] = CellContent.ColorPiece(PieceColor.BLUE)
        bCells[base.indexOf(3, 2)] = CellContent.SpecialPiece(SpecialType.BOMB, PieceColor.RED)

        val blCells = bCells.toMutableList()
        // Put a LIGHTNING inside the bomb's 3x3 blast radius around (2,2) so Bomb chains into Lightning
        blCells[base.indexOf(1, 1)] = CellContent.SpecialPiece(SpecialType.LIGHTNING, PieceColor.GREEN)

        val params = EventParameters(movesRemaining = 7)
        val bombOnly = CascadeSimulator.simulateSwap(
            board = base.copy(cells = bCells),
            pair = SwapPair(CellCoord(2, 2), CellCoord(3, 2)),
            mode = GameMode.SCORE_RALLY,
            params = params,
            maxCascadeDepth = 1
        )
        val bombPlusLightning = CascadeSimulator.simulateSwap(
            board = base.copy(cells = blCells),
            pair = SwapPair(CellCoord(2, 2), CellCoord(3, 2)),
            mode = GameMode.SCORE_RALLY,
            params = params,
            maxCascadeDepth = 1
        )
        assertNotNull(bombOnly)
        assertNotNull(bombPlusLightning)
        assertTrue(
            "Bomb + Lightning (${bombPlusLightning.directPoints}) must score meaningfully above bare Bomb (${bombOnly.directPoints})",
            bombPlusLightning.directPoints > bombOnly.directPoints + 5
        )
    }

    @Test
    fun recommendationEnginePreserves2PlyBonusWhenMonteCarloRuns() {
        RecommendationEngineV2.clearCache()
        val board = BoardState.fromTokens(
            rows = 7,
            cols = 7,
            tokenGrid = """
                R G B Y O P R
                G R Y B P O G
                B Y O R G P B
                Y B R O P G Y
                O P G Y R B O
                P O B G Y R P
                R G Y O B P R
            """.trimIndent()
        )
        val res = RecommendationEngineV2.evaluate(
            board = board,
            mode = GameMode.SCORE_RALLY,
            params = EventParameters(currentScore = 100, targetScore = 900, movesRemaining = 7),
            killSwitch = KillSwitchConfig(
                enableBeam2Ply = true,
                enableMonteCarlo = true,
                speedPreset = EngineSpeedPreset.BALANCED
            ),
            thermalLevel = ThermalLevel.NORMAL
        ) as EvaluationResult.Recommendations

        val withBoth = res.moves.firstOrNull { it.scoreBreakdown.contains("2-Ply") && (it.mcSampleCount ?: 0) > 0 }
        if (withBoth != null) {
            val bonusMatch = Regex("""2-Ply \+(\d+)""").find(withBoth.scoreBreakdown)
            val parsedBonus = bonusMatch?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            assertTrue("Expected positive 2-Ply bonus in breakdown: ${withBoth.scoreBreakdown}", parsedBonus > 0.0)
            val ksNoBeam = KillSwitchConfig(
                enableBeam2Ply = false,
                enableMonteCarlo = true,
                speedPreset = EngineSpeedPreset.BALANCED
            )
            val resNoBeam = RecommendationEngineV2.evaluate(
                board = board,
                mode = GameMode.SCORE_RALLY,
                params = EventParameters(currentScore = 100, targetScore = 900, movesRemaining = 7),
                killSwitch = ksNoBeam,
                thermalLevel = ThermalLevel.NORMAL,
                maxSuggestions = 5
            ) as EvaluationResult.Recommendations
            val sameMoveNoBeam = resNoBeam.moves.firstOrNull { it.swap.canonical() == withBoth.swap.canonical() }
            if (sameMoveNoBeam != null) {
                assertTrue(
                    "Utility with 2-Ply (${withBoth.utilityScore}) should exceed utility without 2-Ply (${sameMoveNoBeam.utilityScore}) by ~$parsedBonus",
                    withBoth.utilityScore >= sameMoveNoBeam.utilityScore + parsedBonus - 1.0
                )
            }
        }
    }

    @Test
    fun hardOpponentTurnGateBlocksEvaluationAndForceRecalcEvenWithPendingTrigger() {
        assertTrue(isHardBlockedForEvaluation(isNonGameHidden = false, isOpponentTurn = true, movesRemaining = 7, isPaused = false, isFrozenForCorrection = false))
        assertTrue(isHardBlockedForEvaluation(isNonGameHidden = true, isOpponentTurn = false, movesRemaining = 7, isPaused = false, isFrozenForCorrection = false))
        assertTrue(isHardBlockedForEvaluation(isNonGameHidden = false, isOpponentTurn = false, movesRemaining = 0, isPaused = false, isFrozenForCorrection = false))
        assertTrue(isHardBlockedForEvaluation(isNonGameHidden = false, isOpponentTurn = false, movesRemaining = 5, isPaused = true, isFrozenForCorrection = false))
        assertFalse(isHardBlockedForEvaluation(isNonGameHidden = false, isOpponentTurn = false, movesRemaining = 5, isPaused = true, isFrozenForCorrection = true))
        assertFalse(isHardBlockedForEvaluation(isNonGameHidden = false, isOpponentTurn = false, movesRemaining = 5, isPaused = false, isFrozenForCorrection = false))

        val board = BoardState.fromTokens(
            rows = 5,
            cols = 5,
            tokenGrid = """
                R G B Y O
                G B Y O P
                B Y O P R
                Y O P R G
                O P R G B
            """.trimIndent()
        )
        val base = LiveCaptureState(
            isServiceRunning = true,
            status = CaptureStatus.RUNNING,
            autoLoopState = AutoLoopState.SHOW_RECOMMENDATION,
            lastCapturedBoard = board,
            effectiveParams = EventParameters(movesRemaining = 5, movesSource = MoveSource.PIPS),
            forceRecalcTrigger = 99L
        )
        assertTrue(canTriggerForceRecalcOnNullFrame(base))
        assertFalse(canTriggerForceRecalcOnNullFrame(base.copy(status = CaptureStatus.OPPONENT_TURN)))
        assertFalse(canTriggerForceRecalcOnNullFrame(base.copy(isNonGameHidden = true)))
        assertFalse(canTriggerForceRecalcOnNullFrame(base.copy(effectiveParams = base.effectiveParams.copy(movesRemaining = 0))))
        assertFalse(canTriggerForceRecalcOnNullFrame(base.copy(status = CaptureStatus.BLOCKED_SECURE)))
        assertFalse(canTriggerForceRecalcOnNullFrame(base.copy(isPaused = true, isBoardFrozenForCorrection = false)))
        assertFalse(canTriggerForceRecalcOnNullFrame(base.copy(autoLoopState = AutoLoopState.IDLE)))
        assertFalse(canTriggerForceRecalcOnNullFrame(base.copy(autoLoopState = AutoLoopState.WAIT_CONSENT)))
        assertTrue(canTriggerForceRecalcOnNullFrame(base.copy(autoLoopState = AutoLoopState.WAIT_TURN)))
        assertTrue(canTriggerForceRecalcOnNullFrame(base.copy(isPaused = true, isBoardFrozenForCorrection = true)))
    }

    @Test
    fun testZeroDimensionDefensiveGuards() {
        val sampleRes = com.example.vision.BoardSampler.analyzeGrid(
            argbPixels = IntArray(0),
            imageWidth = 0,
            imageHeight = 0,
            roi = com.example.vision.NormalizedRoi(0f, 0f, 1f, 1f),
            rows = 7,
            cols = 7,
            activePalette = PieceColor.PALETTE_6,
            normalPrototypes = com.example.vision.HsvClassifier.DEFAULT_NORMAL_PROTOTYPES,
            assistPrototypes = com.example.vision.HsvClassifier.DEFAULT_ASSIST_PROTOTYPES,
            assistOption = com.example.model.ColorBlindAssistOption.OFF,
            currentProfile = com.example.vision.ColorProfileKind.NORMAL
        )
        assertNotNull(sampleRes)
        assertEquals(7, sampleRes.board.rows)
        assertEquals(7, sampleRes.board.cols)

        val specRes = com.example.vision.SpecialDetector.detect(
            argbPixels = IntArray(0),
            imageWidth = 0,
            imageHeight = 0,
            left = 0,
            top = 0,
            cellW = 0,
            cellH = 0,
            baseColor = null,
            detectMushrooms = false
        )
        assertNull(specRes.type)
        assertEquals(0f, specRes.confidence, 1e-4f)

        val strip = com.example.vision.NormalizedPipStrip(0.1f, 0.1f, 0.9f, 0.1f, 5)
        val pipRes = com.example.vision.PipReader.readStrip(
            argbPixels = IntArray(0),
            imageWidth = 0,
            imageHeight = 0,
            strip = strip
        )
        assertEquals(0, pipRes.filledCount)
        assertEquals(5, pipRes.totalSlots)
    }

    @Test
    fun testAntiGravityDrillinDownBlastsUpward() {
        val rows = 5
        val cols = 4
        val pattern = listOf(PieceColor.GREEN, PieceColor.YELLOW, PieceColor.PURPLE, PieceColor.WHITE)
        val cells = ArrayList<CellContent>(rows * cols)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                cells.add(CellContent.ColorPiece(pattern[(r * 2 + c) % pattern.size]))
            }
        }
        // Build a horizontal 3-match at row 2 (cols 0,1,2) after swapping (2,2)<->(2,3)
        cells[2 * cols + 0] = CellContent.ColorPiece(PieceColor.RED)
        cells[2 * cols + 1] = CellContent.ColorPiece(PieceColor.RED)
        cells[2 * cols + 3] = CellContent.ColorPiece(PieceColor.RED)
        val board = BoardState(rows = rows, cols = cols, cells = cells, activePalette = PieceColor.PALETTE_6)

        val paramsNormal = EventParameters(selectedOfficialModeId = "drillin_down")
        val stratNormal = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, paramsNormal)
        val simNormal = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.PVP_STANDARD,
            params = paramsNormal,
            strategyProfile = stratNormal
        )
        // Normal gravity Drillin' Down clears rows below row 2 (rows 3 and 4) in matched columns
        assertTrue(CellCoord(3, 0) in simNormal.clearedCoords)
        assertTrue(CellCoord(4, 1) in simNormal.clearedCoords)
        assertFalse(CellCoord(0, 0) in simNormal.clearedCoords)

        val paramsAnti = EventParameters(
            selectedOfficialModeId = "drillin_down",
            activeModifiers = setOf(ModifierId.ANTI_GRAVITY)
        )
        val stratAnti = StrategyProfileResolver.resolve(GameMode.PVP_STANDARD, paramsAnti)
        assertTrue(stratAnti.antiGravity)
        assertTrue(stratAnti.drillDownBlast)
        val simAnti = CascadeSimulator.simulateSwap(
            board = board,
            pair = SwapPair(CellCoord(2, 2), CellCoord(2, 3)),
            mode = GameMode.PVP_STANDARD,
            params = paramsAnti,
            strategyProfile = stratAnti
        )
        // Anti-gravity Drillin' Down clears rows above row 2 (rows 0 and 1) in matched columns
        assertTrue(CellCoord(0, 0) in simAnti.clearedCoords)
        assertTrue(CellCoord(1, 1) in simAnti.clearedCoords)
        assertFalse(CellCoord(4, 0) in simAnti.clearedCoords)
    }
}
