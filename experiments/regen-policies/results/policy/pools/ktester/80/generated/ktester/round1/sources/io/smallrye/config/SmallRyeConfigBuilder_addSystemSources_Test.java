package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addSystemSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference (helps GC in larger test suites)
        builder = null;
    }

    @Test
    void addSystemSourcesShouldEnableFlag() {
        // given – the builder is freshly created, the flag must be false
        assertFalse(builder.isAddSystemSources(), "addSystemSources flag should be false before the method is invoked");
        // when – invoke the method under test
        builder.addSystemSources();
        // then – the flag must be true
        assertTrue(builder.isAddSystemSources(), "addSystemSources flag should be true after the method is invoked");
    }

    @Test
    void addSystemSourcesShouldReturnSameBuilderInstance() {
        // given
        SmallRyeConfigBuilder original = builder;
        // when
        SmallRyeConfigBuilder returned = builder.addSystemSources();
        // then – the returned instance must be the same as the original (fluent API)
        assertSame(original, returned, "addSystemSources should return the same builder instance for fluent chaining");
    }

    @Test
    void addSystemSourcesIsIdempotentWhenCalledMultipleTimes() {
        // given – first call already set the flag to true
        builder.addSystemSources();
        assertTrue(builder.isAddSystemSources(), "Pre‑condition: flag must be true after first call");
        // when – invoke again
        SmallRyeConfigBuilder secondCall = builder.addSystemSources();
        // then – flag stays true and the same instance is returned
        assertTrue(builder.isAddSystemSources(), "Flag must remain true after subsequent call");
        assertSame(builder, secondCall, "Subsequent call must return the same builder instance");
    }

    @Test
    void addSystemSourcesOverridesExplicitFalseViaSetter() {
        // given – flag explicitly set to false via setter
        builder.setAddSystemSources(false);
        assertFalse(builder.isAddSystemSources(), "Pre‑condition: flag must be false after setter");
        // when
        SmallRyeConfigBuilder returned = builder.addSystemSources();
        // then
        assertTrue(builder.isAddSystemSources(), "addSystemSources must flip flag to true");
        assertSame(builder, returned, "Method must return the same builder instance");
    }

    @Test
    void addSystemSourcesKeepsFlagTrueWhenAlreadyTrueViaSetter() {
        // given – flag explicitly set to true via setter
        builder.setAddSystemSources(true);
        assertTrue(builder.isAddSystemSources(), "Pre‑condition: flag must be true after setter");
        // when
        SmallRyeConfigBuilder returned = builder.addSystemSources();
        // then
        assertTrue(builder.isAddSystemSources(), "Flag must stay true after method call");
        assertSame(builder, returned, "Method must return the same builder instance");
    }

    @Test
    void addSystemSourcesDoesNotAffectOtherFlags() {
        // given – enable a variety of unrelated flags
        builder.setAddDefaultSources(true).setAddDefaultInterceptors(true).setAddDiscoveredSources(true).setAddDiscoveredConverters(true).setAddDiscoveredInterceptors(true).setAddDiscoveredSecretKeysHandlers(true).setAddDiscoveredValidator(true).setAddPropertiesSources(true);
        // sanity check that the unrelated flags are indeed true
        assertAll(() -> assertTrue(builder.isAddDefaultSources()), () -> assertTrue(builder.isAddDefaultInterceptors()), () -> assertTrue(builder.isAddDiscoveredSources()), () -> assertTrue(builder.isAddDiscoveredConverters()), () -> assertTrue(builder.isAddDiscoveredInterceptors()), () -> assertTrue(builder.isAddDiscoveredSecretKeysHandlers()), () -> assertTrue(builder.isAddDiscoveredValidator()), () -> assertTrue(builder.isAddPropertiesSources()));
        // when – enable system sources
        builder.addSystemSources();
        // then – only the system‑sources flag changes; all others retain their values
        assertAll(() -> assertTrue(builder.isAddSystemSources(), "System sources flag must be true"), () -> assertTrue(builder.isAddDefaultSources(), "Default sources flag must stay true"), () -> assertTrue(builder.isAddDefaultInterceptors(), "Default interceptors flag must stay true"), () -> assertTrue(builder.isAddDiscoveredSources(), "Discovered sources flag must stay true"), () -> assertTrue(builder.isAddDiscoveredConverters(), "Discovered converters flag must stay true"), () -> assertTrue(builder.isAddDiscoveredInterceptors(), "Discovered interceptors flag must stay true"), () -> assertTrue(builder.isAddDiscoveredSecretKeysHandlers(), "Discovered secret‑keys handlers flag must stay true"), () -> assertTrue(builder.isAddDiscoveredValidator(), "Discovered validator flag must stay true"), () -> assertTrue(builder.isAddPropertiesSources(), "Properties sources flag must stay true"));
    }

    @Test
    void addSystemSourcesMultipleSequentialFluentCalls() {
        // when – chain three calls
        SmallRyeConfigBuilder afterFirst = builder.addSystemSources();
        SmallRyeConfigBuilder afterSecond = afterFirst.addSystemSources();
        SmallRyeConfigBuilder afterThird = afterSecond.addSystemSources();
        // then – each call returns the same instance and the flag is true
        assertAll(() -> assertSame(builder, afterFirst, "First call must return the original builder"), () -> assertSame(builder, afterSecond, "Second call must return the original builder"), () -> assertSame(builder, afterThird, "Third call must return the original builder"), () -> assertTrue(builder.isAddSystemSources(), "Flag must be true after chained calls"));
    }
}