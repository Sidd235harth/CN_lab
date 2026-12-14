import java.util.Scanner;

public class RSA {
    private static int p, q, n, t, msg;
    private static int e, d;
    private static long cipherText;

    // Checks whether a given integer is prime
    public static boolean isPrime(int num) {
        if (num <= 1) {
            return false;
        }
        int limit = (int) Math.sqrt(num);
        for (int i = 2; i <= limit; i++) {
            if (num % i == 0) {
                return false;
            }
        }
        return true;
    }

    // Computes Greatest Common Divisor (GCD) using Euclidean algorithm
    public static int gcd(int a, int b) {
        while (b != 0) {
            int rem = a % b;
            a = b;
            b = rem;
        }
        return a;
    }

    // Finds modular multiplicative inverse d such that (d * e) % phi == 1
    public static int modInverse(int eVal, int phi) {
        for (int candidate = 2; candidate < phi; candidate++) {
            if (((long) candidate * eVal) % phi == 1) {
                return candidate;
            }
        }
        return -1;
    }

    // Modular exponentiation: computes (base ^ exp) % mod safely using long
    public static long modPow(long base, int exp, int mod) {
        long result = 1 % mod;
        long b = base % mod;
        for (int i = 0; i < exp; i++) {
            result = (result * b) % mod;
        }
        return result;
    }

    // Encrypts plaintext message using public key (e, n): C = (M^e) mod n
    public static void encrypt() {
        cipherText = modPow(msg, e, n);
        System.out.println("\nTHE ENCRYPTED MESSAGE IS: " + cipherText);
    }

    // Decrypts ciphertext using private key (d, n): M = (C^d) mod n
    public static void decrypt() {
        long decryptedMsg = modPow(cipherText, d, n);
        System.out.println("THE DECRYPTED MESSAGE IS: " + decryptedMsg);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Step 1: Input first prime number p
        System.out.print("ENTER FIRST PRIME NUMBER (p): ");
        p = sc.nextInt();
        if (!isPrime(p)) {
            System.out.println("WRONG INPUT: p must be a prime number.");
            sc.close();
            return;
        }

        // Input second distinct prime number q
        System.out.print("ENTER ANOTHER PRIME NUMBER (q): ");
        q = sc.nextInt();
        if (!isPrime(q) || p == q) {
            System.out.println("WRONG INPUT: q must be prime and different from p.");
            sc.close();
            return;
        }

        // Step 2 & 3: Compute n = p * q and Euler's totient t = (p - 1) * (q - 1)
        n = p * q;
        t = (p - 1) * (q - 1);

        // Input numeric message
        System.out.print("ENTER MESSAGE (integer less than " + n + "): ");
        msg = sc.nextInt();
        if (msg < 0 || msg >= n) {
            System.out.println("WRONG INPUT: Message must satisfy 0 <= msg < n.");
            sc.close();
            return;
        }

        // Step 4 & 5: Choose public exponent e (1 < e < t, gcd(e, t) == 1) and compute private exponent d
        e = -1;
        d = -1;
        for (int candidateE = 2; candidateE < t; candidateE++) {
            if (gcd(candidateE, t) == 1) {
                int candidateD = modInverse(candidateE, t);
                if (candidateD != -1 && candidateD != candidateE) {
                    e = candidateE;
                    d = candidateD;
                    break;
                }
            }
        }

        if (e == -1 || d == -1) {
            System.out.println("Could not generate valid RSA keys for given primes.");
            sc.close();
            return;
        }

        System.out.println("\nGenerated Keys:");
        System.out.println("n = " + n + ", t (phi(n)) = " + t);
        System.out.println("Public Key (e, n)  = (" + e + ", " + n + ")");
        System.out.println("Private Key (d, n) = (" + d + ", " + n + ")");

        // Encrypt and decrypt
        encrypt();
        decrypt();

        sc.close();
    }
}
