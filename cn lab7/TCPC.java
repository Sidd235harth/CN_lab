import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPC {
    public static final String HOST = "127.0.0.1";
    public static final int PORT = 4000;

    public static void main(String[] args) { // args = arguments
        try (
            Socket s = new Socket(HOST, PORT); // s = socket
            BufferedReader kb = new BufferedReader(new InputStreamReader(System.in)); // kb = keyboard
            PrintWriter out = new PrintWriter(s.getOutputStream(), true); // out = output stream writer
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream())) // in = input stream reader
        ) {
            System.out.print("Enter the filename: ");
            String fn = kb.readLine(); // fn = fileName

            if (fn == null) {
                return;
            }

            // Send filename to server (auto-flushed via PrintWriter(..., true))
            out.println(fn.trim());

            // Read and print file contents returned by server until EOF
            String rl; // rl = responseLine
            while ((rl = in.readLine()) != null) {
                System.out.println(rl);
            }
        } catch (IOException e) { // e = exception
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
