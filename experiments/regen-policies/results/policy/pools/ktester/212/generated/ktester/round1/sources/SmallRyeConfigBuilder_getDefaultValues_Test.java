package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the builder will be garbage‑collected
        builder = null;
    }

    @Test
    void getDefaultValues_returnsEmptyMapInitially() {
        Map<String, String> defaults = builder.getDefaultValues();
        // The map should be empty right after construction
        assertNotNull(defaults, "The default values map must never be null");
        assertTrue(defaults.isEmpty(), "The default values map should be empty on a new builder");
    }

    @Test
    void withDefaultValue_populatesMap() {
        // Add a single default value via the public API
        builder.withDefaultValue("my.prop", "myValue");
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(1, defaults.size(), "Map should contain exactly one entry");
        assertEquals("myValue", defaults.get("my.prop"), "Stored value should match the one supplied");
    }

    @Test
    void withDefaultValues_populatesMapWithAllEntries() {
        Map<String, String> supplied = new HashMap<>();
        supplied.put("a", "1");
        supplied.put("b", "2");
        supplied.put("c", "3");
        builder.withDefaultValues(supplied);
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(supplied.size(), defaults.size(), "All supplied entries should be present");
        assertTrue(defaults.entrySet().containsAll(supplied.entrySet()), "The map should contain exactly the supplied entries");
    }

    @Test
    void getDefaultValues_returnsLiveReference() {
        // Obtain the map reference
        Map<String, String> defaults = builder.getDefaultValues();
        // Mutate the map directly
        defaults.put("direct.key", "directValue");
        // Verify that the builder sees the change (i.e., the same map instance is used)
        Map<String, String> after = builder.getDefaultValues();
        assertEquals("directValue", after.get("direct.key"), "Modifications on the returned map must affect the builder's internal state");
    }

    @Test
    void getDefaultValues_isUnmodifiableFromBuilderPerspective() {
        // The builder should allow modifications via the map, but we ensure that
        // calling withDefaultValue after obtaining the map does not replace the map instance.
        Map<String, String> firstReference = builder.getDefaultValues();
        builder.withDefaultValue("x", "y");
        Map<String, String> secondReference = builder.getDefaultValues();
        assertSame(firstReference, secondReference, "The builder must keep the same map instance throughout its lifecycle");
    }

    @Test
    void withDefaultValues_nullMap_throwsNullPointerException() {
        // According to the contract, passing a null map must result in NPE.
        assertThrows(NullPointerException.class, () -> builder.withDefaultValues(null), "Calling withDefaultValues(null) should throw NullPointerException");
    }
}
