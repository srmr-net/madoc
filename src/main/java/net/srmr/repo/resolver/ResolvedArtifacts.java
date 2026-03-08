package net.srmr.repo.resolver;

import java.io.File;
import java.util.Optional;

/**
 * Result object containing optional resolved source and javadoc artifacts.
 */
public record ResolvedArtifacts(Optional<File> sources, Optional<File> javadoc) {
    
    /**
     * @return true if both sources and javadoc were not found
     */
    public boolean isEmpty() {
        return sources.isEmpty() && javadoc.isEmpty();
    }
}
