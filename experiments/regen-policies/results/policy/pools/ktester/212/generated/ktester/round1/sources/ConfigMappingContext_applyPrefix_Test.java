package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_applyPrefix_Test {

    @Mock
    SmallRyeConfig configMock;

    @Mock
    SmallRyeConfigBuilder.MappingBuilder mappingBuilderMock;

    private ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ConfigMappingContext iterates over two collections
        // obtained from the MappingBuilder. For the purpose of this unit test we
        // can safely return empty collections.
        when(mappingBuilderMock.getMappingsInstances()).thenReturn(Collections.emptyMap());
        when(mappingBuilderMock.getMappings()).thenReturn(Collections.emptySet());
        // Create the context under test.
        context = new ConfigMappingContext(configMock, mappingBuilderMock);
    }

    /**
     * Provides normal (non‑exception) test cases.
     * Each argument consists of:
     * <ul>
     *   <li>the prefix to apply</li>
     *   <li>the expected content of the {@link StringBuilder} after the call</li>
     *   <li>a description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> normalPrefixProvider() {
        return Stream.of(// basic non‑empty prefix
        Arguments.of("my.prefix", "my.prefix", "Typical non‑empty prefix"), // empty string – clears the builder
        Arguments.of("", "", "Empty prefix clears builder"), // leading whitespace must be preserved
        Arguments.of("  leadingSpace", "  leadingSpace", "Prefix with leading spaces"), // very long prefix – tests internal buffer growth
        Arguments.of("very.long.prefix.that.exceeds.normal.length.and.tests.buffer.behaviour", "very.long.prefix.that.exceeds.normal.length.and.tests.buffer.behaviour", "Long prefix to trigger buffer expansion"), // dot characters
        Arguments.of("prefix.with.dots", "prefix.with.dots", "Dots are preserved"), // hyphens
        Arguments.of("prefix-with-dash", "prefix-with-dash", "Hyphens are preserved"), // underscores
        Arguments.of("prefix_with_underscore", "prefix_with_underscore", "Underscores are preserved"), // special symbols
        Arguments.of("prefix$special!@#", "prefix$special!@#", "Special symbols are preserved"), // non‑ASCII Unicode (Greek)
        Arguments.of("προεπιλογή", "προεπιλογή", "Greek Unicode characters"), // emoji (surrogate pair)
        Arguments.of("😀emoji", "😀emoji", "Emoji character handling"), // only whitespace (three spaces)
        Arguments.of("   ", "   ", "Three spaces only"), // escaped newline – becomes a real newline character
        Arguments.of("line1\nline2", "line1\nline2", "Newline character inside prefix"), // escaped tab – becomes a real tab character
        Arguments.of("tab\tchar", "tab\tchar", "Tab character inside prefix"), // short prefix after a longer one – overwrite behaviour
        Arguments.of("short", "short", "Overwrite longer prefix with shorter one"), // repeat same value – idempotent overwriting
        Arguments.of("repeat", "repeat", "Repeated same prefix"));
    }

    /**
     * Provides cases that are expected to throw {@link NullPointerException}.
     */
    private static Stream<Arguments> nullPrefixProvider() {
        return Stream.of(Arguments.of(null, "Passing null should result in NullPointerException"));
    }

    @Test
    void applyPrefixReplacesExistingContent() {
        // Arrange: give the builder an initial value
        context.applyPrefix("initial.prefix");
        // Act: apply a new prefix
        context.applyPrefix("new.prefix");
        // Assert: the builder now contains exactly the new prefix
        assertEquals("new.prefix", context.getNameBuilder().toString(), "applyPrefix should replace the whole content of the name builder");
    }

    @Test
    void applyPrefixWithEmptyStringClearsBuilder() {
        // Arrange: start with a non‑empty value
        context.applyPrefix("some.value");
        // Act: apply an empty prefix
        context.applyPrefix("");
        // Assert: the builder is now empty
        assertEquals("", context.getNameBuilder().toString(), "Applying an empty prefix should clear the name builder");
    }

    @Test
    void applyPrefixWhenBuilderIsInitiallyEmpty() {
        // Act: apply a prefix to a freshly created context (builder is empty)
        context.applyPrefix("only.prefix");
        // Assert: the builder contains the supplied prefix
        assertEquals("only.prefix", context.getNameBuilder().toString(), "applyPrefix should correctly set the prefix when the builder is initially empty");
    }

    @Test
    void applyPrefixNullThrowsNullPointerException() {
        // The implementation uses StringBuilder.replace which throws NPE for a null argument.
        assertThrows(NullPointerException.class, () -> context.applyPrefix(null), "Passing null to applyPrefix should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalPrefixProvider")
    void applyPrefixVariousScenarios(String prefix, String expectedBuilderContent, String description) {
        // For the two cases that explicitly require a prior longer prefix,
        // we set up that state first.
        if ("short".equals(prefix)) {
            // Apply a longer prefix before the actual test value.
            context.applyPrefix("very.long.prefix.exceeding");
        } else if ("repeat".equals(prefix)) {
            // Apply the same value once before the test to verify idempotence.
            context.applyPrefix(prefix);
        }
        // Act
        context.applyPrefix(prefix);
        // Assert
        assertEquals(expectedBuilderContent, context.getNameBuilder().toString(), () -> "applyPrefix should store exactly the supplied prefix: " + description);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("nullPrefixProvider")
    void applyPrefixNullThrowsException(String prefix, String description) {
        assertThrows(NullPointerException.class, () -> context.applyPrefix(prefix), description);
    }
}
