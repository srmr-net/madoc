package net.srmr.repo.util;

import org.jspecify.annotations.Nullable;

public class PathPredicates {
    private PathPredicates() {

    }

    public static boolean isHTML(@Nullable String filePath) {
        if (filePath == null)
            return false;

        var l = filePath.toLowerCase();

        return l.endsWith(".html") || l.endsWith(".htm");
    }

    public static boolean isMarkdown(@Nullable String filePath) {
        return filePath != null && filePath.toLowerCase().endsWith(".md");
    }

    public static boolean isRelativeLink(@Nullable String href) {
        if (href == null || href.isEmpty())
            return false;

        var lc = href.toLowerCase();

        return !(lc.startsWith("http://") || lc.startsWith("https://"));
    }

}
