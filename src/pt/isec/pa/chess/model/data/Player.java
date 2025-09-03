package pt.isec.pa.chess.model.data;

import java.io.Serializable;

public class Player implements Serializable{
    private static final long serialVersionUID = 1L;
    private Color color;
    private String name;

    public Player(Color color){
        this(color, (color == Color.WHITE ? "White Piece Player" : "Black Piece Player"));
    }
    public Player(Color color, String name){
        this.color = color;
        this.name = name;
    }

    public Color getColor(){
        return color;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString(){
        return "(" + (color == Color.WHITE ? "WHITE" : "BLACK") + ", " + name + ")";
    }
}
