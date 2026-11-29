
package ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import board.board;
import board.position;
import pieces.*;

public class ChessAI {

    private final Random random = new Random();

    public enum Difficulty {
        EASY,
        MEDIUM,
        HARD
    }

    // Store a possible chess move
    public static class Move {

        public final position from;
        public final position to;

        public Move(position from, position to) {
            this.from = from;
            this.to = to;
        }
    }

    // Find every legal move for a player
    public List<Move> getLegalMoves(board engine, color side) {

        List<Move> moves = new ArrayList<>();

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                position from = new position(row, col);
                piece p = engine.getPiece(from);

                if (p == null || p.getColor() != side) {
                    continue;
                }

                for (position to : p.possibleMoves(engine)) {

                    if (engine.isMoveSafe(from, to)) {
                        moves.add(new Move(from, to));
                    }
                }
            }
        }

        return moves;
    }

    // Select a move based on difficulty
    public Move chooseMove(board engine, color side,
                           Difficulty difficulty) {

        List<Move> moves = getLegalMoves(engine, side);

        if (moves.isEmpty()) {
            return null;
        }

        switch (difficulty) {

            case EASY:
                return moves.get(random.nextInt(moves.size()));

            case MEDIUM:
                return chooseCapture(engine, moves);

            case HARD:
                return chooseBestMove(engine, side, moves);

            default:
                return moves.get(0);
        }
    }

    // Assign values to chess pieces
    private int pieceValue(piece p) {

        if (p instanceof pawn)   return 100;
        if (p instanceof knight) return 320;
        if (p instanceof bishop) return 330;
        if (p instanceof rook)   return 500;
        if (p instanceof queen)  return 900;
        if (p instanceof king)   return 20000;

        return 0;
    }

    // Medium difficulty: prioritize captures
    private Move chooseCapture(board engine, List<Move> moves) {

        Move bestMove = moves.get(random.nextInt(moves.size()));

        int bestScore = 0;

        for (Move move : moves) {

            piece target = engine.getPiece(move.to);

            int score = pieceValue(target);

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    // Evaluate the current board
    private int evaluateBoard(board engine, color aiSide) {

        int score = 0;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {

                piece p = engine.getPiece(
                    new position(row, col)
                );

                if (p == null) {
                    continue;
                }

                int value = pieceValue(p);

                // Encourage control of the center
                if (row >= 2 && row <= 5 &&
                    col >= 2 && col <= 5) {

                    value += 15;
                }

                if (p.getColor() == aiSide) {
                    score += value;
                } else {
                    score -= value;
                }
            }
        }

        return score;
    }

    // Hard difficulty: minimax search
    private Move chooseBestMove(board engine, color aiSide,
                                List<Move> moves) {

        Move bestMove = null;

        int bestScore = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (Move move : moves) {

            if (!engine.movePiece(move.from, move.to)) {
                continue;
            }

            int score;

            try {
                score = minimax(
                    engine,
                    2,
                    aiSide.opposite(),
                    aiSide,
                    bestScore,
                    beta
                );
            } finally {
                engine.undoMove();
            }

            if (bestMove == null || score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    // Minimax with alpha-beta pruning
    private int minimax(board engine, int depth,
                        color currentSide, color aiSide,
                        int alpha, int beta) {

        List<Move> moves = getLegalMoves(engine, currentSide);

        // Checkmate or stalemate
        if (moves.isEmpty()) {

            if (engine.isCheck(currentSide)) {

                return currentSide == aiSide
                    ? -1000000 - depth
                    : 1000000 + depth;
            }

            return 0;
        }

        if (depth == 0) {
            return evaluateBoard(engine, aiSide);
        }

        boolean maximizing = currentSide == aiSide;

        int bestScore = maximizing
            ? Integer.MIN_VALUE
            : Integer.MAX_VALUE;

        for (Move move : moves) {

            if (!engine.movePiece(move.from, move.to)) {
                continue;
            }

            int score;

            try {
                score = minimax(
                    engine,
                    depth - 1,
                    currentSide.opposite(),
                    aiSide,
                    alpha,
                    beta
                );
            } finally {
                engine.undoMove();
            }

            if (maximizing) {

                bestScore = Math.max(bestScore, score);
                alpha = Math.max(alpha, bestScore);

            } else {

                bestScore = Math.min(bestScore, score);
                beta = Math.min(beta, bestScore);
            }

            if (beta <= alpha) {
                break;
            }
        }

        return bestScore;
    }
}
