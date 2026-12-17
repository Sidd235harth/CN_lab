import java.util.Random;
import java.util.Scanner;

public class Leaky {
    // --- Shared Bucket State Variables ---
    private int bsize = 0;               // bsize: current Bucket Size (bytes currently filled)
    private int packetNum = 1;           // packetNum: Packet Number counter for accepted packets
    private volatile boolean stopped = false; // Flag to safely stop packet generation across threads

    // --- Constants ---
    public static final int bmax = 1024; // bmax: Bucket Maximum capacity (in bytes)
    public static final int orate = 100; // orate: Output Rate (bytes leaked per interval)
    public static final int delay = 1500; // Delay between each leak cycle (in milliseconds)

    // --- Random Number Generators ---
    private final Random randPacket = new Random();   // randPacket: generates random packet sizes
    private final Random randInterval = new Random(); // randInterval: generates random arrival delays

    // =========================================================================
    // Thread 1: Simulates incoming network packets entering the bucket
    // =========================================================================
    public class Generating extends Thread {
        @Override
        public void run() {
            while (!stopped) {
                int tgen = randInterval.nextInt(3000);     // tgen: Time to Generate next packet (0 to 2999 ms)
                int packet = randPacket.nextInt(512) + 1;  // Random incoming packet size (1 to 512 bytes)

                // Synchronized block prevents race conditions with the Leaking thread when modifying bsize
                synchronized (Leaky.this) {
                    if (stopped) {
                        break;
                    }

                    // Check if the incoming packet fits in the bucket
                    if (bsize + packet <= bmax) {
                        bsize += packet;
                        System.out.printf("%10d %12d %14d %16d %12s%n",
                                packetNum++, packet, bsize, bmax - bsize, "-");
                    } else {
                        // Bucket overflow: packet is dropped
                        System.out.printf("%10s %12d %14d %16d %12s%n",
                                "DROP", packet, bsize, bmax - bsize, "OVERFLOW");
                    }
                }

                // Pause before generating the next packet
                try {
                    Thread.sleep(tgen);
                } catch (InterruptedException e) { // e: caught Exception
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    // =========================================================================
    // Thread 2: Simulates data leaking out of the bucket at a constant rate
    // =========================================================================
    public class Leaking extends Thread {
        @Override
        public void run() {
            while (true) {
                int leaked = 0;               // Bytes actually leaked in this cycle
                int currentSize;              // Snapshot of bsize after leaking
                int remainingSpace;           // Remaining free capacity (bmax - bsize)
                boolean shouldExit = false;   // Becomes true once stopped AND bucket is completely empty

                // Synchronized block safely reads and reduces bsize
                synchronized (Leaky.this) {
                    if (bsize > 0) {
                        // Leak either the full orate or whatever is left in the bucket
                        leaked = Math.min(bsize, orate);
                        bsize -= leaked;
                    } else if (stopped) {
                        shouldExit = true;
                    }
                    currentSize = bsize;
                    remainingSpace = bmax - bsize;
                }

                // Print final drained message and exit thread when no data remains
                if (shouldExit) {
                    System.out.printf("%10s %12s %14d %16d %12d%n",
                            "DRAINED", "-", currentSize, remainingSpace, 0);
                    break;
                }

                // Print current leak event details
                System.out.printf("%10s %12s %14d %16d %12d%n",
                        "LEAK", "-", currentSize, remainingSpace, leaked);

                // Wait for the fixed leak interval before leaking again
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) { // e: caught Exception
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    // =========================================================================
    // Main Method: Sets up threads, displays table header, and handles user stop
    // =========================================================================
    public static void main(String[] args) {
        Leaky le = new Leaky();                // le: instance of the Leaky class
        Scanner sc = new Scanner(System.in);   // sc: Scanner reading input from the keyboard
        Generating g = le.new Generating();    // g: Generating thread instance
        Leaking l = le.new Leaking();          // l: Leaking thread instance

        // Print simulation configuration and table column headers
        System.out.println("Started");
        System.out.println("Bucket Capacity: " + bmax + " bytes | Output Rate: " + orate + " bytes every " + (delay / 1000.0) + " sec");
        System.out.println("Press Enter (or type any text and press Enter) to stop packet generation:");
        System.out.printf("%10s %12s %14s %16s %12s%n",
                "Pkt/Event", "InputPkt", "BucketFilled", "RemainingSpace", "OutputRate");

        // Start both threads concurrently
        g.start();
        l.start();

        // Wait until the user presses Enter, then signal threads to stop
        if (sc.hasNextLine()) {
            sc.nextLine();
        }
        le.stopped = true;

        // Wait for both threads to finish executing before closing input
        try {
            g.join();
            l.join();
        } catch (InterruptedException e) { // e: caught Exception
            Thread.currentThread().interrupt();
        }
        sc.close();
    }
}
