package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getConfigSources_Test {

    @Mock
    ConfigSourceFactory // factory used by the class under test
    factory;

    @Mock
    ConfigSourceContext // context passed to getConfigSources
    context;

    @Mock
    ConfigSource // a plain (non‑configurable) ConfigSource
    simpleSource;

    // instance of the class we are testing
    ConfigurableConfigSource underTest;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of ConfigurableConfigSource for each test
        underTest = new ConfigurableConfigSource(factory);
    }

    /**
     * Verify that when the factory returns a single non‑configurable ConfigSource,
     * the method returns a list containing exactly that source.
     */
    @Test
    void testGetConfigSources_WithSimpleSource() {
        // GIVEN
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(simpleSource));
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(1, result.size(), "Result list should contain exactly one element");
        assertSame(simpleSource, result.get(0), "The element should be the simple source returned by the factory");
        verify(factory, times(1)).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    /**
     * Verify that when the factory returns a ConfigurableConfigSource, the method
     * recursively flattens the inner sources.
     */
    @Test
    void testGetConfigSources_WithNestedConfigurableSource() {
        // GIVEN
        // Inner simple source that will be returned by the nested ConfigurableConfigSource
        ConfigSource innerSimple = mock(ConfigSource.class);
        // Factory for the nested ConfigurableConfigSource
        ConfigSourceFactory nestedFactory = mock(ConfigSourceFactory.class);
        when(nestedFactory.getConfigSources(context)).thenReturn(Collections.singletonList(innerSimple));
        // Nested ConfigurableConfigSource that uses the nestedFactory
        ConfigurableConfigSource nestedConfigurable = new ConfigurableConfigSource(nestedFactory);
        // Outer factory returns the nested ConfigurableConfigSource
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nestedConfigurable));
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(1, result.size(), "Result list should contain the inner simple source after flattening");
        assertSame(innerSimple, result.get(0), "The element should be the inner simple source returned by the nested factory");
        // Verify interactions
        verify(factory, times(1)).getConfigSources(context);
        verify(nestedFactory, times(1)).getConfigSources(context);
        verifyNoMoreInteractions(factory, nestedFactory);
    }

    /**
     * Verify that multiple nested ConfigurableConfigSource instances are flattened correctly.
     */
    @Test
    void testGetConfigSources_WithMultipleLevelsOfNesting() {
        // GIVEN
        ConfigSource leaf1 = mock(ConfigSource.class);
        ConfigSource leaf2 = mock(ConfigSource.class);
        // Level‑2 factory returns leaf1 and leaf2
        ConfigSourceFactory level2Factory = mock(ConfigSourceFactory.class);
        when(level2Factory.getConfigSources(context)).thenReturn(Arrays.asList(leaf1, leaf2));
        ConfigurableConfigSource level2Configurable = new ConfigurableConfigSource(level2Factory);
        // Level‑1 factory returns the level‑2 ConfigurableConfigSource
        ConfigSourceFactory level1Factory = mock(ConfigSourceFactory.class);
        when(level1Factory.getConfigSources(context)).thenReturn(Collections.singletonList(level2Configurable));
        ConfigurableConfigSource level1Configurable = new ConfigurableConfigSource(level1Factory);
        // Outer factory (the one used by the class under test) returns the level‑1 ConfigurableConfigSource
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(level1Configurable));
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertNotNull(result);
        assertEquals(2, result.size(), "All leaf sources should be flattened into a single list");
        assertTrue(result.containsAll(Arrays.asList(leaf1, leaf2)), "Result should contain both leaf sources");
        // Verify each factory was called exactly once
        verify(factory, times(1)).getConfigSources(context);
        verify(level1Factory, times(1)).getConfigSources(context);
        verify(level2Factory, times(1)).getConfigSources(context);
        verifyNoMoreInteractions(factory, level1Factory, level2Factory);
    }

    /**
     * Empty factory result – the method should return an empty list.
     */
    @Test
    void testGetConfigSources_EmptyFactoryResult() {
        // GIVEN
        when(factory.getConfigSources(context)).thenReturn(Collections.emptyList());
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertTrue(result.isEmpty(), "Result should be an empty list when factory returns no sources");
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    /**
     * Configurable source returning an empty list – outer method should also return empty.
     */
    @Test
    void testGetConfigSources_ConfigurableReturnsEmptyList() {
        // GIVEN
        ConfigurableConfigSource nested = mock(ConfigurableConfigSource.class);
        when(nested.getConfigSources(context)).thenReturn(Collections.emptyList());
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nested));
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertNotNull(result);
        assertTrue(result.isEmpty(), "Result should be empty because nested Configurable returns no elements");
        verify(factory).getConfigSources(context);
        verify(nested).getConfigSources(context);
        verifyNoMoreInteractions(factory, nested);
    }

    /**
     * Mixed Configurable and non‑Configurable sources – order must be preserved.
     */
    @Test
    void testGetConfigSources_MixedSources_OrderPreserved() {
        // GIVEN
        ConfigSource nonConfig1 = mock(ConfigSource.class);
        ConfigSource nonConfig2 = mock(ConfigSource.class);
        ConfigSource leaf = mock(ConfigSource.class);
        // inner configurable that returns a leaf (non‑configurable)
        ConfigurableConfigSource innerConfigurable = mock(ConfigurableConfigSource.class);
        when(innerConfigurable.getConfigSources(context)).thenReturn(Collections.singletonList(leaf));
        // factory returns: nonConfig1, innerConfigurable, nonConfig2
        when(factory.getConfigSources(context)).thenReturn(Arrays.asList(nonConfig1, innerConfigurable, nonConfig2));
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertEquals(3, result.size(), "Result should contain three elements");
        assertEquals(nonConfig1, result.get(0), "First element must be the first non‑configurable source");
        assertEquals(leaf, result.get(1), "Second element must be the leaf returned by the inner Configurable source");
        assertEquals(nonConfig2, result.get(2), "Third element must be the second non‑configurable source");
        verify(factory).getConfigSources(context);
        verify(innerConfigurable).getConfigSources(context);
        verifyNoMoreInteractions(factory, innerConfigurable);
    }

    /**
     * Null context propagation – the underlying factory throws NPE which should propagate.
     */
    @Test
    void testGetConfigSources_NullContextPropagation() {
        // GIVEN
        when(factory.getConfigSources(null)).thenThrow(new NullPointerException("context is null"));
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> underTest.getConfigSources(null), "Method should propagate NullPointerException from factory");
        assertEquals("context is null", npe.getMessage());
        verify(factory).getConfigSources(null);
        verifyNoMoreInteractions(factory);
    }

    /**
     * Factory returns null collection – iteration over null leads to NPE.
     */
    @Test
    void testGetConfigSources_FactoryReturnsNullCollection() {
        // GIVEN
        when(factory.getConfigSources(context)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> underTest.getConfigSources(context), "Iterating over a null collection should cause NullPointerException");
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    /**
     * Multiple Configurable sources with children – verify order preservation across sources.
     */
    @Test
    void testGetConfigSources_MultipleConfigurableSources_OrderPreserved() {
        // GIVEN
        ConfigSource leafA1 = mock(ConfigSource.class);
        ConfigSource leafA2 = mock(ConfigSource.class);
        ConfigSource leafB1 = mock(ConfigSource.class);
        ConfigSource leafB2 = mock(ConfigSource.class);
        ConfigurableConfigSource confA = mock(ConfigurableConfigSource.class);
        ConfigurableConfigSource confB = mock(ConfigurableConfigSource.class);
        when(confA.getConfigSources(context)).thenReturn(Arrays.asList(leafA1, leafA2));
        when(confB.getConfigSources(context)).thenReturn(Arrays.asList(leafB1, leafB2));
        when(factory.getConfigSources(context)).thenReturn(Arrays.asList(confA, confB));
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertEquals(4, result.size(), "Four leaf sources should be flattened");
        assertEquals(Arrays.asList(leafA1, leafA2, leafB1, leafB2), result, "Children of the first Configurable source must appear before those of the second");
        verify(factory).getConfigSources(context);
        verify(confA).getConfigSources(context);
        verify(confB).getConfigSources(context);
        verifyNoMoreInteractions(factory, confA, confB);
    }

    /**
     * Configurable source returning a list that contains a null element.
     * The null should be added to the result list because instanceof null is false.
     */
    @Test
    void testGetConfigSources_ConfigurableReturnsListWithNull() {
        // GIVEN
        ConfigSource nonConfig = mock(ConfigSource.class);
        ConfigurableConfigSource nested = mock(ConfigurableConfigSource.class);
        when(nested.getConfigSources(context)).thenReturn(Arrays.asList(null, nonConfig));
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nested));
        // WHEN
        List<ConfigSource> result = underTest.getConfigSources(context);
        // THEN
        assertEquals(2, result.size(), "Result should contain two elements (null and the non‑configurable source)");
        assertNull(result.get(0), "First element should be null");
        assertSame(nonConfig, result.get(1), "Second element should be the non‑configurable source");
        verify(factory).getConfigSources(context);
        verify(nested).getConfigSources(context);
        verifyNoMoreInteractions(factory, nested);
    }

    /**
     * Cyclic Configurable reference – the method recurses indefinitely and eventually throws StackOverflowError.
     */
    @Test
    @Disabled("Demonstrates stack overflow; kept disabled to avoid test suite crash")
    void testGetConfigSources_CyclicReference_StackOverflow() {
        // GIVEN
        ConfigurableConfigSource a = mock(ConfigurableConfigSource.class);
        ConfigurableConfigSource b = mock(ConfigurableConfigSource.class);
        // a -> b, b -> a
        when(a.getConfigSources(context)).thenReturn(Collections.singletonList(b));
        when(b.getConfigSources(context)).thenReturn(Collections.singletonList(a));
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(a));
        // WHEN / THEN
        assertThrows(StackOverflowError.class, () -> underTest.getConfigSources(context), "A cyclic reference should lead to StackOverflowError");
    }

    /**
     * Null factory field – constructing ConfigurableConfigSource with a null factory and invoking the method
     * should result in NullPointerException.
     */
    @Test
    void testGetConfigSources_NullFactoryField() {
        // GIVEN
        ConfigurableConfigSource withNullFactory = new ConfigurableConfigSource(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> withNullFactory.getConfigSources(context), "Calling getConfigSources with a null factory should throw NPE");
    }

    /**
     * Factory throws an unchecked exception – it must propagate unchanged.
     */
    @Test
    void testGetConfigSources_FactoryThrowsUncheckedException() {
        // GIVEN
        when(factory.getConfigSources(context)).thenThrow(new IllegalArgumentException("boom"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> underTest.getConfigSources(context), "Exception from factory should propagate");
        assertEquals("boom", ex.getMessage());
        verify(factory).getConfigSources(context);
        verifyNoMoreInteractions(factory);
    }

    /**
     * Configurable source returns null list – outer method calls addAll(null) leading to NPE.
     */
    @Test
    void testGetConfigSources_ConfigurableReturnsNullList() {
        // GIVEN
        ConfigurableConfigSource nested = mock(ConfigurableConfigSource.class);
        when(nested.getConfigSources(context)).thenReturn(null);
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nested));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> underTest.getConfigSources(context), "addAll(null) should cause NullPointerException");
        verify(factory).getConfigSources(context);
        verify(nested).getConfigSources(context);
        verifyNoMoreInteractions(factory, nested);
    }

    /**
     * Configurable source throws unchecked exception – it should propagate.
     */
    @Test
    void testGetConfigSources_ConfigurableThrowsUncheckedException() {
        // GIVEN
        ConfigurableConfigSource nested = mock(ConfigurableConfigSource.class);
        when(nested.getConfigSources(context)).thenThrow(new IllegalStateException("inner failure"));
        when(factory.getConfigSources(context)).thenReturn(Collections.singletonList(nested));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> underTest.getConfigSources(context), "Exception from nested Configurable should propagate");
        assertEquals("inner failure", ex.getMessage());
        verify(factory).getConfigSources(context);
        verify(nested).getConfigSources(context);
        verifyNoMoreInteractions(factory, nested);
    }
}