package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public record MoveRejected(String reason) implements Serializable {
    private static final long serialVersionUID = 1L;
}
