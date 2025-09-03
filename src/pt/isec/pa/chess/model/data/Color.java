package pt.isec.pa.chess.model.data;

public enum Color {WHITE, BLACK;
    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
};
