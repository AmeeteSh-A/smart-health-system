import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommentRemover {
    public static void main(String[] args) {
        File folder = new File("."); // Current directory
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".java"));

        if (files == null) {
            System.out.println("No Java files found.");
            return;
        }

        // Regex to match: Strings OR Single-line comments OR Multi-line comments
        // We capture strings (Group 1) to preserve them, and ignore the rest (comments).
        String regex = "(\"(?:\\\\.|[^\\\\\"\\n])*\")|//.*?$|/\\*[\\s\\S]*?\\*/";
        Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);

        System.out.println("Cleaning comments from " + files.length + " files...");

        for (File file : files) {
            // Don't clean this tool itself, or it might delete its own logic explanation!
            if (file.getName().equals("CommentRemover.java")) continue;

            try {
                String content = Files.readString(file.toPath());
                StringBuilder newCode = new StringBuilder();
                Matcher matcher = pattern.matcher(content);

                while (matcher.find()) {
                    if (matcher.group(1) != null) {
                        // It found a string (e.g., "http://..."), Keep it!
                        matcher.appendReplacement(newCode, Matcher.quoteReplacement(matcher.group(1)));
                    } else {
                        // It found a comment, Replace with empty string
                        matcher.appendReplacement(newCode, "");
                    }
                }
                matcher.appendTail(newCode);

                // Extra polish: Remove empty lines left by deleted comments
                String cleanContent = newCode.toString().replaceAll("(?m)^[ \t]*\r?\n", "");

                Files.writeString(file.toPath(), cleanContent);
                System.out.println("✔ Cleaned: " + file.getName());

            } catch (IOException e) {
                System.out.println("❌ Error processing " + file.getName());
            }
        }
        System.out.println("Done! Your code is now comment-free.");
    }
}