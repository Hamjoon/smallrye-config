package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps GC in larger test suites
        builder = null;
    }

    @Test
    void setAddDiscoveredConverters_true_returnsBuilderAndUpdatesFlag() {
        // given
        boolean expected = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(expected);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertTrue(builder.isAddDiscoveredConverters(), "isAddDiscoveredConverters() should reflect the value set via setAddDiscoveredConverters(true)");
    }

    @Test
    void setAddDiscoveredConverters_false_returnsBuilderAndUpdatesFlag() {
        // given
        // Initially the flag is false by default, but we explicitly set it to true first
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: flag should be true before resetting to false");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(false);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertFalse(builder.isAddDiscoveredConverters(), "isAddDiscoveredConverters() should reflect the value set via setAddDiscoveredConverters(false)");
    }

    @Test
    void chainTwoCalls_setTrueThenFalse_finalFlagIsFalse() {
        // first call: set to true
        SmallRyeConfigBuilder firstReturn = builder.setAddDiscoveredConverters(true);
        assertSame(builder, firstReturn, "First call should return the same builder instance");
        assertTrue(builder.isAddDiscoveredConverters(), "Flag should be true after the first call");
        // second call: set to false
        SmallRyeConfigBuilder secondReturn = builder.setAddDiscoveredConverters(false);
        assertSame(builder, secondReturn, "Second call should also return the same builder instance");
        assertFalse(builder.isAddDiscoveredConverters(), "Flag should reflect the last call (false)");
    }

    @Test
    void chainTwoCalls_setTrueThenTrue_finalFlagRemainsTrue() {
        // first call: set to true
        SmallRyeConfigBuilder firstReturn = builder.setAddDiscoveredConverters(true);
        assertSame(builder, firstReturn, "First call should return the same builder instance");
        assertTrue(builder.isAddDiscoveredConverters(), "Flag should be true after the first call");
        // second call: set to true again
        SmallRyeConfigBuilder secondReturn = builder.setAddDiscoveredConverters(true);
        assertSame(builder, secondReturn, "Second call should also return the same builder instance");
        assertTrue(builder.isAddDiscoveredConverters(), "Flag should remain true after the second identical call");
    }
}