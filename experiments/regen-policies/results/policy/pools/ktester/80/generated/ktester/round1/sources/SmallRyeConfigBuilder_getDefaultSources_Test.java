package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultSources_Test {

    /**
     * Builder under test – a Mockito spy so we can stub protected methods.
     */
    private SmallRyeConfigBuilder builder;

    /**
     * Sample mock ConfigSource objects used in the tests.
     */
    private ConfigSource sysSource1;

    private ConfigSource sysSource2;

    private ConfigSource propSource1;

    private ConfigSource propSource2;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder spy for every test.
        builder = Mockito.spy(new SmallRyeConfigBuilder());
        // Create mock ConfigSource instances.
        sysSource1 = mock(ConfigSource.class);
        sysSource2 = mock(ConfigSource.class);
        propSource1 = mock(ConfigSource.class);
        propSource2 = mock(ConfigSource.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mocks – Mockito does this automatically between tests,
        // but explicit reset makes the intent clear.
        reset(builder, sysSource1, sysSource2, propSource1, propSource2);
    }

    /**
     * Verifies that {@code getDefaultSources()} returns a list containing
     * the system sources followed by the properties sources, preserving order.
     */
    @Test
    void testGetDefaultSources_combinesSystemAndProperties() {
        // GIVEN – stub the protected methods that supply the individual source lists.
        List<ConfigSource> systemSources = Arrays.asList(sysSource1, sysSource2);
        List<ConfigSource> propertiesSources = Arrays.asList(propSource1, propSource2);
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        // WHEN – invoke the method under test.
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        // THEN – the result must contain all sources in the expected order.
        assertNotNull(defaultSources, "The returned list must not be null");
        assertEquals(4, defaultSources.size(), "The combined list should contain exactly 4 elements");
        // Order: system sources first, then properties sources.
        assertSame(sysSource1, defaultSources.get(0), "First element should be the first system source");
        assertSame(sysSource2, defaultSources.get(1), "Second element should be the second system source");
        assertSame(propSource1, defaultSources.get(2), "Third element should be the first properties source");
        assertSame(propSource2, defaultSources.get(3), "Fourth element should be the second properties source");
    }

    /**
     * Verifies that an empty system‑source list is handled correctly.
     */
    @Test
    void testGetDefaultSources_emptySystemSources() {
        // GIVEN
        List<ConfigSource> systemSources = Collections.emptyList();
        List<ConfigSource> propertiesSources = Collections.singletonList(propSource1);
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        // WHEN
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        // THEN
        assertEquals(1, defaultSources.size());
        assertSame(propSource1, defaultSources.get(0));
    }

    /**
     * Verifies that an empty properties‑source list is handled correctly.
     */
    @Test
    void testGetDefaultSources_emptyPropertiesSources() {
        // GIVEN
        List<ConfigSource> systemSources = Collections.singletonList(sysSource1);
        List<ConfigSource> propertiesSources = Collections.emptyList();
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        // WHEN
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        // THEN
        assertEquals(1, defaultSources.size());
        assertSame(sysSource1, defaultSources.get(0));
    }

    /**
     * Verifies that both lists being empty yields an empty result.
     */
    @Test
    void testGetDefaultSources_bothEmpty() {
        // GIVEN
        doReturn(Collections.emptyList()).when(builder).getSystemSources();
        doReturn(Collections.emptyList()).when(builder).getPropertiesSources();
        // WHEN
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        // THEN
        assertTrue(defaultSources.isEmpty(), "Result should be empty when both source lists are empty");
    }

    @Test
    void testGetDefaultSources_nullSystemSources_throwsNPE() {
        // system sources = null, properties sources = empty list
        doReturn(null).when(builder).getSystemSources();
        doReturn(Collections.emptyList()).when(builder).getPropertiesSources();
        assertThrows(NullPointerException.class, () -> builder.getDefaultSources(), "Calling addAll(null) on system sources must throw NullPointerException");
    }

    @Test
    void testGetDefaultSources_nullPropertiesSources_throwsNPE() {
        // system sources = empty list, properties sources = null
        doReturn(Collections.emptyList()).when(builder).getSystemSources();
        doReturn(null).when(builder).getPropertiesSources();
        assertThrows(NullPointerException.class, () -> builder.getDefaultSources(), "Calling addAll(null) on properties sources must throw NullPointerException");
    }

    @Test
    void testGetDefaultSources_bothNull_throwsNPE() {
        // both lists are null
        doReturn(null).when(builder).getSystemSources();
        doReturn(null).when(builder).getPropertiesSources();
        assertThrows(NullPointerException.class, () -> builder.getDefaultSources(), "First addAll(null) should throw NullPointerException");
    }

    @Test
    void testGetDefaultSources_returnedListIsMutableAndDoesNotAffectOriginalLists() {
        List<ConfigSource> systemSources = new ArrayList<>(Arrays.asList(sysSource1));
        List<ConfigSource> propertiesSources = new ArrayList<>(Arrays.asList(propSource1));
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        // mutate the returned list
        ConfigSource dummy = mock(ConfigSource.class);
        defaultSources.add(dummy);
        // original source lists must stay unchanged
        assertEquals(1, systemSources.size(), "System source list must remain unchanged");
        assertEquals(1, propertiesSources.size(), "Properties source list must remain unchanged");
        assertFalse(systemSources.contains(dummy));
        assertFalse(propertiesSources.contains(dummy));
    }

    @Test
    void testGetDefaultSources_returnedListIsDistinctFromSourceLists() {
        List<ConfigSource> systemSources = new ArrayList<>(Arrays.asList(sysSource1, sysSource2));
        List<ConfigSource> propertiesSources = new ArrayList<>(Arrays.asList(propSource1, propSource2));
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        assertNotSame(systemSources, defaultSources, "Returned list must not be the same instance as system list");
        assertNotSame(propertiesSources, defaultSources, "Returned list must not be the same instance as properties list");
    }

    @Test
    void testGetDefaultSources_largeSourceCountSizeVerification() {
        // 100 system sources
        List<ConfigSource> systemSources = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            systemSources.add(mock(ConfigSource.class, "sys" + i));
        }
        // 150 properties sources
        List<ConfigSource> propertiesSources = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            propertiesSources.add(mock(ConfigSource.class, "prop" + i));
        }
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        assertEquals(250, defaultSources.size(), "Combined size must be 250");
        // verify ordering: first 100 are system sources
        assertEquals(systemSources, defaultSources.subList(0, 100));
        assertEquals(propertiesSources, defaultSources.subList(100, 250));
    }

    @Test
    void testGetDefaultSources_unmodifiableSourceLists() {
        List<ConfigSource> systemSources = Collections.unmodifiableList(Arrays.asList(sysSource1, sysSource2));
        List<ConfigSource> propertiesSources = Collections.unmodifiableList(Arrays.asList(propSource1));
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        List<ConfigSource> defaultSources = builder.getDefaultSources();
        // verify content
        assertEquals(3, defaultSources.size());
        assertTrue(defaultSources.containsAll(systemSources));
        assertTrue(defaultSources.containsAll(propertiesSources));
        // the returned list must be mutable – adding a dummy element should succeed
        ConfigSource dummy = mock(ConfigSource.class);
        defaultSources.add(dummy);
        assertEquals(4, defaultSources.size());
        assertSame(dummy, defaultSources.get(3));
    }

    @Test
    void testGetDefaultSources_freshListPerInvocation() {
        List<ConfigSource> systemSources = Collections.singletonList(sysSource1);
        List<ConfigSource> propertiesSources = Collections.singletonList(propSource1);
        doReturn(systemSources).when(builder).getSystemSources();
        doReturn(propertiesSources).when(builder).getPropertiesSources();
        List<ConfigSource> firstCall = builder.getDefaultSources();
        firstCall.add(mock(ConfigSource.class, "dummy"));
        List<ConfigSource> secondCall = builder.getDefaultSources();
        // second call must not contain the dummy element added to the first call
        assertEquals(2, secondCall.size(), "Second call should contain only the two original sources");
        assertFalse(secondCall.contains(null), "No nulls should be present");
        assertFalse(secondCall.stream().anyMatch(cs -> "dummy".equals(cs.getName())), "Dummy element must not appear in the second call");
    }

    @Test
    void testGetDefaultSources_concurrentModificationDuringSystemSourcesAddition() {
        // Mock a List that throws ConcurrentModificationException when iterated.
        @SuppressWarnings("unchecked")
        List<ConfigSource> buggySystemList = mock(List.class);
        when(buggySystemList.iterator()).thenThrow(new ConcurrentModificationException());
        doReturn(buggySystemList).when(builder).getSystemSources();
        doReturn(Collections.emptyList()).when(builder).getPropertiesSources();
        assertThrows(ConcurrentModificationException.class, () -> builder.getDefaultSources(), "Concurrent modification during addAll should propagate as ConcurrentModificationException");
    }
}