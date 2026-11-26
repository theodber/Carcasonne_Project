package connection;

import java.util.ArrayList;
import java.util.List;

import carcassonne.game.Game;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.player.Player;

public class MainArbitre {

    public static void main(String[] args) {
        int numberOfPlayers = Integer.parseInt(args[0]);
        final String uri = "ws://localhost:3000";

        System.out.println("=== Initialisation du Programme Arbitre ===");

        String[] tileDescs = {"c-f-c1-f", "f-f-f-f:A", "c-frf-frf-f","c-c-f-f", "frf-frf-frf-frf", "C-frf0-f0rf-C", "f-c0-f-c9", "f1-c-f2-c"};
        List<Tile> tiles = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            String desc = tileDescs[i % 8];
            tiles.add(TileParser.parseTile(desc, new Position(0, 0)));
        }

        String refereeId = "arbitre"; 
        ProtocolHandler protocolHandler = new ProtocolHandler(refereeId);
        GameClient client = new GameClient(protocolHandler, refereeId);
        
        protocolHandler.setNetworkClient(client);
        Thread networkThread = new Thread(() -> {
            try {
                System.out.println("Tentative de connexion au réflecteur sur " + uri + " ...");
                client.start(uri);
            } catch (InterruptedException e) {
                System.err.println("La connexion réseau a été interrompue.");
            } catch (Exception e) {
                System.err.println("Impossible de se connecter au réflecteur : " + e.getMessage());
            }
        });
        networkThread.start();
        synchronized (protocolHandler) {
            while (protocolHandler.getPlayers().size() < numberOfPlayers) {
                try {
                    System.out.println("En attente de " + (numberOfPlayers - protocolHandler.getPlayers().size()) + " joueurs");
                    protocolHandler.wait();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
        List<Player> players = protocolHandler.getPlayers();
        Game game = new Game(players, tiles);
        protocolHandler.setGame(game);

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        protocolHandler.startGame();
    }
}