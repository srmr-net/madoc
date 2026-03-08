package net.srmr;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import jakarta.ws.rs.NotFoundException;

import jakarta.inject.Inject;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import net.srmr.html.HtmlLinkFixer;
import net.srmr.html.HtmlMetaRefreshParser;
import net.srmr.md.MarkdownConverterService;
import net.srmr.repo.Repo;
import net.srmr.repo.RepoResource;
import net.srmr.repo.util.PathPredicates;
import net.srmr.repo.util.PathUtils;

import org.jboss.resteasy.reactive.RestPath;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Element;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Path("/docs")
public class DocsResource {
    @Inject
    MarkdownConverterService converterService;

    @GET
    @Path("/{groupId}/{artifactId}/{version}")
    @Produces(MediaType.TEXT_PLAIN)
    public Response index(@RestPath String groupId, @RestPath String artifactId, @RestPath String version) {
        var uri = UriBuilder.fromUri("/docs/{groupId}/{artifactId}/{version}/index.html").build(groupId, artifactId, version);
        return Response.temporaryRedirect(uri).build();
    }

    @GET
    @Path("/{groupId}/{artifactId}/{version}/{filePath:.+}")
    public Response getFile(@RestPath String groupId, @RestPath String artifactId, @RestPath String version, @RestPath String filePath) {

        if (PathPredicates.isHTML(filePath)){
            var redirectTo = PathUtils.toMarkDownPath(filePath);
            var uri = UriBuilder
                            .fromUri("/docs/{groupId}/{artifactId}/{version}")
                            .path(redirectTo)
                            .build(groupId, artifactId, version);

            return Response.temporaryRedirect(uri).build();

        }

        if (PathPredicates.isMarkdown(filePath)) {
            var htmlPath = PathUtils.toHtmlPath(filePath);
            var resource = Repo.findJavadoc(groupId, artifactId, version, htmlPath).orElseThrow(NotFoundException::new);
            var html = new String(resource.content(), StandardCharsets.UTF_8);
            var redirect = HtmlMetaRefreshParser.getRedirect(html);

            if (redirect != null) {
                var uri = UriBuilder
                            .fromUri("/docs/{groupId}/{artifactId}/{version}")
                            .path(redirect)
                            .build(groupId, artifactId, version);
                return Response.temporaryRedirect(uri).build();
            }

            var doc = Jsoup.parse(html);
            doc.getElementsByTag("noscript").forEach(Element::remove);
            doc.select(".top-nav").forEach(Element::remove);
            doc.select(".nav-list-search").forEach(Element::remove);

            var md = converterService.convertToMarkdown(doc.html());

            return Response.ok(md.getBytes(StandardCharsets.UTF_8), "text/markdown").build();
        }

        throw new NotFoundException();
   }
}
