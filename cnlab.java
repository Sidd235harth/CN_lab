import java.util.Random;
import java.util.Scanner;

public class Leaky {
    private int bsize = 0;
    private int packetNum = 1;
    private volatile boolean stopped = false;

    public static final int bmax = 1024;
    public static final int orate = 100;
    public static final int delay = 1500;

    private final Random randPacket = new Random();
    private final Random randInterval = new Random();

    public class Generating extends Thread {
        @Override
        public void run() {
            while (!stopped) {
                int tgen = randInterval.nextInt(3000);
                int packet = randPacket.nextInt(512) + 1;

                synchronized (Leaky.this) {
                    if (stopped) {
                        break;
                    }
                    if (bsize + packet <= bmax) {
                        bsize += packet;
                        System.out.printf("%10d %12d %14d %16d %12s%n",
                                packetNum++, packet, bsize, bmax - bsize, "-");
                    } else {
                        System.out.printf("%10s %12d %14d %16d %12s%n",
                                "DROP", packet, bsize, bmax - bsize, "OVERFLOW");
                    }
                }

                try {
                    Thread.sleep(tgen);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public class Leaking extends Thread {
        @Override
        public void run() {
            while (true) {
                int leaked = 0;
                int currentSize;
                int remainingSpace;
                boolean shouldExit = false;

                synchronized (Leaky.this) {
                    if (bsize > 0) {
                        leaked = Math.min(bsize, orate);
                        bsize -= leaked;
                    } else if (stopped) {
                        shouldExit = true;
                    }
                    currentSize = bsize;
                    remainingSpace = bmax - bsize;
                }

                if (shouldExit) {
                    System.out.printf("%10s %12s %14d %16d %12d%n",
                            "DRAINED", "-", currentSize, remainingSpace, 0);
                    break;
                }

                System.out.printf("%10s %12s %14d %16d %12d%n",
                        "LEAK", "-", currentSize, remainingSpace, leaked);

                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public static void main(String[] args) {
        Leaky le = new Leaky();
        Scanner in = new Scanner(System.in);

        Generating g = le.new Generating();
        Leaking l = le.new Leaking();

        System.out.println("Started");
        System.out.println("Bucket Capacity: " + bmax + " bytes | Output Rate: " + orate +
                " bytes every " + (delay / 1000.0) + " sec");
        System.out.println("Press Enter (or type any text and press Enter) to stop packet generation:");
        System.out.printf("%10s %12s %14s %16s %12s%n",
                "Pkt/Event", "InputPkt", "BucketFilled", "RemainingSpace", "OutputRate");

        g.start();
        l.start();

        if (in.hasNextLine()) {
            in.nextLine();
        }
        le.stopped = true;

        try {
            g.join();
            l.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        in.close();
    }
}
