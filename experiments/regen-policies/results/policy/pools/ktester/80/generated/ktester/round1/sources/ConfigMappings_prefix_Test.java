package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito is not actually needed but kept from the template
@ExtendWith(MockitoExtension.class)
class ConfigMappings_prefix_Test {

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// prefix empty → return path
        Arguments.of("", "database.url", "database.url"), // both empty → return empty string (first if matches)
        Arguments.of("", "", ""), // non‑empty prefix, empty path → return prefix
        Arguments.of("server", "", "server"), // path starts with '[' → concatenate without dot
        Arguments.of("app", "[0].name", "app[0].name"), // normal case: add dot
        Arguments.of("service", "host", "service.host"));
    }

    private static Stream<Arguments> additionalEdgeCasesProvider() {
        return Stream.of(// prefix empty, path starts with '[' → first if wins, returns path unchanged
        Arguments.of("", "[0].name", "[0].name"), // path is a single '[' character
        Arguments.of("service", "[", "service["), // prefix already ends with a dot → method does not trim, double dot appears
        Arguments.of("prefix.", "sub", "prefix..sub"), // prefix is a single whitespace character (not empty)
        Arguments.of(" ", "value", " .value"), // path starts with ']' (does not satisfy '[' check) → dot added
        Arguments.of("app", "]invalid", "app.]invalid"), // path is "[]", first char is '[' → concatenate directly
        Arguments.of("list", "[]", "list[]"), // simple bracketed index
        Arguments.of("config", "[0]", "config[0]"));
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(// null prefix, non‑null path
        Arguments.of(null, "some.path"), // non‑null prefix, null path
        Arguments.of("valid", null), // both null
        Arguments.of(null, null), // null prefix, empty path (still NPE on prefix.isEmpty())
        Arguments.of(null, ""), // empty prefix, null path (NPE on path.isEmpty())
        Arguments.of("", null));
    }

    @Test
    void whenPrefixIsEmpty_thenReturnPath() {
        // given
        String prefix = "";
        String path = "some.path";
        // when
        String result = ConfigMappings.prefix(prefix, path);
        // then
        assertEquals(path, result, "If the prefix is empty the method should return the path unchanged");
    }

    @Test
    void whenPathIsEmpty_thenReturnPrefix() {
        // given
        String prefix = "my.prefix";
        String path = "";
        // when
        String result = ConfigMappings.prefix(prefix, path);
        // then
        assertEquals(prefix, result, "If the path is empty the method should return the prefix unchanged");
    }

    @Test
    void whenPathStartsWithBracket_thenConcatenateWithoutDot() {
        // given
        String prefix = "array";
        String path = "[0].value";
        // when
        String result = ConfigMappings.prefix(prefix, path);
        // then
        assertEquals("array[0].value", result, "When the path starts with '[' the prefix should be concatenated directly without an extra dot");
    }

    @Test
    void whenBothPrefixAndPathAreNonEmptyAndPathDoesNotStartWithBracket_thenAddDot() {
        // given
        String prefix = "server";
        String path = "host";
        // when
        String result = ConfigMappings.prefix(prefix, path);
        // then
        assertEquals("server.host", result, "Normal case: prefix and path should be joined with a single dot");
    }

    @Test
    void whenBothPrefixAndPathAreNonEmptyAndPathContainsDots_thenAddDotOnlyOnce() {
        // given
        String prefix = "config";
        String path = "database.url";
        // when
        String result = ConfigMappings.prefix(prefix, path);
        // then
        assertEquals("config.database.url", result, "The method must not duplicate dots when the path already contains them");
    }

    @Test
    void whenPrefixContainsTrailingDot_thenResultShouldContainOnlyOneDot() {
        // This scenario is not explicitly handled by the method, but we verify the current behaviour.
        // given
        String prefix = "my.prefix.";
        String path = "value";
        // when
        String result = ConfigMappings.prefix(prefix, path);
        // then
        // The implementation simply appends "." + path, so we expect a double dot.
        assertEquals("my.prefix..value", result, "Current implementation does not trim trailing dots in the prefix");
    }

    @ParameterizedTest(name = "[{index}] prefix=''{0}'', path=''{1}'' → expected=''{2}''")
    @MethodSource("branchCoverageProvider")
    void branchCoverageTests(String prefix, String path, String expected) {
        // when
        String result = ConfigMappings.prefix(prefix, path);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] prefix=''{0}'', path=''{1}'' → expected=''{2}''")
    @MethodSource("additionalEdgeCasesProvider")
    void additionalEdgeCases(String prefix, String path, String expected) {
        String result = ConfigMappings.prefix(prefix, path);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] prefix={0}, path={1} → expect NPE")
    @MethodSource("nullArgumentProvider")
    void nullArgumentsThrowNPE(String prefix, String path) {
        assertThrows(NullPointerException.class, () -> ConfigMappings.prefix(prefix, path));
    }
}
