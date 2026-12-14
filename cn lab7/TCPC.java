import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPC {
    public static final String HOST = "127.0.0.1";
    public static final int PORT = 4000;

    public static void main(String[] args) {
        try (
            Socket socket = new Socket(HOST, PORT);
            BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            System.out.print("Enter the filename: ");
            String fileName = keyboard.readLine();

            if (fileName == null) {
                return;
            }

            // Send filename to server (auto-flushed via PrintWriter(..., true))
            out.println(fileName.trim());

            // Read and print file contents returned by server until EOF
            String responseLine;
            while ((responseLine = in.readLine()) != null) {
                System.out.println(responseLine);
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
