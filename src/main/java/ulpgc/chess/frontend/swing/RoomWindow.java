package ulpgc.chess.frontend.swing;

import ulpgc.chess.frontend.application.RoomController;
import ulpgc.chess.frontend.dto.RoomSession;
import ulpgc.chess.frontend.ports.RoomView;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class RoomWindow extends JFrame implements RoomView {

    private final JTextField playerNameField = new JTextField();
    private final JTextField roomIdField = new JTextField();

    private final JButton createButton = new JButton("Crear sala");
    private final JButton joinButton = new JButton("Unirse a sala");

    private final JLabel statusLabel =
            new JLabel(" ", SwingConstants.CENTER);

    private final Consumer<RoomSession> onGameStarted;

    public RoomWindow(Consumer<RoomSession> onGameStarted) {
        this.onGameStarted = onGameStarted;

        setTitle("Cono Chess");
        setSize(400, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeComponents();
    }

    private void initializeComponents() {
        JPanel panel = new JPanel();

        panel.setLayout(new GridLayout(9, 1, 0, 10));

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel title = new JLabel(
                "CONO CHESS", SwingConstants.CENTER
        );

        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        playerNameField.setFont(
                new Font("SansSerif", Font.PLAIN, 16)
        );

        roomIdField.setFont(
                new Font("SansSerif", Font.PLAIN, 16)
        );

        statusLabel.setForeground(Color.RED);

        panel.add(title);
        panel.add(new JLabel("Nombre del jugador"));
        panel.add(playerNameField);
        panel.add(createButton);
        panel.add(new JSeparator());
        panel.add(new JLabel("Código de sala"));
        panel.add(roomIdField);
        panel.add(joinButton);
        panel.add(statusLabel);

        add(panel);
    }

    public void setController(RoomController controller) {

        createButton.addActionListener(e ->
                controller.createRoom(
                        playerNameField.getText()
                )
        );

        joinButton.addActionListener(e ->
                controller.joinRoom(
                        roomIdField.getText(),
                        playerNameField.getText()
                )
        );
    }

    @Override
    public void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
    }

    @Override
    public void showLoading(boolean loading) {
        createButton.setEnabled(!loading);
        joinButton.setEnabled(!loading);

        playerNameField.setEnabled(!loading);
        roomIdField.setEnabled(!loading);

        statusLabel.setForeground(Color.DARK_GRAY);
        statusLabel.setText(loading ? "Conectando..." : " ");
    }

    @Override
    public void openGame(RoomSession session) {
        onGameStarted.accept(session);
        dispose();
    }
}