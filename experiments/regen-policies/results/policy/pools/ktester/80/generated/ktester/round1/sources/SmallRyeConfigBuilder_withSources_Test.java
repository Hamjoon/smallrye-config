package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    /**
     * Supplies pairs of mock {@link ConfigSource}s for the parameterized test.
     */
    private static Stream<Arguments> provideTwoSources() {
        ConfigSource src1 = mock(ConfigSource.class);
        ConfigSource src2 = mock(ConfigSource.class);
        return Stream.of(Arguments.of(src1, src2));
    }

    @Test
    void withSourcesAddsGivenConfigSources() {
        // given
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        // when
        builder.withSources(sourceA, sourceB);
        // then
        List<ConfigSource> resultingSources = builder.getSources();
        assertEquals(2, resultingSources.size(), "Builder should contain exactly two ConfigSource instances after withSources");
        assertSame(sourceA, resultingSources.get(0), "First source should be the first argument");
        assertSame(sourceB, resultingSources.get(1), "Second source should be the second argument");
    }

    @Test
    void withSourcesWithEmptyArrayLeavesSourcesUnchanged() {
        // given
        // (builder already has an empty source list)
        // when
        // empty var‑args – disambiguated by passing an explicit empty ConfigSource array
        builder.withSources(new ConfigSource[0]);
        // then
        assertTrue(builder.getSources().isEmpty(), "Builder should still have an empty source list when withSources is called with no arguments");
    }

    /**
     * Verifies that {@code withSources} returns the same builder instance
     * (enabling method chaining) and that the internal list preserves the
     * insertion order of the supplied {@link ConfigSource}s.
     */
    @Test
    void withSourcesReturnsBuilderAndPreservesOrder() {
        // given
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);
        // when
        SmallRyeConfigBuilder returned = builder.withSources(source1, source2);
        // then
        assertSame(builder, returned, "withSources must return the builder itself for chaining");
        List<ConfigSource> actual = builder.getSources();
        assertEquals(Arrays.asList(source1, source2), actual, "The sources list must contain the supplied ConfigSources in the same order");
    }

    /**
     * Checks cumulative behaviour: a second call to {@code withSources}
     * must append to the already‑present sources rather than replace them.
     */
    @Test
    void withSourcesAppendsWhenCalledMultipleTimes() {
        // first call – two sources
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);
        builder.withSources(source1, source2);
        // second call – one additional source
        ConfigSource source3 = mock(ConfigSource.class);
        builder.withSources(source3);
        // expected order: source1, source2, source3
        List<ConfigSource> expected = Arrays.asList(source1, source2, source3);
        assertEquals(expected, builder.getSources(), "Subsequent withSources calls must append to the existing list, preserving order");
    }

    /**
     * An empty var‑args array must not modify the current list of sources.
     * The test first adds a few sources, then calls {@code withSources()} with
     * no arguments and finally asserts that the list is unchanged.
     */
    @Test
    void withSourcesEmptyArrayDoesNotAlterExistingSources() {
        // initial population
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);
        builder.withSources(source1, source2);
        // invoke with an empty array – disambiguated explicitly
        builder.withSources(new ConfigSource[0]);
        // verify unchanged
        List<ConfigSource> after = builder.getSources();
        assertEquals(Arrays.asList(source1, source2), after, "Calling withSources() with an empty var‑args array must leave the sources list untouched");
    }

    /**
     * Passing {@code null} as the var‑args array should result in a
     * {@link NullPointerException}. This follows the contract of
     * {@link Collections#addAll(Collection, Object[])} which throws NPE when the
     * supplied array is {@code null}.
     */
    @Test
    void withSourcesNullArrayThrowsNPE() {
        // given a null array
        ConfigSource[] nullArray = null;
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSource[]) nullArray), "withSources(null) must throw NullPointerException");
    }

    /**
     * Parameterized version of the first JSON case – adds two sources and
     * asserts both the returned builder instance and the resulting order.
     */
    @ParameterizedTest(name = "add two sources: [{0}]")
    @MethodSource("provideTwoSources")
    void withSourcesAddsTwoSourcesAndReturnsBuilder(ConfigSource sourceA, ConfigSource sourceB) {
        // when
        SmallRyeConfigBuilder returned = builder.withSources(sourceA, sourceB);
        // then
        assertSame(builder, returned, "Method should return the builder itself");
        List<ConfigSource> actual = builder.getSources();
        assertEquals(Arrays.asList(sourceA, sourceB), actual, "Sources must be stored in insertion order");
    }
}
