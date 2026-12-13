package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getConfigSourceName_Test {

    /**
     * Supplies a {@link Stream} of arguments for {@link #getConfigSourceNameVariousScenarios}.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a {@link ConfigValue} instance built according to the test case</li>
     *   <li>the expected result of {@code getConfigSourceName()}</li>
     *   <li>a human‑readable description (used as the test name)</li>
     * </ul>
     */
    static Stream<Arguments> configSourceNameProvider() {
        // Helper strings for very long names
        String long1000 = "a".repeat(1000);
        String long2000 = "b".repeat(2000);
        return Stream.of(// 1. No name supplied (already covered by a simple test, but kept for completeness)
        Arguments.of(ConfigValue.builder().build(), null, "When a ConfigValue is built without specifying a config source name, getConfigSourceName() should return null."), // 2. Normal non‑empty name
        Arguments.of(ConfigValue.builder().withConfigSourceName("application.properties").build(), "application.properties", "When a non‑empty config source name is set via the builder, getConfigSourceName() must return the exact string that was provided."), // 3. Empty string
        Arguments.of(ConfigValue.builder().withConfigSourceName("").build(), "", "An empty string is a valid config source name; the method should return the empty string unchanged."), // 4. Whitespace‑only name
        Arguments.of(ConfigValue.builder().withConfigSourceName("   ").build(), "   ", "Whitespace‑only names are allowed; the method should return the whitespace characters exactly as stored."), // 5. Unicode / special characters
        Arguments.of(ConfigValue.builder().withConfigSourceName("config-source-🚀-特殊字符").build(), "config-source-🚀-特殊字符", "Unicode and special characters must be preserved; getConfigSourceName() should return the same Unicode string."), // 6. Very long name (1000 characters)
        Arguments.of(ConfigValue.builder().withConfigSourceName(long1000).build(), long1000, "A very long config source name (1000 characters) should be returned unchanged, confirming no truncation or overflow."), // 7. Explicit null via builder
        Arguments.of(ConfigValue.builder().withConfigSourceName(null).build(), null, "When the builder is explicitly given a null config source name, getConfigSourceName() should return null rather than throwing an exception."), // 8. Control characters (newline & tab)
        Arguments.of(ConfigValue.builder().withConfigSourceName("line1\nline2\tend").build(), "line1\nline2\tend", "Control characters (newline and tab) are part of the name and must be preserved exactly."), // 9. Leading and trailing whitespace
        Arguments.of(ConfigValue.builder().withConfigSourceName("  leading and trailing  ").build(), "  leading and trailing  ", "Names containing leading and trailing whitespace should be returned unchanged."), // 10. Name starting with a percent sign (profiling marker)
        Arguments.of(ConfigValue.builder().withConfigSourceName("%profile-config").build(), "%profile-config", "A name that starts with a percent sign (used for profiling) is still just a string for the source name and must be returned as‑is."), // 11. Emoji / surrogate pair characters
        Arguments.of(ConfigValue.builder().withConfigSourceName("emoji-😀-test").build(), "emoji-😀-test", "Unicode characters represented by surrogate pairs (e.g., emoji) must be preserved intact."), // 12. Very long name (2000 characters)
        Arguments.of(ConfigValue.builder().withConfigSourceName(long2000).build(), long2000, "A very long config source name (2000 characters) should be returned unchanged, confirming no hidden length limits."));
    }

    @Test
    void getConfigSourceNameReturnsValueSetInBuilder() {
        // given
        final String expectedSourceName = "MyConfigSource";
        final ConfigValue configValue = ConfigValue.builder().withConfigSourceName(expectedSourceName).build();
        // when
        final String actualSourceName = configValue.getConfigSourceName();
        // then
        assertEquals(expectedSourceName, actualSourceName, "getConfigSourceName() should return the name that was supplied via the builder");
    }

    @Test
    void getConfigSourceNameReturnsNullWhenNotSet() {
        // given – builder without a config source name
        final ConfigValue configValue = ConfigValue.builder().build();
        // when
        final String actualSourceName = configValue.getConfigSourceName();
        // then
        assertNull(actualSourceName, "When no config source name is supplied, getConfigSourceName() should return null");
    }

    @Test
    void withConfigSourceNameCreatesNewInstanceLeavingOriginalUntouched() {
        // given
        final ConfigValue original = ConfigValue.builder().withConfigSourceName("originalSource").build();
        // when
        final ConfigValue modified = original.withConfigSourceName("newSource");
        // then
        assertEquals("originalSource", original.getConfigSourceName(), "Original instance must keep its original config source name");
        assertEquals("newSource", modified.getConfigSourceName(), "Modified instance must reflect the new config source name");
        // Ensure other properties are equal (builder copies them)
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("configSourceNameProvider")
    void getConfigSourceNameVariousScenarios(ConfigValue configValue, String expected, String description) {
        // when
        String actual = configValue.getConfigSourceName();
        // then
        assertEquals(expected, actual, description);
    }
}