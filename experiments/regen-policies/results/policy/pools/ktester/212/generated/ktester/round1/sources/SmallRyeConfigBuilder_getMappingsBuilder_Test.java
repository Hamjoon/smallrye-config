package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getMappingsBuilder_Test {

    /**
     * The builder under test.
     */
    private SmallRyeConfigBuilder builder;

    /**
     * Cached value from the first call to {@code getMappingsBuilder()}.
     */
    private SmallRyeConfigBuilder.MappingBuilder firstMappingBuilder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation.
        builder = new SmallRyeConfigBuilder();
        // Reset the cached value.
        firstMappingBuilder = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helpful for memory‑intensive test suites.
        builder = null;
        firstMappingBuilder = null;
    }

    @Test
    @DisplayName("getMappingsBuilder() returns a non‑null MappingBuilder")
    void testGetMappingsBuilderIsNotNull() {
        // when
        SmallRyeConfigBuilder.MappingBuilder mappingBuilder = builder.getMappingsBuilder();
        // then
        assertNotNull(mappingBuilder, "The MappingBuilder returned by getMappingsBuilder() must not be null");
        assertTrue(mappingBuilder instanceof SmallRyeConfigBuilder.MappingBuilder, "Returned object should be an instance of SmallRyeConfigBuilder.MappingBuilder");
    }

    @Test
    @DisplayName("getMappingsBuilder() returns the same instance on repeated calls")
    void testGetMappingsBuilderIsSingletonPerBuilder() {
        // first call
        SmallRyeConfigBuilder.MappingBuilder first = builder.getMappingsBuilder();
        // second call
        SmallRyeConfigBuilder.MappingBuilder second = builder.getMappingsBuilder();
        // cache for potential further assertions
        firstMappingBuilder = first;
        // then
        assertSame(first, second, "Multiple calls to getMappingsBuilder() must return the same instance");
    }

    @Test
    @DisplayName("Different SmallRyeConfigBuilder instances have distinct MappingBuilder objects")
    void testDistinctBuildersHaveDistinctMappingBuilders() {
        // given a second builder
        SmallRyeConfigBuilder anotherBuilder = new SmallRyeConfigBuilder();
        // when
        SmallRyeConfigBuilder.MappingBuilder builderMapping = builder.getMappingsBuilder();
        SmallRyeConfigBuilder.MappingBuilder anotherMapping = anotherBuilder.getMappingsBuilder();
        // then
        assertNotSame(builderMapping, anotherMapping, "Each SmallRyeConfigBuilder should own its own MappingBuilder instance");
    }
}
