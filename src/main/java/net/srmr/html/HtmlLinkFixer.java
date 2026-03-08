package net.srmr.html;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.function.Function;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import jakarta.ws.rs.core.UriBuilder;
import net.srmr.JavadocResource;
import net.srmr.md.MarkdownConverterService;
import net.srmr.repo.RepoResource;
import net.srmr.repo.util.PathPredicates;
import net.srmr.repo.util.PathUtils;

public class HtmlLinkFixer {
    private final Function<@NonNull String, @NonNull String> fixFunction;


    private HtmlLinkFixer(final @NonNull Function<@NonNull String, @NonNull String> fixFunction) {
        this.fixFunction = fixFunction;
    }

    public static @NonNull HtmlLinkFixer build(@NonNull String groupId, @NonNull String artifactId, @NonNull String version, @NonNull String filePath) {
        return new HtmlLinkFixer(fixFunction(groupId, artifactId, version, filePath));
    }


    public String fix(byte[] bytes) {
        return fix(new String(bytes, StandardCharsets.UTF_8));
    }

    public String fix(String html) {
        return html;
/* 
        var doc = Jsoup.parse(html);
       
        doc.select("a[href]").forEach(link -> {
            href(link)
                .filter(PathPredicates::isRelativeLink)
               // .map(fixFunction)
                .ifPresent(uri ->  {link.attr("href", uri);});
        });
        return doc.html();
        */
    }


    @SuppressWarnings("null")
    private static @NonNull Function<@NonNull String, @NonNull String> fixFunction(@NonNull String groupId, @NonNull String artifactId, @NonNull String version, @NonNull String filePath){
        Function<String, String> prefixHref = href -> UriBuilder
                                .fromUri("/javadoc/{groupId}/{artifactId}/{version}")
                                .path(href)
                                .build(groupId, artifactId, version)
                                .toString();

        var convert = PathPredicates.isMarkdown(filePath);

        return convert
                ? prefixHref.andThen(PathUtils::removeHtmlExtension).andThen(a -> a + ".md")
                : prefixHref;
/*
        return r -> {
            if (r.isNotHTML())
                return r;

            var html = new String(r.content(), StandardCharsets.UTF_8);
            var doc = Jsoup.parse(html);

            HtmlLinkFixer.fixLinks(doc, f);

            if (convert) {
                var converterService = new MarkdownConverterService();
                var md = converterService.convertToMarkdown(doc.html());

                return new RepoResource("text/markdown", md.getBytes(StandardCharsets.UTF_8));
            }

            return new RepoResource("text/html", doc.html().getBytes(StandardCharsets.UTF_8));
        };
*/
    }

    
    @SuppressWarnings("null")
    private static @NonNull Optional<@NonNull String> href(@Nullable Element l) {
        return l == null 
            ? Optional.empty() 
            : Optional.ofNullable(l.attribute("href")).map(Attribute::getValue);
    }

    private static Function<String, String> prefixHref(String groupId, String artifactId, String version) {
        return href -> UriBuilder
                                .fromUri("/javadoc/{groupId}/{artifactId}/{version}")
                                .path(href)
                                .build(groupId, artifactId, version)
                                .toString();
    }
}
