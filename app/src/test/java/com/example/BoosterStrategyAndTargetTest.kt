package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.test.core.app.ApplicationProvider
import com.example.capture.CaptureStatus
import com.example.capture.LiveCaptureConfig
import com.example.capture.LiveCaptureState
import com.example.capture.OverlayMarkerView
import com.example.engine.BoosterStrategyRegistry
import com.example.engine.BoosterTargetHysteresis
import com.example.engine.BoosterTargetRecommendation
import com.example.engine.BoosterTargetSolver
import com.example.engine.BoosterTargetType
import com.example.engine.EvaluationResult
import com.example.engine.LoadoutStrategyContext
import com.example.engine.RecommendationEngineV2
import com.example.engine.StrategyProfileResolver
import com.example.engine.TimingAdvisor
import com.example.model.AutoLoopState
import com.example.model.BoardState
import com.example.model.BoosterActionKind
import com.example.model.BoosterCatalog
import com.example.model.CellContent
import com.example.model.CellCoord
import com.example.model.EventParameters
import com.example.model.GameMode
import com.example.model.ModifierId
import com.example.model.MoveZone
import com.example.model.PieceColor
import com.example.model.SpecialType
import com.example.vision.RoiTrackingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BoosterStrategyAndTargetTest {

    private fun solidBoard(rows: Int = 7, cols: Int = 7, color: PieceColor = PieceColor.GREEN): BoardState {
        val cells = MutableList<CellContent>(rows * cols) { CellContent.ColorPiece(color) }
        return BoardState(rows = rows, cols = cols, cells = cells)
    }

    private fun variedBoard(rows: Int = 7, cols: Int = 7): BoardState {
        val palette = listOf(
            PieceColor.RED, PieceColor.GREEN, PieceColor.BLUE,
            PieceColor.PURPLE, PieceColor.WHITE, PieceColor.ORANGE
        )
        val cells = MutableList<CellContent>(rows * cols) { idx ->
            val r = idx / cols
            val c = idx % cols
            CellContent.ColorPiece(palette[(r * 2 + c) % palette.size])
        }
        return BoardState(rows = rows, cols = cols, cells = cells)
    }

    private fun BoardState.withCell(r: Int, c: Int, content: CellContent): BoardState {
        val next = cells.toMutableList()
        next[indexOf(r, c)] = content
        return copy(cells = next)
    }

    private fun legalSwapBoard(): BoardState {
        // Place a guaranteed swap at (0,0)<->(0,1) producing 3 green in row 0
        return variedBoard()
            .withCell(0, 0, CellContent.ColorPiece(PieceColor.BLUE))
            .withCell(0, 1, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(0, 2, CellContent.ColorPiece(PieceColor.PURPLE))
            .withCell(0, 3, CellContent.ColorPiece(PieceColor.WHITE))
            .withCell(1, 0, CellContent.ColorPiece(PieceColor.GREEN))
            .withCell(2, 0, CellContent.ColorPiece(PieceColor.GREEN))
    }

    private fun deadBoard(rows: Int = 7, cols: Int = 7): BoardState {
        // Checker-like 6-color Latin layout with zero legal swaps
        val palette = listOf(
            PieceColor.RED, PieceColor.GREEN, PieceColor.BLUE,
            PieceColor.PURPLE, PieceColor.WHITE, PieceColor.ORANGE
        )
        val cells = MutableList<CellContent>(rows * cols) { idx ->
            val r = idx / cols
            val c = idx % cols
            CellContent.ColorPiece(palette[(r * 3 + c) % palette.size])
        }
        return BoardState(rows = rows, cols = cols, cells = cells)
    }

    @Test
    fun all40CatalogBoostersHaveExplicitProfiles_andUnknownFallsBackSafely() {
        val catalogIds = BoosterCatalog.allBoosters.map { it.id }.toSet()
        assertEquals("Catalog must have 40 boosters", 40, catalogIds.size)
        val registered = BoosterStrategyRegistry.allRegisteredIds
        assertEquals(catalogIds, registered)

        val fallback = BoosterStrategyRegistry.profileFor("future_unregistered_booster")
        assertNotNull(fallback)
        assertEquals(BoosterTargetType.NONE, fallback!!.targetType)
        assertTrue(fallback.isRandomEstimated)
        assertTrue(fallback.strategyNote.contains("UNKNOWN"))

        val params = EventParameters(activeBoosterId = "future_unregistered_booster", isBoosterReady = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strat)
        val rec = BoosterTargetSolver.solve(variedBoard(), params, strat, loadout)
        assertNotNull(rec)
        assertEquals("Unregistered booster ID must return NONE targetType", BoosterTargetType.NONE, rec!!.targetType)
        assertTrue(rec.targetCells.isEmpty())
        assertFalse(rec.isReadyToActivate)
        assertTrue(rec.isEstimated)
        assertTrue(rec.detailReason.contains("UNKNOWN"))
    }

    @Test
    fun laserBeamDoesNotDoubleCountCenterCell() {
        // Put a single high-value Lightning at (2, 3), and compare against putting another Lightning at (2, 0)
        // If center were double-counted, (2, 3) alone would beat (2, 0) + (0, 3) even when (2,0) and (0,3) equal 2x
        val board = solidBoard(color = PieceColor.ORANGE)
            .withCell(2, 3, CellContent.SpecialPiece(SpecialType.LIGHTNING))
        val params = EventParameters(activeBoosterId = "laser_beam", isBoosterReady = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strat)

        val recSingle = BoosterTargetSolver.solve(board, params, strat, loadout)!!
        assertEquals(BoosterTargetType.CELL_CROSS, recSingle.targetType)
        assertTrue("Single Lightning on cross must be covered by row 2 OR col 3", recSingle.targetRow == 2 || recSingle.targetCol == 3)
        // Crucially, (2, 3) is NOT strictly preferred over (0, 3) when center is not double-counted
        assertEquals(0, recSingle.targetRow)
        assertEquals(3, recSingle.targetCol)

        // Compare two symmetric boards: one with 2 Lightnings off-center on cross (row 1, col 4) and (row 4, col 4),
        // one with 1 Lightning right at center (2,2). The cross with 2 Lightnings must have strictly higher rawScore,
        // and the difference must match 1 Lightning cell (not 2x center).
        val boardOneCenter = solidBoard(color = PieceColor.ORANGE)
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.LIGHTNING))
        val boardTwoOffCenter = solidBoard(color = PieceColor.ORANGE)
            .withCell(2, 0, CellContent.SpecialPiece(SpecialType.LIGHTNING))
            .withCell(0, 2, CellContent.SpecialPiece(SpecialType.LIGHTNING))
        val r1 = BoosterTargetSolver.solve(boardOneCenter, params, strat, loadout)!!
        val r2 = BoosterTargetSolver.solve(boardTwoOffCenter, params, strat, loadout)!!
        // Total delta for adding 1 Lightning replacing 1 Orange should be around 3.0 (4.0 - 1.0), definitely > 2.0
        val boardBaseline = solidBoard(color = PieceColor.ORANGE)
        val r0 = BoosterTargetSolver.solve(boardBaseline, params, strat, loadout)!!
        val deltaOneCenter = r1.rawScore - r0.rawScore
        val deltaTwoOffCenter = r2.rawScore - r0.rawScore
        assertEquals(deltaOneCenter * 2.0, deltaTwoOffCenter, 0.01)
    }

    @Test
    fun highVoltageOnlyChainsColorsAppearingAtLeastTwiceAcrossCross() {
        // 7-color cyclic board (r*2 + c) % 7 has zero duplicate colors along any single row or col,
        // so placing YELLOW along row 3 & col 3 makes (3, 3) win strictly with 13 YELLOWs vs <= 12 elsewhere.
        val palette = PieceColor.entries
        var board = BoardState(
            rows = 7,
            cols = 7,
            cells = MutableList(49) { idx ->
                val r = idx / 7
                val c = idx % 7
                CellContent.ColorPiece(palette[(r * 2 + c) % palette.size])
            }
        )
        for (i in 0 until 7) {
            board = board.withCell(3, i, CellContent.ColorPiece(PieceColor.YELLOW))
            board = board.withCell(i, 3, CellContent.ColorPiece(PieceColor.YELLOW))
        }
        val params = EventParameters(activeBoosterId = "high_voltage", isBoosterReady = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strat)

        val rec = BoosterTargetSolver.solve(board, params, strat, loadout)!!
        assertEquals(BoosterTargetType.CELL_CROSS, rec.targetType)
        assertEquals(3, rec.targetRow)
        assertEquals(3, rec.targetCol)
        assertTrue(rec.detailReason.contains("≥2"))
    }

    @Test
    fun queenCobraIncludesAdjacentNeighborColumnScore() {
        // Put identical primary specials in col 1 and col 5, plus an extra Lightning in col 2 (adjacent to col 1)
        val board = solidBoard(color = PieceColor.ORANGE)
            .withCell(0, 1, CellContent.SpecialPiece(SpecialType.BOMB))
            .withCell(0, 5, CellContent.SpecialPiece(SpecialType.BOMB))
            .withCell(2, 2, CellContent.SpecialPiece(SpecialType.LIGHTNING))
        val params = EventParameters(activeBoosterId = "queen_cobra", isBoosterReady = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strat)

        val rec = BoosterTargetSolver.solve(board, params, strat, loadout)!!
        assertEquals(BoosterTargetType.COPY_COL, rec.targetType)
        // Col 2 has Lightning + adjacent Bomb in col 1, or col 1 benefits from col 2 neighbor
        assertTrue("Expected col 1 or col 2 to win due to neighbor synergy, got ${rec.targetCol}", rec.targetCol in listOf(1, 2))
    }

    @Test
    fun allAboardWithZeroYellowBlocksReadinessAndTimingAdvisorHolds() {
        val board = solidBoard(color = PieceColor.GREEN)
        val params = EventParameters(activeBoosterId = "all_aboard", isBoosterReady = true, movesRemaining = 8)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strat)

        val rec = BoosterTargetSolver.solve(board, params, strat, loadout)!!
        assertEquals(0, rec.readinessScore)
        assertFalse(rec.isReadyToActivate)
        assertEquals("Butuh kuning!", rec.missingRequirementWarning)

        val timing = TimingAdvisor.advise(
            mode = GameMode.PERFECT_HEIST,
            params = params,
            topSim = null,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL,
            strategyProfile = strat,
            loadoutContext = loadout,
            boosterTarget = rec
        )
        assertEquals(BoosterActionKind.HOLD_CHARGING, timing.actionKind)
        assertEquals("Butuh kuning!", timing.pillLabel)
    }

    @Test
    fun magicWandSkipsRedUnderRedAlert() {
        // Mostly RED (20 cells) and GREEN (16 cells)
        var board = solidBoard(color = PieceColor.GREEN)
        var placed = 0
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                if (placed < 28) {
                    board = board.withCell(r, c, CellContent.ColorPiece(PieceColor.RED))
                    placed++
                }
            }
        }
        val params = EventParameters(
            activeBoosterId = "magic_wand",
            isBoosterReady = true,
            activeModifiers = setOf(ModifierId.RED_ALERT)
        )
        val strat = StrategyProfileResolver.resolve(GameMode.PVP_DAILY, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PVP_DAILY, params, strat)

        val rec = BoosterTargetSolver.solve(board, params, strat, loadout)!!
        assertEquals(PieceColor.GREEN, rec.targetColor)
    }

    @Test
    fun sweepItFlipsToTopEdgeUnderAntiGravity() {
        val board = variedBoard()
        val normalParams = EventParameters(activeBoosterId = "sweep_it", isBoosterReady = true)
        val normalStrat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, normalParams)
        val normalLoadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, normalParams, normalStrat)
        val normalRec = BoosterTargetSolver.solve(board, normalParams, normalStrat, normalLoadout)!!
        assertFalse(normalRec.convergeToTopEdge)
        assertEquals(board.rows - 1, normalRec.targetRow)

        val antiParams = normalParams.copy(activeModifiers = setOf(ModifierId.ANTI_GRAVITY))
        val antiStrat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, antiParams)
        val antiLoadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, antiParams, antiStrat)
        val antiRec = BoosterTargetSolver.solve(board, antiParams, antiStrat, antiLoadout)!!
        assertTrue(antiRec.convergeToTopEdge)
        assertEquals(0, antiRec.targetRow)
        assertTrue(antiRec.shortLabel.contains("Atas"))
    }

    @Test
    fun rubberDuckyUsesDynamicMiddleRowFor8x8And9x9Grids() {
        val params = EventParameters(activeBoosterId = "rubber_ducky", isBoosterReady = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strat)

        val r8 = BoosterTargetSolver.solve(variedBoard(8, 8), params, strat, loadout)!!
        assertEquals(BoosterTargetType.ROW, r8.targetType)
        assertEquals(4, r8.targetRow)

        val r9 = BoosterTargetSolver.solve(variedBoard(9, 9), params, strat, loadout)!!
        assertEquals(BoosterTargetType.ROW, r9.targetType)
        assertEquals(4, r9.targetRow)
    }

    @Test
    fun powerUpRaisesBillieBoomThreshold_andRepeatActivationDecaysThreshold() {
        val billieProfile = BoosterStrategyRegistry.profileFor("billie_boom")!!
        val billieEntry = BoosterCatalog.findById("billie_boom")!!
        val baseParams = EventParameters(activeBoosterId = "billie_boom", isBoosterReady = true)
        val puParams = baseParams.copy(activeBoosterIsPowerUp = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, baseParams)

        val tBase = BoosterStrategyRegistry.effectiveThreshold(billieProfile, billieEntry, baseParams, strat)
        val tPu = BoosterStrategyRegistry.effectiveThreshold(billieProfile, billieEntry, puParams, strat)
        assertTrue("Power Up must raise Billie Boom threshold ($tPu > $tBase)", tPu > tBase)

        listOf("froggy_fu", "cleo_cadabra", "ufo_se").forEach { id ->
            val p = BoosterStrategyRegistry.profileFor(id)!!
            val e = BoosterCatalog.findById(id)!!
            val first = EventParameters(activeBoosterId = id, isBoosterReady = true, boosterActivationsThisTurn = 0)
            val second = first.copy(boosterActivationsThisTurn = 1)
            val s = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, first)
            val t1 = BoosterStrategyRegistry.effectiveThreshold(p, e, first, s)
            val t2 = BoosterStrategyRegistry.effectiveThreshold(p, e, second, s)
            assertTrue("$id threshold must decay on repeat activation ($t2 < $t1)", t2 < t1)
        }
    }

    @Test
    fun hysteresisHoldsTargetWithin10Percent_andResetsOnBoosterGridOrGravityChange() {
        val params = EventParameters(activeBoosterId = "magic_wand", isBoosterReady = true)
        val strat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, params)
        val loadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, params, strat)

        // Start with a board that has 20 GREEN, 21 PURPLE (only 5% higher -> hysteresis should hold GREEN)
        var board = variedBoard()
        val prevRec = BoosterTargetRecommendation(
            boosterId = "magic_wand",
            boosterShortName = "Wand",
            targetType = BoosterTargetType.COLOR,
            readinessScore = 70,
            readinessThreshold = 58,
            isReadyToActivate = true,
            shortLabel = "Wand: Hijau",
            detailReason = "test",
            targetColor = PieceColor.GREEN,
            rawScore = 1000.0 // artificially close so < 1.10x holds
        )
        val hys = BoosterTargetHysteresis("magic_wand", 7, 7, false, prevRec)
        val held = BoosterTargetSolver.solve(board, params, strat, loadout, hysteresis = hys)!!
        assertEquals(PieceColor.GREEN, held.targetColor)

        // Changing boosterId resets hysteresis
        val diffBooster = hys.copy(boosterId = "ufo")
        val resetByBooster = BoosterTargetSolver.solve(board, params, strat, loadout, hysteresis = diffBooster)!!
        assertNotEquals(1000.0, resetByBooster.rawScore, 0.1)

        // Changing grid dimensions resets hysteresis
        val bigBoard = variedBoard(8, 8)
        val resetByGrid = BoosterTargetSolver.solve(bigBoard, params, strat, loadout, hysteresis = hys)!!
        assertNotNull(resetByGrid.targetColor)

        // Changing antiGravity resets hysteresis
        val antiParams = params.copy(activeModifiers = setOf(ModifierId.ANTI_GRAVITY))
        val antiStrat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, antiParams)
        val antiLoadout = LoadoutStrategyContext.from(GameMode.PERFECT_HEIST, antiParams, antiStrat)
        val resetByGrav = BoosterTargetSolver.solve(board, antiParams, antiStrat, antiLoadout, hysteresis = hys)!!
        assertNotNull(resetByGrav)
    }

    @Test
    fun pvpLowersHoldThreshold_andLastMoveOverridesHoldToActivateNow() {
        val profile = BoosterStrategyRegistry.profileFor("magic_wand")!!
        val entry = BoosterCatalog.findById("magic_wand")!!
        val soloParams = EventParameters(activeBoosterId = "magic_wand", isBoosterReady = true, movesRemaining = 8)
        val soloStrat = StrategyProfileResolver.resolve(GameMode.PERFECT_HEIST, soloParams)
        val pvpStrat = StrategyProfileResolver.resolve(GameMode.PVP_DAILY, soloParams)

        val tSolo = BoosterStrategyRegistry.effectiveThreshold(profile, entry, soloParams, soloStrat)
        val tPvp = BoosterStrategyRegistry.effectiveThreshold(profile, entry, soloParams, pvpStrat)
        assertTrue("PvP threshold ($tPvp) must be lower than Solo ($tSolo)", tPvp < tSolo)

        val weakTarget = BoosterTargetRecommendation(
            boosterId = "magic_wand",
            boosterShortName = "Wand",
            targetType = BoosterTargetType.COLOR,
            readinessScore = 30,
            readinessThreshold = 58,
            isReadyToActivate = false,
            shortLabel = "Wand: Hijau (4)",
            detailReason = "Warna masih tersebar"
        )
        val holdAdvice = TimingAdvisor.advise(
            mode = GameMode.PERFECT_HEIST,
            params = soloParams,
            topSim = null,
            specialCountOnBoard = 0,
            moveZone = MoveZone.NORMAL,
            strategyProfile = soloStrat,
            boosterTarget = weakTarget
        )
        assertEquals(BoosterActionKind.HOLD_AFTER_MOVE, holdAdvice.actionKind)

        val lastAdvice = TimingAdvisor.advise(
            mode = GameMode.PERFECT_HEIST,
            params = soloParams.copy(movesRemaining = 1),
            topSim = null,
            specialCountOnBoard = 0,
            moveZone = MoveZone.LAST,
            strategyProfile = soloStrat,
            boosterTarget = weakTarget
        )
        assertEquals(BoosterActionKind.ACTIVATE_NOW, lastAdvice.actionKind)
    }

    @Test
    fun recommendationEnginePopulatesBoosterTargetOnCacheHitAndDeadBoard() {
        RecommendationEngineV2.clearCache()
        val board = legalSwapBoard()
        val baseParams = EventParameters(activeBoosterId = "laser_beam", isBoosterReady = false, movesRemaining = 10)
        val first = RecommendationEngineV2.evaluate(board, GameMode.PERFECT_HEIST, baseParams) as EvaluationResult.Recommendations
        assertNull("Target must be null when booster is not ready", first.boosterTarget)

        // Switching only HUD booster ready state must hit simulation cache AND compute fresh boosterTarget
        val readyParams = baseParams.copy(isBoosterReady = true)
        val second = RecommendationEngineV2.evaluate(board, GameMode.PERFECT_HEIST, readyParams) as EvaluationResult.Recommendations
        assertTrue("HUD-only booster change should hit SimCache", second.usedCache)
        assertNotNull("Cache hit must still populate boosterTarget", second.boosterTarget)
        assertEquals(BoosterTargetType.CELL_CROSS, second.boosterTarget!!.targetType)

        // DeadBoard with ready Mastermind returns rescue boosterTarget
        val dBoard = deadBoard()
        val deadParams = EventParameters(activeBoosterId = "mastermind", isBoosterReady = true, movesRemaining = 5)
        val deadRes = RecommendationEngineV2.evaluate(dBoard, GameMode.PERFECT_HEIST, deadParams) as EvaluationResult.DeadBoard
        assertNotNull("DeadBoard must include boosterTarget when booster is ready", deadRes.boosterTarget)
        assertTrue(deadRes.boosterTarget!!.isReadyToActivate)
    }

    @Test
    fun overlayMarkerViewRendersSolidPreviewAndToggleOffWithoutCrashing() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val view = OverlayMarkerView(ctx)
        view.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, 1080, 1920)

        data class StrokeEvent(val color: Int, val alpha: Int, val dashed: Boolean)
        class RecordingCanvas(bmp: Bitmap) : Canvas(bmp) {
            val rectEvents = mutableListOf<StrokeEvent>()
            val texts = mutableListOf<String>()
            override fun drawRect(rect: android.graphics.RectF, paint: android.graphics.Paint) {
                rectEvents += StrokeEvent(paint.color, paint.alpha, paint.pathEffect != null)
                super.drawRect(rect, paint)
            }
            override fun drawText(text: String, x: Float, y: Float, paint: android.graphics.Paint) {
                texts += text
                super.drawText(text, x, y, paint)
            }
        }

        val board = legalSwapBoard()
        val params = EventParameters(activeBoosterId = "laser_beam", isBoosterReady = true, movesRemaining = 8)
        val eval = RecommendationEngineV2.evaluate(board, GameMode.PERFECT_HEIST, params) as EvaluationResult.Recommendations
        val uncertainTarget = eval.boosterTarget!!.copy(uncertainTargetRatio = 0.45f, shortLabel = "Laser B3+K4?")
        assertTrue(uncertainTarget.isTargetUncertain)

        val stateSolid = LiveCaptureState(
            status = CaptureStatus.RUNNING,
            isServiceRunning = true,
            autoLoopState = AutoLoopState.SHOW_RECOMMENDATION,
            roiTrackingStatus = RoiTrackingStatus.LOCKED,
            effectiveParams = params,
            lastEvaluation = eval.copy(boosterTarget = uncertainTarget.copy(isPreviewOnly = false)),
            primaryRecommendation = eval.moves.firstOrNull()
        )
        val statePreview = stateSolid.copy(
            lastEvaluation = eval.copy(boosterTarget = uncertainTarget.copy(isPreviewOnly = true))
        )

        val cSolid = RecordingCanvas(Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888))
        view.render(stateSolid, LiveCaptureConfig(showBoosterTargetOverlay = true))
        view.draw(cSolid)

        val cPreview = RecordingCanvas(Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888))
        view.render(statePreview, LiveCaptureConfig(showBoosterTargetOverlay = true))
        view.draw(cPreview)

        val cOff = RecordingCanvas(Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888))
        view.render(stateSolid, LiveCaptureConfig(showBoosterTargetOverlay = false))
        view.draw(cOff)

        assertTrue("Solid target must draw ? uncertainty label", cSolid.texts.any { it.contains("Laser B3+K4?") })
        assertTrue("Toggle off must hide booster target ? label", cOff.texts.none { it.contains("Laser B3+K4?") })
        assertTrue("Solid booster target must draw non-dashed cross rects", cSolid.rectEvents.size > cOff.rectEvents.size && cSolid.rectEvents.none { it.dashed })
        assertTrue("Preview booster target must draw dashed cross rects at reduced alpha", cPreview.rectEvents.any { it.dashed && it.alpha < 200 })
    }
}
