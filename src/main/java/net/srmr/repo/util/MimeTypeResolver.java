package net.srmr.repo.util;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;


/**
 * Utility class to determine the MIME type of a file based on its name and/or content.
 */
public class MimeTypeResolver {
    private MimeTypeResolver() {
        // Utility class, do not instantiate
    }

    /**
     * Attempts to determine the MIME type of a file given its {@link Path} and content as a byte array.
     * Delegates to {@link #resolveMimeType(String, byte[])}.
     *
     * @param path    the path of the file (can be null)
     * @param content the content of the file as a byte array (can be null)
     * @return the resolved MIME type, or "application/octet-stream" if it could not be determined
     */
    public static String resolveMimeType(Path path, byte[] content) {
        String filename = (path != null && path.getFileName() != null) ? path.getFileName().toString() : null;
        return resolveMimeType(filename, content);
    }

    /**
     * Attempts to determine the MIME type of a file given its filename and content as a byte array.
     * This method first tries to guess the content type from the file extension.
     * If that fails, it tries to guess from the content bytes.
     * If both fail, it returns "application/octet-stream" as a fallback.
     *
     * @param filename the name of the file (can be null if only content sniffing is desired)
     * @param content  the content of the file as a byte array (can be null if only extension sniffing is desired)
     * @return the resolved MIME type, or "application/octet-stream" if it could not be determined
     */
    public static @NonNull String resolveMimeType(@Nullable String filename, byte @Nullable [] content) {
        String mimeType = null;

        // 1. Try to guess from the filename extension using java.nio.file.Files
        if (filename != null && !filename.isEmpty()) {
            Path path = Paths.get(filename);
            try {
                mimeType = Files.probeContentType(path);
            } catch (IOException e) {
                // Ignore and fall back to next method
            }
            
            // Files.probeContentType relies on the OS and might return null if unknown. 
            // Fallback to URLConnection's filename map if it's null.
            if (mimeType == null) {
                mimeType = URLConnection.guessContentTypeFromName(filename);
            }
        }

        // 2. If filename guessing failed, try to guess from the content magic bytes
        if (mimeType == null && content != null && content.length > 0) {
            try (ByteArrayInputStream bais = new ByteArrayInputStream(content)) {
                mimeType = URLConnection.guessContentTypeFromStream(bais);
            } catch (IOException e) {
                // Ignore and fall back to default
            }
        }

        // 3. Optional: Add specific fallbacks for common types that might not be reliably detected
        // especially important for web assets found in Javadoc jars
        if (mimeType == null && filename != null) {
            String lowerCaseName = filename.toLowerCase();
            if (lowerCaseName.endsWith(".css")) {
                mimeType = "text/css";
            } else if (lowerCaseName.endsWith(".js")) {
                mimeType = "text/javascript";
            } else if (lowerCaseName.endsWith(".html") || lowerCaseName.endsWith(".htm")) {
                mimeType = "text/html";
            } else if (lowerCaseName.endsWith(".svg")) {
                mimeType = "image/svg+xml";
            } else if (lowerCaseName.endsWith(".json")) {
                mimeType = "application/json";
            } else if (lowerCaseName.endsWith(".md")) {
                mimeType = "text/markdown";
            }
        }

        // 4. Default fallback
        if (mimeType == null) {
            mimeType = "application/octet-stream";
        }

        return mimeType;
    }
}
