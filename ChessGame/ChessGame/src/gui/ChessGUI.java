
package gui;

import javax.swing.*;
import java.awt.*;

import ai.ChessAI.Difficulty;

public class ChessGUI extends JFrame {

    private final ChessPanel chessPanel;

    private final GameHistory gameHistory;

    private boolean aiEnabled = false;

    private Difficulty difficulty = Difficulty.EASY;

    // Main GUI constructor
    public ChessGUI() {

        setTitle("Briskit Chess - Phase 3");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // Create the game history panel
        gameHistory = new GameHistory();

        // Create the chessboard
        chessPanel = new ChessPanel(gameHistory);

        // Connect the undo button
        gameHistory.setUndoAction(
            () -> chessPanel.undoMove()
        );

        // Add GUI components
        add(chessPanel, BorderLayout.CENTER);

        add(gameHistory, BorderLayout.EAST);

        // Create menus
        createMenuBar();

        pack();

        setSize(1100, 750);

        setMinimumSize(new Dimension(700, 500));

        setLocationRelativeTo(null);

        setVisible(true);
    }

    // Create all menu controls
    private void createMenuBar() {

        JMenuBar menuBar = new JMenuBar();

        // =========================
        // GAME MENU
        // =========================

        JMenu gameMenu = new JMenu("Game");

        JMenuItem newGame = new JMenuItem("New Game");

        newGame.addActionListener(
            e -> chessPanel.newGame()
        );

        JMenuItem undo = new JMenuItem("Undo Move");

        undo.addActionListener(
            e -> chessPanel.undoMove()
        );

        JMenuItem exit = new JMenuItem("Exit");

        exit.addActionListener(
            e -> System.exit(0)
        );

        gameMenu.add(newGame);
        gameMenu.add(undo);
        gameMenu.addSeparator();
        gameMenu.add(exit);

        // =========================
        // GAME MODE MENU
        // =========================

        JMenu modeMenu = new JMenu("Game Mode");

        JRadioButtonMenuItem twoPlayer =
            new JRadioButtonMenuItem(
                "Player vs. Player", true
            );

        JRadioButtonMenuItem computerPlayer =
            new JRadioButtonMenuItem(
                "Player vs. Computer"
            );

        ButtonGroup modeGroup = new ButtonGroup();

        modeGroup.add(twoPlayer);
        modeGroup.add(computerPlayer);

        twoPlayer.addActionListener(e -> {

            aiEnabled = false;

            chessPanel.setGameMode(false, difficulty);

            updateWindowTitle();
        });

        computerPlayer.addActionListener(e -> {

            aiEnabled = true;

            chessPanel.setGameMode(true, difficulty);

            updateWindowTitle();
        });

        modeMenu.add(twoPlayer);
        modeMenu.add(computerPlayer);

        // =========================
        // AI DIFFICULTY MENU
        // =========================

        JMenu difficultyMenu = new JMenu("AI Difficulty");

        JRadioButtonMenuItem easy =
            new JRadioButtonMenuItem("Easy", true);

        JRadioButtonMenuItem medium =
            new JRadioButtonMenuItem("Medium");

        JRadioButtonMenuItem hard =
            new JRadioButtonMenuItem("Hard");

        ButtonGroup difficultyGroup = new ButtonGroup();

        difficultyGroup.add(easy);
        difficultyGroup.add(medium);
        difficultyGroup.add(hard);

        easy.addActionListener(
            e -> changeDifficulty(Difficulty.EASY)
        );

        medium.addActionListener(
            e -> changeDifficulty(Difficulty.MEDIUM)
        );

        hard.addActionListener(
            e -> changeDifficulty(Difficulty.HARD)
        );

        difficultyMenu.add(easy);
        difficultyMenu.add(medium);
        difficultyMenu.add(hard);

        // =========================
        // SETTINGS MENU
        // =========================

        JMenu settingsMenu = new JMenu("Settings");

        JMenuItem classic =
            new JMenuItem("Classic Board");

        classic.addActionListener(e ->

            chessPanel.setBoardColors(
                new Color(238, 238, 210),
                new Color(118, 150, 86)
            )
        );

        JMenuItem gray =
            new JMenuItem("Gray Board");

        gray.addActionListener(e ->

            chessPanel.setBoardColors(
                new Color(220, 220, 220),
                new Color(100, 100, 100)
            )
        );

        JMenuItem blue =
            new JMenuItem("Blue Board");

        blue.addActionListener(e ->

            chessPanel.setBoardColors(
                new Color(235, 240, 245),
                new Color(90, 140, 190)
            )
        );

        JMenuItem small =
            new JMenuItem("Small Board");

        small.addActionListener(
            e -> chessPanel.setSquareSize(50)
        );

        JMenuItem mediumSize =
            new JMenuItem("Medium Board");

        mediumSize.addActionListener(
            e -> chessPanel.setSquareSize(65)
        );

        JMenuItem large =
            new JMenuItem("Large Board");

        large.addActionListener(
            e -> chessPanel.setSquareSize(80)
        );

        settingsMenu.add(classic);
        settingsMenu.add(gray);
        settingsMenu.add(blue);

        settingsMenu.addSeparator();

        settingsMenu.add(small);
        settingsMenu.add(mediumSize);
        settingsMenu.add(large);

        // =========================
        // HELP MENU
        // =========================

        JMenu helpMenu = new JMenu("Help");

        JMenuItem about = new JMenuItem("About");

        about.addActionListener(e ->

            JOptionPane.showMessageDialog(
                this,

                "Briskit Chess - Phase 3\n\n" +
                "CS 3354 Chess Project\n\n" +

                "Features:\n" +
                "- Player vs. Player\n" +
                "- Player vs. Computer\n" +
                "- Three AI difficulty levels\n" +
                "- Legal move validation\n" +
                "- Check and checkmate\n" +
                "- Move history and undo\n\n" +

                "AI Algorithms:\n" +
                "Easy: Random legal moves\n" +
                "Medium: Capture prioritization\n" +
                "Hard: Minimax with alpha-beta pruning",

                "About Briskit Chess",

                JOptionPane.INFORMATION_MESSAGE
            )
        );

        helpMenu.add(about);

        // Add menus to the menu bar
        menuBar.add(gameMenu);
        menuBar.add(modeMenu);
        menuBar.add(difficultyMenu);
        menuBar.add(settingsMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    // Change computer difficulty
    private void changeDifficulty(Difficulty level) {

        difficulty = level;

        if (aiEnabled) {

            chessPanel.setGameMode(true, difficulty);
        }

        updateWindowTitle();
    }

    // Display the current game mode
    private void updateWindowTitle() {

        if (aiEnabled) {

            setTitle(
                "Briskit Chess - Player vs. Computer (" +
                difficulty + ")"
            );

        } else {

            setTitle(
                "Briskit Chess - Player vs. Player"
            );
        }
    }

    // Start the application
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            () -> new ChessGUI()
        );
    }
}
