package connection;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CountDownLatch;


public class GameClient implements WebSocket.Listener {

    private final ProtocolHandler protocolHandler;
    private final String myId;
    private CountDownLatch latch;
    private WebSocket webSocket;
    private StringBuilder messageBuffer;

    public GameClient(ProtocolHandler protocolHandler, String myId) {
        this.protocolHandler = protocolHandler;
        this.myId = myId;
        this.latch = new CountDownLatch(1);
        this.messageBuffer = new StringBuilder();
    }


    public void sendMessage(String message) {
        if (this.webSocket != null) {
            System.out.println("JAVA ENVOIE : " + message);
            this.webSocket.sendText(message, true);
        }
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        this.webSocket = webSocket;
        System.out.println("JAVA : Connecté au réflecteur en tant qu'Arbitre !");
        

        webSocket.sendText(myId + " ENTERS", true);
        webSocket.request(1); 
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        messageBuffer.append(data);
        if (last) {
            protocolHandler.handleMessage(messageBuffer.toString());
            messageBuffer.setLength(0); 
        }
        webSocket.request(1); 
        return null;
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        System.out.println("JAVA : Déconnecté du réflecteur.");
        latch.countDown();
        return null;
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        latch.countDown();
    }

    public void start(String uri) throws InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        client.newWebSocketBuilder()
              .buildAsync(URI.create(uri), this)
              .join();
        latch.await(); 
    }
}
