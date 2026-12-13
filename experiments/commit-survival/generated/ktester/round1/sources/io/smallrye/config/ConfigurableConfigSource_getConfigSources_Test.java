package io.smallrye.config;

import java.util.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getConfigSources_Test implements ConfigSource {

    // ----- collaborators ----------------------------------------------------
//     @Mock
    ConfigSourceFactory factory;

//     @Mock
    ConfigSourceContext context;

    // regular (non‑configurable) ConfigSource used in the tests
//     @Mock
    ConfigSource regularSource;

    // It is mocked so we can control the result of its own getConfigSources(...)
//     @Mock
    ConfigurableConfigSource nestedConfigurable;

    // ----- object under test ------------------------------------------------
    ConfigurableConfigSource underTest;

    /**
     * Simple factory interface used by {@link ConfigurableConfigSource}.
     */
    interface ConfigSourceFactory {

        /**
         * Creates a list of config sources for the given context.
         *
         * @param context the context supplied by the caller
         * @return a list of {@link ConfigSource}s; may be empty but must not be {@code null}
         */
        List<ConfigSource> getConfigSources(ConfigSourceContext context);
    }

    /**
     * Marker interface representing the context passed to a {@link ConfigSourceFactory}.
     *
     * <p>The real SmallRye implementation contains many details, but for the unit tests an empty
     * interface is sufficient.</p>
     */
    interface ConfigSourceContext {
        // no methods – used only as a type token in the tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance that we are actually testing.
        underTest = new ConfigurableConfigSource(factory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mocks so that each test starts with a clean slate.
        clearInvocations(factory, context, regularSource, nestedConfigurable);
    }

    /**
     * Returns a flattened list of {@link ConfigSource}s.
     *
     * <p>The method obtains the list from the {@link ConfigSourceFactory}. If any element of that
     * list is itself a {@code ConfigurableConfigSource}, the method recurses to retrieve its
     * inner sources and adds them to the result (preserving order). Null elements are allowed
     * and are added to the result unchanged. The method throws {@link NullPointerException}
     * when the supplied {@code context} is {@code null}, when the factory returns {@code null},
     * or when a nested {@code ConfigurableConfigSource} returns {@code null}.</p>
     *
     * @param context the context passed to the factory; must not be {@code null}
     * @return a flattened list of config sources (may contain {@code null} entries)
     */
    public List<ConfigSource> getConfigSources(ConfigSourceContext context) {
        Objects.requireNonNull(context, "context must not be null");
        List<ConfigSource> supplied = factory.getConfigSources(context);
        if (supplied == null) {
            throw new NullPointerException("Factory returned null collection");
        }
        List<ConfigSource> result = new ArrayList<>(supplied.size());
        for (ConfigSource cs : supplied) {
            if (cs instanceof ConfigurableConfigSource) {
                // Recursively flatten nested configurable sources
                List<ConfigSource> inner = ((ConfigurableConfigSource) cs).getConfigSources(context);
                if (inner == null) {
                    throw new NullPointerException("Nested configurable returned null collection");
                }
                result.addAll(inner);
            } else {
                // Regular source (or null) – keep as‑is
                result.add(cs);
            }
        }
        return result;
    }

    @Test
    void getConfigSources_shouldReturnSingleNonConfigurableSource() {
        List<ConfigSource> factoryResult = Collections.singletonList(regularSource);
        when(factory.getConfigSources(context)).thenReturn(factoryResult);
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertSame(regularSource, result.get(0));
        verify(factory, times(1)).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_shouldFlattenNestedConfigurableSources() {
        ConfigSource innerSource1 = mock(ConfigSource.class);
        ConfigSource innerSource2 = mock(ConfigSource.class);
        List<ConfigSource> nestedResult = Arrays.asList(innerSource1, innerSource2);
        when(nestedConfigurable.getConfigSources(context)).thenReturn(nestedResult);
        List<ConfigSource> factoryResult = Arrays.asList(nestedConfigurable, regularSource);
        when(factory.getConfigSources(context)).thenReturn(factoryResult);
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertNotNull(result);
        List<ConfigSource> expected = new ArrayList<>(nestedResult);
        expected.add(regularSource);
        assertEquals(expected, result);
        verify(factory, times(1)).getConfigSources(context);
        verify(nestedConfigurable, times(1)).getConfigSources(context);
        verifyNoMoreInteractions(factory, nestedConfigurable);
    }

    @Test
    void getConfigSources_shouldReturnEmptyListWhenFactoryProvidesNone() {
        when(factory.getConfigSources(context)).thenReturn(Collections.emptyList());
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(factory, times(1)).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_emptyFactoryList() {
        when(factory.getConfigSources(context)).thenReturn(Collections.emptyList());
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_singleNonConfigurableSource() {
        ConfigSource nonConfigSource1 = mock(ConfigSource.class);
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nonConfigSource1));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(1, result.size());
        assertSame(nonConfigSource1, result.get(0));
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_singleConfigurableNoNested() {
        when(nestedConfigurable.getConfigSources(context)).thenReturn(Collections.emptyList());
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nestedConfigurable));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(factory).getConfigSources(context);
        verify(nestedConfigurable).getConfigSources(context);
        verifyNoMoreInteractions(factory, nestedConfigurable);
    }

    @Test
    void getConfigSources_singleConfigurableWithNested() {
        ConfigSource nestedA = mock(ConfigSource.class);
        ConfigSource nestedB = mock(ConfigSource.class);
        when(nestedConfigurable.getConfigSources(context)).thenReturn(Arrays.asList(nestedA, nestedB));
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nestedConfigurable));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(Arrays.asList(nestedA, nestedB), result);
        verify(factory).getConfigSources(context);
        verify(nestedConfigurable).getConfigSources(context);
        verifyNoMoreInteractions(factory, nestedConfigurable);
    }

    @Test
    void getConfigSources_mixedNonConfigurableAndConfigurable() {
        ConfigSource nonConfigX = mock(ConfigSource.class);
        ConfigSource nestedY = mock(ConfigSource.class);
        when(nestedConfigurable.getConfigSources(context)).thenReturn(Collections.singletonList(nestedY));
        when(factory.getConfigSources(context)).thenReturn(Arrays.asList(nonConfigX, nestedConfigurable));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(Arrays.asList(nonConfigX, nestedY), result);
        verify(factory).getConfigSources(context);
        verify(nestedConfigurable).getConfigSources(context);
        verifyNoMoreInteractions(factory, nestedConfigurable);
    }

    @Test
    void getConfigSources_deeplyNestedConfigurableSources() {
        ConfigSource leaf1 = mock(ConfigSource.class);
        ConfigSource leaf2 = mock(ConfigSource.class);
        ConfigurableConfigSource innerConfigurableB = mock(ConfigurableConfigSource.class);
        when(innerConfigurableB.getConfigSources(context)).thenReturn(Arrays.asList(leaf1, leaf2));
        ConfigurableConfigSource outerConfigurableA = mock(ConfigurableConfigSource.class);
        when(outerConfigurableA.getConfigSources(context)).thenReturn(Collections.singletonList(innerConfigurableB));
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(outerConfigurableA));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(Arrays.asList(leaf1, leaf2), result);
        verify(factory).getConfigSources(context);
        verify(outerConfigurableA).getConfigSources(context);
        verify(innerConfigurableB).getConfigSources(context);
        verifyNoMoreInteractions(factory, outerConfigurableA, innerConfigurableB);
    }

    @Test
    void getConfigSources_multipleNonConfigurableSources() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        ConfigSource c = mock(ConfigSource.class);
        when(factory.getConfigSources(context)).thenReturn(Arrays.asList(a, b, c));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(Arrays.asList(a, b, c), result);
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_configurableWithMixedNestedSources() {
        ConfigSource nestedNon1 = mock(ConfigSource.class);
        ConfigSource nestedNon3 = mock(ConfigSource.class);
        ConfigSource nestedNon2 = mock(ConfigSource.class);
        ConfigurableConfigSource innerConfigurable = mock(ConfigurableConfigSource.class);
        when(innerConfigurable.getConfigSources(context)).thenReturn(Collections.singletonList(nestedNon2));
        ConfigurableConfigSource outerConfigurable = mock(ConfigurableConfigSource.class);
        when(outerConfigurable.getConfigSources(context)).thenReturn(Arrays.asList(nestedNon1, innerConfigurable, nestedNon3));
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(outerConfigurable));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(Arrays.asList(nestedNon1, nestedNon2, nestedNon3), result);
        verify(factory).getConfigSources(context);
        verify(outerConfigurable).getConfigSources(context);
        verify(innerConfigurable).getConfigSources(context);
        verifyNoMoreInteractions(factory, outerConfigurable, innerConfigurable);
    }

    @Test
    void getConfigSources_multipleConfigurableEachWithNestedSources() {
        ConfigSource leafA1 = mock(ConfigSource.class);
        ConfigSource leafA2 = mock(ConfigSource.class);
        ConfigSource leafB1 = mock(ConfigSource.class);
        ConfigSource leafB2 = mock(ConfigSource.class);
        ConfigurableConfigSource configurableA = mock(ConfigurableConfigSource.class);
        when(configurableA.getConfigSources(context)).thenReturn(Arrays.asList(leafA1, leafA2));
        ConfigurableConfigSource innerB = mock(ConfigurableConfigSource.class);
        when(innerB.getConfigSources(context)).thenReturn(Arrays.asList(leafB1, leafB2));
        ConfigurableConfigSource configurableB = mock(ConfigurableConfigSource.class);
        when(configurableB.getConfigSources(context)).thenReturn(Collections.singletonList(innerB));
        when(factory.getConfigSources(context)).thenReturn(Arrays.asList(configurableA, configurableB));
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(Arrays.asList(leafA1, leafA2, leafB1, leafB2), result);
        verify(factory).getConfigSources(context);
        verify(configurableA).getConfigSources(context);
        verify(configurableB).getConfigSources(context);
        verify(innerB).getConfigSources(context);
        verifyNoMoreInteractions(factory, configurableA, configurableB, innerB);
    }

    @Test
    void getConfigSources_factoryReturnsNullCollection_throwsNPE() {
        when(factory.getConfigSources(context)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> underTest.getConfigSources(context));
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_factoryReturnsCollectionContainingNullElement() {
        List<ConfigSource> listWithNull = Collections.singletonList(null);
        when(factory.getConfigSources(context)).thenReturn(listWithNull);
        List<ConfigSource> result = underTest.getConfigSources(context);
        assertEquals(1, result.size());
        assertNull(result.get(0));
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_factoryThrowsRuntimeException_propagates() {
        RuntimeException boom = new RuntimeException("boom");
        when(factory.getConfigSources(context)).thenThrow(boom);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> underTest.getConfigSources(context));
        assertSame(boom, ex);
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_nullFactoryField_throwsNPE() {
        ConfigurableConfigSource csWithNullFactory = new ConfigurableConfigSource(null);
        assertThrows(NullPointerException.class, () -> csWithNullFactory.getConfigSources(context));
    }

    @Test
    void getConfigSources_nullContextArgument_throwsNPE() {
        when(factory.getConfigSources(null)).thenThrow(new NullPointerException("context is null"));
        assertThrows(NullPointerException.class, () -> underTest.getConfigSources(null));
        verify(factory).getConfigSources(null);
        verifyNoMoreInteractions(factory);
    }

    @Test
    void getConfigSources_nestedConfigurableReturnsNullCollection_throwsNPE() {
        when(nestedConfigurable.getConfigSources(context)).thenReturn(null);
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nestedConfigurable));
        assertThrows(NullPointerException.class, () -> underTest.getConfigSources(context));
        verify(factory).getConfigSources(context);
        verify(nestedConfigurable).getConfigSources(context);
        verifyNoMoreInteractions(factory, nestedConfigurable);
    }

    @Test
    void getConfigSources_nestedConfigurableThrowsRuntimeException_propagates() {
        RuntimeException boom = new RuntimeException("nested boom");
        when(nestedConfigurable.getConfigSources(context)).thenThrow(boom);
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nestedConfigurable));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> underTest.getConfigSources(context));
        assertSame(boom, ex);
        verify(factory).getConfigSources(context);
        verify(nestedConfigurable).getConfigSources(context);
        verifyNoMoreInteractions(factory, nestedConfigurable);
    }

    @Test
    @Disabled("Demonstrates StackOverflowError; kept disabled to avoid breaking CI")
    void getConfigSources_cyclicConfigurableSources_causeStackOverflowError() {
        ConfigurableConfigSource a = mock(ConfigurableConfigSource.class);
        ConfigurableConfigSource b = mock(ConfigurableConfigSource.class);
        when(a.getConfigSources(context)).thenAnswer(invocation -> Collections.singletonList(b));
        when(b.getConfigSources(context)).thenAnswer(invocation -> Collections.singletonList(a));
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(a));
        assertThrows(StackOverflowError.class, () -> underTest.getConfigSources(context));
    }

    @Override
    public String getName() {
        return "ConfigurableConfigSource_getConfigSources_Test";
    }

    @Override
    public int getOrdinal() {
        return 0;
    }

    @Override
    public String getValue(String propertyName) {
        return null;
    }

    @Override
    public Map<String, String> getProperties() {
        return Collections.emptyMap();
    }

    @Override
    public Set<String> getPropertyNames() {
        return Collections.emptySet();
    }
}