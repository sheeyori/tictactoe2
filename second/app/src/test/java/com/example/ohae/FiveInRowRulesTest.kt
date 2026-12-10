package com.example.ohae

import com.example.ohae.domain.*
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class FiveInRowRulesTest {
    @Test fun fourNeverWinsOnNewFiveByFiveInAnyDirectionForEitherMark() {
        for (mark in "XO") for (row in 0..4) for (col in 0..4) {
            for ((dr, dc) in listOf(0 to 1, 1 to 0, 1 to 1, 1 to -1)) {
                if (row+3*dr !in 0..4 || col+3*dc !in 0..4) continue
                val board = CharArray(25) { '_' }
                repeat(4) { board[(row+it*dr)*5+col+it*dc] = mark }
                assertEquals(Outcome.IN_PROGRESS, GameEngine.outcome(board.concatToString()))
                assertEquals(4, GameEngine.winningCells(board.concatToString(), 4).size)
            }
        }
    }

    @Test fun newReplayContinuesAfterFourAndEndsExactlyAtFive() {
        val frames = MatchReplay.boards("051627384", 5)
        assertEquals(Outcome.IN_PROGRESS, GameEngine.outcome(frames[7]))
        assertEquals(Outcome.IN_PROGRESS, GameEngine.outcome(frames[8]))
        assertEquals(Outcome.WIN, GameEngine.outcome(frames.last()))
        assertEquals(listOf(0,1,2,3,4), GameEngine.winningCells(frames.last()))
        assertThrows(IllegalArgumentException::class.java) { GameEngine.play(frames.last(),9,'O') }
        assertThrows(IllegalArgumentException::class.java) { MatchReplay.boards("0516273849",5) }
    }

    @Test fun legacyReplayRetainsFourWhileNewGamesRequireTheirBoardSize() {
        assertEquals(listOf(3,4,5), (3..5).map(GameEngine::winLength))
        val old = MatchReplay.boards("0516273",5,4).last()
        assertEquals(Outcome.WIN,GameEngine.outcome(old,4))
        assertEquals(Outcome.IN_PROGRESS,GameEngine.outcome(old))
        assertThrows(IllegalArgumentException::class.java) { MatchReplay.boards("05162738",5,4) }
        assertThrows(IllegalArgumentException::class.java) { GameEngine.outcome(old,3) }
    }

    @Test fun botWinsAndBlocksAtFifthCellAndEasyNeverStopsAtFour() {
        val win = "OOOO_"+"XXXX_"+"X____"+"_____"+"_____"
        val threat = "XXXX_"+"OOO__"+"_____"+"_____"+"_____"
        for (level in listOf(Difficulty.MEDIUM,Difficulty.HARD)) {
            assertEquals(4,GameEngine.chooseMove(win,level))
            assertEquals(4,GameEngine.chooseMove(threat,level))
        }
        assertNotNull(GameEngine.chooseMove(threat,Difficulty.EASY,Random(1)))
        assertEquals(GameSound.MOVE_X, GameFeedback.sound("XXX__OOO"+"_".repeat(17),
            "XXXX_OOO"+"_".repeat(17),GameMode.LOCAL))
    }
}
