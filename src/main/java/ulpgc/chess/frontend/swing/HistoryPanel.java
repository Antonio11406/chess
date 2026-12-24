package ulpgc.chess.frontend.swing;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HistoryPanel extends JPanel {

    private final DefaultListModel<String> model =
            new DefaultListModel<>();

    private final JList<String> moveList = new JList<>(model);

    private final JButton previousButton = new JButton("◀");
    private final JButton nextButton = new JButton("▶");
    private final JButton liveButton = new JButton("Directo");
    private final JButton historyButton = new JButton("Ver historial");

    private final JLabel positionLabel =
            new JLabel("En directo", SwingConstants.CENTER);

    public HistoryPanel() {
        setLayout(new BorderLayout(5, 10));
        setPreferredSize(new Dimension(200, 0));

        setBorder(BorderFactory.createEmptyBorder(
                10, 10, 10, 10
        ));

        initializeComponents();
    }

    private void initializeComponents() {
        JLabel title = new JLabel(
                "Historial", SwingConstants.CENTER
        );

        title.setFont(new Font("SansSerif", Font.BOLD, 18));

        moveList.setFont(
                new Font("SansSerif", Font.PLAIN, 15)
        );

        moveList.setFixedCellHeight(30);
        moveList.setEnabled(false);

        JScrollPane scrollPane = new JScrollPane(moveList);

        JPanel navigationPanel =
                new JPanel(new GridLayout(1, 2, 5, 5));

        navigationPanel.add(previousButton);
        navigationPanel.add(nextButton);

        JPanel controls =
                new JPanel(new GridLayout(4, 1, 5, 5));

        controls.add(positionLabel);
        controls.add(historyButton);
        controls.add(navigationPanel);
        controls.add(liveButton);

        add(title, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);

        showLive();
    }

    public void setMoves(List<String> moves) {
        model.clear();

        for (String move : moves) {
            model.addElement(move);
        }
    }

    public void updatePosition(int index, int total) {
        positionLabel.setText("Movimiento " + index + " / " + total);

        previousButton.setEnabled(index > 0);
        nextButton.setEnabled(index < total);
        liveButton.setEnabled(true);
        historyButton.setEnabled(false);

        if (index > 0) {
            moveList.setSelectedIndex(index - 1);
            moveList.ensureIndexIsVisible(index - 1);
        } else {
            moveList.clearSelection();
        }
    }

    public void showLive() {
        positionLabel.setText("En directo");

        previousButton.setEnabled(false);
        nextButton.setEnabled(false);
        liveButton.setEnabled(false);
        historyButton.setEnabled(true);

        moveList.clearSelection();
        model.clear();
    }

    public void setHistoryListener(Runnable action) {
        historyButton.addActionListener(e -> action.run());
    }

    public void setPreviousListener(Runnable action) {
        previousButton.addActionListener(e -> action.run());
    }

    public void setNextListener(Runnable action) {
        nextButton.addActionListener(e -> action.run());
    }

    public void setLiveListener(Runnable action) {
        liveButton.addActionListener(e -> action.run());
    }
}