package io.smallrye.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ConfigMappings_prefix_2_Test {

    private static Stream<Arguments> branchCoverageCases() {
        return Stream.of(// 1. prefix empty → return path unchanged
        Arguments.of("", "database.url", new StringBuilder(), "database.url", null, "When the prefix is empty the method should return the path unchanged"), // 2. path empty → return prefix unchanged
        Arguments.of("app.logging", "", new StringBuilder(), "app.logging", null, "When the path is empty the method should return the prefix unchanged"), // 3. path starts with '[' → append path directly (no dot)
        Arguments.of("service", "[0]", new StringBuilder(), "[0]", null, "Path starts with '[' – the method should concatenate without a dot"), // 4. normal path → prepend dot
        Arguments.of("service", "host", new StringBuilder(), ".host", null, "Standard case: non‑empty prefix and path, path does not start with '['"), // 5. pre‑populated StringBuilder, normal path
        Arguments.of("service", "host", new StringBuilder("base"), "base.host", null, "StringBuilder already contains data – a dot and the path are appended"), // 6. pre‑populated StringBuilder, path starts with '['
        Arguments.of("service", "[1]", new StringBuilder("base"), "base[1]", null, "Path starts with '[' and StringBuilder already contains data – path appended directly"), // 7. both prefix and path empty
        Arguments.of("", "", new StringBuilder(), "", null, "Both prefix and path are empty – the method returns an empty string"));
    }

    private static Stream<Arguments> additionalCases() {
        return Stream.of(// 1. empty prefix, path starts with '['
        Arguments.of("", "[2]", new StringBuilder(), "[2]", null, "Prefix empty, path starts with '[' – return the path unchanged"), // 2. empty prefix, normal path, StringBuilder pre‑filled (should be ignored)
        Arguments.of("", "service.host", new StringBuilder("ignored"), "service.host", null, "Prefix empty, normal path – StringBuilder content is ignored"), // 3. non‑empty prefix, empty path, StringBuilder pre‑filled (should be ignored)
        Arguments.of("app", "", new StringBuilder("ignored"), "app", null, "Path empty, prefix non‑empty – return prefix, ignore StringBuilder"), // 4. non‑empty prefix, empty path, null StringBuilder (should be ignored)
        Arguments.of("app", "", null, "app", null, "Path empty, StringBuilder is null – method returns prefix without NPE"), // 5. non‑empty prefix & path, null StringBuilder → NPE
        Arguments.of("app", "host", null, null, NullPointerException.class, "Both prefix and path non‑empty, null StringBuilder → NullPointerException"), // 6. path starts with '[' but also contains a dot
        Arguments.of("service", "[0].host", new StringBuilder(), "[0].host", null, "Path starts with '[' and contains a dot – whole path appended without extra dot"), // 7. path begins with a dot (double dot situation)
        Arguments.of("service", ".host", new StringBuilder(), "..host", null, "Path begins with a dot – method still prepends another dot, resulting in '..host'"), // 8. both prefix and path empty, StringBuilder pre‑populated
        Arguments.of("", "", new StringBuilder("xyz"), "", null, "Both prefix and path empty – return empty string regardless of StringBuilder content"));
    }

    private static Stream<Arguments> nullArgumentCases() {
        return Stream.of(// 1. null prefix
        Arguments.of(null, "host", new StringBuilder(), NullPointerException.class, "Prefix is null – should throw NullPointerException before any other processing"), // 2. null path (prefix non‑empty)
        Arguments.of("service", null, new StringBuilder(), NullPointerException.class, "Path is null while prefix is non‑empty – NullPointerException on path.isEmpty()"), // 3. both prefix and path null
        Arguments.of(null, null, new StringBuilder(), NullPointerException.class, "Both prefix and path are null – NullPointerException on prefix.isEmpty()"), // 4. null StringBuilder when path starts with '['
        Arguments.of("service", "[0]", null, NullPointerException.class, "StringBuilder is null and path starts with '[' – NullPointerException when attempting sb.append(path)"));
    }

    @Test
    void prefixWhenPrefixIsEmptyReturnsPath() {
        String prefix = "";
        String path = "some.path";
        // sb is empty
        StringBuilder sb = new StringBuilder(prefix);
        String result = ConfigMappings.prefix(prefix, path, sb);
        assertEquals(path, result, "When prefix is empty the method should return the path unchanged");
    }

    @Test
    void prefixWhenPathIsEmptyReturnsPrefix() {
        String prefix = "my.prefix";
        String path = "";
        StringBuilder sb = new StringBuilder(prefix);
        String result = ConfigMappings.prefix(prefix, path, sb);
        assertEquals(prefix, result, "When path is empty the method should return the prefix unchanged");
    }

    @Test
    void prefixWhenPathStartsWithBracketAppendsPathDirectly() {
        String prefix = "array";
        String path = "[0]";
        StringBuilder sb = new StringBuilder(prefix);
        String result = ConfigMappings.prefix(prefix, path, sb);
        assertEquals("array[0]", result, "When path starts with '[' the method should concatenate without a dot");
    }

    @Test
    void prefixWhenPathIsNormalAppendsDotAndPath() {
        String prefix = "server";
        String path = "host";
        StringBuilder sb = new StringBuilder(prefix);
        String result = ConfigMappings.prefix(prefix, path, sb);
        assertEquals("server.host", result, "When path is a normal segment the method should insert a dot between prefix and path");
    }

    /**
     * Covers the main conditional branches of {@code ConfigMappings.prefix}.
     */
    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("branchCoverageCases")
    void prefix_branchCoverage(String prefix, String path, StringBuilder sb, String expectedResult, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> ConfigMappings.prefix(prefix, path, sb), description);
        } else {
            String actual = ConfigMappings.prefix(prefix, path, sb);
            assertEquals(expectedResult, actual, description);
        }
    }

    /**
     * Additional scenarios that are not covered by the basic branch tests.
     */
    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("additionalCases")
    void prefix_additionalCases(String prefix, String path, StringBuilder sb, String expectedResult, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            assertThrows(expectedException, () -> ConfigMappings.prefix(prefix, path, sb), description);
        } else {
            String actual = ConfigMappings.prefix(prefix, path, sb);
            assertEquals(expectedResult, actual, description);
        }
    }

    /**
     * Verifies that {@code NullPointerException} is thrown when mandatory
     * arguments are {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("nullArgumentCases")
    void prefix_nullArgumentExceptions(String prefix, String path, StringBuilder sb, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ConfigMappings.prefix(prefix, path, sb), description);
    }
}
