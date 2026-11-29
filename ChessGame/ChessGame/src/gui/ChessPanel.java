
package gui;

import javax.swing.*;
import java.awt.*;

import board.position;
import board.board;
import pieces.*;

public class ChessPanel extends JPanel {

    // Connect the GUI to the chess engine
    private final board engine = new board();

    private JButton[][] squares = new JButton[8][8];

    private position selected = null;
    private color currentTurn = color.WHITE;

    private Color lightColor = new Color(238, 238, 210);
    private Color darkColor = new Color(118, 150, 86);

    private int squareSize = 65;

    private GameHistory history;

    private boolean gameOver = false;

    // Create the graphical chessboard
    public ChessPanel(GameHistory history) {

        this.history = history;

        setLayout(new GridLayout(8, 8));

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                final int row = r;
                final int col = c;

                JButton square = new JButton();

                square.setFont(
                    new Font("Serif", Font.PLAIN, 40)
                );

                square.setFocusPainted(false);
                square.setOpaque(true);
                square.setBorderPainted(false);

                square.addActionListener(
                    e -> handleClick(row, col)
                );

                squares[r][c] = square;

                add(square);
            }
        }

        newGame();
    }

    // Reset the game
    public void newGame() {

        engine.setupBoard();

        history.clearHistory();

        currentTurn = color.WHITE;

        selected = null;

        gameOver = false;

        updateBoard();
    }

    // Handle mouse clicks
    private void handleClick(int row, int col) {

        if (gameOver) {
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

        // Deselect the current piece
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

        // Attempt to move the selected piece
        movePiece(selected, clicked);

        selected = null;

        updateBoard();
    }

    // Connect GUI movement to the chess engine
    private void movePiece(position from, position to) {

        piece moving = engine.getPiece(from);

        piece captured = engine.getPiece(to);

        // Check the player's turn and validate the move
        if (moving == null ||
            moving.getColor() != currentTurn ||
            !engine.movePiece(from, to)) {

            return;
        }

        // Record successful moves
        history.addMove(
            currentTurn + " " +
            moving.getClass().getSimpleName() +
            ": " + squareName(from) +
            " -> " + squareName(to)
        );

        // Record captured pieces
        if (captured != null) {

            history.addCapture(
                currentTurn + " captured " +
                captured.getClass().getSimpleName()
            );
        }

        // Switch players
        currentTurn = currentTurn.opposite();

        String message = null;

        // Check for checkmate
        if (engine.isCheckmate(currentTurn)) {

            gameOver = true;

            message = "Checkmate! " +
                      currentTurn.opposite() + " wins!";

        } else if (engine.isStalemate(currentTurn)) {

            gameOver = true;

            message = "Stalemate. Draw.";
        }

        selected = null;

        updateBoard();

        if (message != null) {

            JOptionPane.showMessageDialog(this, message);
        }
    }

    // Undo the last move
    public void undoMove() {

        if (!engine.undoMove()) {
            return;
        }

        currentTurn = currentTurn.opposite();

        selected = null;

        gameOver = false;

        history.undoLastMove();

        updateBoard();
    }

    // Convert board coordinates into chess notation
    private String squareName(position p) {

        char file = (char) ('A' + p.getColumn());

        int rank = 8 - p.getRow();

        return "" + file + rank;
    }

    // Update the graphical chessboard
    private void updateBoard() {

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                JButton square = squares[r][c];

                piece p = engine.getPiece(
                    new position(r, c)
                );

                square.setText(getSymbol(p));

                // Set normal square colors
                if ((r + c) % 2 == 0) {

                    square.setBackground(lightColor);

                } else {

                    square.setBackground(darkColor);
                }

                // Highlight the selected piece
                if (selected != null &&
                    selected.getRow() == r &&
                    selected.getColumn() == c) {

                    square.setBackground(Color.YELLOW);
                }

                // Highlight legal destinations
                position dest = new position(r, c);

                piece chosen = engine.getPiece(selected);

                if (chosen != null &&
                    chosen.possibleMoves(engine).contains(dest) &&
                    engine.isMoveSafe(selected, dest)) {

                    square.setBackground(
                        new Color(130, 210, 130)
                    );
                }

                square.setPreferredSize(
                    new Dimension(squareSize, squareSize)
                );
            }
        }

        setToolTipText(
            currentTurn + " to move" +
            (engine.isCheck(currentTurn) ? " - Check" : "")
        );

        revalidate();

        repaint();
    }

    // Change the chessboard colors
    public void setBoardColors(Color light, Color dark) {

        lightColor = light;

        darkColor = dark;

        updateBoard();
    }

    // Change the chessboard size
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

        Window window = SwingUtilities.getWindowAncestor(this);

        if (window != null) {
            window.pack();
        }

        repaint();
    }

    // Return the correct chess symbol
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
