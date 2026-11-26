package connection;

import java.util.ArrayList;
import java.util.List;
import carcassonne.game.Game;
import carcassonne.game.board.CannotPlaceException;
import carcassonne.game.board.position.Position;
import carcassonne.game.board.segment.Segment;
import carcassonne.game.board.segment.SegmentPart;
import carcassonne.game.board.tile.Tile;
import carcassonne.game.player.Player;

public class ProtocolHandler {
    
    private Game game;
    private GameClient networkClient;
    private String refereeId;
    private int globalMessageRank = 0; 
    private List<String> connectedPlayerNames = new ArrayList<>();

    public ProtocolHandler(String refereeId) {
        this.refereeId = refereeId;
    }

    public List<Player> getPlayers() {
        List<Player> players = new ArrayList<>();
        for (String name : connectedPlayerNames) {
            players.add(new Player(name));
        }
        return players;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public void setNetworkClient(GameClient client) {
        this.networkClient = client;
    }

    public void handleMessage(String rawMessage) {
        rawMessage = rawMessage.trim();
        if (rawMessage.isEmpty() || rawMessage.startsWith("#")) return;

        globalMessageRank++; 
        System.out.println("JAVA RECOIT (Rang " + globalMessageRank + ") : " + rawMessage);

        String[] parts = rawMessage.split("\\s+");
        if (parts.length < 2) return;

        String senderId = parts[0];
        String command = parts[1];

        if (senderId.equals(refereeId)) return;

        if (command.equals("PLACES")) {
            handlePlayerPlacement(senderId, parts);
        } else if (command.equals("ENTERS")) {
            synchronized (this) {
                if (game == null && !connectedPlayerNames.contains(senderId)) {
                    connectedPlayerNames.add(senderId);
                    System.out.println("Arbitre : Joueur enregistré : " + senderId);
                    this.notifyAll();
                }
            }
        } else if (command.equals("LEAVES")) {
            synchronized (this) {
                if (game == null && connectedPlayerNames.contains(senderId)) {
                    connectedPlayerNames.remove(senderId);
                    System.out.println("Arbitre : Joueur déconnecté : " + senderId);
                    this.notifyAll();
                }
            }
        }
    }

    private void handlePlayerPlacement(String senderId, String[] parts) {
        try {

            if (!senderId.equals(game.getCurrentPlayer().getName())) {
                networkClient.sendMessage(refereeId + " BLAMES " + globalMessageRank + " not-your-turn");
                return;
            }

            String tileDesc = parts[2];
            String[] coords = parts[3].split(":");
            int x = Integer.parseInt(coords[0]);
            int y = Integer.parseInt(coords[1]);
            Position pos = new Position(x, y);
            String meepleNumber = (parts.length > 4) ? parts[4] : "null";

            Tile offeredTile = game.offerNextTile();

            try {
                Tile tileToPlace = TileParser.parseTile(tileDesc, pos);
                offeredTile.setUp(tileToPlace.getUp());
                offeredTile.setRight(tileToPlace.getRight());
                offeredTile.setDown(tileToPlace.getDown());
                offeredTile.setLeft(tileToPlace.getLeft());
                offeredTile.setDescription(tileDesc);
            } catch (Exception e) {
                networkClient.sendMessage(refereeId + " BLAMES " + globalMessageRank + " illegal-tile");
                return;
            }
            try {
                game.placeOfferedTileAt(pos);
            } catch (CannotPlaceException e) {
                networkClient.sendMessage(refereeId + " BLAMES " + globalMessageRank + " illegal-position");
                return;
            }

            if (!meepleNumber.equals("null")) {
                try {
                    String[] indices = meepleNumber.split(":");
                    int edgeIndex = Integer.parseInt(indices[0]);
                    int partIndexInEdge = (indices.length > 1) ? Integer.parseInt(indices[1]) : 0;

                    SegmentPart targetPart = offeredTile.getSegmentPartByNumber(edgeIndex, partIndexInEdge);
                    
                    if (targetPart == null) {
                        throw new IllegalArgumentException("Partie de tuile inexistante");
                    }

                    Segment meepleSegment = targetPart.getSegment();
                    int partIndexInSegment = meepleSegment.getPartOrder().indexOf(targetPart);
                    
                    game.placeMeeple(meepleSegment, partIndexInSegment);

                } catch (Exception e) {
                    game.getBoard().removeTile(pos);
                    networkClient.sendMessage(refereeId + " BLAMES " + globalMessageRank + " illegal-meeple");
                    return; 
                }
            }

            System.out.println("Arbitre : Coup valide de " + senderId + " !");
            game.finishTurn();
            checkAndOfferNext();

        } catch (Exception e) {
            System.err.println("Arbitre : Erreur inconnue : " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void startGame() {
        checkAndOfferNext();
    }

    private void checkAndOfferNext() {
        if (game.isGameOver()) {
            handleEndGame();
            return;
        }
        Tile nextTile = game.offerNextTile();
        String nextPlayer = game.getCurrentPlayer().getName();
        networkClient.sendMessage(refereeId + " OFFERS " + nextTile.getDescription() + " " + nextPlayer);
    }

    private void handleEndGame() {
        if (!game.isEndGameScored()) game.scoreEndGame();
        for (Player p : game.getPlayers()) {
            networkClient.sendMessage(refereeId + " SCORES " + globalMessageRank + " " + p.getScore());
        }
        networkClient.sendMessage(refereeId + " CLOSES");
    }
}