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
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    @Test
    void setAddDiscoveredSources_true_shouldEnableFlagAndReturnSameBuilder() {
        // given
        boolean flag = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(flag);
        // then
        assertSame(builder, returned, "setAddDiscoveredSources should return the same builder instance");
        assertTrue(builder.isAddDiscoveredSources(), "isAddDiscoveredSources() should return true after setting flag to true");
    }

    @Test
    void setAddDiscoveredSources_false_shouldDisableFlagAndReturnSameBuilder() {
        // given
        // first enable the flag to ensure we can later disable it
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: flag should be true");
        boolean flag = false;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(flag);
        // then
        assertSame(builder, returned, "setAddDiscoveredSources should return the same builder instance");
        assertFalse(builder.isAddDiscoveredSources(), "isAddDiscoveredSources() should return false after setting flag to false");
    }

    @Test
    void setAddDiscoveredSources_true_thenChainAnotherSetter_flagRemainsTrue() {
        // given
        // first call the method we are testing
        SmallRyeConfigBuilder intermediate = builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: addDiscoveredSources flag should be true after first call");
        // when
        // chain another unrelated setter (e.g., setAddDefaultSources)
        SmallRyeConfigBuilder returned = intermediate.setAddDefaultSources(false);
        // then
        // the same builder instance should be returned throughout the chain
        assertSame(builder, returned, "Chained call should still return the original builder instance");
        // the flag set by the first call must stay unchanged
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources flag must remain true after chaining another setter");
        // additionally verify that the second setter actually changed its own flag
        assertFalse(builder.isAddDefaultSources(), "setAddDefaultSources(false) should have updated the default‑sources flag");
    }
}
