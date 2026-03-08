package net.srmr;

import java.nio.charset.StandardCharsets;

import org.jboss.resteasy.reactive.RestPath;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import net.srmr.repo.Repo;

@Path("/sources")
public class SourcesResource {

    @GET
    @Path("/{groupId}/{artifactId}/{version}/{filePath:.+}")
    @Produces(MediaType.TEXT_PLAIN)
    public String hello(@RestPath String groupId, @RestPath String artifactId, @RestPath String version, @RestPath String filePath) {
        var source = Repo.findSources(groupId, artifactId, version, filePath).orElseThrow(NotFoundException::new);;
        return new String(source, StandardCharsets.UTF_8);
    }
}
