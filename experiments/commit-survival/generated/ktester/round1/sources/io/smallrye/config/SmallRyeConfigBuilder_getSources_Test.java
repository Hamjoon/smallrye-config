package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSources_Test {

    /**
     * Builder instance used in each test
     */
    private SmallRyeConfigBuilder builder;

    /**
     * A mock ConfigSource used to verify that sources can be added
     */
    private ConfigSource mockSource;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test method
        builder = new SmallRyeConfigBuilder();
        // Prepare a mock ConfigSource that can be added via the public API.
        // No stubbing is required – the tests only check object identity.
        mockSource = mock(ConfigSource.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern clear
        builder = null;
        mockSource = null;
    }

    /**
     * Provides arguments for {@link #getSources_AfterAddingSources_ShouldPreserveOrderAndDuplicates}.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>A descriptive name (used by JUnit for reporting)</li>
     *   <li>An array of {@link ConfigSource} objects to be passed to {@code withSources}</li>
     *   <li>The expected list content after the call</li>
     * </ul>
     */
    private static Stream<Arguments> sourcesProvider() {
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        // case 1 – two distinct sources, order must be preserved
        ConfigSource[] distinct = new ConfigSource[] { sourceA, sourceB };
        List<ConfigSource> expectedDistinct = List.of(sourceA, sourceB);
        // case 2 – same instance added three times, duplicates must be kept
        ConfigSource[] duplicates = new ConfigSource[] { sourceA, sourceA, sourceA };
        List<ConfigSource> expectedDuplicates = List.of(sourceA, sourceA, sourceA);
        return Stream.of(Arguments.of("distinctSources", distinct, expectedDistinct), Arguments.of("duplicateSources", duplicates, expectedDuplicates));
    }

    @Test
    void getSources_ShouldReturnEmptyList_ByDefault() {
        // when
        List<ConfigSource> sources = builder.getSources();
        // then
        assertNotNull(sources, "The returned list must never be null");
        assertTrue(sources.isEmpty(), "A new builder should start with no ConfigSources");
    }

    @Test
    void getSources_ShouldReflectSourcesAddedViaPublicApi() {
        // given
        builder.withSources(mockSource);
        // when
        List<ConfigSource> sources = builder.getSources();
        // then
        assertEquals(1, sources.size(), "The list should contain exactly one source after adding");
        assertSame(mockSource, sources.get(0), "The source returned must be the same instance that was added");
    }

    @Test
    void getSources_ReturnedListIsLiveReference() {
        // given
        List<ConfigSource> returned = builder.getSources();
        assertTrue(returned.isEmpty(), "Pre‑condition: list starts empty");
        // when – modify the list directly
        returned.add(mockSource);
        // then – the builder must see the same modification because the list is not a copy
        List<ConfigSource> fromBuilder = builder.getSources();
        assertEquals(1, fromBuilder.size(), "Modifying the returned list should affect the builder's internal list");
        assertSame(mockSource, fromBuilder.get(0), "The element inside the builder must be the one we added");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sourcesProvider")
    void getSources_AfterAddingSources_ShouldPreserveOrderAndDuplicates(String caseName, ConfigSource[] toAdd, List<ConfigSource> expected) {
        // given – add the supplied sources via the public API
        builder.withSources(toAdd);
        // when
        List<ConfigSource> actual = builder.getSources();
        // then – the list must contain exactly the expected elements in the same order
        assertEquals(expected.size(), actual.size(), "The size of the returned list does not match the expected size for case: " + caseName);
        assertIterableEquals(expected, actual, "The order or content of the returned list is incorrect for case: " + caseName);
    }

    @Test
    void getSources_ShouldReturnSameListInstance_OnSuccessiveCalls() {
        // given – obtain the list twice
        List<ConfigSource> firstCall = builder.getSources();
        List<ConfigSource> secondCall = builder.getSources();
        // then – both references must be identical (not just equal)
        assertSame(firstCall, secondCall, "Successive calls to getSources() must return the exact same List instance");
    }

    @Test
    void getSources_ExternalAdd_ShouldBeReflectedInBuilder() {
        // given – obtain the live list reference
        List<ConfigSource> liveList = builder.getSources();
        // when – add a source directly to the returned list
        liveList.add(mockSource);
        // then – the builder's internal list must contain the new element
        List<ConfigSource> fromBuilder = builder.getSources();
        assertEquals(1, fromBuilder.size(), "Adding via the returned list must increase the builder's size");
        assertSame(mockSource, fromBuilder.get(0), "The element added externally must be present inside the builder");
    }

    @Test
    void getSources_ExternalRemove_ShouldBeReflectedInBuilder() {
        // given – add a source via the public API and obtain the live list
        builder.withSources(mockSource);
        List<ConfigSource> liveList = builder.getSources();
        assertEquals(1, liveList.size(), "Pre‑condition: list must contain the source added via API");
        // when – remove the source using the list reference
        liveList.remove(0);
        // then – the builder must now be empty
        List<ConfigSource> afterRemoval = builder.getSources();
        assertTrue(afterRemoval.isEmpty(), "Removing an element via the returned list must also remove it from the builder's internal collection");
    }
}
