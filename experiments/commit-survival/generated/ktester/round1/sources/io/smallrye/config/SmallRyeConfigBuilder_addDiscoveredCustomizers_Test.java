package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredCustomizers_Test {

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
    void addDiscoveredCustomizers_shouldEnableFlagAndReturnSameBuilder() {
        // Given: a newly created builder (default flag is false)
        assertFalse(builder.isAddDiscoveredCustomizers(), "Pre‑condition: addDiscoveredCustomizers flag should be false before invocation");
        // When: the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        // Then: the builder instance is returned (fluent API)
        assertSame(builder, returned, "Method should return the same builder instance");
        // And: the flag is now true
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should be true after invoking addDiscoveredCustomizers()");
    }

    @Test
    void addDiscoveredCustomizers_isIdempotent() {
        // Given: the flag already set to true
        builder.addDiscoveredCustomizers();
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should be true after first invocation");
        // When: the method is called again
        SmallRyeConfigBuilder secondReturned = builder.addDiscoveredCustomizers();
        // Then: the flag remains true and the same instance is returned
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should remain true after subsequent invocations");
        assertSame(builder, secondReturned, "Subsequent calls should continue to return the original builder");
    }

    @Test
    void defaultState_flagIsFalse() {
        // Verify that a newly created builder has the flag set to false.
        assertFalse(builder.isAddDiscoveredCustomizers(), "Pre‑condition: addDiscoveredCustomizers flag should be false before any method call");
    }

    @Test
    void methodChaining_withDefaultValues_andAddDiscoveredCustomizers_maintainsState() {
        // Chain: withDefaultValue -> addDiscoveredCustomizers -> withDefaultValue
        builder.withDefaultValue("key1", "value1").addDiscoveredCustomizers().withDefaultValue("key2", "value2");
        // Verify the flag is true after the chain
        assertTrue(builder.isAddDiscoveredCustomizers(), "Flag should be true after chaining addDiscoveredCustomizers()");
        // Verify that both default values are present and unchanged
        Map<String, String> defaults = builder.getDefaultValues();
        assertEquals(2, defaults.size(), "Two default values should be stored");
        assertEquals("value1", defaults.get("key1"), "First default value must be preserved");
        assertEquals("value2", defaults.get("key2"), "Second default value must be added");
    }
}
