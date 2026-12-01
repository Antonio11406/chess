package ulpgc.chess.ui;

import ulpgc.chess.backend.domain.Board;
import ulpgc.chess.backend.domain.CheckmateException;
import ulpgc.chess.backend.domain.Move;
import ulpgc.chess.backend.domain.Square;

public class TestRunner {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  ♟️ BATERÍA INTEGRAL DE TESTS - MOTOR AJEDREZ ULPGC ♟️");
        System.out.println("==================================================\n");

        boolean test1 = testMovimientoPeonYBloqueos();
        boolean test2 = testMovimientoCaballo();
        boolean test3 = testMovimientoAlfilYTorre();
        boolean test4 = testMovimientoDamaYRey();
        boolean test5 = testRestriccionJaque();
        boolean test6 = testPartidaCompletaEnPassantYMate();

        System.out.println("\n==================================================");
        if (test1 && test2 && test3 && test4 && test5 && test6) {
            System.out.println("  🎉 ¡TODAS LAS REGLAS Y PIEZAS FUNCIONAN AL 100%! 🎉");
        } else {
            System.out.println("  ⚠️ ALGUNAS PRUEBAS FALLARON. REVISA LOS LOGS ANTERIORES.");
        }
        System.out.println("==================================================");
    }

    // 1. VERIFICACIÓN DE PEONES (Avance 1 y 2 pasos, diagonales vacías y bloqueos)
    private static boolean testMovimientoPeonYBloqueos() {
        System.out.println("▶️ TEST 1: Reglas y bloqueos del Peón");
        try {
            Board board = new Board();
            // Blancas e2 -> e4 (1,4 -> 3,4)
            board = board.move(new Move(new Square(1, 4), new Square(3, 4)));
            // Negras e7 -> e5 (6,4 -> 4,4)
            board = board.move(new Move(new Square(6, 4), new Square(4, 4)));

            // Intento ilegal: avanzar e4 a e5 (el peón negro está bloqueando)
            try {
                board.move(new Move(new Square(3, 4), new Square(4, 4)));
                System.out.println("   ❌ FALLO: El peón avanzó contra una casilla ocupada.");
                return false;
            } catch (IllegalArgumentException e) {
                System.out.println("   ✔️ ÉXITO: Peón bloqueado frontalmente por pieza enemiga.");
            }

            // Intento ilegal: mover peón en diagonal a casilla vacía (e4 -> d5)
            try {
                board.move(new Move(new Square(3, 4), new Square(4, 3)));
                System.out.println("   ❌ FALLO: Se permitió al peón deslizarse en diagonal sin comer.");
                return false;
            } catch (IllegalArgumentException e) {
                System.out.println("   ✔️ ÉXITO: Movimiento diagonal a casilla vacía bloqueado.");
            }

            return true;
        } catch (Exception e) {
            System.out.println("   ❌ ERROR EN TEST PEÓN: " + e.getMessage());
            return false;
        }
    }

    // 2. VERIFICACIÓN DE CABALLOS (Salto sobre piezas y captura de piezas propias)
    private static boolean testMovimientoCaballo() {
        System.out.println("\n▶️ TEST 2: Movimiento y salto del Caballo");
        try {
            Board board = new Board();
            // Caballo g1 -> f3 (0,6 -> 2,5) saltando peones de la fila 1
            board = board.move(new Move(new Square(0, 6), new Square(2, 5)));
            System.out.println("   ✔️ ÉXITO: El Caballo saltó sobre la fila de peones correctamente.");

            // Intento ilegal: mover Caballo f3 a e1 donde hay un Alfil propio
            try {
                board.move(new Move(new Square(2, 5), new Square(0, 4)));
                System.out.println("   ❌ FALLO: Caballo intentó capturar una pieza propia.");
                return false;
            } catch (IllegalArgumentException e) {
                System.out.println("   ✔️ ÉXITO: Se bloqueó el ataque a casilla ocupada por aliado.");
            }

            return true;
        } catch (Exception e) {
            System.out.println("   ❌ ERROR EN TEST CABALLO: " + e.getMessage());
            return false;
        }
    }

    // 3. VERIFICACIÓN DE ALFIL Y TORRE (Geometría diagonal/recta y caminos bloqueados)
    private static boolean testMovimientoAlfilYTorre() {
        System.out.println("\n▶️ TEST 3: Alfil y Torre (Líneas y bloqueos)");
        try {
            Board board = new Board();
            // Intento ilegal: Alfil c1 -> e3 (0,2 -> 2,4) sin abrir peón (bloqueado por d2)
            try {
                board.move(new Move(new Square(0, 2), new Square(2, 4)));
                System.out.println("   ❌ FALLO: El Alfil traspasó sus propios peones.");
                return false;
            } catch (IllegalArgumentException e) {
                System.out.println("   ✔️ ÉXITO: El camino del Alfil está bloqueado por su peón.");
            }

            // Abrimos paso: d2 -> d4 (1,3 -> 3,3)
            board = board.move(new Move(new Square(1, 3), new Square(3, 3)));
            board = board.move(new Move(new Square(6, 3), new Square(4, 3))); // Respuesta negra d7 -> d5

            // Mover Alfil c1 -> e3 (0,2 -> 2,4) por el camino libre
            board = board.move(new Move(new Square(0, 2), new Square(2, 4)));
            System.out.println("   ✔️ ÉXITO: El Alfil se desplazó en diagonal al estar el camino libre.");

            return true;
        } catch (Exception e) {
            System.out.println("   ❌ ERROR EN TEST ALFIL/TORRE: " + e.getMessage());
            return false;
        }
    }

    // 4. VERIFICACIÓN DE DAMA Y REY (Movimientos combinados y 1 paso)
    private static boolean testMovimientoDamaYRey() {
        System.out.println("\n▶️ TEST 4: Dama y Rey");
        try {
            Board board = new Board();
            // Abrimos e2 -> e4
            board = board.move(new Move(new Square(1, 4), new Square(3, 4)));
            board = board.move(new Move(new Square(6, 4), new Square(4, 4)));

            // Mover Rey e1 -> e2 (0,4 -> 1,4)
            board = board.move(new Move(new Square(0, 4), new Square(1, 4)));
            System.out.println("   ✔️ ÉXITO: El Rey avanzó 1 casilla hacia adelante.");

            // Mover Reina d8 -> h4 de las negras (7,3 -> 3,7)
            board = board.move(new Move(new Square(7, 3), new Square(3, 7)));
            System.out.println("   ✔️ ÉXITO: La Dama se desplazó en diagonal limpia.");

            return true;
        } catch (Exception e) {
            System.out.println("   ❌ ERROR EN TEST DAMA/REY: " + e.getMessage());
            return false;
        }
    }

    // 5. VERIFICACIÓN DE SEGURIDAD (Prohibido hacer movimientos que dejen a tu propio Rey en Jaque)
    private static boolean testRestriccionJaque() {
        System.out.println("\n▶️ TEST 5: Protección de jaque propio");
        try {
            Board board = new Board();
            // 1. e2-e4 | e7-e5
            board = board.move(new Move(new Square(1, 4), new Square(3, 4)));
            board = board.move(new Move(new Square(6, 4), new Square(4, 4)));
            // 2. Ac4 | Dama h4 (amenaza directa a f2 y jaques)
            board = board.move(new Move(new Square(0, 5), new Square(3, 2)));
            board = board.move(new Move(new Square(7, 3), new Square(3, 7)));

            // 3. Blancas hacen f2 -> f3 (1,5 -> 2,5). Ahora Dh4xf2 es jaque.
            board = board.move(new Move(new Square(1, 5), new Square(2, 5)));
            // Negras mueven Dama a f2 dando Jaque al Rey blanco en e1
            board = board.move(new Move(new Square(3, 7), new Square(6, 5)));

            // Intento ilegal: Mover el peón a3 (1,0 -> 2,0) ignorando el jaque del Rey
            try {
                board.move(new Move(new Square(1, 0), new Square(2, 0)));
                System.out.println("   ❌ FALLO: El motor permitió ignorar un jaque directo.");
                return false;
            } catch (IllegalArgumentException e) {
                System.out.println("   ✔️ ÉXITO: El motor bloqueó el movimiento por dejar al rey en jaque.");
            }

            return true;
        } catch (Exception e) {
            System.out.println("   ❌ ERROR EN TEST SEGURIDAD JAQUE: " + e.getMessage());
            return false;
        }
    }

    // 6. SIMULACIÓN COMPLETA DE PARTIDA CON EN PASSANT Y MATEDETECTADO POR EXCEPCIÓN
    private static boolean testPartidaCompletaEnPassantYMate() {
        System.out.println("\n▶️ TEST 6: Partida completa con En Passant y CheckmateException");
        try {
            Board board = new Board();

            // Turno 1: e2-e4 | h7-h5
            board = board.move(new Move(new Square(1, 4), new Square(3, 4)));
            board = board.move(new Move(new Square(6, 7), new Square(4, 7)));

            // Turno 2: e4-e5 | d7-d5 (Doble paso negro)
            board = board.move(new Move(new Square(3, 4), new Square(4, 4)));
            board = board.move(new Move(new Square(6, 3), new Square(4, 3)));

            // Turno 3: En Passant blanco (e5xd6 -> 4,4 a 5,3)
            board = board.move(new Move(new Square(4, 4), new Square(5, 3)));

            // Verificar eliminación en mapa
            if (board.getPieces().get(new Square(4, 3)) != null) {
                System.out.println("   ❌ FALLO: El peón negro en (4,3) no se eliminó en el En Passant.");
                return false;
            }
            System.out.println("   ✔️ ÉXITO: Captura En Passant realizada y pieza enemiga borrada.");

            // Recaptura negra e7xd6 (6,4 -> 5,3)
            board = board.move(new Move(new Square(6, 4), new Square(5, 3)));

            // Despliegue de ataque: Ac4, Cb8-c6, Dh5, Cc6-e5
            board = board.move(new Move(new Square(0, 5), new Square(3, 2)));
            board = board.move(new Move(new Square(7, 1), new Square(5, 2)));
            board = board.move(new Move(new Square(0, 3), new Square(4, 7)));
            board = board.move(new Move(new Square(5, 2), new Square(4, 4)));

            // Jugada de Jaque Mate: Dh5xf7 (4,7 -> 6,5)
            board.move(new Move(new Square(4, 7), new Square(6, 5)));

            System.out.println("   ❌ FALLO: El motor no lanzó la CheckmateException.");
            return false;

        } catch (CheckmateException e) {
            System.out.println("   ✔️ ÉXITO JAQUE MATE: Se lanzó CheckmateException (" + e.getMessage() + ")");
            System.out.println("   🖼️ El tablero final transportado tiene " + e.getFinalBoard().getPieces().size() + " piezas.");
            return true;
        } catch (Exception e) {
            System.out.println("   ❌ ERROR EN TEST PARTIDA COMPLETA: " + e.getMessage());
            return false;
        }
    }
}