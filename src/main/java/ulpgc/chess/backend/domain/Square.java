package ulpgc.chess.backend.domain;

public record Square(int x, int y) {
    public Square {
        if (x < 0 || x > 7 ||  y < 0 || y > 7){
            throw new IllegalArgumentException("Las coordenadas de la casilla deben estar entre 0 y 7.");
        }
    }
}
