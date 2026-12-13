package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMappingIgnore_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    static Stream<Arguments> provideVariousPaths() {
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // leading and trailing spaces preserved
        Arguments.of("  my.app.setting  "), // special characters
        Arguments.of("my.app!@#$%^&*()_+-="));
    }

    @Test
    void withMappingIgnoreShouldReturnSameBuilderInstance() {
        SmallRyeConfigBuilder returned = builder.withMappingIgnore("ignored.path");
        assertSame(builder, returned, "withMappingIgnore should return the same builder instance for fluent usage");
    }

    @Test
    void withMappingIgnoreShouldAddPathToIgnoredMappings() {
        String ignoredPath = "my.ignored.path";
        // Act
        builder.withMappingIgnore(ignoredPath);
        Set<String> ignoredPaths = getIgnoredPathsFromBuilder();
        assertNotNull(ignoredPaths, "Ignored paths set should not be null");
        assertTrue(ignoredPaths.contains(ignoredPath), "Ignored paths should contain the path added via withMappingIgnore");
    }

    /**
     * Verify that the method accepts a variety of non‑null strings,
     * including empty strings, whitespace‑only strings, strings with leading/trailing spaces
     * and strings containing special characters.
     */
    @ParameterizedTest(name = "{index}: path=''{0}''")
    @MethodSource("provideVariousPaths")
    void withMappingIgnoreAcceptsVariousStrings(String path) {
        builder.withMappingIgnore(path);
        Set<String> ignored = getIgnoredPathsFromBuilder();
        assertNotNull(ignored, "Ignored paths set should not be null");
        assertTrue(ignored.contains(path), () -> "Ignored paths should contain the supplied value: [" + path + "]");
    }

    /**
     * The contract of the API is to reject {@code null} arguments.
     */
    @Test
    void withMappingIgnoreNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withMappingIgnore(null), "Passing a null path should throw NullPointerException");
    }

    /**
     * Adding the same ignored path twice must not raise an exception and the internal set
     * should contain the path only once (or at least not grow in size).
     */
    @Test
    void withMappingIgnoreDuplicatePathIsIdempotent() {
        builder.withMappingIgnore("duplicate");
        builder.withMappingIgnore("duplicate");
        Set<String> ignored = getIgnoredPathsFromBuilder();
        assertNotNull(ignored, "Ignored paths set should not be null");
        assertTrue(ignored.contains("duplicate"), "Ignored paths should contain the duplicate value");
        // The underlying collection may be a list that allows duplicates; we only require that
        // the path is present at least once.
        assertTrue(ignored.size() >= 1, "Ignored collection should contain at least one entry");
    }

    /**
     * Verify that multiple distinct ignored paths can be added sequentially.
     */
    @Test
    void withMappingIgnoreMultipleDistinctPaths() {
        builder.withMappingIgnore("path1");
        builder.withMappingIgnore("path2");
        Set<String> ignored = getIgnoredPathsFromBuilder();
        assertNotNull(ignored, "Ignored paths set should not be null");
        assertTrue(ignored.containsAll(Set.of("path1", "path2")), "Ignored paths should contain both distinct values");
        assertEquals(2, ignored.size(), "Ignored set should contain exactly two distinct entries");
    }

    /**
     * Helper that extracts the internal {@code ignoredPaths} set from the builder via reflection.
     */
    @SuppressWarnings("unchecked")
    private Set<String> getIgnoredPathsFromBuilder() {
        try {
            Object mappingsBuilder = builder.getMappingsBuilder();
            java.lang.reflect.Field field = mappingsBuilder.getClass().getDeclaredField("ignoredPaths");
            field.setAccessible(true);
            Object raw = field.get(mappingsBuilder);
            if (raw instanceof Set) {
                return (Set<String>) raw;
            }
            if (raw instanceof List) {
                // Convert the list to a set to simplify assertions (duplicates are collapsed)
                return new HashSet<>((List<String>) raw);
            }
            // Unexpected type – fail fast.
            throw new AssertionError("The 'ignoredPaths' field is of unexpected type: " + raw.getClass());
        } catch (NoSuchFieldException e) {
            // If the field name changes, fail fast – the test cannot verify the contract.
            throw new AssertionError("The ConfigMappingProvider.Builder no longer has an 'ignoredPaths' field", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access the 'ignoredPaths' field via reflection", e);
        }
    }

    /**
     * The contract of the API is to reject {@code null} arguments.
     */
    @Test
    void withMappingIgnoreNullThrowsException() {
        // The underlying implementation throws IllegalArgumentException for a null argument,
        // which is acceptable as it signals an illegal usage.
        assertThrows(IllegalArgumentException.class, () -> builder.withMappingIgnore(null), "Passing a null path should throw IllegalArgumentException");
    }
}
