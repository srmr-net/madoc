package net.srmr.repo.resolver;

import eu.maveniverse.maven.mima.context.Context;
import eu.maveniverse.maven.mima.context.ContextOverrides;
import eu.maveniverse.maven.mima.context.Runtime;
import eu.maveniverse.maven.mima.context.Runtimes;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.artifact.DefaultArtifact;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.resolution.ArtifactResult;

import java.io.File;
import java.util.Optional;

public class ArtifactResolver {
    private final Runtime runtime;
    private final ContextOverrides overrides;

    /**
     * Create a new resolver utilizing the default MIMA runtime and user settings.
     */
    public ArtifactResolver() {
        this.runtime = Runtimes.INSTANCE.getRuntime();
        this.overrides = ContextOverrides.create().withUserSettings(true).build();
    }

    /**
     * Resolves both javadoc and sources for a given Maven dependency coordinate (GAV).
     *
     * @param groupId    the group ID
     * @param artifactId the artifact ID
     * @param version    the version
     * @return a record potentially containing the resolved files
     */
    public ResolvedArtifacts resolve(String groupId, String artifactId, String version) {
        return new ResolvedArtifacts(
                resolveClassifier(groupId, artifactId, version, "sources"),
                resolveClassifier(groupId, artifactId, version, "javadoc")
        );
    }

    /**
     * Resolves the javadoc jar for a given Maven dependency.
     */
    public Optional<File> resolveJavadoc(String groupId, String artifactId, String version) {
        return resolveClassifier(groupId, artifactId, version, "javadoc");
    }

    /**
     * Resolves the sources jar for a given Maven dependency.
     */
    public Optional<File> resolveSources(String groupId, String artifactId, String version) {
        return resolveClassifier(groupId, artifactId, version, "sources");
    }

    private Optional<File> resolveClassifier(String groupId, String artifactId, String version, String classifier) {
        try (Context context = runtime.create(overrides)) {
            // Extension is "jar" for both javadoc and sources
            Artifact artifact = new DefaultArtifact(groupId, artifactId, classifier, "jar", version);
            
            ArtifactRequest artifactRequest = new ArtifactRequest();
            artifactRequest.setArtifact(artifact);
            artifactRequest.setRepositories(context.remoteRepositories());

            ArtifactResult artifactResult = context.repositorySystem()
                    .resolveArtifact(context.repositorySystemSession(), artifactRequest);

            if (artifactResult.isResolved() && artifactResult.getArtifact() != null) {
                return Optional.of(artifactResult.getArtifact().getFile());
            }
        } catch (ArtifactResolutionException e) {
            // Will occur if the specific classifier jar does not exist in the repositories.
            // We return empty since javadoc/sources are often optional or missing.
        }
        return Optional.empty();
    }
}
