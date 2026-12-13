package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import java.util.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    @Test
    void testGetSourcesInitiallyEmpty() {
        List<ConfigSource> sources = builder.getSources();
        // The list should be non‑null and initially empty
        assertNotNull(sources, "getSources() should never return null");
        assertTrue(sources.isEmpty(), "New builder should have no config sources");
    }

    @Test
    void testGetSourcesAfterAdding(@Mock ConfigSource mockSource) {
        // Add a mocked ConfigSource via the public API
        builder.withSources(mockSource);
        List<ConfigSource> sources = builder.getSources();
        // The list should now contain exactly the mock we added
        assertEquals(1, sources.size(), "Builder should contain one ConfigSource after withSources(...) call");
        assertSame(mockSource, sources.get(0), "The ConfigSource returned by getSources() should be the one that was added");
    }

    @Test
    void testGetSourcesReturnsLiveList(@Mock ConfigSource mockSource1, @Mock ConfigSource mockSource2) {
        // Obtain the list reference first
        List<ConfigSource> sources = builder.getSources();
        // Directly modify the returned list
        sources.add(mockSource1);
        sources.add(mockSource2);
        // Verify that the builder's internal state reflects the modifications
        assertEquals(2, builder.getSources().size(), "Modifying the list returned by getSources() should affect the builder's internal list");
        assertTrue(builder.getSources().contains(mockSource1));
        assertTrue(builder.getSources().contains(mockSource2));
    }

    @Test
    void testGetSourcesAfterAddingSingle(@Mock ConfigSource mockSource) {
        builder.withSources(mockSource);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(1, sources.size(), "Exactly one source should be present");
        assertSame(mockSource, sources.get(0), "The source returned must be the one that was added");
    }

    @Test
    void testGetSourcesAfterAddingThree(@Mock ConfigSource mock1, @Mock ConfigSource mock2, @Mock ConfigSource mock3) {
        builder.withSources(mock1);
        builder.withSources(mock2);
        builder.withSources(mock3);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(3, sources.size(), "Three sources should be present");
        assertEquals(Arrays.asList(mock1, mock2, mock3), sources, "Insertion order must be preserved");
    }

    @Test
    void testWithSourcesCollectionTwoElements(@Mock ConfigSource cs1, @Mock ConfigSource cs2) {
        Collection<ConfigSource> coll = Arrays.asList(cs1, cs2);
        builder.withSources(coll);
        List<ConfigSource> result = builder.getSources();
        assertEquals(2, result.size(), "Two sources expected");
        assertEquals(Arrays.asList(cs1, cs2), result, "Order must follow the collection order");
    }

    @Test
    void testWithSourcesCollectionEmpty() {
        builder.withSources(Collections.emptyList());
        assertTrue(builder.getSources().isEmpty(), "Calling withSources with an empty collection must leave the list empty");
    }

    @Test
    void testWithSourcesCollectionNull() {
        assertThrows(NullPointerException.class, () -> builder.withSources((Collection<ConfigSource>) null), "Null collection should trigger NPE");
    }

    @Test
    void testWithSourcesProviderThree(@Mock ConfigSourceProvider provider, @Mock ConfigSource cs1, @Mock ConfigSource cs2, @Mock ConfigSource cs3) {
        // ConfigSourceProvider#getConfigSources expects a ClassLoader argument.
        when(provider.getConfigSources(any(ClassLoader.class))).thenReturn(Arrays.asList(cs1, cs2, cs3));
        builder.withSources(provider);
        List<ConfigSource> list = builder.getSources();
        assertEquals(3, list.size(), "Provider should contribute three sources");
        assertEquals(Arrays.asList(cs1, cs2, cs3), list, "Order must be the same as returned by the provider");
    }

    @Test
    void testWithSourcesProviderNull() {
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceProvider) null), "Passing null provider must throw NPE");
    }

