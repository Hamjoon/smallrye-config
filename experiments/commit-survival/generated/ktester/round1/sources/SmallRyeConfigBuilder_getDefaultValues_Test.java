package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;

class SmallRyeConfigBuilder_getDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        builder = null;
    }

    @Test
    void getDefaultValues_shouldReturnEmptyMapWhenNoDefaultsAdded() {
        Map<String, String> defaults = builder.getDefaultValues();
        assertNotNull(defaults, "The map returned by getDefaultValues() must not be null");
        assertTrue(defaults.isEmpty(), "The map should be empty when no defaults have been added");
    }

    @Test
    void getDefaultValues_shouldContainEntryAddedViaWithDefaultValue() {
        builder.withDefaultValue("my.key", "myValue");
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(1, defaults.size(), "Exactly one entry should be present");
        assertEquals("myValue", defaults.get("my.key"), "The stored value must match the one supplied");
    }

    @Test
    void getDefaultValues_shouldContainAllEntriesAddedViaWithDefaultValues() {
        Map<String, String> supplied = new HashMap<>();
        supplied.put("first", "1");
        supplied.put("second", "2");
        builder.withDefaultValues(supplied);
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(supplied.size(), defaults.size(), "All supplied entries should be present");
        assertEquals(supplied, defaults, "The map returned should be equal to the supplied map");
    }

    @Test
    void getDefaultValues_shouldReturnLiveMapThatCanBeModifiedDirectly() {
        // Obtain the internal map.
        Map<String, String> defaults = builder.getDefaultValues();
        // Directly modify it.
        defaults.put("direct.key", "directValue");
        // The builder should now reflect the change.
        Map<String, String> afterModification = builder.getDefaultValues();
        assertEquals(1, afterModification.size(), "Modification of the returned map must be reflected");
        assertEquals("directValue", afterModification.get("direct.key"));
    }

    @Test
    void getDefaultValues_shouldAcceptNullValue() {
        // The builder should allow a null value (HashMap permits it).
        builder.withDefaultValue("nullKey", null);
        Map<String, String> defaults = builder.getDefaultValues();
        assertTrue(defaults.containsKey("nullKey"), "The map must contain the supplied key");
        assertNull(defaults.get("nullKey"), "The value associated with the key must be null");
    }

    @Test
    void getDefaultValues_shouldThrowWhenNullKeyIsProvided() {
        // HashMap does not allow null keys, so the builder should propagate NPE.
        assertThrows(NullPointerException.class, () -> builder.withDefaultValue(null, "someValue"), "Providing a null key must result in NullPointerException");
    }
}
