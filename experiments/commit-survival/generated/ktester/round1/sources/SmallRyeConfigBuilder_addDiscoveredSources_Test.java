package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;

class SmallRyeConfigBuilder_addDiscoveredSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        builder = null;
    }

    @Test
    void addDiscoveredSources_shouldSetFlagToTrue() {
        // given: a newly created builder (flag defaults to false)
        assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources flag should be false before invocation");
        // when: the method is invoked
        builder.addDiscoveredSources();
        // then: the flag must be true
        assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources flag should be true after invocation");
    }

    @Test
    void addDiscoveredSources_shouldReturnSameBuilderInstance() {
        // given: a builder instance
        SmallRyeConfigBuilder same = builder;
        // when: we invoke the method
        SmallRyeConfigBuilder result = builder.addDiscoveredSources();
        // then: the returned instance must be the same (fluent API)
        assertSame(same, result, "addDiscoveredSources should return the same builder instance for chaining");
    }

    @Test
    void addDiscoveredSources_calledMultipleTimes_keepsFlagTrue() {
        // given: flag is false initially
        assertFalse(builder.isAddDiscoveredSources());
        // when: method is called twice
        builder.addDiscoveredSources();
        builder.addDiscoveredSources();
        // then: flag remains true and no side‑effects occur
        assertTrue(builder.isAddDiscoveredSources(), "Flag should stay true after multiple invocations");
    }

    @Test
    void addDiscoveredSources_afterExplicitFalseFlag_resetsToTrue() {
        // given: flag explicitly set to false via the setter
        builder.setAddDiscoveredSources(false);
        assertFalse(builder.isAddDiscoveredSources(), "Pre‑condition: flag must be false after setter");
        // when: addDiscoveredSources() is called
        SmallRyeConfigBuilder result = builder.addDiscoveredSources();
        // then: flag becomes true and the same instance is returned
        assertTrue(builder.isAddDiscoveredSources(), "Flag should be true after invoking addDiscoveredSources()");
        assertSame(builder, result, "Method must return the original builder instance");
    }

    @Test
    void addDiscoveredSources_whenAlreadyTrue_isIdempotent() {
        // given: flag already true via setter
        builder.setAddDiscoveredSources(true);
        assertTrue(builder.isAddDiscoveredSources(), "Pre‑condition: flag must be true after setter");
        // when: addDiscoveredSources() is invoked
        SmallRyeConfigBuilder result = builder.addDiscoveredSources();
        // then: flag stays true and the same instance is returned
        assertTrue(builder.isAddDiscoveredSources(), "Flag should remain true after invoking addDiscoveredSources() again");
        assertSame(builder, result, "Method must return the original builder instance");
    }

    @Test
    void addDiscoveredSources_doesNotAffectOtherFeatureFlags() {
        // given: all other flags are at their default (false)
        assertFalse(builder.isAddDefaultSources(), "Default sources flag should start false");
        assertFalse(builder.isAddDiscoveredConverters(), "Discovered converters flag should start false");
        assertFalse(builder.isAddDiscoveredInterceptors(), "Discovered interceptors flag should start false");
        assertFalse(builder.isAddDiscoveredValidator(), "Discovered validator flag should start false");
        // when: only addDiscoveredSources() is called
        builder.addDiscoveredSources();
        // then: only its own flag is true, others unchanged
        assertTrue(builder.isAddDiscoveredSources(), "Discovered sources flag must be true");
        assertFalse(builder.isAddDefaultSources(), "Default sources flag must stay false");
        assertFalse(builder.isAddDiscoveredConverters(), "Discovered converters flag must stay false");
        assertFalse(builder.isAddDiscoveredInterceptors(), "Discovered interceptors flag must stay false");
        assertFalse(builder.isAddDiscoveredValidator(), "Discovered validator flag must stay false");
    }

    @Test
    void addDiscoveredSources_combinedWithAddDefaultSources_preservesBothFlags() {
        // given: default sources flag set first
        builder.addDefaultSources();
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: default sources flag must be true");
        // when: discovered sources is added afterwards (fluent chaining)
        SmallRyeConfigBuilder result = builder.addDiscoveredSources();
        // then: both flags are true and the same builder instance is returned
        assertTrue(builder.isAddDiscoveredSources(), "Discovered sources flag must be true");
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must remain true");
        assertSame(builder, result, "Fluent chaining must return the original builder");
    }

    @Test
    void addDiscoveredSources_fluentChainWithAddDefaultSources_returnsSameInstance() {
        // when: chaining the two calls
        SmallRyeConfigBuilder result = builder.addDiscoveredSources().addDefaultSources();
        // then: the same instance is returned and both flags are true
        assertSame(builder, result, "Chained calls must return the original builder");
        assertTrue(builder.isAddDiscoveredSources(), "Discovered sources flag must be true after chaining");
        assertTrue(builder.isAddDefaultSources(), "Default sources flag must be true after chaining");
    }

    @Test
    void addDiscoveredSources_doesNotModifySourceProvidersList() {
        // given: capture the initial size of source providers (should be 0 for a fresh builder)
        List<ConfigSourceProvider> before = builder.getSourceProviders();
        int sizeBefore = before.size();
        // when: addDiscoveredSources() is invoked
        builder.addDiscoveredSources();
        // then: the list reference and its size stay unchanged
        List<ConfigSourceProvider> after = builder.getSourceProviders();
        assertSame(before, after, "The source providers list reference must not change");
        assertEquals(sizeBefore, after.size(), "The size of source providers list must remain unchanged after addDiscoveredSources()");
    }
}