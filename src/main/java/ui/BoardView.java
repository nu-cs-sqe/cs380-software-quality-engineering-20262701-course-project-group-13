package ui;

import application.Messages;
import application.SetupController;
import domain.Board;
import domain.Color;
import domain.Piece;
import domain.PieceType;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;

public class BoardView extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int BOARD_SIZE = 8;
    private static final int TILE_SIZE = 64;
    private static final int PIECE_SIZE = 54;
    private static final int PADDING = 24;
    private static final int GAP = 16;
    private static final int COORDINATE_SIZE = 24;
    private static final int TITLE_SIZE = 28;
    private static final int TEXT_SIZE = 15;
    private static final int BUTTON_PADDING = 12;
    private static final int SELECTION_BORDER = 3;
    private static final java.awt.Color BACKGROUND = new java.awt.Color(246, 244, 239);
    private static final java.awt.Color INK = new java.awt.Color(30, 45, 41);
    private static final java.awt.Color ACCENT = new java.awt.Color(35, 87, 70);
    private static final java.awt.Color LIGHT_SQUARE = new java.awt.Color(238, 226, 206);
    private static final java.awt.Color DARK_SQUARE = new java.awt.Color(112, 145, 128);
    private static final java.awt.Color HIGHLIGHT = new java.awt.Color(210, 151, 37);
    private static final java.awt.Color ERROR = new java.awt.Color(155, 44, 44);
    private static final Map<String, Icon> PIECE_ICONS = loadIcons();
    private final JButton[][] squares = new JButton[BOARD_SIZE][BOARD_SIZE];
    private final transient Messages messages;
    private final transient Runnable newGameAction;
    private final transient BiConsumer<Integer, Integer> squareAction;
    private final JLabel status;
    private final JLabel turnLabel;
    private final JButton claimDrawButton;
    private final JButton offerDrawButton;

    public BoardView(Board board, Color activeColor, Messages messages, SetupController controller) {
        super(new BorderLayout(GAP, GAP));
        this.messages = messages;
        newGameAction = controller::newGame;
        squareAction = controller::handleSquareClick;
        claimDrawButton = actionButton(messages.text("draw.claim"));
        claimDrawButton.setName("claimDrawButton");
        claimDrawButton.addActionListener(event -> controller.claimDraw());
        offerDrawButton = actionButton(messages.text("draw.offer"));
        offerDrawButton.setName("offerDrawButton");
        offerDrawButton.addActionListener(event -> controller.offerDraw());
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        String color = messages.text("color." + activeColor.name().toLowerCase(Locale.ROOT));
        turnLabel = label(messages.text("turn", color), TEXT_SIZE, Font.PLAIN);
        turnLabel.setName("turnLabel");
        add(createHeader(), BorderLayout.NORTH);
        add(createBoard(board), BorderLayout.CENTER);
        status = label(messages.text("board.note"), TEXT_SIZE, Font.PLAIN);
        status.setName("statusLabel");
        add(status, BorderLayout.SOUTH);
        getAccessibleContext().setAccessibleName(messages.text("board.label"));
    }

    public void showSelection(int selectedRow, int selectedCol) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                boolean selected = row == selectedRow && col == selectedCol;
                squares[row][col].setSelected(selected);
                squares[row][col].setBorder(selected
                        ? BorderFactory.createLineBorder(HIGHLIGHT, SELECTION_BORDER)
                        : BorderFactory.createEmptyBorder(
                                SELECTION_BORDER, SELECTION_BORDER, SELECTION_BORDER, SELECTION_BORDER));
            }
        }
        status.setText(messages.text("board.note"));
        status.setForeground(INK);
    }

    public void showCheck(String message) {
        turnLabel.setText(message);
        turnLabel.setForeground(ERROR);
    }

    public void showOutcome(String message) {
        turnLabel.setText(message);
        status.setText("");
        claimDrawButton.setEnabled(false);
        offerDrawButton.setEnabled(false);
        for (JButton[] rank : squares) {
            for (JButton square : rank) {
                square.setEnabled(false);
            }
        }
    }

    public void showInvalidMove(String message) {
        status.setText(message);
        status.setForeground(ERROR);
    }

    private JPanel createHeader() {
        JPanel header = transparentPanel(new BorderLayout(GAP, GAP));
        JPanel headings = transparentPanel(new BorderLayout(0, GAP));
        headings.add(label(messages.text("board.title"), TITLE_SIZE, Font.BOLD), BorderLayout.NORTH);
        headings.add(turnLabel, BorderLayout.SOUTH);
        header.add(headings, BorderLayout.CENTER);
        JButton newGame = actionButton(messages.text("action.newGame"));
        newGame.setName("newGameButton");
        newGame.addActionListener(event -> newGameAction.run());
        JPanel actions = transparentPanel(new GridLayout(1, 0, GAP, 0));
        actions.add(claimDrawButton);
        actions.add(offerDrawButton);
        actions.add(newGame);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel createBoard(Board board) {
        JPanel grid = new JPanel(new GridLayout(BOARD_SIZE, BOARD_SIZE));
        grid.setPreferredSize(new Dimension(BOARD_SIZE * TILE_SIZE, BOARD_SIZE * TILE_SIZE));
        grid.setBorder(BorderFactory.createLineBorder(INK));
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                squares[row][col] = createSquare(board.getPieceAt(row, col), row, col);
                grid.add(squares[row][col]);
            }
        }
        JPanel frame = transparentPanel(new BorderLayout());
        frame.add(grid, BorderLayout.CENTER);
        JPanel ranks = transparentPanel(new GridLayout(BOARD_SIZE, 1));
        for (int rank = BOARD_SIZE; rank > 0; rank--) {
            ranks.add(coordinate(Integer.toString(rank)));
        }
        ranks.setPreferredSize(new Dimension(COORDINATE_SIZE, BOARD_SIZE * TILE_SIZE));
        frame.add(ranks, BorderLayout.WEST);
        JPanel files = transparentPanel(new GridLayout(1, BOARD_SIZE));
        files.setBorder(BorderFactory.createEmptyBorder(0, COORDINATE_SIZE, 0, 0));
        for (int col = 0; col < BOARD_SIZE; col++) {
            files.add(coordinate(Character.toString((char) ('a' + col))));
        }
        files.setPreferredSize(new Dimension(0, COORDINATE_SIZE));
        frame.add(files, BorderLayout.SOUTH);
        return frame;
    }

    private JButton createSquare(Piece piece, int row, int col) {
        JButton square = new JButton();
        square.setUI(new BasicButtonUI());
        square.setName("square." + row + "." + col);
        square.setHorizontalAlignment(SwingConstants.CENTER);
        square.setOpaque(true);
        square.setFocusPainted(true);
        square.setBorder(BorderFactory.createEmptyBorder(
                SELECTION_BORDER, SELECTION_BORDER, SELECTION_BORDER, SELECTION_BORDER));
        square.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        square.addActionListener(event -> squareAction.accept(row, col));
        square.setBackground((row + col) % 2 == 0 ? LIGHT_SQUARE : DARK_SQUARE);
        String coordinate = Character.toString((char) ('a' + col)) + (BOARD_SIZE - row);
        String description;
        if (piece == null) {
            description = messages.text("square.empty", coordinate);
        } else {
            String color = piece.getColor().name().toLowerCase(Locale.ROOT);
            String type = piece.getType().name().toLowerCase(Locale.ROOT);
            square.setIcon(PIECE_ICONS.get(color + "_" + type));
            description = messages.text("square.occupied", coordinate,
                    messages.text("color." + color), messages.text("piece." + type));
        }
        square.setToolTipText(description);
        square.getAccessibleContext().setAccessibleName(description);
        return square;
    }

    private static Map<String, Icon> loadIcons() {
        Map<String, Icon> icons = new HashMap<>();
        for (Color color : Color.values()) {
            for (PieceType type : PieceType.values()) {
                String key = color.name().toLowerCase(Locale.ROOT) + "_" + type.name().toLowerCase(Locale.ROOT);
                URL resource = Objects.requireNonNull(BoardView.class.getResource("/images/" + key + ".png"), key);
                Image image = new ImageIcon(resource).getImage().getScaledInstance(
                        PIECE_SIZE, PIECE_SIZE, Image.SCALE_SMOOTH);
                icons.put(key, new ImageIcon(image));
            }
        }
        return Map.copyOf(icons);
    }

    static JButton actionButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setBackground(ACCENT);
        button.setForeground(java.awt.Color.WHITE);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, TEXT_SIZE));
        button.setFocusPainted(true);
        button.setBorder(BorderFactory.createEmptyBorder(
                BUTTON_PADDING, GAP, BUTTON_PADDING, GAP));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static JLabel coordinate(String text) {
        JLabel label = label(text, TEXT_SIZE, Font.PLAIN);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private static JLabel label(String text, int size, int style) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SANS_SERIF, style, size));
        label.setForeground(INK);
        return label;
    }

    private static JPanel transparentPanel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }
}
