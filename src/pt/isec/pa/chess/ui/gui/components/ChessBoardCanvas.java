package pt.isec.pa.chess.ui.gui.components;
import java.util.List;
import java.awt.*;
import java.util.Optional;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import pt.isec.pa.chess.model.ChessGameManager;
import pt.isec.pa.chess.model.data.Position;
import pt.isec.pa.chess.model.data.pieces.PieceType;
import pt.isec.pa.chess.ui.gui.ImageManager;
import javafx.scene.text.Font;
import javafx.geometry.VPos;

public class ChessBoardCanvas extends Canvas {
    private ChessGameManager gameManager;

    private Position selectedPosition = null;

    public ChessBoardCanvas(ChessGameManager gameManager) {
        this.gameManager = gameManager;
        createViews();
        registerHandlers();
        update();
    }

    private void createViews()
    {
        setWidth(500);
        setHeight(500);
    }

    private void registerHandlers()
    {
        setOnMouseClicked(this::handleMouseClick);
        gameManager.addPropertyChangeListener(ChessGameManager.PROPERTY_BOARD_STATE, evt -> update());
        gameManager.addPropertyChangeListener(ChessGameManager.PROPERTY_GAME_STATE, evt -> update());
        gameManager.addPropertyChangeListener(ChessGameManager.PROPERTY_NEW_GAME, evt -> update());
    }

    private void update()
    {
        drawBoard();
    }

    private void handleMouseClick(MouseEvent e) {
        int chessBoardSize = gameManager.getBoardSize();
        double width = getWidth();
        double height = getHeight();
        double margin = 40;
        double boardSize = Math.min(width - 2*margin, height - 2*margin);
        double squareSize = boardSize / chessBoardSize;
        double offsetX = (width - boardSize) / 2;
        double offsetY = (height - boardSize) / 2;

        double adjustedX = e.getX() - offsetX;
        double adjustedY = e.getY() - offsetY;

        int col = (int) (adjustedX / squareSize);
        int row = chessBoardSize - 1 - (int) (adjustedY / squareSize);

        Position clicked = new Position(col, row);

        if (selectedPosition == null){
            String pieceText = gameManager.getPieceAt(clicked);
            if(pieceText != null && !pieceText.isEmpty()){
                selectedPosition = clicked;

                if (gameManager.isLearningMode() && gameManager.isShowPossibleMoves()) {
                    List<Position> possibleMoves = gameManager.getPossibleMoves(clicked);
                    drawBoard();
                    highlightPossibleMoves(possibleMoves);
                }
            }
        } else {
            //    Antes de mover, verificamos se a peça selecionada era um peão:
            String pieceTextAntes = gameManager.getPieceAt(selectedPosition);
            boolean wasPawn = false;
            if (!pieceTextAntes.isEmpty()) {
                // Convenção: texto de um peão branco é "P", de peão preto é "p".
                char letra = pieceTextAntes.charAt(0);
                wasPawn = (letra == 'P' || letra == 'p');
            }

            boolean moveOK = gameManager.movePiece(selectedPosition, clicked);

            // 3) Se o movimento foi bem-sucedido e era um Pawn que chegou à última fileira,
            //    abrir diálogo de promoção.
            if (moveOK && wasPawn) {
                int destinoRow = clicked.getRow();
                // Para peão branco, última fileira é row == 7. Para preto, row == 0.
                // Podemos verificar a cor do turno anterior (como movePiece já trocou o turn)
                // ou simplesmente checar se o peão está na fileira final:
                if (destinoRow == 7 || destinoRow == 0) {
                    // 3.1) Mostrar diálogo para escolha de peça:
                    ChoiceDialog<String> dialog = new ChoiceDialog<>("Queen",
                            "Queen", "Rook", "Bishop", "Knight");
                    dialog.setTitle("Pawn Promotion");
                    dialog.setHeaderText("Your pawn has reached the last row!");
                    dialog.setContentText("Choose the piece to promote:");

                    // Mostra o diálogo e aguarda resposta:
                    Optional<String> resultado = dialog.showAndWait();
                    if (resultado.isPresent()) {
                        PieceType escolhido;
                        switch (resultado.get()) {
                            case "Rook"   -> escolhido = PieceType.ROOK;
                            case "Bishop" -> escolhido = PieceType.BISHOP;
                            case "Knight" -> escolhido = PieceType.KNIGHT;
                            default       -> escolhido = PieceType.QUEEN;
                        }
                        // 3.2) Chama o método de promoção no gameManager:
                        gameManager.promotePawn(clicked, escolhido);
                    }
                }
            }

            // 4) Em qualquer caso, limpar a seleção e redesenhar
            selectedPosition = null;
            drawBoard();
        }
    }

