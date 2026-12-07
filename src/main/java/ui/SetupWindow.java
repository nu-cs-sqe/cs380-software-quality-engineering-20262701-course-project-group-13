package ui;

import application.Messages;
import application.SetupController;
import application.SetupView;
import domain.Board;
import domain.Color;
import domain.PieceType;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Locale;

public class SetupWindow extends JFrame implements SetupView {
    private static final long serialVersionUID = 1L;
    private static final int WELCOME_WIDTH = 640;
    private static final int WELCOME_HEIGHT = 420;
    private static final int PADDING = 40;
    private static final int GAP = 16;
    private static final int TITLE_SIZE = 30;
    private static final int TEXT_SIZE = 15;
    private static final java.awt.Color BACKGROUND = new java.awt.Color(246, 244, 239);
    private static final java.awt.Color INK = new java.awt.Color(30, 45, 41);
    private final transient SetupController controller;
    private final JComboBox<Locale> languages;
    private final JCheckBox superKnights = new JCheckBox();
    private final JLabel eyebrow = new JLabel();
    private final JLabel title = new JLabel();
    private final JLabel description = new JLabel();
    private final JLabel languageLabel = new JLabel();
    private final JButton start = BoardView.actionButton("");
    private BoardView boardView;

    public SetupWindow() {
        controller = new SetupController(this);
        languages = new JComboBox<>(Messages.supportedLocales().toArray(new Locale[0]));
        languages.setName("languageSelector");
        languages.setRenderer(new LanguageRenderer());
        superKnights.setName("superKnightsCheckbox");
        start.setName("startButton");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(createWelcome());
        languages.addActionListener(event -> updateWelcomeText());
        start.addActionListener(event -> controller.startGame((Locale) languages.getSelectedItem(),
                superKnights.isSelected()));
        updateWelcomeText();
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void showGame(Board board, Color activeColor, Messages messages) {
        boolean firstBoard = boardView == null;
        setTitle(messages.text("app.title"));
        boardView = new BoardView(board, activeColor, messages, controller);
        setContentPane(boardView);
        pack();
        if (firstBoard) {
            setLocationRelativeTo(null);
        }
        revalidate();
        repaint();
    }

    @Override
    public void showSelection(int row, int col) {
        if (boardView != null) {
            boardView.showSelection(row, col);
        }
    }

    @Override
    public void showCheck(String message) {
        boardView.showCheck(message);
    }

    @Override
    public void showOutcome(String message) {
        boardView.showOutcome(message);
    }

    @Override
    public void showInvalidMove(String message) {
        if (boardView != null) {
            boardView.showInvalidMove(message);
        }
    }

    @Override
    public PieceType choosePromotion(Messages messages) {
        PieceType[] choices = {PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT};
        String[] buttons = new String[choices.length + 1];
        for (int index = 0; index < choices.length; index++) {
            String key = "piece." + choices[index].name().toLowerCase(Locale.ROOT);
            buttons[index] = messages.text(key);
        }
        buttons[choices.length] = messages.text("action.cancel");

        int choice = JOptionPane.showOptionDialog(this, messages.text("promotion.prompt"),
                messages.text("promotion.title"), JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, buttons, buttons[0]);
        return choice >= 0 && choice < choices.length ? choices[choice] : null;
    }

    @Override
    public boolean confirmDraw(Messages messages) {
        String[] choices = {messages.text("draw.accept"), messages.text("action.cancel")};
        return JOptionPane.showOptionDialog(this, messages.text("draw.agreementPrompt"),
                messages.text("draw.offer"), JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, choices, choices[1]) == 0;
    }

    private JPanel createWelcome() {
        JPanel content = new JPanel(new BorderLayout(GAP, GAP));
        content.setPreferredSize(new Dimension(WELCOME_WIDTH, WELCOME_HEIGHT));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        JPanel headings = new JPanel();
        headings.setOpaque(false);
        headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
        style(eyebrow, TEXT_SIZE, Font.BOLD);
        style(title, TITLE_SIZE, Font.BOLD);
        style(description, TEXT_SIZE, Font.PLAIN);
        headings.add(eyebrow);
        headings.add(Box.createVerticalStrut(GAP));
        headings.add(title);
        headings.add(Box.createVerticalStrut(GAP));
        headings.add(description);
        content.add(headings, BorderLayout.NORTH);
        JPanel controls = new JPanel(new BorderLayout(GAP, GAP));
        controls.setOpaque(false);
        style(languageLabel, TEXT_SIZE, Font.BOLD);
        languageLabel.setLabelFor(languages);
        languages.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, TEXT_SIZE));
        superKnights.setFont(languages.getFont());
        superKnights.setForeground(INK);
        superKnights.setOpaque(false);
        JPanel options = new JPanel(new BorderLayout(GAP, GAP));
        options.setOpaque(false);
        options.add(languages, BorderLayout.NORTH);
        options.add(superKnights, BorderLayout.SOUTH);
        controls.add(languageLabel, BorderLayout.NORTH);
        controls.add(options, BorderLayout.CENTER);
        controls.add(start, BorderLayout.SOUTH);
        content.add(controls, BorderLayout.SOUTH);
        return content;
    }

    private void updateWelcomeText() {
        Messages messages = new Messages((Locale) languages.getSelectedItem());
        setTitle(messages.text("app.title"));
        eyebrow.setText(messages.text("welcome.eyebrow"));
        title.setText(messages.text("welcome.title"));
        description.setText(messages.text("welcome.description"));
        languageLabel.setText(messages.text("welcome.language"));
        superKnights.setText(messages.text("welcome.superKnights"));
        start.setText(messages.text("action.start"));
        languages.getAccessibleContext().setAccessibleName(messages.text("welcome.language"));
    }

    private static void style(JLabel label, int size, int weight) {
        label.setFont(new Font(Font.SANS_SERIF, weight, size));
        label.setForeground(INK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static class LanguageRenderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                     boolean selected, boolean focus) {
            super.getListCellRendererComponent(list, value, index, selected, focus);
            if (value instanceof Locale) {
                Locale locale = (Locale) value;
                setText(locale.getDisplayLanguage(locale));
            }
            return this;
        }
    }
}
