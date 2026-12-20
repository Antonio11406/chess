package ulpgc.chess.backend.infrastructure;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ulpgc.chess.backend.domain.*;
import ulpgc.chess.backend.ports.output.RoomRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static javax.management.remote.JMXConnectorFactory.connect;

public class SQLiteRoomRepository implements RoomRepository {

    private final String url;
    private final  Gson gson = new Gson();

    public SQLiteRoomRepository(String url) {
        this.url = "jdbc:sqlite:" + url;
        initializeDatabase();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void initializeDatabase() {
        String sql = """
            CREATE TABLE IF NOT EXISTS rooms (
                id TEXT PRIMARY KEY,
                white_id TEXT NOT NULL,
                white_name TEXT NOT NULL,
                black_id TEXT,
                black_name TEXT,
                fen TEXT NOT NULL,
                status TEXT NOT NULL,
                created_at TEXT NOT NULL,
                moves TEXT NOT NULL
            )
            """;

        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(sql);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al inicializar la base de datos", e
            );
        }
    }

    @Override
    public void save(Room room) {
        String sql = """
                INSERT INTO rooms(id, white_id, white_name, black_id, black_name,
                fen, status, created_at, moves)
                VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET 
                white_id = excluded.white_id,
                white_name = excluded.white_name,
                black_id = excluded.black_id,
                black_name = excluded.black_name,
                fen = excluded.fen,
                status = excluded.status,
                created_at = excluded.created_at,
                moves = excluded.moves
                """;
        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            Player white = room.getWhitePlayer();
            Player black = room.getBlackPlayer();

            statement.setString(1, room.getId());
            statement.setString(2, white.id());
            statement.setString(3, white.name());

            statement.setString(4, black == null ? null : black.id());
            statement.setString(5, black == null ? null : black.name());

            statement.setString(6,
                    FenMapper.toFen(room.getBoard()));

            statement.setString(7,
                    room.getStatus().name());

            statement.setString(8,
                    room.getCreatedAt().toString());

            statement.setString(9,
                    gson.toJson(room.getMoves()));

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar la sala", e
            );
        }
    }

    @Override
    public Optional<Room> findById(String id) {
        String sql = " SELECT * FROM rooms WHERE id = ?";
        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapRoom(result));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la sala", e
            );
        }
    }

    private Room mapRoom(ResultSet result)
            throws SQLException {

        String id = result.getString("id");

        Player white = new Player(
                result.getString("white_id"),
                result.getString("white_name")
        );
        Player black = null;

        if (result.getString("black_id") != null &&
                result.getString("black_name") != null) {

            black = new Player(
                    result.getString("black_id"),
                    result.getString("black_name")
            );
        }

        Board board = FenMapper.fromFen(
                result.getString("fen")
        );

        GameStatus status = GameStatus.valueOf(
                result.getString("status")
        );

        LocalDateTime createdAt = LocalDateTime.parse(
                result.getString("created_at")
        );

        List<Move> moves = gson.fromJson(
                result.getString("moves"),
                new TypeToken<List<Move>>() {}.getType()
        );

        return new Room(
                id, white, black, board,
                status, createdAt, moves
        );
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM rooms WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al comprobar la sala", e
            );
        }
    }
}
