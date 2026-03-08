package net.srmr.repo;

import java.io.File;
import java.nio.file.Files;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.jsoup.Jsoup;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.LoggerFactory;

import jakarta.ws.rs.core.UriBuilder;
import net.srmr.html.HtmlLinkFixer;
import net.srmr.md.MarkdownConverterService;
import net.srmr.repo.resolver.ArtifactResolver;
import net.srmr.repo.util.MimeTypeResolver;
import net.srmr.repo.util.PathPredicates;
import net.srmr.repo.util.PathUtils;

/**
 * Utility to create a {@link FileSystem} from a resolved JAR file.
 * <p>
 * This follows the approach described in the {@code jdk.zipfs} module summary.
 */
public class Repo {

    private Repo() {
        // utility class, prevent instantiation
    }


    @SuppressWarnings("null")
    @NullMarked
    public static Optional<byte[]> findSources(String groupId, String artifactId, String version, String filePath) {
        var resolver = new ArtifactResolver();
        var source = resolver
            .resolveSources(groupId, artifactId, version)
            .map(File::toPath)
            .map(Repo::jarPathToURI)
            .map(uri -> Repo.readFileInJar(uri, filePath));
        
        if (source.isPresent())
            return source;

        return resolver
            .resolveSources(groupId, artifactId, version)
            .map(File::toPath)
            .map(Repo::jarPathToURI)
            .map(uri -> Repo.readFileInJar(uri, filePath.replace('.', '/') + ".java"));
    }

    @SuppressWarnings("null")
    public static @NonNull Optional<RepoResource> findJavadoc(@Nullable String groupId, @Nullable String artifactId, @Nullable String version, @Nullable String filePath) {
        var resolver = new ArtifactResolver();

        return resolver
            .resolveJavadoc(groupId, artifactId, version)
            .map(File::toPath)
            .map(path -> readResourceInJar(path, filePath));
    }


    public static synchronized @Nullable RepoResource readResourceInJar(@Nullable Path jarPath, @Nullable String filePathName) {
        if (jarPath == null || filePathName == null || filePathName.isEmpty())
            return null;

        var uri = jarPathToURI(jarPath);
        Map<String, String> env = Map.of();
        
        try (var fs = FileSystems.newFileSystem(uri, env)) {
            var filePath = findPath(fs, filePathName);      
            var content = filePath == null ? null : Files.readAllBytes(filePath);
            var mimeType = MimeTypeResolver.resolveMimeType(filePath, content);

            return filePath == null ? null : new RepoResource(mimeType, content);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;        
    }

    static byte @Nullable [] readFileInJar(@Nullable URI uri, @Nullable String filePathName) {
        Map<String, String> env = Map.of();
        try (var fs = FileSystems.newFileSystem(uri, env)) {
            var filePath = findPath(fs, filePathName);
            return filePath == null ? null : Files.readAllBytes(filePath);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }


    static URI jarPathToURI(Path jarPath) {
        return URI.create("jar:" + jarPath.toUri().toString());
    }

    static @Nullable Path findPath(@Nullable FileSystem fs, @Nullable String filePath) {
        if (fs == null || filePath == null || filePath.isEmpty())
            return null;

        try {
            var path = fs.getPath(filePath);
            if (Files.exists(path))
                return path;
        } catch (InvalidPathException ex) {

        }

        try {
            var path = fs.getPath(filePath + ".html");
            if (Files.exists(path))
                return path;
        } catch (InvalidPathException ex) {

        }


        if (filePath.toLowerCase().endsWith(".md")) {
            var fp = filePath.substring(0, filePath.length() - 3) + ".html";
            try {
                var path = fs.getPath(fp);
                if (Files.exists(path))
                    return path;
            } catch (InvalidPathException ex) {

            }

        }

        return null;
    }    

}