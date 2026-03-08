package net.srmr.md;

import org.jspecify.annotations.Nullable;

import com.vladsch.flexmark.html2md.converter.FlexmarkHtmlConverter;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MarkdownConverterService {

    // The converter is thread-safe after initialization
    private final FlexmarkHtmlConverter converter;

    public MarkdownConverterService() {
        this.converter = FlexmarkHtmlConverter.builder().build();
    }

    public String convertToMarkdown(String html) {
        if (html == null || html.isBlank()) {
            return "";
        }
        return converter.convert(html);
    }

    public static boolean shouldBeConverted(@Nullable String filePath) {
        if (filePath == null || filePath.isEmpty())
            return false;

        var lfp = filePath.toLowerCase();
        return lfp.endsWith(".html") || lfp.endsWith(".htm");
    }
}