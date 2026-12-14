import java.io.*;
import java.net.*;
import java.util.*;

public class UDPS {
    public static void main(String[] args) {
        DatagramSocket skt = null;
        Scanner sc = new Scanner(System.in);
        
        try {
            // Step 1: Create DatagramSocket bound to port 2400
            skt = new DatagramSocket(2400);
            System.out.println("UDP Server running on port 2400... Waiting for client connection.");

            // Buffer to receive incoming request packet from client
            byte[] buffer = new byte[1000];

            while (true) {
                // Step 2: Prepare packet to receive trigger from the client
                DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                skt.receive(request); // Blocks until a packet arrives

                // Display that client contacted server
                String clientMsg = new String(request.getData(), 0, request.getLength()).trim();
                System.out.println("Received signal from client: " + clientMsg);

                // Step 3: Server user types message to send back
                System.out.print("Type message to send to client: ");
                String message = sc.nextLine();
                
                byte[] sendMsg = message.getBytes();

                // Step 4: Create a reply DatagramPacket targeting client's IP and port
                DatagramPacket reply = new DatagramPacket(
                    sendMsg, 
                    sendMsg.length, 
                    request.getAddress(), 
                    request.getPort()
                );

                // Step 5: Send message packet via UDP socket
                skt.send(reply);
                System.out.println("Message sent to client.");
            }
        } catch (Exception ex) {
            System.err.println("Server exception: " + ex.getMessage());
        } finally {
            if (skt != null && !skt.isClosed()) {
                skt.close();
            }
            sc.close();
        }
    }
}
