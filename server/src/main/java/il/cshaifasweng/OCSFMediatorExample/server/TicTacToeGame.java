package il.cshaifasweng.OCSFMediatorExample.server;

import java.util.Arrays;

import il.cshaifasweng.OCSFMediatorExample.entities.GameState;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Mark;
import il.cshaifasweng.OCSFMediatorExample.entities.GameState.Phase;

final class TicTacToeGame {
    private static final int[][] WINNING_LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };

    private final char[] board = new char[9];
    private Phase phase = Phase.WAITING;
    private Mark turn;
    private Mark winner;
    private int moves;

    TicTacToeGame() {
        Arrays.fill(board, ' ');
    }

    void start(Mark firstTurn) {
        turn = firstTurn;
        phase = Phase.PLAYING;
    }

    String play(Mark player, int cell) {
        if (phase != Phase.PLAYING) {
            return "There is no game in progress.";
        }
        if (player != turn) {
            return "Wait for your turn.";
        }
        if (cell < 0 || cell >= board.length) {
            return "Choose a cell on the board.";
        }
        if (board[cell] != ' ') {
            return "That cell is already occupied.";
        }

        char mark = player.name().charAt(0);
        board[cell] = mark;
        moves++;
        if (hasWon(mark)) {
            phase = Phase.WON;
            winner = player;
            turn = null;
        } else if (moves == board.length) {
            phase = Phase.DRAW;
            turn = null;
        } else {
            turn = turn.opposite();
        }
        return null;
    }

    void abandon() {
        if (phase == Phase.PLAYING) {
            phase = Phase.ABANDONED;
            turn = null;
        }
    }

    GameState snapshot(Mark player) {
        return new GameState(new String(board), phase, player, turn, winner);
    }

    private boolean hasWon(char mark) {
        for (int[] line : WINNING_LINES) {
            if (board[line[0]] == mark && board[line[1]] == mark && board[line[2]] == mark) {
                return true;
            }
        }
        return false;
    }
}
