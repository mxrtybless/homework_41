import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class EchoServer {

    private final int port;

    private EchoServer(int port) {
        this.port = port;
    }

    public static EchoServer bindToPort(int port) {
        return new EchoServer(port);
    }

    public void run() {
        try (ServerSocket server = new ServerSocket(port)) {
            try (var clientSocket = server.accept()) {
                handle(clientSocket);
            }
        } catch (IOException e) {
            System.out.printf("Вероятнее всего порт %s занят.%n", port);
            e.printStackTrace();
        }
    }

    private void handle(Socket socket) throws IOException {

        var input = socket.getInputStream();
        var output = socket.getOutputStream();

        InputStreamReader isr = new InputStreamReader(input, "UTF-8");

        PrintWriter writer = new PrintWriter(output);

        try (Scanner sc = new Scanner(isr); writer) {

            while (true) {

                String message = sc.nextLine().strip();

                String reversed =
                        new StringBuilder(message)
                                .reverse()
                                .toString();

                System.out.printf("Got: %s%n", message);

                writer.println(reversed);
                writer.flush();

                if ("bye".equalsIgnoreCase(message)) {
                    System.out.println("Bye Bye");
                    return;
                }
            }

        } catch (NoSuchElementException ex) {
            System.out.println("Client dropped connection");
        }
    }
}