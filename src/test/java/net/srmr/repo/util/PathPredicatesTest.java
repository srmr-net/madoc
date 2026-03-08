package net.srmr.repo.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class PathPredicatesTest {
    @Test
    void testIsMarkdown() {
        assertFalse(PathPredicates.isMarkdown(null));
        assertFalse(PathPredicates.isMarkdown("file.html"));
        assertTrue(PathPredicates.isMarkdown("file.md"));
    }
}