    private void highlightPossibleMoves(List<Position> moves) {
        GraphicsContext gc = getGraphicsContext2D();
        double width = getWidth();
        double height = getHeight();
        double margin = 40;
        double boardSize = Math.min(width - 2 * margin, height - 2 * margin);
        int chessBoardSize = gameManager.getBoardSize();
        double squareSize = boardSize / chessBoardSize;
        double offsetX = (width - boardSize) / 2;
        double offsetY = (height - boardSize) / 2 + 15;
        for (Position move : moves) {
            double x = offsetX + move.getColumn() * squareSize;
            double y = offsetY + (chessBoardSize - 1 - move.getRow()) * squareSize;
            gc.setFill(javafx.scene.paint.Color.color(1.0, 1.0, 0.0, 0.5)); // Yellow with 50% transparency
            gc.fillRect(x, y, squareSize, squareSize);
        }
    }

    private void clearHighlights() {
        drawBoard(); // Redraw the board to clear highlights
    }

    private void drawBoard(){
        int chessBoardSize = gameManager.getBoardSize();
        double width = getWidth();
        double height = getHeight();

        double margin = 40;
        double boardSize = Math.min(width - 2*margin, height - 2*margin);
        double squareSize = boardSize / chessBoardSize;

        // offset para centrar o board com labels
        double offsetX = (width - boardSize) / 2;
        double offsetY = (height - boardSize) / 2 + 15;

        GraphicsContext gc = getGraphicsContext2D();

        //dar clear ao nome do jogador e ao vencedor
        gc.clearRect(offsetX, offsetY - 55, boardSize, 30);
        gc.clearRect(offsetX + 190, offsetY - 150, boardSize, 30);

        //Fundo do tabuleiro
        for(int row = 0; row < chessBoardSize; row++){
            for(int col = 0; col < chessBoardSize; col++){
                boolean lightSquare = (row + col) % 2 == 0;
                gc.setFill(lightSquare ? Color.GRAY: Color.BEIGE );
                gc.fillRect(offsetX + col*squareSize, offsetY + (chessBoardSize - 1 - row)*squareSize, squareSize, squareSize);
            }
        }

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial",16));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        // Desenhar as labels das colunas
        for (int col = 0; col < chessBoardSize; col++) {
            char columnLabel = (char)('a' + col);
            double x = offsetX + col * squareSize + squareSize / 2;
            gc.fillText(String.valueOf(columnLabel), x, offsetY - 15);
            gc.fillText(String.valueOf(columnLabel), x, offsetY + boardSize + 15);
        }

        // Desenhar as labels das linhas
        for (int row = 0; row < chessBoardSize; row++) {
            int rowLabel = chessBoardSize - row;
            double y = offsetY + row * squareSize + squareSize / 2;
            gc.fillText(String.valueOf(rowLabel), offsetX - 15, y);
            gc.fillText(String.valueOf(rowLabel), offsetX + boardSize + 15, y);
        }

        //Desenhar as peças de xadrez
        for (int row = 0; row < chessBoardSize; row++) {
            for (int col = 0; col < chessBoardSize; col++) {
                Position pos = new Position(col, row);
                String piece = gameManager.getPieceAt(pos);
                if(!piece.isEmpty()){
                    drawPiece(gc,piece,col,row,squareSize, offsetX, offsetY);
                }
            }
        }


        if (gameManager.isGameOver()) {
            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));

            double textX = offsetX + 190;
            double textY = offsetY - 40;

            // "Winner:" em preto
            gc.setFill(Color.BLACK);
            gc.fillText("Winner:", textX - 40, textY);

            // vencedor em vermelho
            gc.setFill(Color.RED);
            gc.fillText(gameManager.getWinner() , textX + 90, textY);
    }else {
            //Mostrar quem é o jogador atual
            gc.setFill(Color.BLACK);
            gc.setTextAlign(TextAlignment.LEFT);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 13));
            gc.setTextBaseline(VPos.TOP);
            gc.fillText("Current Turn: " + gameManager.getCurrentTurn(), offsetX + 135, offsetY - 55);
        }

    }

    private void drawPiece(GraphicsContext gc, String piece, int col, int row, double squareSize, double offsetX, double offsetY){
        int chessBoardSize = gameManager.getBoardSize();
        if (piece == null || piece.isEmpty()) return;

        char letter = piece.charAt(0);
        System.out.println("Peça recebida: '" + letter + "'");

        String imageName = switch (letter) {
            case 'P' -> "pawnW.png";
            case 'p' -> "pawnB.png";
            case 'R' -> "rookW.png";
            case 'r' -> "rookB.png";
            case 'N' -> "knightW.png";
            case 'n' -> "knightB.png";
            case 'B' -> "bishopW.png";
            case 'b' -> "bishopB.png";
            case 'Q' -> "queenW.png";
            case 'q' -> "queenB.png";
            case 'K' -> "kingW.png";
            case 'k' -> "kingB.png";
            default -> null;
        };

        var img = ImageManager.getImage(imageName);
        if(img != null){
            double x = offsetX + col * squareSize + squareSize * 0.1;
            double y = offsetY + (chessBoardSize - 1 - row) * squareSize + squareSize * 0.1;
            double size = squareSize * 0.8;
            gc.drawImage(img, x, y, size, size);
        }
        System.out.println(gameManager.toString());
    }

    public void clear() {
        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, getWidth(), getHeight());
        selectedPosition = null;
        update();
    }
}
