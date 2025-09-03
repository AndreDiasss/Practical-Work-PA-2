package pt.isec.pa.chess.model.data;

import java.io.*;

public class ChessGameSerialization {

    //Construtor privado para prevenir instanciação
    private ChessGameSerialization(){}

    public static void serialize(ChessGame game, String fileName) throws IOException {
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(game);
        }
    }

    public static ChessGame deserialize(String fileName) throws IOException, ClassNotFoundException {
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            return (ChessGame) ois.readObject();
        }
    }
}
