package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    private ConfigSource source1;

    @Mock
    private ConfigSource source2;

    /**
     * Minimal {@link ConfigSource} implementation used for most test cases.
     */
    private static class DummyConfigSource implements ConfigSource {

        private final String name;

        DummyConfigSource(String name) {
            this.name = Objects.requireNonNull(name);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public String toString() {
            return "DummyConfigSource{" + "name='" + name + '\'' + '}';
        }
    }

    /**
     * A custom subclass of {@link ConfigSource} to verify polymorphic acceptance.
     */
    private static class CustomConfigSource implements ConfigSource {

        private final String name;

        CustomConfigSource(String name) {
            this.name = Objects.requireNonNull(name);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public String toString() {
            return "CustomConfigSource{" + "name='" + name + '\'' + '}';
        }
    }

    /**
     * Initialise a fresh builder and reset mocks before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (necessary when using @Mock fields without a runner)
        MockitoAnnotations.openMocks(this);
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Clean up after each test – release the builder reference and reset mocks.
     */
    @AfterEach
    void teardownAfterEach() {
        builder = null;
        // Resetting mocks is optional here because a new mock instance is created for each test,
        // but we do it for completeness.
        reset(source1, source2);
    }

    /**
     * Supplies arguments for the {@link #withSourcesVarArgsParameterized(Object[])} test.
     * Each entry contains:
     * <ul>
     *   <li>description – for readability in test reports</li>
     *   <li>array of ConfigSource objects (may contain nulls)</li>
     *   <li>expected list after invocation</li>
     * </ul>
     */
    private static Stream<Arguments> varArgsProvider() {
        DummyConfigSource a = new DummyConfigSource("a");
        DummyConfigSource b = new DummyConfigSource("b");
        DummyConfigSource c = new DummyConfigSource("c");
        return Stream.of(Arguments.of("single source", new ConfigSource[] { a }, List.of(a)), Arguments.of("two sources", new ConfigSource[] { a, b }, List.of(a, b)), Arguments.of("null element in middle", new ConfigSource[] { a, null, b }, List.of(a, null, b)), Arguments.of("all nulls", new ConfigSource[] { null, null }, List.of(null, null)), Arguments.of("duplicates and nulls", new ConfigSource[] { a, a, null, b }, List.of(a, a, null, b)));
    }

    @Test
    void withSourcesAddsProvidedSourcesAndReturnsBuilder() {
        // given
        // (builder and mocks are already prepared in @BeforeEach)
        // when
        SmallRyeConfigBuilder returned = builder.withSources(source1, source2);
        // then
        assertSame(builder, returned, "withSources should return the same builder instance for chaining");
        List<ConfigSource> actualSources = builder.getSources();
        assertEquals(2, actualSources.size(), "Builder should contain exactly two sources after withSources");
        assertTrue(actualSources.contains(source1), "First mock source should be present in the builder");
        assertTrue(actualSources.contains(source2), "Second mock source should be present in the builder");
    }

    @Test
    void withSourcesWithNoArgumentsLeavesSourceListUnchanged() {
        // given
        // Ensure the builder starts with an empty source list
        assertTrue(builder.getSources().isEmpty(), "Pre‑condition: builder should start with no sources");
        // when
        SmallRyeConfigBuilder returned = builder.withSources(Collections.emptyList());
        // then
        assertSame(builder, returned, "withSources should still return the same builder instance");
        assertTrue(builder.getSources().isEmpty(), "Source list must remain empty when no sources are supplied");
    }

    @Test
    void withMultipleSourcesAddsAllInOrderAndReturnsBuilder() {
        DummyConfigSource s1 = new DummyConfigSource("source1");
        DummyConfigSource s2 = new DummyConfigSource("source2");
        DummyConfigSource s3 = new DummyConfigSource("source3");
        SmallRyeConfigBuilder returned = builder.withSources(s1, s2, s3);
        assertSame(builder, returned, "Method must return the same builder instance for fluent API");
        List<ConfigSource> actual = builder.getSources();
        assertEquals(List.of(s1, s2, s3), actual, "Sources must be stored in the exact order they were supplied");
    }

    @Test
    void withEmptyVarArgsLeavesSourcesUnchanged() {
        assertTrue(builder.getSources().isEmpty(), "Pre‑condition: builder starts empty");
        SmallRyeConfigBuilder returned = builder.withSources(Collections.emptyList());
        assertSame(builder, returned);
        assertTrue(builder.getSources().isEmpty(), "Empty var‑args must not modify the source list");
    }

    @Test
    void withNullArrayThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSource[]) null), "Passing a null var‑args array should propagate NPE from Collections.addAll");
    }

    @Test
    void withArrayContainingNullElementKeepsNullInList() {
        DummyConfigSource valid = new DummyConfigSource("valid");
        DummyConfigSource another = new DummyConfigSource("another");
        builder.withSources(valid, null, another);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(3, actual.size(), "List size must reflect all supplied elements");
        assertEquals(valid, actual.get(0));
        assertNull(actual.get(1), "Null element must be preserved in the internal list");
        assertEquals(another, actual.get(2));
    }

    @Test
    void withDuplicateSourcesKeepsBothInstances() {
        DummyConfigSource dup = new DummyConfigSource("dup");
        builder.withSources(dup, dup);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(List.of(dup, dup), actual, "Duplicate instances must both appear in the list in supplied order");
    }

    @Test
    void withSingleSourceAddsIt() {
        DummyConfigSource only = new DummyConfigSource("onlyOne");
        builder.withSources(only);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(1, actual.size());
        assertSame(only, actual.get(0));
    }

    @Test
    void cumulativeCallsAppendSourcesPreservingOrder() {
        DummyConfigSource first = new DummyConfigSource("first");
        DummyConfigSource second = new DummyConfigSource("second");
        DummyConfigSource third = new DummyConfigSource("third");
        SmallRyeConfigBuilder r1 = builder.withSources(first);
        assertSame(builder, r1);
        SmallRyeConfigBuilder r2 = builder.withSources(second, third);
        assertSame(builder, r2);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(List.of(first, second, third), actual, "Sources from successive calls must be concatenated preserving order");
    }

    @Test
    void withOnlyNullElementsCreatesListOfNulls() {
        builder.withSources((ConfigSource) null, (ConfigSource) null, (ConfigSource) null);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(3, actual.size(), "All null entries must be added");
        assertTrue(actual.stream().allMatch(Objects::isNull), "Each entry should be null");
    }

    @Test
    void withCustomConfigSourceIsAccepted() {
        CustomConfigSource custom = new CustomConfigSource("custom");
        builder.withSources(custom);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(1, actual.size());
        assertSame(custom, actual.get(0));
    }

    @Test
    void withLargeNumberOfSourcesPreservesAllAndOrder() {
        List<DummyConfigSource> many = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            many.add(new DummyConfigSource("src" + i));
        }
        // Convert list to var‑args array
        builder.withSources(many.toArray(new ConfigSource[0]));
        List<ConfigSource> actual = builder.getSources();
        assertEquals(many, actual, "All 20 sources must be present in the original order");
    }

    @Test
    void withMixedContentPreservesExactSequence() {
        DummyConfigSource v1 = new DummyConfigSource("valid1");
        DummyConfigSource v2 = new DummyConfigSource("valid2");
        // distinct instance but same name
        DummyConfigSource v1Dup = new DummyConfigSource("valid1");
        builder.withSources(v1, null, v1Dup, v2, null);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(5, actual.size());
        assertEquals(v1, actual.get(0));
        assertNull(actual.get(1));
        assertEquals(v1Dup, actual.get(2));
        assertEquals(v2, actual.get(3));
        assertNull(actual.get(4));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("varArgsProvider")
    void withSourcesVarArgsParameterized(String description, ConfigSource[] input, List<ConfigSource> expected) {
        builder.withSources(input);
        assertEquals(expected, builder.getSources(), "Builder sources must match expected list for case: " + description);
    }
}
