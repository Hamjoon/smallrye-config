package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDefaultSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (not strictly required)
        builder = null;
    }

    @Test
    void addDefaultSourcesShouldEnableFlagAndReturnSameBuilder() {
        // given: a newly created builder (default flag is false)
        assertFalse(builder.isAddDefaultSources(), "Initially, addDefaultSources flag should be false");
        // when: addDefaultSources() is invoked
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // then: the flag is set to true
        assertTrue(builder.isAddDefaultSources(), "After invoking addDefaultSources(), flag should be true");
        // and: the method returns the same builder instance (fluent API)
        assertSame(builder, returned, "addDefaultSources() should return the same SmallRyeConfigBuilder instance");
    }

    @Test
    void addDefaultSourcesIdempotentWhenCalledMultipleTimes() {
        // given: flag is initially false
        assertFalse(builder.isAddDefaultSources());
        // when: called twice
        builder.addDefaultSources();
        builder.addDefaultSources();
        // then: flag remains true and no side‑effects occur
        assertTrue(builder.isAddDefaultSources(), "Flag should stay true after multiple invocations");
    }

    @Test
    void addDefaultSourcesOverridesExplicitFalse() {
        // given: the flag has been explicitly set to false
        builder.setAddDefaultSources(false);
        assertFalse(builder.isAddDefaultSources(), "Pre‑condition: flag must be false after setter");
        // when: addDefaultSources() is called
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // then: the flag is forced to true and the same instance is returned
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources() should set the flag to true even after it was set to false");
        assertSame(builder, returned, "Returned builder must be the original instance");
    }

    @Test
    void addDefaultSourcesWhenAlreadyTrueViaSetter() {
        // given: flag set to true via the explicit setter
        builder.setAddDefaultSources(true);
        assertTrue(builder.isAddDefaultSources(), "Pre‑condition: flag must be true after setter");
        // when: addDefaultSources() is invoked again
        SmallRyeConfigBuilder returned = builder.addDefaultSources();
        // then: flag stays true and the same instance is returned
        assertTrue(builder.isAddDefaultSources(), "Calling addDefaultSources() when flag is already true must keep it true");
        assertSame(builder, returned, "Returned builder must be the original instance");
    }

    @Test
    void addDefaultSourcesDoesNotAffectOtherBooleanFlags() {
        // given: set a handful of other flags to true
        builder.setAddSystemSources(true);
        builder.setAddDefaultInterceptors(true);
        builder.setAddDiscoveredSources(true);
        builder.setAddDiscoveredConverters(true);
        builder.setAddDiscoveredInterceptors(true);
        builder.setAddDiscoveredSecretKeysHandlers(true);
        builder.setAddDiscoveredValidator(true);
        builder.setAddPropertiesSources(true);
        // sanity check that they are indeed true before the call
        assertAll(() -> assertTrue(builder.isAddSystemSources()), () -> assertTrue(builder.isAddDefaultInterceptors()), () -> assertTrue(builder.isAddDiscoveredSources()), () -> assertTrue(builder.isAddDiscoveredConverters()), () -> assertTrue(builder.isAddDiscoveredInterceptors()), () -> assertTrue(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertTrue(builder.isAddDiscoveredValidator()), () -> assertTrue(builder.isAddPropertiesSources()));
        // when: addDefaultSources() is called
        builder.addDefaultSources();
        // then: only the addDefaultSources flag changes, all others stay true
        assertAll(() -> assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag must be true"), () -> assertTrue(builder.isAddSystemSources(), "addSystemSources flag must remain true"), () -> assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors flag must remain true"), () -> assertTrue(builder.isAddDiscoveredSources(), "addDiscoveredSources flag must remain true"), () -> assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag must remain true"), () -> assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag must remain true"), () -> assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers flag must remain true"), () -> assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag must remain true"), () -> assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources flag must remain true"));
    }

    @Test
    void addDefaultSourcesPreservesCustomClassLoader() {
        // given: a custom class loader (empty URLClassLoader)
        ClassLoader customLoader = new URLClassLoader(new URL[0], getClass().getClassLoader());
        builder.forClassLoader(customLoader);
        assertSame(customLoader, builder.getClassLoader(), "Pre‑condition: builder must hold the custom class loader");
        // when: addDefaultSources() is invoked
        builder.addDefaultSources();
        // then: the class loader is unchanged
        assertSame(customLoader, builder.getClassLoader(), "addDefaultSources() must not modify the builder's class loader");
    }

    @Test
    void addDefaultSourcesRetainsPreviouslyAddedDefaultValues() {
        // given: a default property is added before calling addDefaultSources()
        builder.withDefaultValue("my.prop", "value");
        Map<String, String> before = builder.getDefaultValues();
        assertTrue(before.containsKey("my.prop"), "Pre‑condition: default values map must contain the entry before the call");
        // when: addDefaultSources() is called
        builder.addDefaultSources();
        // then: the map still contains the entry
        Map<String, String> after = builder.getDefaultValues();
        assertEquals("value", after.get("my.prop"), "Default values must be preserved after addDefaultSources()");
        assertSame(before, after, "The underlying map instance should not be replaced");
    }

    @Test
    void addDefaultSourcesReturnsNonNullSameInstanceAndThrowsNoException() {
        // when: method is invoked
        SmallRyeConfigBuilder result = null;
        try {
            result = builder.addDefaultSources();
        } catch (Exception e) {
            fail("addDefaultSources() should not throw any exception", e);
        }
        // then: result is non‑null and the same instance
        assertNotNull(result, "Returned builder must not be null");
        assertSame(builder, result, "Returned builder must be the same instance as the original");
    }
}
