package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_setAddDiscoveredValidator_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder instance for each test method
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        builder = null;
    }

    @Test
    void setAddDiscoveredValidator_true_returnsBuilderAndSetsFlag() {
        // given
        boolean expected = true;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(expected);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertTrue(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag should be true after calling setAddDiscoveredValidator(true)");
    }

    @Test
    void setAddDiscoveredValidator_false_returnsBuilderAndClearsFlag() {
        // given
        // first set to true to ensure the flag can be cleared
        builder.setAddDiscoveredValidator(true);
        assertTrue(builder.isAddDiscoveredValidator(), "Pre‑condition: flag should be true");
        boolean expected = false;
        // when
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredValidator(expected);
        // then
        assertSame(builder, returned, "Method should return the same builder instance for fluent API");
        assertFalse(builder.isAddDiscoveredValidator(), "addDiscoveredValidator flag should be false after calling setAddDiscoveredValidator(false)");
    }

    @Test
    void defaultState_flagIsFalse_andBuilderIsNotNull() {
        // given – builder is freshly created in @BeforeEach
        // when – we query the flag without having called the setter
        boolean flag = builder.isAddDiscoveredValidator();
        // then – the default must be false and the builder instance must exist
        assertNotNull(builder, "Builder instance should not be null after construction");
        assertFalse(flag, "addDiscoveredValidator flag should be false by default");
    }

    @Test
    void chainTwoCalls_secondOverridesFirst_andReturnsSameInstance() {
        // given – first call sets the flag to true
        SmallRyeConfigBuilder firstReturned = builder.setAddDiscoveredValidator(true);
        assertSame(builder, firstReturned, "First call should return the original builder instance");
        assertTrue(builder.isAddDiscoveredValidator(), "Flag should be true after the first call");
        // when – second call sets the flag to false
        SmallRyeConfigBuilder secondReturned = builder.setAddDiscoveredValidator(false);
        // then
        assertSame(builder, secondReturned, "Second call should also return the original builder instance");
        assertFalse(builder.isAddDiscoveredValidator(), "Flag should be false after the second call, overriding the first");
    }
}
