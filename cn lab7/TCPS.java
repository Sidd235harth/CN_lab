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

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server ready for connection on port " + PORT);

            try (
                Socket clientSocket = serverSocket.accept();
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
            ) {
                System.out.println("Connection established with " + clientSocket.getInetAddress() + ":" + clientSocket.getPort());

                String fileName = in.readLine();
                if (fileName == null || fileName.trim().isEmpty()) {
                    out.println("ERROR: No filename received.");
                    return;
                }

                fileName = fileName.trim();
                File file = new File(fileName);

                if (!file.exists() || !file.isFile()) {
                    out.println("ERROR: File '" + fileName + "' not found on server.");
                    return;
                }

                try (BufferedReader fileReader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = fileReader.readLine()) != null) {
                        out.println(line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}
