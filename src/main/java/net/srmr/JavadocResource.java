package net.srmr;

import java.nio.charset.StandardCharsets;

import jakarta.ws.rs.NotFoundException;

import jakarta.inject.Inject;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import net.srmr.html.HtmlMetaRefreshParser;
import net.srmr.md.MarkdownConverterService;
import net.srmr.repo.Repo;

import org.jboss.resteasy.reactive.RestPath;


@Path("/javadocs")
public class JavadocResource {

    @Inject
    MarkdownConverterService converterService;

    @GET
    @Path("/{groupId}/{artifactId}/{version}")
    @Produces(MediaType.TEXT_PLAIN)
    public Response index(@RestPath String groupId, @RestPath String artifactId, @RestPath String version) {
        var uri = UriBuilder.fromUri("/javadocs/{groupId}/{artifactId}/{version}/index.html").build(groupId, artifactId, version);
        return Response.temporaryRedirect(uri).build();
    }

    @GET
    @Path("/{groupId}/{artifactId}/{version}/{filePath:.+}")
    public Response getFile(@RestPath String groupId, @RestPath String artifactId, @RestPath String version, @RestPath String filePath) {
        var resource = Repo.findJavadoc(groupId, artifactId, version, filePath).orElseThrow(NotFoundException::new);

        if (resource.isNotHTML()) 
            return Response.ok(resource.content(), resource.mimeType()).build();

        var html = new String(resource.content(), StandardCharsets.UTF_8);
        var redirect = HtmlMetaRefreshParser.getRedirect(html);

        if (redirect != null) {
            var uri = UriBuilder
                        .fromUri("/javadocs/{groupId}/{artifactId}/{version}")
                        .path(redirect)
                        .build(groupId, artifactId, version);
            return Response.temporaryRedirect(uri).build();
        }
        return Response.ok(resource.content(), resource.mimeType()).build();
    }

}
