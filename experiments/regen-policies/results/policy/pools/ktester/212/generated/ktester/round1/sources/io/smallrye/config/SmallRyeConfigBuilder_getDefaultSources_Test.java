package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultSources_Test {

    // -----------------------------------------------------------------------
    @Mock
    ConfigSource sysSource1;

    @Mock
    ConfigSource sysSource2;

    @Mock
    ConfigSource propSource1;

    @Mock
    ConfigSource propSourceA;

    @Mock
    ConfigSource propSourceB;

    // -----------------------------------------------------------------------
    private static class TestableSmallRyeConfigBuilder extends SmallRyeConfigBuilder {

        private List<ConfigSource> systemSources;

        private List<ConfigSource> propertiesSources;

        TestableSmallRyeConfigBuilder(List<ConfigSource> systemSources, List<ConfigSource> propertiesSources) {
            this.systemSources = systemSources;
            this.propertiesSources = propertiesSources;
        }

        @Override
        protected List<ConfigSource> getSystemSources() {
            return systemSources;
        }

        @Override
        protected List<ConfigSource> getPropertiesSources() {
            return propertiesSources;
        }

        /**
         * Expose the protected method for the test.
         */
        public List<ConfigSource> invokeGetDefaultSources() {
            return super.getDefaultSources();
        }

        /**
         * Mutators used by mutation‑reflection tests.
         */
        void setSystemSources(List<ConfigSource> newList) {
            this.systemSources = newList;
        }

        void setPropertiesSources(List<ConfigSource> newList) {
            this.propertiesSources = newList;
        }
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> compositionProvider() {
        return Stream.of(// both non‑empty
        Arguments.of(List.of(mock(ConfigSource.class, "systemSource1"), mock(ConfigSource.class, "systemSource2")), List.of(mock(ConfigSource.class, "propertySourceA"), mock(ConfigSource.class, "propertySourceB")), "systemSource1,systemSource2,propertySourceA,propertySourceB"), // system empty, properties non‑empty
        Arguments.of(Collections.emptyList(), List.of(mock(ConfigSource.class, "propertySourceA"), mock(ConfigSource.class, "propertySourceB")), "propertySourceA,propertySourceB"), // properties empty, system non‑empty
        Arguments.of(List.of(mock(ConfigSource.class, "systemSource1"), mock(ConfigSource.class, "systemSource2")), Collections.emptyList(), "systemSource1,systemSource2"), // both empty
        Arguments.of(Collections.emptyList(), Collections.emptyList(), ""));
    }

    @Test
    void getDefaultSources_combinesSystemAndPropertiesSourcesInOrder() {
        // GIVEN: a builder that returns two system sources and one properties source
        List<ConfigSource> system = new ArrayList<>();
        Collections.addAll(system, sysSource1, sysSource2);
        List<ConfigSource> properties = Collections.singletonList(propSource1);
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        // WHEN: the default sources are retrieved
        List<ConfigSource> defaultSources = builder.invokeGetDefaultSources();
        // THEN: the list contains all three sources in the expected order
        assertNotNull(defaultSources, "Default sources list must not be null");
        assertEquals(3, defaultSources.size(), "Unexpected number of default sources");
        assertSame(sysSource1, defaultSources.get(0), "First source should be the first system source");
        assertSame(sysSource2, defaultSources.get(1), "Second source should be the second system source");
        assertSame(propSource1, defaultSources.get(2), "Third source should be the properties source");
    }

    @Test
    void getDefaultSources_returnsEmptyListWhenNoSystemOrPropertiesSources() {
        // GIVEN: a builder that returns empty lists for both system and properties sources
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(Collections.emptyList(), Collections.emptyList());
        // WHEN: the default sources are retrieved
        List<ConfigSource> defaultSources = builder.invokeGetDefaultSources();
        // THEN: the result is an empty list (not null)
        assertNotNull(defaultSources, "Default sources list must not be null");
        assertTrue(defaultSources.isEmpty(), "Default sources should be empty when no underlying sources exist");
    }

    @ParameterizedTest(name = "Composition case {index}")
    @MethodSource("compositionProvider")
    void getDefaultSources_composition(List<ConfigSource> sys, List<ConfigSource> props, String expectedCsv) {
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(sys, props);
        List<ConfigSource> result = builder.invokeGetDefaultSources();
        assertNotNull(result, "Result must never be null");
        String[] expectedNames = expectedCsv.isEmpty() ? new String[0] : expectedCsv.split(",");
        assertEquals(expectedNames.length, result.size(), "Result size does not match expectation");
        for (int i = 0; i < expectedNames.length; i++) {
            String expectedName = expectedNames[i];
            ConfigSource actual = result.get(i);
            // The mock name is stored in Mockito's toString() – we compare that.
            assertTrue(actual.toString().contains(expectedName), "Element " + i + " should be " + expectedName);
        }
    }

    // -----------------------------------------------------------------------
    @Test
    void getDefaultSources_isolationAfterModification() {
        List<ConfigSource> system = new ArrayList<>(List.of(sysSource1));
        List<ConfigSource> properties = new ArrayList<>(List.of(propSourceA));
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        List<ConfigSource> first = builder.invokeGetDefaultSources();
        assertEquals(2, first.size());
        // Mutate the returned list
        first.remove(0);
        // Second call must give a fresh list containing both original sources
        List<ConfigSource> second = builder.invokeGetDefaultSources();
        assertEquals(2, second.size());
        assertSame(sysSource1, second.get(0));
        assertSame(propSourceA, second.get(1));
    }

    // -----------------------------------------------------------------------
    @Test
    void getDefaultSources_reflectsSystemListMutation() {
        List<ConfigSource> system = new ArrayList<>(List.of(sysSource1));
        List<ConfigSource> properties = new ArrayList<>(List.of(propSourceA));
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        // First call – baseline
        List<ConfigSource> first = builder.invokeGetDefaultSources();
        assertEquals(List.of(sysSource1, propSourceA), first);
        // Mutate underlying system list
        system.add(sysSource2);
        // Second call – should see the new system source
        List<ConfigSource> second = builder.invokeGetDefaultSources();
        assertEquals(List.of(sysSource1, sysSource2, propSourceA), second);
    }

    @Test
    void getDefaultSources_reflectsPropertiesListMutation() {
        List<ConfigSource> system = new ArrayList<>(List.of(sysSource1));
        List<ConfigSource> properties = new ArrayList<>(List.of(propSourceA));
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        // First call – baseline
        List<ConfigSource> first = builder.invokeGetDefaultSources();
        assertEquals(List.of(sysSource1, propSourceA), first);
        // Mutate underlying properties list
        properties.add(propSourceB);
        // Second call – should see the new property source
        List<ConfigSource> second = builder.invokeGetDefaultSources();
        assertEquals(List.of(sysSource1, propSourceA, propSourceB), second);
    }

    // -----------------------------------------------------------------------
    @Test
    void getDefaultSources_preservesDuplicates() {
        // Duplicate objects across system and property lists
        ConfigSource dup = mock(ConfigSource.class, "dup");
        List<ConfigSource> system = List.of(dup, dup);
        List<ConfigSource> properties = List.of(dup, dup);
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        List<ConfigSource> result = builder.invokeGetDefaultSources();
        assertEquals(4, result.size());
        // order: system dup, system dup, property dup, property dup
        assertSame(dup, result.get(0));
        assertSame(dup, result.get(1));
        assertSame(dup, result.get(2));
        assertSame(dup, result.get(3));
    }

    // -----------------------------------------------------------------------
    @Test
    void getDefaultSources_includesNullEntries() {
        List<ConfigSource> system = List.of(null, sysSource1);
        List<ConfigSource> properties = List.of(propSourceA, null);
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        List<ConfigSource> result = builder.invokeGetDefaultSources();
        assertEquals(4, result.size());
        assertNull(result.get(0), "First element should be null");
        assertSame(sysSource1, result.get(1));
        assertSame(propSourceA, result.get(2));
        assertNull(result.get(3), "Last element should be null");
    }

    // -----------------------------------------------------------------------
    @Test
    void getDefaultSources_returnsDistinctListInstances() {
        List<ConfigSource> system = List.of(sysSource1);
        List<ConfigSource> properties = List.of(propSourceA);
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        List<ConfigSource> first = builder.invokeGetDefaultSources();
        List<ConfigSource> second = builder.invokeGetDefaultSources();
        assertNotSame(first, second, "Two calls must return different List objects");
        // Mutate first list and verify second is unaffected
        first.remove(0);
        assertEquals(2, second.size(), "Second list must stay unchanged after mutating the first");
    }

    // -----------------------------------------------------------------------
    @Test
    void getDefaultSources_handlesLargeNumberOfSources() {
        List<ConfigSource> system = new ArrayList<>();
        List<ConfigSource> properties = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            system.add(mock(ConfigSource.class, "sys" + i));
            properties.add(mock(ConfigSource.class, "prop" + i));
        }
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(system, properties);
        List<ConfigSource> result = builder.invokeGetDefaultSources();
        assertEquals(100, result.size(), "Expected 100 combined sources");
        assertTrue(result.get(0).toString().contains("sys0"));
        assertTrue(result.get(49).toString().contains("sys49"));
        assertTrue(result.get(50).toString().contains("prop0"));
        assertTrue(result.get(99).toString().contains("prop49"));
    }

    // -----------------------------------------------------------------------
    @Test
    void getDefaultSources_throwsWhenSystemSourcesIsNull() {
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(null, List.of(propSourceA));
        assertThrows(NullPointerException.class, builder::invokeGetDefaultSources, "Null system sources must cause NPE");
    }

    @Test
    void getDefaultSources_throwsWhenPropertiesSourcesIsNull() {
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(List.of(sysSource1), null);
        assertThrows(NullPointerException.class, builder::invokeGetDefaultSources, "Null property sources must cause NPE");
    }

    @Test
    void getDefaultSources_throwsWhenBothSourcesAreNull() {
        TestableSmallRyeConfigBuilder builder = new TestableSmallRyeConfigBuilder(null, null);
        assertThrows(NullPointerException.class, builder::invokeGetDefaultSources, "Both sources null must cause NPE");
    }
}
