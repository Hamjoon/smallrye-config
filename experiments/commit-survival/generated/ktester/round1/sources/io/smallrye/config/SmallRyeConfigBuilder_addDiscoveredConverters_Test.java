package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_addDiscoveredConverters_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void addDiscoveredConverters_shouldEnableFlagAndReturnSelf() {
        // given – a freshly created builder (default flag is false)
        assertFalse(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag should be false before invocation");
        // when – the method under test is called
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        // then – the builder itself is returned (fluent API) and the flag is set to true
        assertSame(builder, returned, "addDiscoveredConverters should return the same builder instance");
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag should be true after invocation");
    }

    @Test
    void addDiscoveredConverters_isIdempotent() {
        // given – flag already enabled
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: flag should be true after first call");
        // when – invoke again
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        // then – flag remains true and the same instance is returned
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters flag should stay true after repeated calls");
        assertSame(builder, returned, "addDiscoveredConverters should continue to return the same builder instance");
    }

    @Test
    void setAddDiscoveredConverters_canResetFlag() {
        // given – flag enabled via the method under test
        builder.addDiscoveredConverters();
        assertTrue(builder.isAddDiscoveredConverters(), "Pre‑condition: flag should be true after addDiscoveredConverters");
        // when – explicitly reset the flag
        builder.setAddDiscoveredConverters(false);
        assertFalse(builder.isAddDiscoveredConverters(), "Flag should be false after explicit reset");
        // and – call addDiscoveredConverters again
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        // then – flag is true again and the same instance is returned
        assertTrue(builder.isAddDiscoveredConverters(), "addDiscoveredConverters should set the flag to true after reset");
        assertSame(builder, returned, "Returned instance should still be the original builder");
    }
}
