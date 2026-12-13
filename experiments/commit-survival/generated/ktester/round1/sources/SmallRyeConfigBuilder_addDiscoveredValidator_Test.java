package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse
        builder = null;
    }

    @Test
    void addDiscoveredValidator_shouldEnableFlagAndReturnSameBuilder() {
        // given – the builder is freshly created, the flag must be false
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag should be false before invoking the method");
        // when – invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();
        // then – the same instance is returned (fluent API)
        assertSame(builder, returned, "addDiscoveredValidator should return the same builder instance");
        // and – the flag is now true
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag should be true after invoking the method");
    }

    @Test
    void addDiscoveredValidator_calledMultipleTimes_shouldRemainTrue() {
        // given – initial state is false
        assertFalse(builder.isAddDiscoveredValidator());
        // when – call the method twice
        builder.addDiscoveredValidator();
        builder.addDiscoveredValidator();
        // then – flag stays true and no side‑effects occur
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag should remain true after multiple invocations");
    }

    @Test
    void addDiscoveredValidator_afterSetterFalse_shouldOverrideToTrue() {
        // given – explicitly set the flag to false via the setter
        builder.setAddDiscoveredValidator(false);
        assertFalse(builder.isAddDiscoveredValidator(), "Flag should be false after calling setAddDiscoveredValidator(false)");
        // when – call addDiscoveredValidator()
        builder.addDiscoveredValidator();
        // then – flag becomes true
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should set the flag to true even after it was set to false");
    }

    @Test
    void addDiscoveredValidator_afterSetterTrue_shouldRemainTrue() {
        // given – explicitly set the flag to true via the setter
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Flag should be true after calling setAddDiscoveredValidator(true)");
        // when – call addDiscoveredValidator()
        builder.addDiscoveredValidator();
        // then – flag stays true (no regression)
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should keep the flag true when it was already true");
    }

    @Test
    void addDiscoveredValidator_doesNotAffectOtherDiscoveryFlags() {
        // given – a fresh builder where all discovery flags are at their default (false)
        assertAll(() -> assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters default false"), () -> assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources default false"), () -> assertFalse(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers default false"), () -> assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors default false"), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers default false"));
        // when – enable only the validator discovery flag
        builder.addDiscoveredValidator();
        // then – validator flag is true, all others remain false
        assertAll(() -> assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should be true"), () -> assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should stay false"), () -> assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources should stay false"), () -> assertFalse(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers should stay false"), () -> assertFalse(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors should stay false"), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers should stay false"));
    }
}