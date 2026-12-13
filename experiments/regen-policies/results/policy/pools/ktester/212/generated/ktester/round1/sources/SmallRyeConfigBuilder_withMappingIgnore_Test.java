package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMappingIgnore_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        builder = null;
    }

    private static Stream<Arguments> provideSimplePaths() {
        return Stream.of(// empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // single asterisk wildcard
        Arguments.of("*"), // double‑asterisk pattern
        Arguments.of("prefix.**"), // very long path
        Arguments.of("aVeryLongPath_".repeat(50)));
    }

    @Test
    void withMappingIgnore_shouldAddIgnoredPath_andReturnSameBuilder() {
        // given
        String ignoredPath = "my.custom.path";
        // when
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(ignoredPath);
        // then
        assertSame(builder, returned, "withMappingIgnore should return the same builder instance");
        assertTrue(builder.getMappingsBuilder().getIgnoredPaths().contains(ignoredPath), "Ignored paths should contain the path supplied to withMappingIgnore");
    }

    @Test
    void withMappingIgnore_nullPath_shouldThrowException() {
        // given
        String nullPath = null;
        // when / then
        assertThrows(IllegalArgumentException.class, () -> builder.withMappingIgnore(nullPath), "Calling withMappingIgnore with a null argument should throw IllegalArgumentException");
    }

    /**
     * Covers:
     * - empty string
     * - whitespace string
     * - single‑character wildcard "*"
     * - double‑asterisk pattern "prefix.**"
     * - very long path
     */
    @ParameterizedTest(name = "[{index}] path=''{0}''")
    @MethodSource("provideSimplePaths")
    void withMappingIgnore_variousValidPaths_shouldStorePathAndReturnBuilder(String path) {
        // when
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(path);
        // then
        assertSame(builder, returned, "Method should return the same builder for chaining");
        assertTrue(builder.getMappingsBuilder().getIgnoredPaths().contains(path), () -> "Ignored paths should contain the supplied path: '" + path + "'");
    }

    /**
     * Verifies that adding the same path twice does not create duplicates
     * because the underlying collection is a {@link java.util.Set}.
     */
    @Test
    void withMappingIgnore_duplicatePath_shouldNotCreateDuplicateEntries() {
        String duplicate = "duplicate.path";
        // first call
        builder.withMappingIgnore(duplicate);
        // second call – same value
        builder.withMappingIgnore(duplicate);
        assertTrue(builder.getMappingsBuilder().getIgnoredPaths().contains(duplicate), "Ignored paths should contain the duplicate value");
        assertEquals(1, builder.getMappingsBuilder().getIgnoredPaths().size(), "Ignored paths set size must be 1 after adding the same path twice");
    }

    /**
     * Sequentially adds three distinct paths and checks that all are present.
     */
    @Test
    void withMappingIgnore_multipleDistinctPaths_shouldAccumulateAll() {
        String first = "first.path";
        String second = "second.path";
        String third = "third.path";
        builder.withMappingIgnore(first).withMappingIgnore(second).withMappingIgnore(third);
        var ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertAll(() -> assertTrue(ignored.contains(first), "Should contain first.path"), () -> assertTrue(ignored.contains(second), "Should contain second.path"), () -> assertTrue(ignored.contains(third), "Should contain third.path"), () -> assertEquals(3, ignored.size(), "Ignored paths set should contain exactly three entries"));
    }
}
