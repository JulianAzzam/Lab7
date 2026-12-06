package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/** A cell index from 0 to 8, in row-major order. */
public record Move(int cell) implements Serializable {
    private static final long serialVersionUID = 1L;
}
