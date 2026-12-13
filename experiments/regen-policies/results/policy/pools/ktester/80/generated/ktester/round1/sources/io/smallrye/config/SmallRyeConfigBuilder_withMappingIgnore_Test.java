package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_withMappingIgnore_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean‑up not required for this builder
        builder = null;
    }

    static Stream<Arguments> validPathProvider() {
        return Stream.of(// regular path
        Arguments.of("my.path"), // empty string – allowed because not null
        Arguments.of(""), // special characters, wildcards etc.
        Arguments.of("my.*.path?"));
    }

    @Test
    void withMappingIgnoreAddsPathToIgnoredPaths() {
        // given
        String ignoredPath = "my.ignore.path";
        // when
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(ignoredPath);
        // then
        assertSame(builder, returned, "Method should return the same builder instance");
        assertNotNull(builder.getMappingsBuilder(), "MappingsBuilder should be non‑null");
        assertTrue(builder.getMappingsBuilder().getIgnoredPaths().contains(ignoredPath), "Ignored paths should contain the supplied path");
        // also verify that the list size is exactly 1 (no previous entries)
        assertEquals(1, builder.getMappingsBuilder().getIgnoredPaths().size(), "Ignored paths list should contain exactly one entry");
    }

    @Test
    void withMappingIgnoreNullPathThrowsException() {
        // given
        String nullPath = null;
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> builder.withMappingIgnore(nullPath), "withMappingIgnore(null) should throw IllegalArgumentException");
        // The message comes from Assert.checkNotNullParam; we only verify that an exception is thrown
        assertNotNull(thrown.getMessage());
    }

    /**
     * Tests that a variety of non‑null strings are accepted and stored unchanged.
     */
    @ParameterizedTest(name = "[{index}] path=''{0}''")
    @MethodSource("validPathProvider")
    void withMappingIgnoreAcceptsValidPath(String path) {
        // when
        SmallRyeConfigBuilder returned = builder.withMappingIgnore(path);
        // then
        assertSame(builder, returned, "Builder should be returned for fluent usage");
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(1, ignored.size(), "Exactly one entry should be stored");
        assertEquals(path, ignored.get(0), "Stored path must match the supplied argument");
    }

    @Test
    void withMappingIgnoreAllowsDuplicatePaths() {
        // given
        String duplicate = "duplicate.path";
        // when – call twice with the same value
        builder.withMappingIgnore(duplicate);
        builder.withMappingIgnore(duplicate);
        // then
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(2, ignored.size(), "Two entries should be present");
        assertEquals(duplicate, ignored.get(0), "First entry should be the first call");
        assertEquals(duplicate, ignored.get(1), "Second entry should be the second call");
    }

    @Test
    void withMappingIgnorePreservesInsertionOrder() {
        // given
        String first = "first.path";
        String second = "second.path";
        String third = "third.path";
        // when – three distinct calls
        builder.withMappingIgnore(first);
        builder.withMappingIgnore(second);
        builder.withMappingIgnore(third);
        // then
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(List.of(first, second, third), ignored, "Ignored paths must preserve the exact order of insertion");
    }

    @Test
    void withMappingIgnoreHandlesVeryLongPath() {
        // given – a string of 10 000 'a' characters
        String longPath = "a".repeat(10_000);
        // when
        builder.withMappingIgnore(longPath);
        // then
        List<String> ignored = builder.getMappingsBuilder().getIgnoredPaths();
        assertEquals(1, ignored.size(), "Exactly one entry should be stored");
        assertEquals(10_000, ignored.get(0).length(), "Stored string length must be 10 000");
        assertTrue(ignored.get(0).chars().allMatch(ch -> ch == 'a'), "All characters must be 'a'");
    }
}
