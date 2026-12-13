package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurableConfigSource_getConfigSources_Test {

    @Mock
    ConfigSourceFactory // factory used by the subject under test
    topFactory;

    @Mock
    ConfigSourceContext // context passed to getConfigSources
    context;

    @Mock
    ConfigSource // a plain ConfigSource returned by the factory
    regularConfigSource;

    // instance under test
    ConfigurableConfigSource subject;

    @BeforeEach
    void setupBeforeEach() {
        // The subject is created for each test with the mocked topFactory.
        subject = new ConfigurableConfigSource(topFactory);
    }

    /**
     * Verifies that a nested {@link ConfigurableConfigSource} is recursively expanded
     * and its inner {@link ConfigSource}s are added to the resulting list.
     */
    @Test
    void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // ---- GIVEN ---------------------------------------------------------
        // Leaf ConfigSource that will be returned by the nested factory.
        ConfigSource leafConfigSource = mock(ConfigSource.class);
        // Factory for the nested ConfigurableConfigSource that returns the leaf.
        ConfigSourceFactory leafFactory = mock(ConfigSourceFactory.class);
        when(leafFactory.getConfigSources(any())).thenReturn(List.of(leafConfigSource));
        // Nested ConfigurableConfigSource (the one that will be returned by topFactory).
        ConfigurableConfigSource nestedConfigurable = new ConfigurableConfigSource(leafFactory);
        // The topFactory returns a mixture: a regular ConfigSource and the nested ConfigurableConfigSource.
        when(topFactory.getConfigSources(any())).thenReturn(List.of(regularConfigSource, nestedConfigurable));
        // ---- WHEN ----------------------------------------------------------
        List<ConfigSource> result = subject.getConfigSources(context);
        // ---- THEN ----------------------------------------------------------
        // The result should contain the regular ConfigSource and the leaf from the nested source.
        assertEquals(2, result.size(), "Result list size should be 2 (regular + leaf)");
        assertTrue(result.contains(regularConfigSource), "Result should contain the regular ConfigSource");
        assertTrue(result.contains(leafConfigSource), "Result should contain the leaf ConfigSource from nested ConfigurableConfigSource");
    }

    /**
     * Verifies that when the factory returns only regular {@link ConfigSource}s,
     * the method returns them unchanged.
     */
    @Test
    void testGetConfigSourcesReturnsOnlyRegularSources() {
        // ---- GIVEN ---------------------------------------------------------
        ConfigSource anotherRegular = mock(ConfigSource.class);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(regularConfigSource, anotherRegular));
        // ---- WHEN ----------------------------------------------------------
        List<ConfigSource> result = subject.getConfigSources(context);
        // ---- THEN ----------------------------------------------------------
        assertEquals(2, result.size(), "Result list size should match the number of regular sources");
        assertTrue(result.contains(regularConfigSource), "Result should contain the first regular ConfigSource");
        assertTrue(result.contains(anotherRegular), "Result should contain the second regular ConfigSource");
    }

    @Test
    void testEmptyFactoryResult() {
        when(topFactory.getConfigSources(any())).thenReturn(Collections.emptyList());
        List<ConfigSource> result = subject.getConfigSources(context);
        assertTrue(result.isEmpty(), "Result should be empty when factory returns an empty collection");
    }

    @Test
    void testSingleNonConfigurableSource() {
        when(topFactory.getConfigSources(any())).thenReturn(List.of(regularConfigSource));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertEquals(1, result.size(), "Result should contain exactly one element");
        assertSame(regularConfigSource, result.get(0), "The element should be the same instance returned by the factory");
    }

    @Test
    void testSingleConfigurableSourceOneLevel() {
        // leaf sources that the inner ConfigurableConfigSource will expose
        ConfigSource leaf1 = mock(ConfigSource.class);
        ConfigSource leaf2 = mock(ConfigSource.class);
        ConfigSourceFactory leafFactory = mock(ConfigSourceFactory.class);
        when(leafFactory.getConfigSources(any())).thenReturn(List.of(leaf1, leaf2));
        ConfigurableConfigSource inner = new ConfigurableConfigSource(leafFactory);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(inner));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertEquals(2, result.size(), "Result size should equal inner list size");
        assertEquals(List.of(leaf1, leaf2), result, "Result should contain the two leaf ConfigSources in order");
    }

    @Test
    void testMixedSourcesConfigurableAndNonConfigurable() {
        ConfigSource regular = regularConfigSource;
        ConfigSource leaf = mock(ConfigSource.class);
        ConfigSourceFactory leafFactory = mock(ConfigSourceFactory.class);
        when(leafFactory.getConfigSources(any())).thenReturn(List.of(leaf));
        ConfigurableConfigSource nested = new ConfigurableConfigSource(leafFactory);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(regular, nested));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertEquals(2, result.size(), "Result should contain regular source followed by leaf");
        assertEquals(regular, result.get(0), "First element should be the regular ConfigSource");
        assertEquals(leaf, result.get(1), "Second element should be the leaf from nested ConfigurableConfigSource");
    }

    @Test
    void testRecursiveNestingDeepHierarchy() {
        // Level 2 (deepest) leaf sources
        ConfigSource leaf1 = mock(ConfigSource.class);
        ConfigSource leaf2 = mock(ConfigSource.class);
        ConfigSource leaf3 = mock(ConfigSource.class);
        ConfigSourceFactory level2Factory = mock(ConfigSourceFactory.class);
        when(level2Factory.getConfigSources(any())).thenReturn(List.of(leaf1, leaf2, leaf3));
        ConfigurableConfigSource level2 = new ConfigurableConfigSource(level2Factory);
        // Level 1 returns Level 2
        ConfigSourceFactory level1Factory = mock(ConfigSourceFactory.class);
        when(level1Factory.getConfigSources(any())).thenReturn(List.of(level2));
        ConfigurableConfigSource level1 = new ConfigurableConfigSource(level1Factory);
        // Top factory returns Level 1
        when(topFactory.getConfigSources(any())).thenReturn(List.of(level1));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertEquals(3, result.size(), "Result should contain all three leaf ConfigSources");
        assertEquals(List.of(leaf1, leaf2, leaf3), result, "Order must be preserved from deepest level");
    }

    @Test
    void testNullConfigSourceContextThrowsNPE() {
        // Simulate factory throwing NPE when null context is supplied
        when(topFactory.getConfigSources(null)).thenThrow(NullPointerException.class);
        assertThrows(NullPointerException.class, () -> subject.getConfigSources(null), "Passing a null ConfigSourceContext should result in NullPointerException");
    }

    @Test
    void testFactoryReturnsNullCollectionThrowsNPE() {
        when(topFactory.getConfigSources(any())).thenReturn(null);
        assertThrows(NullPointerException.class, () -> subject.getConfigSources(context), "Factory returning null should cause NullPointerException when iterated");
    }

    @Test
    void testConfigurableSourceWithEmptyInnerList() {
        ConfigSourceFactory emptyFactory = mock(ConfigSourceFactory.class);
        when(emptyFactory.getConfigSources(any())).thenReturn(Collections.emptyList());
        ConfigurableConfigSource nested = new ConfigurableConfigSource(emptyFactory);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(nested));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertTrue(result.isEmpty(), "Result should be empty when nested ConfigurableConfigSource returns an empty list");
    }

    @Test
    void testMultipleConfigurableSourcesAtSameLevel() {
        // First nested source with two leaves
        ConfigSource leafA = mock(ConfigSource.class);
        ConfigSource leafB = mock(ConfigSource.class);
        ConfigSourceFactory factoryA = mock(ConfigSourceFactory.class);
        when(factoryA.getConfigSources(any())).thenReturn(List.of(leafA, leafB));
        ConfigurableConfigSource nestedA = new ConfigurableConfigSource(factoryA);
        // Second nested source with two leaves
        ConfigSource leafC = mock(ConfigSource.class);
        ConfigSource leafD = mock(ConfigSource.class);
        ConfigSourceFactory factoryB = mock(ConfigSourceFactory.class);
        when(factoryB.getConfigSources(any())).thenReturn(List.of(leafC, leafD));
        ConfigurableConfigSource nestedB = new ConfigurableConfigSource(factoryB);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(nestedA, nestedB));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertEquals(4, result.size(), "Result should contain all leaf ConfigSources from both nested ConfigurableConfigSource instances");
        assertEquals(List.of(leafA, leafB, leafC, leafD), result, "Order must follow the outer factory list order");
    }

    @Test
    void testMultipleNonConfigurableSourcesPreservingOrder() {
        ConfigSource src1 = mock(ConfigSource.class);
        ConfigSource src2 = mock(ConfigSource.class);
        ConfigSource src3 = mock(ConfigSource.class);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(src1, src2, src3));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertEquals(3, result.size(), "Result size should match number of regular sources");
        assertEquals(List.of(src1, src2, src3), result, "Order must be preserved exactly as returned by the factory");
    }

    @Test
    void testDuplicateConfigSourceObjectsAreNotDeduplicated() {
        ConfigSource duplicate = mock(ConfigSource.class);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(duplicate, duplicate));
        List<ConfigSource> result = subject.getConfigSources(context);
        assertEquals(2, result.size(), "Result should contain both duplicate entries");
        assertSame(duplicate, result.get(0), "First element should be the duplicate instance");
        assertSame(duplicate, result.get(1), "Second element should be the same duplicate instance");
    }

    @Test
    void testCircularConfigurableNestingThrowsStackOverflowError() {
        // Create a ConfigurableConfigSource that returns itself, creating a cycle.
        ConfigurableConfigSource selfReference = new ConfigurableConfigSource(topFactory);
        when(topFactory.getConfigSources(any())).thenReturn(List.of(selfReference));
        // The subject is the same instance to trigger the recursion.
        ConfigurableConfigSource cyclicSubject = selfReference;
        assertThrows(StackOverflowError.class, () -> cyclicSubject.getConfigSources(context), "Circular nesting should eventually cause a StackOverflowError");
    }

    @Test
    void testNullFactoryInOuterConfigurableConfigSourceThrowsNPE() {
        ConfigurableConfigSource nullFactorySubject = new ConfigurableConfigSource(null);
        assertThrows(NullPointerException.class, () -> nullFactorySubject.getConfigSources(context), "Constructing with a null factory should cause NullPointerException when getConfigSources is invoked");
    }
}