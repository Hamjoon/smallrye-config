package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.*;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Minimal {@link ConfigSource} implementation used for testing.
     */
    private static final class TestConfigSource implements ConfigSource {

        private final String name;

        TestConfigSource(String name) {
            this.name = Objects.requireNonNull(name);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            // default ordinal
            return 100;
        }

        @Override
        public String toString() {
            return "TestConfigSource{name='" + name + "'}";
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void withSourcesAddsAllProvidedSourcesAndReturnsBuilder() {
        // given
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);
        // when
        SmallRyeConfigBuilder returned = builder.withSources(source1, source2);
        // then
        assertSame(builder, returned, "withSources should return the same builder instance for fluency");
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "Two sources should have been added");
        assertTrue(sources.containsAll(List.of(source1, source2)), "The added sources must be present in the builder's source list");
    }

    @Test
    void withSourcesCanBeCalledMultipleTimesAndAccumulatesSources() {
        // given
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        ConfigSource sourceC = mock(ConfigSource.class);
        // when
        builder.withSources(sourceA);
        builder.withSources(sourceB, sourceC);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(3, sources.size(), "All three sources should be present after two calls");
        assertTrue(sources.containsAll(List.of(sourceA, sourceB, sourceC)), "All added sources must be present in the builder's source list");
    }

    @Test
    void withSourcesHandlesEmptyVarargsGracefully() {
        // when
        // disambiguate overload
        SmallRyeConfigBuilder returned = builder.withSources(new ConfigSource[0]);
        // then
        assertSame(builder, returned, "Even with no arguments, the builder should be returned");
        assertTrue(builder.getSources().isEmpty(), "No sources should be added when called with empty varargs");
    }

    @Test
    void withSourcesEmptyArrayReturnsEmptyList() {
        // when
        // disambiguate overload
        builder.withSources(new ConfigSource[0]);
        // then
        assertTrue(builder.getSources().isEmpty(), "Calling withSources with no arguments should not modify the internal sources list.");
    }

    @Test
    void withSourcesSingleSourceIsAdded() {
        // given
        TestConfigSource src = new TestConfigSource("source1");
        // when
        builder.withSources(src);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(1, sources.size(), "A single ConfigSource should be added to the internal list.");
        assertEquals(src, sources.get(0), "The added source must be the one provided.");
    }

    @Test
    void withSourcesMultipleSourcesPreserveOrder() {
        // given
        TestConfigSource src1 = new TestConfigSource("source1");
        TestConfigSource src2 = new TestConfigSource("source2");
        TestConfigSource src3 = new TestConfigSource("source3");
        // when
        builder.withSources(src1, src2, src3);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(List.of(src1, src2, src3), sources, "Multiple ConfigSource instances are added preserving the order of the var‑args array.");
    }

    @Test
    void withSourcesRepeatedCallsAppendInOrder() {
        // given
        TestConfigSource first = new TestConfigSource("first");
        TestConfigSource second = new TestConfigSource("second");
        // when
        builder.withSources(first);
        builder.withSources(second);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "After two calls builder.getSources() size = 2");
        assertEquals(List.of(first, second), sources, "Order must be [first, second] after repeated calls.");
    }

    @Test
    void withSourcesNullVarargsThrowsNPE() {
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSource[]) null), "Passing a null var‑args array should cause NullPointerException.");
    }

    @Test
    void withSourcesNullElementIsStored() {
        // given
        TestConfigSource valid = new TestConfigSource("valid");
        // when
        builder.withSources(valid, null);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "builder.getSources() contains the valid source followed by a null entry (size 2)");
        assertEquals(valid, sources.get(0), "First element must be the valid source");
        assertNull(sources.get(1), "Second element must be null");
    }

    @Test
    void withSourcesDuplicateReferenceIsNotDeduplicated() {
        // given
        TestConfigSource src = new TestConfigSource("dup");
        // when
        builder.withSources(src, src);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "builder.getSources() contains src twice in the order [src, src] (size 2)");
        assertSame(src, sources.get(0));
        assertSame(src, sources.get(1));
    }

    @Test
    void withSourcesDuplicateAcrossCallsAppendsAll() {
        // given
        TestConfigSource src = new TestConfigSource("dup");
        // when
        builder.withSources(src, src);
        builder.withSources(src);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(3, sources.size(), "Repeated calls with the same instance should keep appending.");
        assertEquals(List.of(src, src, src), sources, "Order should be [src, src, src]");
    }

    @Test
    void withSourcesNullAtVariousPositions() {
        // given
        TestConfigSource first = new TestConfigSource("first");
        TestConfigSource middle = new TestConfigSource("middle");
        TestConfigSource end = new TestConfigSource("end");
        // when
        builder.withSources(null, first);
        builder.withSources(middle, null, end);
        builder.withSources(end, null);
        // then
        List<ConfigSource> sources = builder.getSources();
        List<ConfigSource> expected = List.of(null, first, middle, null, end, end, null);
        assertEquals(expected, sources, "Nulls should be retained in the exact positions they appear in the var‑args arrays.");
    }

    @Test
    void withSourcesArrayImmutabilityAfterCall() {
        // given
        TestConfigSource src0 = new TestConfigSource("src0");
        TestConfigSource src1 = new TestConfigSource("src1");
        ConfigSource[] array = new ConfigSource[] { src0, src1 };
        // when
        builder.withSources(array);
        // mutate the original array after the call
        array[0] = mock(ConfigSource.class);
        array[1] = null;
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "Builder should have copied the array contents.");
        assertEquals(List.of(src0, src1), sources, "Modifying the original array must not affect the builder's internal list.");
    }

    @Test
    void withSourcesLargeNumberPreservesOrder() {
        // given 100 distinct sources
        ConfigSource[] many = IntStream.range(0, 100).mapToObj(i -> new TestConfigSource("src" + i)).toArray(ConfigSource[]::new);
        // when
        builder.withSources(many);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(100, sources.size(), "builder.getSources() size = 100");
        for (int i = 0; i < 100; i++) {
            assertEquals(many[i], sources.get(i), "Order of source at index " + i + " must match the original array.");
        }
    }
}
