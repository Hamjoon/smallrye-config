package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addPropertiesSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void addPropertiesSourcesShouldEnableFlagAndReturnBuilder() {
        // Given: a newly created builder (flag is false by default)
        assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources flag should be false before invocation");
        // When: addPropertiesSources() is called
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        // Then: the flag is true and the same builder instance is returned
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources flag should be true after invocation");
        assertSame(builder, returned, "addPropertiesSources should return the same builder instance for fluent API");
    }

    @Test
    void addPropertiesSourcesIsIdempotent() {
        // Given: flag already set to true
        builder.addPropertiesSources();
        assertTrue(builder.isAddPropertiesSources());
        // When: addPropertiesSources() is called again
        builder.addPropertiesSources();
        // Then: flag remains true and no side‑effects occur
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources flag should remain true after repeated calls");
    }

    @Test
    void addPropertiesSourcesDoesNotAffectOtherFlags() {
        // Given: default values for other flags
        assertFalse(builder.isAddDefaultSources());
        assertFalse(builder.isAddSystemSources());
        assertFalse(builder.isAddDiscoveredSources());
        // When: only addPropertiesSources() is invoked
        builder.addPropertiesSources();
        // Then: other flags stay unchanged
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources flag should stay false");
        assertFalse(builder.isAddSystemSources(), "addSystemSources flag should stay false");
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources flag should stay false");
    }

    @Test
    void addPropertiesSourcesAfterExplicitDisable() {
        // Given: the flag was explicitly disabled via the setter
        builder.setAddPropertiesSources(false);
        assertFalse(builder.isAddPropertiesSources());
        // When: addPropertiesSources() is called
        builder.addPropertiesSources();
        // Then: the flag becomes true
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources flag should become true after calling addPropertiesSources()");
    }

    @Test
    void addDefaultSourcesFlagRemainsTrueAfterAddPropertiesSources() {
        // Given: addDefaultSources flag is enabled via the public method
        // this should set isAddDefaultSources() to true
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag should be true before invoking addPropertiesSources()");
        // When: addPropertiesSources() is invoked
        builder.addPropertiesSources();
        // Then: addDefaultSources flag stays true
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag must remain true after calling addPropertiesSources()");
    }

    @Test
    void addSystemSourcesFlagRemainsTrueAfterAddPropertiesSources() {
        // Given: system sources flag is enabled via the setter
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "addSystemSources flag should be true before invoking addPropertiesSources()");
        // When: addPropertiesSources() is invoked
        builder.addPropertiesSources();
        // Then: system sources flag stays true
        assertTrue(builder.isAddSystemSources(), "addSystemSources flag must remain true after calling addPropertiesSources()");
    }

    @Test
    void addDiscoveredSourcesFlagRemainsTrueAfterAddPropertiesSources() {
        // Given: discovered sources flag is enabled via the public method
        // sets isAddDiscoveredSources() to true
        builder.addDiscoveredSources();
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources flag should be true before invoking addPropertiesSources()");
        // When: addPropertiesSources() is invoked
        builder.addPropertiesSources();
        // Then: discovered sources flag stays true
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources flag must remain true after calling addPropertiesSources()");
    }
}
