package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** A player's view of the board. Spaces represent empty cells. */
public record GameState(String board, Phase phase, Mark yourMark, Mark turn, Mark winner)
        implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Phase {
        WAITING, PLAYING, WON, DRAW, ABANDONED, FULL
    }

    public enum Mark {
        X, O;

        public Mark opposite() {
            return this == X ? O : X;
        }
    }
}
