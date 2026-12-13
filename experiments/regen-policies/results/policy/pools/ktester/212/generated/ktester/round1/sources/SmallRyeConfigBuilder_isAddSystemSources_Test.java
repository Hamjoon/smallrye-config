package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddSystemSources_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern consistent
        builder = null;
    }

    @Test
    void isAddSystemSources_DefaultIsFalse() {
        // GIVEN a newly created builder (setup in @BeforeEach)
        // WHEN we query the flag
        boolean result = builder.isAddSystemSources();
        // THEN it should be false by default
        assertFalse(result, "addSystemSources should be false by default");
    }

    @Test
    void isAddSystemSources_AfterSettingTrue() {
        // GIVEN a builder with addSystemSources explicitly set to true
        builder.setAddSystemSources(true);
        // WHEN we query the flag
        boolean result = builder.isAddSystemSources();
        // THEN it should reflect the value we set
        assertTrue(result, "addSystemSources should be true after setAddSystemSources(true)");
    }

    @Test
    void isAddSystemSources_AfterSettingFalse() {
        // GIVEN a builder where we first set the flag to true and then back to false
        builder.setAddSystemSources(true);
        builder.setAddSystemSources(false);
        // WHEN we query the flag
        boolean result = builder.isAddSystemSources();
        // THEN it should be false
        assertFalse(result, "addSystemSources should be false after setAddSystemSources(false)");
    }

    @Test
    void addSystemSources_MethodEnablesFlag() {
        // GIVEN a fresh builder (addSystemSources flag is false)
        // WHEN we invoke the convenience method
        SmallRyeConfigBuilder returned = builder.addSystemSources();
        // THEN the flag must be true and the method should return the same builder (fluent API)
        assertTrue(builder.isAddSystemSources(), "addSystemSources() should set the addSystemSources flag to true");
        assertSame(builder, returned, "addSystemSources() should return the same builder instance for chaining");
    }

    @Test
    void chaining_AfterAddSystemSourcesThenSetFalse() {
        // GIVEN a builder where addSystemSources() has been called
        builder.addSystemSources();
        // WHEN we reset the flag using the setter
        builder.setAddSystemSources(false);
        // THEN the flag must be false again
        assertFalse(builder.isAddSystemSources(), "setAddSystemSources(false) after addSystemSources() must reset the flag");
    }

    @Test
    void chaining_AfterSetTrueThenAddSystemSourcesKeepsTrue() {
        // GIVEN a builder where the flag has been set to true via the setter
        builder.setAddSystemSources(true);
        // WHEN we call the convenience method
        builder.addSystemSources();
        // THEN the flag should remain true (idempotent)
        assertTrue(builder.isAddSystemSources(), "addSystemSources() after setAddSystemSources(true) must keep the flag true");
    }

    @Test
    void repeatedAddSystemSourcesCalls_Idempotent() {
        // GIVEN a builder with the flag initially false
        assertFalse(builder.isAddSystemSources());
        // WHEN we call addSystemSources() twice
        builder.addSystemSources();
        builder.addSystemSources();
        // THEN the flag stays true and no side‑effects occur
        assertTrue(builder.isAddSystemSources(), "Repeated addSystemSources() calls should leave the flag true");
    }

    @Test
    void repeatedSetAddSystemSourcesTrue_Idempotent() {
        // GIVEN a builder where we set the flag to true twice
        builder.setAddSystemSources(true);
        builder.setAddSystemSources(true);
        // THEN the flag remains true
        assertTrue(builder.isAddSystemSources(), "Repeated setAddSystemSources(true) calls should keep the flag true");
    }

    @Test
    void unrelatedBuilderConfiguration_DoesNotAffectAddSystemSources() {
        // GIVEN a builder where we manipulate other flags
        builder.setAddDefaultSources(true);
        builder.setAddDiscoveredSources(true);
        // WHEN we query the addSystemSources flag
        boolean result = builder.isAddSystemSources();
        // THEN it should still be false (default)
        assertFalse(result, "Changing unrelated flags must not modify addSystemSources flag");
    }
}
