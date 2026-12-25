package ulpgc.chess.frontend.application;

import ulpgc.chess.backend.domain.*;
import ulpgc.chess.backend.infrastructure.FenMapper;
import ulpgc.chess.frontend.dto.MoveResponse;
import ulpgc.chess.frontend.dto.RoomSession;
import ulpgc.chess.frontend.dto.RoomState;
import ulpgc.chess.frontend.ports.ChessService;
import ulpgc.chess.frontend.ports.ChessView;
import ulpgc.chess.frontend.ports.SquareClickListener;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ChessController implements SquareClickListener {

    private final ChessView view;
    private final ChessService service;
    private final RoomSession session;
    private final Executor ui;
    private final HistoryController historyController =
            new HistoryController();

    private boolean viewingHistory;

    private final ScheduledExecutorService worker =
            Executors.newSingleThreadScheduledExecutor();

    private Board board;
    private Square selectedSquare;
    private String status;
    private boolean finished;

    public ChessController(ChessView view, ChessService service, RoomSession session,
                           Executor ui) {
        this.view = view;
        this.service = service;
        this.session = session;
        this.ui = ui;
    }

    @Override
    public void onSquareClicked(Square square) {
        worker.execute(() -> handleClick(square));
    }

    public void start() {
        worker.scheduleWithFixedDelay(
                this::refreshRoom,
                0,
                1,
                TimeUnit.SECONDS
        );
    }

    private void refreshRoom() {
        if (finished || viewingHistory) return;

        try {
            RoomState room = service.getRoom(session.roomId());

            ui.execute(() ->
                    view.setLastMove(room.lastMove())
            );

            updateBoard(room.fen(), room.status());

        } catch (Exception e) {
            ui.execute(() -> view.showError(e.getMessage()));
        }
    }

    private void updateBoard(String fen, String status) {
        Board newBoard = FenMapper.fromFen(fen);

        if (board == null ||
                !FenMapper.toFen(board).equals(fen)) {
            selectedSquare = null;
        }

        this.board = newBoard;
        this.status = status;

        renderBoard();

        if (status.equals("CHECKMATE")) {
            finished = true;

            String winner = isMyTurn()
                    ? "Has perdido"
                    : "Has ganado";

            ui.execute(() ->
                    view.showGameOver("Jaque mate. " + winner)
            );

        } else if (status.equals("STALEMATE")) {
            finished = true;

            ui.execute(() ->
                    view.showGameOver("Tablas por ahogado")
            );

        } else if (status.equals("WAITING")) {
            ui.execute(() ->
                    view.showStatus(
                            "Esperando rival. Sala: " + session.roomId()
                    )
            );

        } else {
            String message = isMyTurn()
                    ? "Es tu turno"
                    : "Esperando al rival";

            ui.execute(() -> view.showStatus(message));
        }
    }

    private boolean isMyTurn() {
        return board.getCurrentTurn()
                .name()
                .equalsIgnoreCase(session.color());
    }

    private void renderBoard() {
        Board currentBoard = board;
        Square selection = selectedSquare;

        ui.execute(() ->
                view.render(currentBoard, selection)
        );
    }

    private void handleClick(Square square) {
        if (board == null || finished) return;

        if (status.equals("WAITING")) return;

        if (!isMyTurn()) return;

        if (isMyPiece(square)) {

            if (square.equals(selectedSquare)) {
                selectedSquare = null;
            } else {
                selectedSquare = square;
            }

            renderBoard();
            return;
        }

        if (selectedSquare != null) {
            makeMove(selectedSquare, square);
        }
    }

    private boolean isMyPiece(Square square) {
        var piece = board.getPieces().get(square);

        return piece != null &&
                piece.color().name()
                        .equalsIgnoreCase(session.color());
    }

    private void makeMove(Square from, Square to) {
        selectedSquare = null;
        try {
            PieceType promotion = null;
            if (isPromotion(from, to)) {
                promotion = requestPromotion();
                if (promotion == null) {
                    renderBoard();
                    return;
                }
            }
            MoveResponse response = service.sendMove(
                    session.roomId(),
                    session.playerId(),
                    from.x(),
                    from.y(),
                    to.x(),
                    to.y(),
                    promotion
            );
            Move lastMove = new Move(from, to, promotion);
            ui.execute(() -> view.setLastMove(lastMove));
            updateBoard(
                    response.fen(),
                    response.status()
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } catch (Exception e) {
            renderBoard();

            ui.execute(() ->
                    view.showError(e.getMessage())
            );
        }
    }

    public void stop() {
        worker.shutdownNow();
    }

    public void showHistory() {
        worker.execute(() -> {
            if (viewingHistory) return;

            try {
                List<Move> moves =
                        service.getHistory(session.roomId());

                historyController.loadHistory(moves);

                List<String> formattedMoves = new ArrayList<>();

                for (int i = 0; i < moves.size(); i++) {

                    String movement = historyController.formatMove(
                            moves.get(i)
                    );

                    formattedMoves.add((i + 1) + ". " + movement);
                }

                viewingHistory = true;
                selectedSquare = null;

                ui.execute(() ->
                        view.showHistory(formattedMoves)
                );

                renderHistory();

            } catch (Exception e) {
                ui.execute(() ->
                        view.showError(e.getMessage())
                );
            }
        });
    }

    private void renderHistory() {
        Board historicalBoard =
                historyController.getCurrentBoard();

        int index = historyController.getCurrentIndex();
        int total = historyController.getMoves().size();

        Move lastMove = index == 0
                ? null
                : historyController.getMoves().get(index - 1);

        ui.execute(() -> {
            view.setLastMove(lastMove);

            view.render(historicalBoard, null);

            view.updateHistoryPosition(index, total);

            view.showStatus(
                    "Reproduciendo historial: "
                            + index + " / " + total
            );
        });
    }

    public void previousMove() {
        worker.execute(() -> {
            if (!viewingHistory) return;

            historyController.previous();

            renderHistory();
        });
    }

    public void nextMove() {
        worker.execute(() -> {
            if (!viewingHistory) return;

            historyController.next();

            renderHistory();
        });
    }

    public void returnToLive() {
        worker.execute(() -> {
            if (!viewingHistory) return;

            try {
                RoomState room = service.getRoom(session.roomId());

                viewingHistory = false;
                selectedSquare = null;

                ui.execute(() -> {
                    view.showLive();
                    view.setLastMove(room.lastMove());
                });

                updateBoard(room.fen(), room.status());

            } catch (Exception e) {
                ui.execute(() ->
                        view.showError(e.getMessage())
                );
            }
        });
    }

    private boolean isPromotion(Square from, Square to) {
        Piece piece = board.getPieces().get(from);
        if (piece == null || piece.type() != PieceType.PAWN) {
            return false;
        }
        int promotionRow = piece.color() == Color.white ? 7 : 0;
        return to.x() == promotionRow
                && board.getLegalMoves(from).contains(to);
    }

    private PieceType requestPromotion() throws Exception {
        FutureTask<PieceType> task =
                new FutureTask<>(view::choosePromotion);
        ui.execute(task);
        return task.get();
    }
}