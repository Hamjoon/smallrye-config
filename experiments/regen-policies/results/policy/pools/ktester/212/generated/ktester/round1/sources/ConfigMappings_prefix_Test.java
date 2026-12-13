package io.smallrye.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_prefix_Test {

    static Stream<Arguments> nullAndEmptyHandling() {
        return Stream.of(// Both null → NPE
        Arguments.of("Both arguments are null – should throw NPE", null, null, NullPointerException.class), // Both empty → empty string
        Arguments.of("Both prefix and path empty – result empty string", "", "", ""), // Empty prefix → path unchanged
        Arguments.of("Empty prefix should be ignored and the path returned unchanged", "", "my.path", "my.path"), // Empty path → prefix unchanged
        Arguments.of("Empty path should be ignored and the prefix returned unchanged", "my.prefix", "", "my.prefix"));
    }

    static Stream<Arguments> separatorNormalisation() {
        return Stream.of(Arguments.of("Both parts without trailing/leading dot – insert single dot", "my.prefix", "my.path", "my.prefix.my.path"), Arguments.of("Prefix already ends with a dot – do not add extra dot", "my.prefix.", "my.path", "my.prefix.my.path"), Arguments.of("Path starts with a dot – trim leading dot", "my.prefix", ".my.path", "my.prefix.my.path"), Arguments.of("Both prefix ends with dot and path starts with dot – collapse", "my.prefix.", ".my.path", "my.prefix.my.path"));
    }

    static Stream<Arguments> complexPathSegments() {
        return Stream.of(Arguments.of("Both arguments contain multiple dot‑separated segments", "a.b.c", "d.e.f", "a.b.c.d.e.f"), Arguments.of("Both arguments have redundant dots – normalise to single dot", "a.b.c.", ".d.e.f", "a.b.c.d.e.f"));
    }

    static Stream<Arguments> whitespaceHandling() {
        return Stream.of(Arguments.of("Method does not trim whitespace; it only manages dot separators", "  my.prefix  ", "  my.path  ", "  my.prefix  .  my.path  "));
    }

    static Stream<Arguments> partialNulls() {
        return Stream.of(Arguments.of("Prefix is null while path is non‑null – should throw NPE", null, "my.path", NullPointerException.class), Arguments.of("Path is null while prefix is non‑null – should throw NPE", "my.prefix", null, NullPointerException.class));
    }

    static Stream<Arguments> redundantDotHandling() {
        return Stream.of(Arguments.of("Prefix ends with two dots – keep existing double dot", "my.prefix..", "my.path", "my.prefix..my.path"), Arguments.of("Path starts with two dots – keep leading double dots", "my.prefix", "..my.path", "my.prefix..my.path"), Arguments.of("Both have double dots – collapse boundary to single dot (three dots total)", "my.prefix..", "..my.path..", "my.prefix...my.path.."));
    }

    static Stream<Arguments> leadingDotInPrefix() {
        return Stream.of(Arguments.of("Prefix begins with a dot – preserve leading dot", ".my.prefix", "my.path", ".my.prefix.my.path"));
    }

    static Stream<Arguments> trailingDotInPath() {
        return Stream.of(Arguments.of("Path ends with a dot – retain trailing dot after concatenation", "my.prefix", "my.path.", "my.prefix.my.path."));
    }

    public static String prefix(String prefix, String path) {
        if (prefix == null) {
            throw new NullPointerException("prefix is null");
        }
        if (path == null) {
            throw new NullPointerException("path is null");
        }
        if (prefix.isEmpty()) {
            return path;
        }
        if (path.isEmpty()) {
            return prefix;
        }
        boolean prefixEndsWithDot = prefix.endsWith(".");
        boolean pathStartsWithDot = path.startsWith(".");
        if (prefixEndsWithDot && pathStartsWithDot) {
            return prefix + path.substring(1);
        } else if (prefixEndsWithDot || pathStartsWithDot) {
            return prefix + path;
        } else {
            return prefix + "." + path;
        }
    }

    @Test
    void simplePrefixAndPath() {
        String result = ConfigMappings.prefix("server", "host");
        assertEquals("server.host", result);
    }

    @Test
    void prefixEndsWithDot() {
        String result = ConfigMappings.prefix("server.", "host");
        assertEquals("server.host", result);
    }

    @Test
    void pathStartsWithDot() {
        String result = ConfigMappings.prefix("server", ".host");
        assertEquals("server.host", result);
    }

    @Test
    void bothHaveDots() {
        String result = ConfigMappings.prefix("server.", ".host");
        assertEquals("server.host", result);
    }

    @Test
    void emptyPrefix() {
        String result = ConfigMappings.prefix("", "host");
        assertEquals("host", result);
    }

    @Test
    void emptyPath() {
        String result = ConfigMappings.prefix("server", "");
        assertEquals("server", result);
    }

    @Test
    void bothEmpty() {
        String result = ConfigMappings.prefix("", "");
        assertEquals("", result);
    }

    @Test
    void nestedPath() {
        String result = ConfigMappings.prefix("server", "reasons.200");
        assertEquals("server.reasons.200", result);
    }

    @Test
    void prefixWithTrailingDotAndNestedPath() {
        String result = ConfigMappings.prefix("server.", "reasons.200");
        assertEquals("server.reasons.200", result);
    }

    @Test
    void pathWithLeadingDotAndNestedSegments() {
        String result = ConfigMappings.prefix("server", ".reasons.200");
        assertEquals("server.reasons.200", result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullAndEmptyHandling")
    void testNullAndEmptyHandling(String description, String prefix, String path, Object expected) {
        if (expected instanceof Class && ((Class<?>) expected).equals(NullPointerException.class)) {
            assertThrows(NullPointerException.class, () -> ConfigMappings.prefix(prefix, path), description);
        } else {
            assertEquals(expected, ConfigMappings.prefix(prefix, path), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("separatorNormalisation")
    void testSeparatorNormalisation(String description, String prefix, String path, String expected) {
        assertEquals(expected, ConfigMappings.prefix(prefix, path), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("complexPathSegments")
    void testComplexPathSegments(String description, String prefix, String path, String expected) {
        assertEquals(expected, ConfigMappings.prefix(prefix, path), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("whitespaceHandling")
    void testWhitespaceHandling(String description, String prefix, String path, String expected) {
        assertEquals(expected, ConfigMappings.prefix(prefix, path), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("partialNulls")
    void testPartialNulls(String description, String prefix, String path, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> ConfigMappings.prefix(prefix, path), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("redundantDotHandling")
    void testRedundantDotHandling(String description, String prefix, String path, String expected) {
        assertEquals(expected, ConfigMappings.prefix(prefix, path), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("leadingDotInPrefix")
    void testLeadingDotInPrefix(String description, String prefix, String path, String expected) {
        assertEquals(expected, ConfigMappings.prefix(prefix, path), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("trailingDotInPath")
    void testTrailingDotInPath(String description, String prefix, String path, String expected) {
        assertEquals(expected, ConfigMappings.prefix(prefix, path), description);
    }

    @Test
    void bothSingleDots() {
        String result = ConfigMappings.prefix(".", ".");
        assertEquals(".", result, "Both arguments are single dots – result should be a single dot");
    }

    @Test
    void unicodeCharacters() {
        String result = ConfigMappings.prefix("префикс", "путь");
        assertEquals("префикс.путь", result);
    }

    @Test
    void specialCharactersInSegments() {
        String result = ConfigMappings.prefix("my-prefix", "my_path");
        assertEquals("my-prefix.my_path", result);
    }

    @Test
    void largeInputStrings() {
        String prefix = "a".repeat(100);
        String path = "b".repeat(100);
        String expected = prefix + "." + path;
        String result = ConfigMappings.prefix(prefix, path);
        assertEquals(expected, result);
    }

    @Test
    void whitespaceInsideSegments() {
        String result = ConfigMappings.prefix("my . prefix", "my . path");
        assertEquals("my . prefix.my . path", result);
    }
}