//     @Test
//     void testWithSourcesFactoryVarargsTwo(@Mock ConfigSourceFactory f1, @Mock ConfigSourceFactory f2, @Mock ConfigSource cs1, @Mock ConfigSource cs2) {
//         // Each factory creates its own ConfigSource. The current SmallRye version
//         // defines the method as getConfigSource(ClassLoader, ConfigSourceContext).
//         when(f1.getConfigSource(any(ClassLoader.class), any())).thenReturn(cs1);
//         when(f2.getConfigSource(any(ClassLoader.class), any())).thenReturn(cs2);
//         builder.withSources(f1, f2);
//         List<ConfigSource> list = builder.getSources();
//         assertEquals(2, list.size(), "Two factories should yield two sources");
//         assertEquals(Arrays.asList(cs1, cs2), list, "Sources must appear in the same order as factories");
//     }

    @Test
    void testWithSourcesFactoryVarargsNullElement(@Mock ConfigSourceFactory f1) {
        ConfigSourceFactory[] factories = new ConfigSourceFactory[] { f1, null };
        assertThrows(NullPointerException.class, () -> builder.withSources(factories), "Null element in varargs array must cause NPE");
    }

    @Test
    void testAddDefaultSourcesAddsAtLeastOne() {
        builder.addDefaultSources();
        List<ConfigSource> list = builder.getSources();
        assertFalse(list.isEmpty(), "addDefaultSources() should add at least one built‑in source");
    }

    @Test
    void testAddSystemSourcesAddsSystemSources() {
        builder.addSystemSources();
        List<ConfigSource> list = builder.getSources();
        // The exact number of system sources depends on the JDK, but there should be at least one.
        assertFalse(list.isEmpty(), "addSystemSources() must add system property / env sources");
        // Simple sanity check: class name should contain 'System' or 'Env' for at least one entry.
        boolean containsSystem = list.stream().anyMatch(cs -> cs.getClass().getSimpleName().toLowerCase().contains("system") || cs.getClass().getSimpleName().toLowerCase().contains("env"));
        assertTrue(containsSystem, "At least one of the added system sources should be a system or env source");
    }

    @Test
    void testAddPropertiesSourcesDoesNotFail() {
        // This test only ensures that the method can be called without throwing.
        // The actual number of loaded sources depends on test resources.
        assertDoesNotThrow(() -> builder.addPropertiesSources(), "addPropertiesSources() should not throw even if no properties files are present");
        // Verify that the internal list is still a valid List instance.
        assertNotNull(builder.getSources(), "After addPropertiesSources() the internal list must still be non‑null");
    }

    @Test
    void testDuplicateSourcesAreAllowed(@Mock ConfigSource dup) {
        builder.withSources(dup);
        // add the same instance again
        builder.withSources(dup);
        List<ConfigSource> list = builder.getSources();
        assertEquals(2, list.size(), "Duplicate entries should be kept");
        assertSame(dup, list.get(0));
        assertSame(dup, list.get(1));
    }

    @Test
    void testOrderAcrossMultipleAddMethods(@Mock ConfigSource custom1, @Mock ConfigSource custom2) {
        // 1. default sources
        builder.addDefaultSources();
        List<ConfigSource> afterDefault = new ArrayList<>(builder.getSources());
        // 2. custom sources via withSources (varargs)
        builder.withSources(custom1, custom2);
        // 3. system sources
        builder.addSystemSources();
        List<ConfigSource> finalList = builder.getSources();
        // Find indices of the custom sources
        int idx1 = finalList.indexOf(custom1);
        int idx2 = finalList.indexOf(custom2);
        assertTrue(idx1 > afterDefault.size() - 1, "custom1 must appear after all default sources");
        assertTrue(idx2 > idx1, "custom2 must appear after custom1, preserving insertion order");
        // System sources must appear after the custom ones
        boolean systemAfterCustom = finalList.subList(idx2 + 1, finalList.size()).stream().anyMatch(cs -> cs.getClass().getSimpleName().toLowerCase().contains("system") || cs.getClass().getSimpleName().toLowerCase().contains("env"));
        assertTrue(systemAfterCustom, "At least one system source should be placed after the custom sources");
    }

    @Test
    void testListIdentityAfterClear(@Mock ConfigSource cs) {
        // Populate with a single source
        builder.withSources(cs);
        List<ConfigSource> list = builder.getSources();
        assertEquals(1, list.size());
        // Clear via the obtained reference
        list.clear();
        // Subsequent call must see the cleared state
        List<ConfigSource> afterClear = builder.getSources();
        assertTrue(afterClear.isEmpty(), "Clearing the list obtained from getSources() must affect the builder");
    }
}