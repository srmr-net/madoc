package net.srmr.html;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

/**
 * Utility class to parse HTML and extract the content of a meta refresh tag.
 */
public class HtmlMetaRefreshParser {
    // Matches the entire <meta ...> tag
    private static final Pattern META_TAG_PATTERN = Pattern.compile("<meta\\s+([^>]+)>", Pattern.CASE_INSENSITIVE);
    
    // Matches the http-equiv="refresh" attribute (handles optional quotes)
    private static final Pattern HTTP_EQUIV_PATTERN = Pattern.compile("http-equiv\\s*=\\s*(['\"]?)refresh\\1", Pattern.CASE_INSENSITIVE);
    
    // Matches the content="<value>" attribute, handling double quotes, single quotes, or unquoted values
    private static final Pattern CONTENT_PATTERN = Pattern.compile("content\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))", Pattern.CASE_INSENSITIVE);

    private HtmlMetaRefreshParser() {
        // Utility class, do not instantiate
    }



    public static @Nullable String getRedirect(@Nullable String html) {
        if (html == null || html.isEmpty())
            return null;

        return removeUrlPrefix(removeUrlPrefix(stripSeconds(extractRefreshContent(html))));
    }

    /**
     * Finds a {@code <meta>} tag with {@code http-equiv="refresh"} in the given HTML string
     * and returns the value of its {@code content} attribute.
     *
     * @param html the HTML string to parse
     * @return an {@link String} containing the refresh content if found, or null otherwise
     */
    public static @Nullable String extractRefreshContent(@Nullable String html) {
        if (html == null || html.isEmpty())
            return null;

        Matcher metaMatcher = META_TAG_PATTERN.matcher(html);
        while (metaMatcher.find()) {
            String attributes = metaMatcher.group(1);
            
            // Check if this meta tag is a refresh tag
            if (HTTP_EQUIV_PATTERN.matcher(attributes).find()) {
                Matcher contentMatcher = CONTENT_PATTERN.matcher(attributes);
                if (contentMatcher.find()) {
                    // Extract the content value based on which group matched
                    String content = contentMatcher.group(1);     // Double quotes
                    if (content == null) {
                        content = contentMatcher.group(2); // Single quotes
                    }
                    if (content == null) {
                        content = contentMatcher.group(3); // Unquoted
                    }
                    return content;
                }
            }
        }
        
        return null;
    }

    /**
     * Removes the seconds count and semicolon from the refresh content, if present.
     * For example, given {@code "0;url=https://example.com/"},
     * this returns {@code "url=https://example.com/"}.
     *
     * @param content the String containing the refresh content
     * @return a String containing the content without the seconds count and semicolon
     */
    @SuppressWarnings("null")
    public static @Nullable String stripSeconds(@Nullable String content) {
        if (content == null || content.isEmpty())
            return null;

        String trimmed = content.trim();
        int semiIndex = trimmed.indexOf(';');
        if (semiIndex != -1) {
            // Check if the part before the semicolon is numeric
            String potentialSeconds = trimmed.substring(0, semiIndex).trim();
            if (potentialSeconds.matches("\\d+")) {
                return trimmed.substring(semiIndex + 1).trim();
            }
        }
        return trimmed;
    }

    /**
     * Removes the "url=" prefix (case-insensitive) from the refresh content, if present.
     * Leading and trailing whitespace are also removed.
     * For example, given {@code "url=https://example.com/"},
     * this returns {@code "https://example.com/"}.
     *
     * @param content the String containing the refresh content
     * @return an String containing the content without the "url=" prefix
     */
    public static @Nullable String removeUrlPrefix(@Nullable String content) {
        if (content == null || content.isEmpty()) {
            return null;
        }

        String trimmed = content.trim();
        // Case-insensitive check for the "url=" prefix
        if (trimmed.regionMatches(true, 0, "url=", 0, 4)) {
            return trimmed.substring(4).trim();
        }
        return trimmed;
        
    }




}
