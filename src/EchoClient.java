import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class EchoClient {

    private final int port;
    private final String host;

    private EchoClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public static EchoClient connectTo(int port) {
        String localhost = "127.0.0.1";
        return new EchoClient(localhost, port);
    }

    public void run() {

        System.out.printf("Напиши bye, чтобы выйти%n%n%n");

        try (Socket socket = new Socket(host, port)) {

            Scanner keyboardScanner = new Scanner(System.in, "UTF-8");

            var output = socket.getOutputStream();
            var input = socket.getInputStream();

            PrintWriter writer = new PrintWriter(output);

            Scanner serverScanner =
                    new Scanner(
                            new InputStreamReader(input, "UTF-8")
                    );

            try (keyboardScanner; writer; serverScanner) {

                while (true) {

                    String message = keyboardScanner.nextLine();

                    writer.println(message);
                    writer.flush();

                    String response = serverScanner.nextLine();

                    System.out.printf(
                            "Server replied: %s%n",
                            response
                    );

                    if ("bye".equalsIgnoreCase(message)) {
                        return;
                    }
                }
            }

        } catch (NoSuchElementException ex) {
            System.out.printf("Connection dropped!%n");
        } catch (IOException e) {
            System.out.printf("Can't connect to %s:%s%n", host, port);
        }
    }
}