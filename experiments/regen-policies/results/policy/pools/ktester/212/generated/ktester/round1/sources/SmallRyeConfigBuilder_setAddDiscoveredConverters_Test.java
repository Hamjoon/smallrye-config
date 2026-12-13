package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    @Test
    void setAddDiscoveredConverters_shouldEnableFlagAndReturnSelf() {
        // given – the builder is freshly created, the flag defaults to false
        assertFalse(builder.isAddDiscoveredConverters(), "Pre‑condition: addDiscoveredConverters should be false by default");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(true);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.isAddDiscoveredConverters(), "Flag should be true after calling setAddDiscoveredConverters(true)");
    }

    @Test
    void setAddDiscoveredConverters_shouldDisableFlagAndReturnSelf() {
        // given – first enable the flag to ensure the method can also turn it off
        builder.setAddDiscoveredConverters(true);
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: addDiscoveredConverters should be true after enabling");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(false);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(builder.isAddDiscoveredConverters(), "Flag should be false after calling setAddDiscoveredConverters(false)");
    }

    /**
     * Verify that calling {@code setAddDiscoveredConverters(false)} on a newly created builder
     * leaves the flag at its default value (false) and returns the same builder instance.
     */
    @Test
    void setAddDiscoveredConverters_falseOnNewBuilder_returnsSameInstanceAndKeepsFlagFalse() {
        // given – the builder is freshly created, the flag defaults to false
        assertFalse(builder.isAddDiscoveredConverters(), "Pre‑condition: addDiscoveredConverters should be false by default");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(false);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertFalse(builder.isAddDiscoveredConverters(), "Flag should remain false after calling setAddDiscoveredConverters(false)");
    }

    /**
     * Verify that calling {@code setAddDiscoveredConverters(true)} updates the internal flag
     * to true and returns the same builder instance.
     */
    @Test
    void setAddDiscoveredConverters_trueEnablesFlagAndReturnsSameInstance() {
        // given – the flag is initially false
        assertFalse(builder.isAddDiscoveredConverters(), "Pre‑condition: addDiscoveredConverters should be false before enabling");
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredConverters(true);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(builder.isAddDiscoveredConverters(), "Flag should be true after calling setAddDiscoveredConverters(true)");
    }

    /**
     * After setting the flag to true, calling {@code setAddDiscoveredConverters(false)} should
     * overwrite the previous value, leaving the flag false. Each call must still return the
     * original builder instance.
     */
    @Test
    void setAddDiscoveredConverters_overwritePreviousValue_returnsSameInstanceAndUpdatesFlag() {
        // first enable the flag
        SmallRyeConfigBuilder firstReturn = builder.setAddDiscoveredConverters(true);
        assertSame(builder, firstReturn, "First call must return the original builder");
        assertTrue(builder.isAddDiscoveredConverters(), "Flag should be true after the first call");
        // now disable it
        SmallRyeConfigBuilder secondReturn = builder.setAddDiscoveredConverters(false);
        assertSame(builder, secondReturn, "Second call must also return the original builder");
        assertFalse(builder.isAddDiscoveredConverters(), "Flag should be false after the second call overwriting the previous value");
    }

    /**
     * Chain {@code setAddDiscoveredConverters(true)} with another setter
     * {@code setAddDefaultSources(false)} to ensure the fluent API works correctly:
     * each method returns the same builder instance and each flag is set independently.
     */
    @Test
    void setAddDiscoveredConverters_andSetAddDefaultSources_fluentChaining_independentFlags() {
        // when – chain the two setters
        SmallRyeConfigBuilder afterFirst = builder.setAddDiscoveredConverters(true);
        SmallRyeConfigBuilder afterSecond = afterFirst.setAddDefaultSources(false);
        // then – both returned instances must be the original builder
        assertSame(builder, afterFirst, "First setter must return the original builder");
        assertSame(builder, afterSecond, "Second setter must also return the original builder");
        // and each flag must reflect the value passed to its respective setter
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag should be true after chaining");
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources flag should be false after chaining");
    }
}