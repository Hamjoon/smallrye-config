package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredInterceptors_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed
        builder = null;
    }

    @Test
    @DisplayName("Default state of addDiscoveredInterceptors flag is false")
    void defaultAddDiscoveredInterceptorsIsFalse() {
        // given – a freshly created builder (handled in @BeforeEach)
        // when
        boolean flag = builder.isAddDiscoveredInterceptors();
        // then
        assertFalse(flag, "addDiscoveredInterceptors should be false by default");
    }

    @Test
    @DisplayName("addDiscoveredInterceptors() enables the flag and returns the same builder")
    void addDiscoveredInterceptorsEnablesFlagAndReturnsBuilder() {
        // given – a freshly created builder (handled in @BeforeEach)
        // when
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
        assertTrue(builder.isAddDiscoveredInterceptors(), "addDiscoveredInterceptors flag should be true after invoking the method");
    }

    @Test
    @DisplayName("Repeated calls to addDiscoveredInterceptors() keep the flag true")
    void repeatedCallsKeepFlagTrue() {
        // given
        // first call
        builder.addDiscoveredInterceptors();
        // when
        // second call
        builder.addDiscoveredInterceptors();
        // then
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag should remain true after multiple invocations");
    }

    @Test
    @DisplayName("No side‑effects on other boolean configuration flags")
    void otherFlagsRemainUnchangedAfterAddDiscoveredInterceptors() {
        // when
        builder.addDiscoveredInterceptors();
        // then – each of the other flags should still be false (their default)
        assertAll(() -> assertFalse(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should stay false"), () -> assertFalse(builder.isAddDefaultSources(), "addDefaultSources should stay false"), () -> assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should stay false"), () -> assertFalse(builder.isAddDiscoveredCustomizers(), "addDiscoveredCustomizers should stay false"), () -> assertFalse(builder.isAddDiscoveredSecretKeysHandlers(), "addDiscoveredSecretKeysHandlers should stay false"), () -> assertFalse(builder.isAddDiscoveredSources(), "addDiscoveredSources should stay false"), () -> assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator should stay false"), () -> assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources should stay false"), () -> assertFalse(builder.isAddSystemSources(), "addSystemSources should stay false"));
    }

    @Test
    @DisplayName("Method chaining with another builder call retains flag and type")
    void chainingWithOtherBuilderMethodKeepsFlag() {
        // when – chain addDiscoveredInterceptors() with withDefaultValue()
        SmallRyeConfigBuilder chainResult = builder.addDiscoveredInterceptors().withDefaultValue("my.key", "myValue");
        // then
        assertSame(builder, chainResult, "Chaining should return the original builder instance");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag must stay true after the chain");
    }

    @Test
    @DisplayName("setAddDiscoveredInterceptors(false) then addDiscoveredInterceptors() enables flag")
    void setFalseThenAddEnablesFlag() {
        // given – explicitly set flag to false
        builder.setAddDiscoveredInterceptors(false);
        // when
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        // then
        assertSame(builder, returned, "Returned instance should be the original builder");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag should be true after calling addDiscoveredInterceptors()");
    }

    @Test
    @DisplayName("addDiscoveredInterceptors() then reset with setAddDiscoveredInterceptors(false)")
    void addThenResetClearsFlag() {
        // given – set flag to true via the method
        builder.addDiscoveredInterceptors();
        // when – reset it
        builder.setAddDiscoveredInterceptors(false);
        // then
        assertFalse(builder.isAddDiscoveredInterceptors(), "Flag should be false after resetting with setAddDiscoveredInterceptors(false)");
    }

    @Test
    @DisplayName("Multiple consecutive addDiscoveredInterceptors() calls")
    void multipleConsecutiveCalls() {
        // when – call three times, collecting the returned instances
        SmallRyeConfigBuilder r1 = builder.addDiscoveredInterceptors();
        SmallRyeConfigBuilder r2 = builder.addDiscoveredInterceptors();
        SmallRyeConfigBuilder r3 = builder.addDiscoveredInterceptors();
        // then – all instances must be the same original builder
        assertAll(() -> assertSame(builder, r1, "First call should return original builder"), () -> assertSame(builder, r2, "Second call should return original builder"), () -> assertSame(builder, r3, "Third call should return original builder"), () -> assertTrue(builder.isAddDiscoveredInterceptors(), "Flag must be true after multiple invocations"));
    }

    @Test
    @DisplayName("Interceptors collection size unchanged after setting the flag")
    void interceptorsSizeUnchangedByFlagToggle() {
        // capture size before
        List<?> before = builder.getInterceptors();
        int sizeBefore = before.size();
        // invoke the method that only toggles the flag
        builder.addDiscoveredInterceptors();
        // capture size after
        List<?> after = builder.getInterceptors();
        int sizeAfter = after.size();
        // then – sizes must be equal (no eager loading)
        assertEquals(sizeBefore, sizeAfter, "Interceptor collection size should remain unchanged after addDiscoveredInterceptors()");
    }

    @Test
    @DisplayName("Explicit true set followed by addDiscoveredInterceptors() keeps flag true")
    void explicitTrueThenAddKeepsFlag() {
        // given – explicitly enable the flag
        builder.setAddDiscoveredInterceptors(true);
        // when – call addDiscoveredInterceptors() again
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();
        // then
        assertSame(builder, returned, "Returned instance should still be the original builder");
        assertTrue(builder.isAddDiscoveredInterceptors(), "Flag should remain true after calling addDiscoveredInterceptors() when already true");
    }
}
