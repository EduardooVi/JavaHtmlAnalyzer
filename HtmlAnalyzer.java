// Arquivo: HtmlAnalyzer.java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

public class HtmlAnalyzer {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java HtmlAnalyzer <url>");
            return;
        }

        String urlString = args[0];
        String deepestText = findDeepestText(urlString);

        if (deepestText == null) {
            System.out.println("URL connection error");
        } else {
            System.out.println(deepestText);
        }
    }

    private static String findDeepestText(String urlString) {
        String htmlContent;
        try {
            URL url = new URL(urlString);
            URLConnection conn = url.openConnection();
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
            htmlContent = sb.toString();
        } catch (IOException e) {
            return null; // Indicate connection error
        }

        String[] lines = htmlContent.split("\n");

        int currentDepth = 0;
        int maxDepth = -1;
        String resultText = "";

        for (String rawLine : lines) {
            String line = rawLine.strip(); // Remove leading/trailing spaces
            if (line.isEmpty()) continue;

            if (isOpeningTag(line)) {
                currentDepth++;
            } else if (isClosingTag(line)) {
                if (currentDepth == 0) {
                    System.out.println("malformed HTML");
                    System.exit(0); // Encerra imediatamente se detectar erro
                }
                currentDepth--;
            } else { // It's a text node
                if (currentDepth > maxDepth) {
                    maxDepth = currentDepth;
                    resultText = line;
                }
            }
        }

        if (currentDepth != 0) {
            System.out.println("malformed HTML");
            System.exit(0); // Encerra imediatamente se detectar erro
        }

        return resultText;
    }

    private static boolean isOpeningTag(String s) {
        return s.startsWith("<") && !s.startsWith("</");
    }

    private static boolean isClosingTag(String s) {
        return s.startsWith("</");
    }
}