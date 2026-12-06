package il.cshaifasweng.OCSFMediatorExample.server;

import static il.cshaifasweng.OCSFMediatorExample.entities.GameState.Mark.O;
import static il.cshaifasweng.OCSFMediatorExample.entities.GameState.Mark.X;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Mark;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Phase;

public class TicTacToeGameTest {
    @Test
    public void rejectsIllegalMovesWithoutChangingState() {
        var game = new TicTacToeGame();
        assertNotNull(game.play(X, 0));
        game.start(O);
        var initialState = game.snapshot(O);

        assertNotNull(game.play(X, 0));
        assertNotNull(game.play(O, -1));
        assertNotNull(game.play(O, 9));
        assertEquals(initialState, game.snapshot(O));

        assertNull(game.play(O, 0));
        var afterMove = game.snapshot(X);
        assertNotNull(game.play(X, 0));
        assertEquals(afterMove, game.snapshot(X));
        assertEquals('O', afterMove.board().charAt(0));
        assertEquals(X, afterMove.turn());
    }

    @Test
    public void detectsWinAndRejectsFurtherMoves() {
        var game = new TicTacToeGame();
        game.start(O);
        play(game, O, 0, 1, 4, 2, 8);

        var result = game.snapshot(X);
        assertEquals(Phase.WON, result.phase());
        assertEquals(O, result.winner());
        assertNull(result.turn());
        assertNotNull(game.play(X, 3));
        assertEquals(result, game.snapshot(X));
    }

    @Test
    public void detectsDrawOnFullBoard() {
        var game = new TicTacToeGame();
        game.start(X);
        play(game, X, 0, 1, 2, 4, 3, 5, 7, 6, 8);

        var result = game.snapshot(X);
        assertEquals(Phase.DRAW, result.phase());
        assertNull(result.turn());
        assertNull(result.winner());
    }

    private void play(TicTacToeGame game, Mark mark, int... cells) {
        for (int cell : cells) {
            assertNull(game.play(mark, cell));
            mark = mark.opposite();
        }
    }
}
