package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    // -----------------------------------------------------------------
    private static class DummyConfigSource implements ConfigSource {

        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance before each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    @Test
    void addDefaultSourcesShouldEnableFlagAndReturnBuilderItself() {
        // given – a newly created builder (default flag is false)
        assertFalse(builder.isAddDefaultSources(), "addDefaultSources flag should be false before invoking the method");
        // when – the method under test is invoked
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // then – the flag is set to true and the same instance is returned
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag should be true after invoking the method");
        assertSame(builder, returned, "addDefaultSources should return the same builder instance for fluent usage");
    }

    @Test
    void addDefaultSourcesIdempotentWhenCalledMultipleTimes() {
        // given – flag is initially false
        assertFalse(builder.isAddDefaultSources());
        // when – called twice
        SmallRyeConfigBuilder first = builder.addDefaultSources();
        SmallRyeConfigBuilder second = builder.addDefaultSources();
        // then – flag remains true and the same instance is returned each time
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag should stay true after multiple invocations");
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
    }

    /**
     * ------------------------------------------------------------
     *  Interaction with the explicit setter.
     * ------------------------------------------------------------
     */
    @Test
    void setterCanToggleFlagOffAfterAddDefaultSources() {
        // when – enable via method, then disable via setter
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "Flag must be true after addDefaultSources()");
        builder.setAddDefaultSources(false);
        // then – flag is back to false
        assertFalse(builder.isAddDefaultSources(), "Flag should be false after calling setAddDefaultSources(false)");
    }

    /**
     * ------------------------------------------------------------
     *  Ensure build() works after enabling default sources.
     * ------------------------------------------------------------
     */
    @Test
    void buildDoesNotThrowWhenDefaultSourcesEnabled() {
        // given – enable default sources
        builder.addDefaultSources();
        // when / then – building should not throw and produce a config instance
        assertDoesNotThrow(() -> {
            SmallRyeConfig config = builder.build();
            assertNotNull(config, "Built SmallRyeConfig should not be null");
        }, "Building the config after enabling default sources must not throw");
    }

    /**
     * ------------------------------------------------------------
     *  Explicit setter true before calling addDefaultSources().
     * ------------------------------------------------------------
     */
    @Test
    void addDefaultSourcesAfterExplicitSetterTrueKeepsFlagTrue() {
        // given – flag set via setter
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Precondition: flag must be true after setter");
        // when – call the fluent method
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // then – flag stays true and same instance is returned
        assertTrue(builder.isAddDefaultSources(), "Flag should remain true after calling addDefaultSources() when already true");
        assertSame(builder, returned, "Method should still return the original builder for fluent usage");
    }

    /**
     * ------------------------------------------------------------
     *  Enabling default sources must not affect other flags.
     * ------------------------------------------------------------
     */
    @Test
    void addDefaultSourcesDoesNotTouchUnrelatedFlags() {
        // precondition – unrelated flag is false
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag should start as false");
        // when – enable default sources
        builder.addDefaultSources();
        // then – unrelated flag stays false
        assertFalse(builder.isAddDefaultInterceptors(), "addDefaultSources must not modify addDefaultInterceptors flag");
    }

    /**
     * ------------------------------------------------------------
     *  Preserve previously configured default values and custom sources.
     * ------------------------------------------------------------
     */
    @Test
    void addDefaultSourcesPreservesPriorConfiguration() {
        // given – a default value and a custom ConfigSource
        builder.withDefaultValue("my.prop", "123");
        ConfigSource custom = new DummyConfigSource("custom-source");
        builder.withSources(custom);
        // sanity checks before calling addDefaultSources()
        assertEquals("123", builder.getDefaultValues().get("my.prop"), "Default value must be present before enabling default sources");
        assertTrue(builder.getSources().contains(custom), "Custom source must be present before enabling default sources");
        // when – enable default sources
        builder.addDefaultSources();
        // then – flag is true, builder unchanged, and prior config is still there
        assertTrue(builder.isAddDefaultSources(), "Flag must be true after addDefaultSources()");
        assertEquals("123", builder.getDefaultValues().get("my.prop"), "Default value should be preserved after addDefaultSources()");
        assertTrue(builder.getSources().contains(custom), "Custom source should be preserved after addDefaultSources()");
    }

    /**
     * ------------------------------------------------------------
     *  Fluent chaining after other builder methods.
     * ------------------------------------------------------------
     */
    @Test
    void fluentChainingWorksAfterOtherBuilderCalls() {
        // when – chain several calls before addDefaultSources()
        SmallRyeConfigBuilder returned = builder.withProfile("dev").withValidateUnknown(true).addDefaultSources();
        // then – flag is true and the same builder is returned, allowing further chaining
        assertTrue(builder.isAddDefaultSources(), "Flag must be true after chained addDefaultSources()");
        assertSame(builder, returned, "addDefaultSources should return the original builder for further chaining");
    }

    /**
     * ------------------------------------------------------------
     *  Idempotence after flag set via setter.
     * ------------------------------------------------------------
     */
    @Test
    void idempotenceAfterSetterTrue() {
        // given – flag set via explicit setter
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Precondition: flag must be true after setter");
        // when – call addDefaultSources() twice
        SmallRyeConfigBuilder first = builder.addDefaultSources();
        SmallRyeConfigBuilder second = builder.addDefaultSources();
        // then – flag stays true and each call returns the same builder instance
        assertTrue(builder.isAddDefaultSources(), "Flag should remain true after multiple addDefaultSources() calls");
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
    }
}
