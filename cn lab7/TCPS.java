import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPS {
    public static final int PORT = 4000;

    public static void main(String[] args) { // args = arguments
        try (ServerSocket ss = new ServerSocket(PORT)) { // ss = serverSocket
            System.out.println("Server ready for connection on port " + PORT);

            try (
                Socket cs = ss.accept(); // cs = clientSocket
                BufferedReader in = new BufferedReader(new InputStreamReader(cs.getInputStream())); // in = input stream reader
                PrintWriter out = new PrintWriter(cs.getOutputStream(), true) // out = output stream writer
            ) {
                System.out.println("Connection established with " + cs.getInetAddress() + ":" + cs.getPort());

                String fn = in.readLine(); // fn = fileName
                if (fn == null || fn.trim().isEmpty()) {
                    out.println("ERROR: No filename received.");
                    return;
                }

                fn = fn.trim();
                File f = new File(fn); // f = file

                if (!f.exists() || !f.isFile()) {
                    out.println("ERROR: File '" + fn + "' not found on server.");
                    return;
                }

                try (BufferedReader fr = new BufferedReader(new FileReader(f))) { // fr = fileReader
                    String ln; // ln = line
                    while ((ln = fr.readLine()) != null) {
                        out.println(ln);
                    }
                }
            }
        } catch (IOException e) { // e = exception
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
