package pt.isec.pa.chess.model.data;

import java.io.Serial;
import java.io.Serializable;

public class Position implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int column;
    private final int row;

    //Coluna e depois linha porque no xadrez a notação é ColunaLinha (i.e. E8)
    public Position(int column, int row) {
        this.column = column;
        this.row = row;
    }

    public int getColumn() {
        return column;
    }

    public int getRow() {
        return row;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Position position = (Position) obj;

        return column == position.getColumn() && row == position.getRow();
    }

    @Override
    public int hashCode() {
        return 31 * column + row;
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + column) + (row + 1);
    }
}
