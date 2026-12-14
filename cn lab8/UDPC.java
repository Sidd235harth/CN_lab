import java.io.*;
import java.net.*;

public class UDPC {
    public static void main(String[] args) {
        DatagramSocket skt = null;
        
        try {
            // Step 1: Create a client datagram socket (binds to any available ephemeral port)
            skt = new DatagramSocket();

            // Step 2: Prepare initial trigger message to contact the server
            String msg = "Hello Server, waiting for your message...";
            byte[] b = msg.getBytes();
            
            InetAddress host = InetAddress.getByName("127.0.0.1"); // localhost
            int serverPort = 2400;

            // Step 3: Create and send packet to the server
            DatagramPacket request = new DatagramPacket(b, b.length, host, serverPort);
            skt.send(request);
            System.out.println("Sent signal to server... waiting for server to type a message...");

            // Step 4: Prepare buffer to receive the server's reply packet
            byte[] buffer = new byte[1000];
            DatagramPacket reply = new DatagramPacket(buffer, buffer.length);

            // Receive packet (blocks until server sends back text)
            skt.receive(reply);

            // Step 5: Extract and print the received message accurately based on received length
            String receivedMessage = new String(reply.getData(), 0, reply.getLength());
            System.out.println("\n[Client received]: " + receivedMessage);

        } catch (Exception ex) {
            System.err.println("Client exception: " + ex.getMessage());
        } finally {
            if (skt != null && !skt.isClosed()) {
                skt.close();
            }
        }
    }
}
