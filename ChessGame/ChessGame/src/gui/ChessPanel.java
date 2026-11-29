
package gui;

import javax.swing.*;
import java.awt.*;

import board.board;
import board.position;
import pieces.*;

import ai.ChessAI;
import ai.ChessAI.Difficulty;

public class ChessPanel extends JPanel {

    // Backend chess engine
    private final board engine = new board();

    // Computer opponent
    private final ChessAI computer = new ChessAI();

    private boolean aiEnabled = false;
    private boolean aiThinking = false;

    private Difficulty difficulty = Difficulty.EASY;

    private Timer aiTimer;

    // GUI components
    private final JButton[][] squares = new JButton[8][8];

    private final JLabel statusLabel =
        new JLabel("WHITE to move", SwingConstants.CENTER);

    private final JPanel boardPanel =
        new JPanel(new GridLayout(8, 8));

    private final GameHistory history;

    private position selected = null;
    private color currentTurn = color.WHITE;

    private Color lightColor = new Color(238, 238, 210);
    private Color darkColor = new Color(118, 150, 86);

    private int squareSize = 65;

    private boolean gameOver = false;

    private String resultMessage = "";

    // Constructor
    public ChessPanel(GameHistory history) {

        this.history = history;

        setLayout(new BorderLayout());

        statusLabel.setFont(
            new Font("Arial", Font.BOLD, 20)
        );

        statusLabel.setBorder(
            BorderFactory.createEmptyBorder(10, 5, 10, 5)
        );

        add(statusLabel, BorderLayout.NORTH);
        add(boardPanel, BorderLayout.CENTER);

        // Create all 64 chess squares
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                final int row = r;
                final int col = c;

                JButton square = new JButton();

                square.setFont(
                    new Font("Serif", Font.PLAIN, 40)
                );

                square.setForeground(Color.BLACK);
                square.setFocusPainted(false);
                square.setOpaque(true);
                square.setContentAreaFilled(true);
                square.setBorderPainted(false);

                square.setMargin(
                    new Insets(0, 0, 0, 0)
                );

                square.addActionListener(
                    e -> handleClick(row, col)
                );

                squares[r][c] = square;

                boardPanel.add(square);
            }
        }

        // Give the computer a short delay before moving
        aiTimer = new Timer(400, e -> makeAIMove());
        aiTimer.setRepeats(false);

        newGame();
    }

    // Select player versus player or player versus AI
    public void setGameMode(boolean enabled,
                            Difficulty level) {

        aiEnabled = enabled;
        difficulty = level;

        newGame();
    }

    // Restart the game
    public void newGame() {

        aiTimer.stop();

        aiThinking = false;

        engine.setupBoard();

        history.clearHistory();

        currentTurn = color.WHITE;

        selected = null;

        gameOver = false;

        resultMessage = "";

        updateBoard();
    }

    // Handle player mouse input
    private void handleClick(int row, int col) {

        if (gameOver || aiThinking) {
            return;
        }

        // Human cannot control Black in AI mode
        if (aiEnabled && currentTurn == color.BLACK) {
            return;
        }

        position clicked = new position(row, col);

        piece clickedPiece = engine.getPiece(clicked);

        // Select a piece
        if (selected == null) {

            if (clickedPiece != null &&
                clickedPiece.getColor() == currentTurn) {

                selected = clicked;

                updateBoard();
            }

            return;
        }

        // Deselect the selected piece
        if (selected.getRow() == row &&
            selected.getColumn() == col) {

            selected = null;

            updateBoard();

            return;
        }

        // Select another friendly piece
        if (clickedPiece != null &&
            clickedPiece.getColor() == currentTurn) {

            selected = clicked;

            updateBoard();

            return;
        }

        // Attempt the player's move
        boolean moved = movePiece(selected, clicked);

        selected = null;

        updateBoard();

        // Start the computer's turn
        if (moved && aiEnabled &&
            currentTurn == color.BLACK && !gameOver) {

            scheduleAIMove();
        }
    }

    // Validate and execute a move using the backend
    private boolean movePiece(position from, position to) {

        if (gameOver) {
            return false;
        }

        piece moving = engine.getPiece(from);

        piece captured = engine.getPiece(to);

        if (moving == null ||
            moving.getColor() != currentTurn) {

            return false;
        }

        // Backend validates movement and king safety
        if (!engine.movePiece(from, to)) {
            return false;
        }

        String player = currentTurn.toString();

        if (aiEnabled && currentTurn == color.BLACK) {
            player = "Computer";
        }

        // Record the move
        history.addMove(
            player + " " +
            moving.getClass().getSimpleName() +
            ": " + squareName(from) +
            " -> " + squareName(to)
        );

        // Record captures
        if (captured != null) {

            history.addCapture(
                player + " captured " +
                captured.getClass().getSimpleName()
            );
        }

        // Alternate turns
        currentTurn = currentTurn.opposite();

        selected = null;

        checkGameStatus();

        updateBoard();

        return true;
    }

    // Schedule the computer's move
    private void scheduleAIMove() {

        if (!aiEnabled || gameOver ||
            currentTurn != color.BLACK) {

            return;
        }

        aiThinking = true;

        updateBoard();

        aiTimer.restart();
    }

    // Execute the computer's move
    private void makeAIMove() {

        if (!aiEnabled || gameOver ||
            currentTurn != color.BLACK) {

            aiThinking = false;

            updateBoard();

            return;
        }

        ChessAI.Move move = computer.chooseMove(
            engine,
            color.BLACK,
            difficulty
        );

        aiThinking = false;

        if (move == null) {

            checkGameStatus();

            if (!gameOver) {
                gameOver = true;
                resultMessage = "Computer could not find a move.";
            }

            updateBoard();

            return;
        }

        // AI uses the same movement rules as the human
        if (!movePiece(move.from, move.to)) {

            gameOver = true;

            resultMessage = "Computer move failed.";

            JOptionPane.showMessageDialog(
                this,
                resultMessage
            );
        }

        updateBoard();
    }

    // Detect checkmate and stalemate
    private void checkGameStatus() {

        if (engine.isCheckmate(currentTurn)) {

            gameOver = true;

            color winner = currentTurn.opposite();

            if (aiEnabled && winner == color.BLACK) {

                resultMessage = "Checkmate! Computer wins!";

            } else if (aiEnabled && winner == color.WHITE) {

                resultMessage = "Checkmate! You win!";

            } else {

                resultMessage =
                    "Checkmate! " + winner + " wins!";
            }

        } else if (engine.isStalemate(currentTurn)) {

            gameOver = true;

            resultMessage = "Stalemate! Game is a draw.";
        }

        if (gameOver) {

            aiTimer.stop();

            aiThinking = false;

            updateBoard();

            JOptionPane.showMessageDialog(
                this,
                resultMessage,
                "Game Over",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // Undo one backend move
    private boolean undoSingleMove() {

        if (!engine.undoMove()) {
            return false;
        }

        currentTurn = currentTurn.opposite();

        history.undoLastMove();

        return true;
    }

    // Undo moves
    public void undoMove() {

        aiTimer.stop();

        aiThinking = false;

        if (!undoSingleMove()) {
            updateBoard();
            return;
        }

        // In AI mode, undo until it is the human's turn
        if (aiEnabled && currentTurn == color.BLACK) {
            undoSingleMove();
        }

        selected = null;

        gameOver = false;

        resultMessage = "";

        updateBoard();
    }

    // Convert coordinates to chess notation
    private String squareName(position p) {

        char file = (char) ('A' + p.getColumn());

        int rank = 8 - p.getRow();

        return "" + file + rank;
    }

    // Update all chess squares
    private void updateBoard() {

        piece chosen = engine.getPiece(selected);

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                JButton square = squares[r][c];

                position dest = new position(r, c);

                piece p = engine.getPiece(dest);

                square.setText(getSymbol(p));

                // Normal board colors
                if ((r + c) % 2 == 0) {

                    square.setBackground(lightColor);

                } else {

                    square.setBackground(darkColor);
                }

                // Highlight selected square
                if (selected != null &&
                    selected.getRow() == r &&
                    selected.getColumn() == c) {

                    square.setBackground(Color.YELLOW);
                }

                // Highlight legal moves
                if (chosen != null &&
                    chosen.possibleMoves(engine).contains(dest) &&
                    engine.isMoveSafe(selected, dest)) {

                    square.setBackground(
                        new Color(130, 210, 130)
                    );
                }

                // Highlight a king in check
                if (p instanceof king &&
                    p.getColor() == currentTurn &&
                    engine.isCheck(currentTurn)) {

                    square.setBackground(
                        new Color(230, 90, 90)
                    );
                }

                square.setPreferredSize(
                    new Dimension(squareSize, squareSize)
                );
            }
        }

        updateStatus();

        revalidate();

        repaint();
    }

    // Update the visible game status
    private void updateStatus() {

        if (gameOver) {

            statusLabel.setText(resultMessage);

            statusLabel.setForeground(
                new Color(180, 30, 30)
            );

            return;
        }

        if (aiThinking) {

            statusLabel.setText(
                "Computer is thinking... (" + difficulty + ")"
            );

            statusLabel.setForeground(
                new Color(40, 100, 180)
            );

            return;
        }

        String status = currentTurn + " to move";

        if (aiEnabled && currentTurn == color.WHITE) {

            status = "Your turn (White)";
        }

        if (engine.isCheck(currentTurn)) {

            status += " - CHECK!";

            statusLabel.setForeground(Color.RED);

        } else {

            statusLabel.setForeground(Color.BLACK);
        }

        statusLabel.setText(status);
    }

    // Change board colors
    public void setBoardColors(Color light, Color dark) {

        lightColor = light;
        darkColor = dark;

        updateBoard();
    }

    // Change board size
    public void setSquareSize(int size) {

        squareSize = size;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                squares[r][c].setPreferredSize(
                    new Dimension(size, size)
                );

                squares[r][c].setFont(
                    new Font("Serif", Font.PLAIN, size * 2 / 3)
                );
            }
        }

        revalidate();

        Window window =
            SwingUtilities.getWindowAncestor(this);

        if (window != null) {
            window.pack();
        }

        repaint();
    }

    // Display chess symbols
    private String getSymbol(piece p) {

        if (p == null) {
            return "";
        }

        boolean white = p.getColor() == color.WHITE;

        if (p instanceof king)
            return white ? "♔" : "♚";

        if (p instanceof queen)
            return white ? "♕" : "♛";

        if (p instanceof rook)
            return white ? "♖" : "♜";

        if (p instanceof bishop)
            return white ? "♗" : "♝";

        if (p instanceof knight)
            return white ? "♘" : "♞";

        if (p instanceof pawn)
            return white ? "♙" : "♟";

        return "";
    }
}
