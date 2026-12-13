package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    @Test
    void setAddDiscoveredSources_shouldEnableDiscoveryAndReturnSelf() {
        // given
        boolean expected = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(expected);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.isAddDiscoveredSources(), "Builder should report discovered sources as enabled");
    }

    @Test
    void setAddDiscoveredSources_shouldDisableDiscoveryAndReturnSelf() {
        // given
        // First enable to ensure state change is observable
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: discovery should be enabled");
        boolean expected = false;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(expected);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(builder.isAddDiscoveredSources(), "Builder should report discovered sources as disabled");
    }

    @Test
    void setAddDiscoveredSources_toggleFromTrueToFalse() {
        // given: start with the flag set to true
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: discovery should be enabled before toggling");
        // when: set the flag to false
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(false);
        // then
        assertSame(builder, returned, "Method should still return the original builder after toggling");
        assertFalse(builder.isAddDiscoveredSources(), "Builder should report discovered sources as disabled after toggle");
    }

    @Test
    void setAddDiscoveredSources_idempotentWhenSettingTrueMultipleTimes() {
        // given: call the method once with true
        SmallRyeConfigBuilder firstCall = builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Flag should be true after the first call");
        // when: call the method again with true
        SmallRyeConfigBuilder secondCall = builder.setAddDiscoveredSources(true);
        // then
        assertSame(builder, firstCall, "First call must return the original builder");
        assertSame(builder, secondCall, "Second call must also return the original builder");
        assertTrue(builder.isAddDiscoveredSources(), "Flag must remain true after repeated true assignments (idempotent)");
    }

    @Test
    void setAddDiscoveredSources_idempotentWhenSettingFalseMultipleTimes() {
        // given: ensure the flag is false initially (default)
        assertFalse(builder.isAddDiscoveredSources(), "Default state of the flag should be false");
        // when: call the method twice with false
        SmallRyeConfigBuilder firstCall = builder.setAddDiscoveredSources(false);
        SmallRyeConfigBuilder secondCall = builder.setAddDiscoveredSources(false);
        // then
        assertSame(builder, firstCall, "First call must return the original builder");
        assertSame(builder, secondCall, "Second call must also return the original builder");
        assertFalse(builder.isAddDiscoveredSources(), "Flag must remain false after repeated false assignments (idempotent)");
    }
}