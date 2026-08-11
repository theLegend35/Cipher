import java.util.Scanner;

/**
 * Simple cipher toolbox I wrote for practice — encode/decode text with a few
 * classic schemes: Caesar, Vigenere, Atbash, Affine, and Baconian.
 */
public class Cipher {

    public static void main(String[] args) {
        // quick sanity checks
        System.out.println(cipherFinder("Caesar 1", "Hello", false));
        System.out.println(cipherFinder("Caesar 1", "Ifmmp", true));
        System.out.println(cipherFinder("Vigenere KEY", "Hello", false));
        System.out.println(cipherFinder("Vigenere KEY", "Rijvs", true));
        System.out.println(cipherFinder("Atbash", "Hello", false));
        System.out.println(cipherFinder("Atbash", "Svool", true));
        System.out.println(cipherFinder("Baconian", "HELLO", false));
        System.out.println(cipherFinder("Baconian", "aabbb aabaa ababb ababb abbba", true));
        System.out.println(cipherFinder("Affine 5 8", "Hello", false));
        System.out.println(cipherFinder("Affine 5 8", "Rclla", true));

        System.out.println();
        runInteractive();
    }

    // cipher string looks like "Caesar 3" or "Vigenere SECRET" or "Affine 5 8"
    public static String cipherFinder(String cipher, String text, boolean reverse) {
        String[] parts = cipher.trim().split("\\s+");
        if (parts.length == 0) {
            return "Not a valid cipher...";
        }

        return switch (parts[0]) {
            case "Caesar" -> {
                if (parts.length < 2) yield "Caesar needs a shift, like: Caesar 3";
                yield caesarCipher(text, Integer.parseInt(parts[1]), reverse);
            }
            case "Vigenere" -> {
                if (parts.length < 2) yield "Vigenere needs a key, like: Vigenere KEY";
                yield vigenereCipher(text, parts[1], reverse);
            }
            case "Atbash" -> atbashCipher(text);
            case "Affine" -> {
                if (parts.length < 3) yield "Affine needs two keys, like: Affine 5 8";
                yield affineCipher(text, Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), reverse);
            }
            case "Baconian" -> baconianCipher(text, reverse);
            default -> "Not a valid cipher...";
        };
    }

    private static String caesarCipher(String text, int shift, boolean reverse) {
        if (reverse) {
            shift = -shift;
        }
        // keep shift in a sane range so big numbers still work
        shift = ((shift % 26) + 26) % 26;

        StringBuilder out = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isLowerCase(c) ? 'a' : 'A';
                out.append((char) ((c - base + shift) % 26 + base));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static String vigenereCipher(String text, String key, boolean reverse) {
        StringBuilder out = new StringBuilder();
        int keyIndex = 0;
        String cleanKey = key.replaceAll("[^A-Za-z]", "");
        if (cleanKey.isEmpty()) {
            return "Vigenere key needs at least one letter.";
        }

        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isLowerCase(c) ? 'a' : 'A';
                int shift = Character.toLowerCase(cleanKey.charAt(keyIndex)) - 'a';
                if (reverse) {
                    shift = -shift;
                }
                out.append((char) ((c - base + shift + 26) % 26 + base));
                keyIndex = (keyIndex + 1) % cleanKey.length();
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    // Atbash is its own inverse, so encode and decode are the same
    private static String atbashCipher(String text) {
        StringBuilder out = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                if (Character.isLowerCase(c)) {
                    out.append((char) ('a' + ('z' - c)));
                } else {
                    out.append((char) ('A' + ('Z' - c)));
                }
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    // a/b groups for A-Z (added bbaaa/bbaab so Y and Z don't blow up)
    public static String baconianCipher(String text, boolean reverse) {
        final String[] codes = {
                "aaaaa", "aaaab", "aaaba", "aaabb", "aabaa", "aabab", "aabba", "aabbb",
                "abaaa", "abaab", "ababa", "ababb", "abbaa", "abbab", "abbba", "abbbb",
                "baaaa", "baaab", "baaba", "baabb", "babaa", "babab", "babba", "babbb",
                "bbaaa", "bbaab"
        };

        StringBuilder out = new StringBuilder();

        if (reverse) {
            String packed = text.toLowerCase().replaceAll("[^ab]", "");
            if (packed.isEmpty() || packed.length() % 5 != 0) {
                return "Invalid Baconian encoding!";
            }

            for (int i = 0; i < packed.length(); i += 5) {
                String chunk = packed.substring(i, i + 5);
                for (int j = 0; j < codes.length; j++) {
                    if (codes[j].equals(chunk)) {
                        out.append((char) ('A' + j));
                        break;
                    }
                }
            }
        } else {
            for (char c : text.toUpperCase().toCharArray()) {
                if (c >= 'A' && c <= 'Z') {
                    out.append(codes[c - 'A']).append(' ');
                }
            }
        }

        return out.toString().trim();
    }

    private static String affineCipher(String text, int a, int b, boolean reverse) {
        int inv = modInverse(a, 26);
        if (inv == -1) {
            return "Affine key 'a' must be coprime with 26 (try 1,3,5,7,9,11,15,17,19,21,23,25).";
        }

        StringBuilder out = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                int x = c - base;
                int y = reverse
                        ? Math.floorMod(inv * (x - b), 26)
                        : Math.floorMod(a * x + b, 26);
                out.append((char) (y + base));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    // returns -1 if there is no inverse
    public static int modInverse(int a, int m) {
        a = Math.floorMod(a, m);
        for (int x = 1; x < m; x++) {
            if ((a * x) % m == 1) {
                return x;
            }
        }
        return -1;
    }

    private static void runInteractive() {
        Scanner in = new Scanner(System.in);
        System.out.println("=== Cipher Tool ===");
        System.out.println("Formats: Caesar <n> | Vigenere <key> | Atbash | Affine <a> <b> | Baconian");
        System.out.println("Type quit to exit.\n");

        while (true) {
            System.out.print("Cipher: ");
            String cipher = in.nextLine().trim();
            if (cipher.equalsIgnoreCase("quit") || cipher.equalsIgnoreCase("exit")) {
                break;
            }

            System.out.print("Text: ");
            String text = in.nextLine();

            System.out.print("Encode or decode? (e/d): ");
            String mode = in.nextLine().trim().toLowerCase();
            boolean reverse = mode.startsWith("d");

            System.out.println("-> " + cipherFinder(cipher, text, reverse));
            System.out.println();
        }
    }
}
