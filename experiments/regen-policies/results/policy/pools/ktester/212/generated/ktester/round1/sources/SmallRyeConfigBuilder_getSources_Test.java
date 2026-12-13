package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new SmallRyeConfigBuilder();
    }

    private static Stream<Arguments> emptyVarArgsProvider() {
        // explicit empty array
        return Stream.of(Arguments.of((Object) new ConfigSource[0]));
    }

    @Test
    void getSources_ShouldReturnEmptyList_WhenBuilderIsNew() {
        List<ConfigSource> sources = builder.getSources();
        assertNotNull(sources, "The returned list must never be null");
        assertTrue(sources.isEmpty(), "A newly created builder should have no sources");
    }

    @Test
    void getSources_ShouldReflectSourcesAddedViaWithSourcesVarargs() {
        ConfigSource cs1 = mock(ConfigSource.class);
        ConfigSource cs2 = mock(ConfigSource.class);
        builder.withSources(cs1, cs2);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "Two sources should be present");
        assertEquals(cs1, sources.get(0), "First source should preserve order");
        assertEquals(cs2, sources.get(1), "Second source should preserve order");
    }

    @Test
    void getSources_ShouldReflectSourcesAddedViaWithSourcesCollection() {
        ConfigSource cs1 = mock(ConfigSource.class);
        ConfigSource cs2 = mock(ConfigSource.class);
        Collection<ConfigSource> collection = List.of(cs1, cs2);
        builder.withSources(collection);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "Two sources should be present");
        assertEquals(cs1, sources.get(0), "First source should preserve collection order");
        assertEquals(cs2, sources.get(1), "Second source should preserve collection order");
    }

    @Test
    void getSources_ShouldReflectSourcesAddedViaConfigSourceProvider() {
        ConfigSource cs1 = mock(ConfigSource.class);
        ConfigSource cs2 = mock(ConfigSource.class);
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        when(provider.getConfigSources(any())).thenReturn(List.of(cs1, cs2));

        builder.withSources(provider);
        List<ConfigSource> sources = builder.getSources();

        assertEquals(2, sources.size(), "Provider should contribute two sources");
        assertTrue(sources.containsAll(List.of(cs1, cs2)));
        verify(provider).getConfigSources(any());
    }

    @Test
    void getSources_ShouldReturnMutableListThatReflectsFurtherAdditions() {
        ConfigSource cs1 = mock(ConfigSource.class);
        builder.withSources(cs1);
        List<ConfigSource> firstSnapshot = builder.getSources();

        ConfigSource cs2 = mock(ConfigSource.class);
        builder.withSources(cs2);
        List<ConfigSource> secondSnapshot = builder.getSources();

        assertEquals(1, firstSnapshot.size());
        assertTrue(firstSnapshot.contains(cs1));

        assertEquals(2, secondSnapshot.size());
        assertTrue(secondSnapshot.containsAll(List.of(cs1, cs2)));
    }

    @Test
    void getSources_ShouldReturnSameInstance_OnSuccessiveCalls() {
        List<ConfigSource> first = builder.getSources();
        List<ConfigSource> second = builder.getSources();
        assertSame(first, second, "Successive calls must return the identical List instance");
    }

    @Test
    void getSources_ShouldExposeMutableList_ExternalAdditionsAreReflected() {
        ConfigSource cs1 = mock(ConfigSource.class);
        builder.withSources(cs1);

        List<ConfigSource> exposed = builder.getSources();
        ConfigSource cs2 = mock(ConfigSource.class);
        exposed.add(cs2);

        List<ConfigSource> later = builder.getSources();
        assertEquals(2, later.size(), "External addition must be reflected in subsequent calls");
        assertTrue(later.containsAll(List.of(cs1, cs2)));
    }

    @Test
    void getSources_ShouldExposeMutableList_ExternalClearIsReflected() {
        ConfigSource cs1 = mock(ConfigSource.class);
        builder.withSources(cs1);
        assertFalse(builder.getSources().isEmpty(), "Pre‑condition: list not empty");
        builder.getSources().clear();
        assertTrue(builder.getSources().isEmpty(), "Clearing the exposed list must empty the builder's internal state");
    }

    @ParameterizedTest(name = "{index}: empty var‑args should keep same list instance")
    @MethodSource("emptyVarArgsProvider")
    void getSources_EmptyVarArgs_ShouldNotMutateList(ConfigSource... sources) {
        List<ConfigSource> before = builder.getSources();
        builder.withSources(sources);
        List<ConfigSource> after = builder.getSources();
        assertSame(before, after, "Empty var‑args must not create a new list");
        assertTrue(after.isEmpty(), "List should remain empty");
    }

    @Test
    void getSources_NullVarArgs_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> builder.withSources((ConfigSource[]) null),
                "Passing null var‑args must result in NPE");
    }

    @Test
    void getSources_ProviderReturningEmptyList_ShouldLeaveBuilderEmpty() {
        ConfigSourceProvider emptyProvider = mock(ConfigSourceProvider.class);
        when(emptyProvider.getConfigSources(any())).thenReturn(Collections.emptyList());

        builder.withSources(emptyProvider);
        List<ConfigSource> sources = builder.getSources();
        assertTrue(sources.isEmpty(), "Builder must remain empty when provider returns no sources");
        verify(emptyProvider).getConfigSources(any());
    }

    @Test
    void getSources_MultipleVarArgs_PreserveOrder() {
        ConfigSource src1 = mock(ConfigSource.class);
        ConfigSource src2 = mock(ConfigSource.class);
        builder.withSources(src1, src2);
        List<ConfigSource> list = builder.getSources();
        assertEquals(2, list.size(), "Two sources expected");
        assertSame(src1, list.get(0), "First var‑arg must be first in list");
        assertSame(src2, list.get(1), "Second var‑arg must be second in list");
    }

    @Test
    void getSources_CollectionArgument_PreserveOrder() {
        ConfigSource c1 = mock(ConfigSource.class);
        ConfigSource c2 = mock(ConfigSource.class);
        List<ConfigSource> collection = new ArrayList<>(List.of(c1, c2));
        builder.withSources(collection);
        List<ConfigSource> list = builder.getSources();
        assertEquals(2, list.size(), "Two sources expected");
        assertSame(c1, list.get(0), "First collection element must be first in list");
        assertSame(c2, list.get(1), "Second collection element must be second in list");
    }

    @Test
    void getSources_ReferenceEqualityAfterMutations() {
        ConfigSource cs1 = mock(ConfigSource.class);
        builder.withSources(cs1);
        List<ConfigSource> first = builder.getSources();

        ConfigSource cs2 = mock(ConfigSource.class);
        first.add(cs2);

        List<ConfigSource> second = builder.getSources();
        assertSame(first, second, "Mutations should not change the list reference");
        assertEquals(2, second.size(), "List must reflect added element");
    }
}