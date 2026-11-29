
package board;

import java.util.ArrayList;
import java.util.List;

import pieces.bishop;
import pieces.color;
import pieces.king;
import pieces.knight;
import pieces.pawn;
import pieces.piece;
import pieces.queen;
import pieces.rook;

public class board {

    private final piece[][] grid = new piece[8][8];
    private final List<piece> captured = new ArrayList<>();
    private final List<MoveRecord> moves = new ArrayList<>();

    public board() {
        setupBoard();
    }

    // Initialize the chessboard
    public void setupBoard() {

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                grid[r][c] = null;
            }
        }

        captured.clear();
        moves.clear();

        placeBackRank(0, color.BLACK);
        placeBackRank(7, color.WHITE);

        for (int c = 0; c < 8; c++) {
            place(new pawn(color.BLACK, new position(1, c)));
            place(new pawn(color.WHITE, new position(6, c)));
        }
    }

    private void placeBackRank(int row, color color) {

        place(new rook(color, new position(row, 0)));
        place(new knight(color, new position(row, 1)));
        place(new bishop(color, new position(row, 2)));
        place(new queen(color, new position(row, 3)));
        place(new king(color, new position(row, 4)));
        place(new bishop(color, new position(row, 5)));
        place(new knight(color, new position(row, 6)));
        place(new rook(color, new position(row, 7)));
    }

    private void place(piece piece) {

        position p = piece.getPosition();
        grid[p.getRow()][p.getColumn()] = piece;
    }

    public piece getPiece(position position) {

        if (position == null || !position.isValid()) {
            return null;
        }

        return grid[position.getRow()][position.getColumn()];
    }

    public List<piece> getCaptured() {
        return captured;
    }

    // Validate and execute a move
    public boolean movePiece(position from, position to) {

        if (from == null || to == null ||
            !from.isValid() || !to.isValid()) {
            return false;
        }

        piece piece = getPiece(from);

        if (piece == null) {
            return false;
        }

        piece target = getPiece(to);

        // Prevent friendly captures and king captures
        if (target != null) {

            if (target.getColor() == piece.getColor()) {
                return false;
            }

            if (target instanceof king) {
                return false;
            }
        }

        // Use existing piece movement logic
        if (!piece.possibleMoves(this).contains(to)) {
            return false;
        }

        // Prevent moves that expose the king
        if (!isMoveSafe(from, to)) {
            return false;
        }

        moves.add(new MoveRecord(from, to, target));

        if (target != null) {
            captured.add(target);
        }

        grid[from.getRow()][from.getColumn()] = null;
        grid[to.getRow()][to.getColumn()] = piece;

        piece.setPosition(to);

        return true;
    }

    // Store information required to undo a move
    private static class MoveRecord {

        final position from;
        final position to;
        final piece capturedPiece;

        MoveRecord(position from, position to,
                   piece capturedPiece) {

            this.from = from;
            this.to = to;
            this.capturedPiece = capturedPiece;
        }
    }

    // Undo the most recent move
    public boolean undoMove() {

        if (moves.isEmpty()) {
            return false;
        }

        MoveRecord m = moves.remove(moves.size() - 1);

        piece moving = getPiece(m.to);

        grid[m.from.getRow()][m.from.getColumn()] = moving;

        grid[m.to.getRow()][m.to.getColumn()] =
            m.capturedPiece;

        moving.setPosition(m.from);

        if (m.capturedPiece != null) {
            captured.remove(captured.size() - 1);
        }

        return true;
    }

    // Determine whether a king is in check
    public boolean isCheck(color color) {

        position kingPos = findKing(color);

        if (kingPos == null) {
            return false;
        }

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                piece p = grid[r][c];

                if (p != null &&
                    p.getColor() != color &&
                    p.possibleMoves(this).contains(kingPos)) {

                    return true;
                }
            }
        }

        return false;
    }

    // Simulate a move to determine king safety
    public boolean isMoveSafe(position from, position to) {

        if (from == null || to == null ||
            !from.isValid() || !to.isValid()) {
            return false;
        }

        piece piece = getPiece(from);

        if (piece == null) {
            return false;
        }

        piece target = getPiece(to);

        if (target != null &&
            (target.getColor() == piece.getColor() ||
             target instanceof king)) {

            return false;
        }

        // Temporarily move the piece
        grid[from.getRow()][from.getColumn()] = null;
        grid[to.getRow()][to.getColumn()] = piece;

        piece.setPosition(to);

        boolean safe = !isCheck(piece.getColor());

        // Restore the original board
        grid[to.getRow()][to.getColumn()] = target;
        grid[from.getRow()][from.getColumn()] = piece;

        piece.setPosition(from);

        return safe;
    }

    // Check whether a player has any legal moves
    public boolean hasLegalMove(color color) {

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                piece p = grid[r][c];

                if (p == null || p.getColor() != color) {
                    continue;
                }

                for (position dest : p.possibleMoves(this)) {

                    if (isMoveSafe(p.getPosition(), dest)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean isCheckmate(color color) {
        return isCheck(color) && !hasLegalMove(color);
    }

    public boolean isStalemate(color color) {
        return !isCheck(color) && !hasLegalMove(color);
    }

    // Locate a player's king
    private position findKing(color color) {

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {

                piece p = grid[r][c];

                if (p instanceof king &&
                    p.getColor() == color) {

                    return p.getPosition();
                }
            }
        }

        return null;
    }

    // Display the board in the terminal
    public void display() {

        System.out.print("  ");

        for (char file = 'A'; file <= 'H'; file++) {
            System.out.print(file + "  ");
        }

        System.out.println();

        for (int r = 0; r < 8; r++) {

            System.out.print((8 - r) + " ");

            for (int c = 0; c < 8; c++) {

                piece p = grid[r][c];

                if (p != null) {
                    System.out.print(p.getSymbol());
                } else if ((r + c) % 2 == 1) {
                    System.out.print("##");
                } else {
                    System.out.print("  ");
                }

                System.out.print(" ");
            }

            System.out.println();
        }
    }
}
