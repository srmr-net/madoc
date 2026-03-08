package net.srmr.repo.util;

import org.jspecify.annotations.Nullable;

public class PathUtils {
    private PathUtils() {

    }


    /**
     * Removes the ".html" or ".htm" extension (case-insensitive) from the refresh content, if present at the end.
     * For example, given {@code Optional.of("https://example.com/page.html")},
     * this returns {@code Optional.of("https://example.com/page")}.
     *
     * @param contentOpt the Optional containing the refresh content
     * @return an Optional containing the content without the ".html" or ".htm" extension
     */
    public static @Nullable String removeHtmlExtension(@Nullable String content) {
        if (content == null || content.isEmpty())
            return null;
        
        String trimmed = content.trim();
        String lowerCase = trimmed.toLowerCase();
        if (lowerCase.endsWith(".html")) {
            return trimmed.substring(0, trimmed.length() - 5);
        } else if (lowerCase.endsWith(".htm")) {
            return trimmed.substring(0, trimmed.length() - 4);
        }
        return trimmed;
        
    }

    public static @Nullable String removeMDExtension(@Nullable String content) {
        if (content == null || content.isEmpty())
            return null;
        
        String trimmed = content.trim();
        String lowerCase = trimmed.toLowerCase();
        if (lowerCase.endsWith(".md")) {
            return trimmed.substring(0, trimmed.length() - 3);
        } 
        return trimmed;
        
    }

    public static @Nullable String toMarkDownPath(@Nullable String path) {
        if (path == null)
            return null;

        return removeHtmlExtension(path) + ".md";
    }


    public static @Nullable String toHtmlPath(@Nullable String path) {
        if (path == null)
            return null;

        return removeMDExtension(path) + ".html";
    }

}
