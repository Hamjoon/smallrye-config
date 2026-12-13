package io.smallrye.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class SmallRyeConfigBuilder_setAddPropertiesSources_Test {

    @Test
    void setAddPropertiesSources_shouldEnableWhenTrue() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when
        builder.setAddPropertiesSources(true);
        // then
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources flag should be true after calling setAddPropertiesSources(true)");
    }

    @Test
    void setAddPropertiesSources_shouldDisableWhenFalse() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when
        builder.setAddPropertiesSources(false);
        // then
        assertFalse(builder.isAddPropertiesSources(), "addPropertiesSources flag should be false after calling setAddPropertiesSources(false)");
    }

    @Test
    void setAddPropertiesSources_shouldReturnBuilderForChaining() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(true);
        // then
        assertSame(builder, returned, "setAddPropertiesSources should return the same builder instance to allow method chaining");
    }

    @Test
    void setAddPropertiesSources_overwritesPreviousValue() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: first enable, then disable
        SmallRyeConfigBuilder r1 = builder.setAddPropertiesSources(true);
        SmallRyeConfigBuilder r2 = builder.setAddPropertiesSources(false);
        // then
        assertFalse(builder.isAddPropertiesSources(), "The last call with false must overwrite the previous true value");
        assertSame(builder, r1, "First call should return the same builder instance");
        assertSame(builder, r2, "Second call should also return the same builder instance");
    }

    @Test
    void setAddPropertiesSources_fluentChainingWithOtherSetters() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: chain two different setters
        builder.setAddPropertiesSources(true).setAddDefaultSources(true);
        // then
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources flag must be true after chaining");
        assertTrue(builder.isAddDefaultSources(), "addDefaultSources flag must be true after chaining");
    }

    @Test
    void setAddPropertiesSources_idempotentCallsSameValue() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: call the same value twice
        SmallRyeConfigBuilder r1 = builder.setAddPropertiesSources(true);
        SmallRyeConfigBuilder r2 = builder.setAddPropertiesSources(true);
        // then
        assertTrue(builder.isAddPropertiesSources(), "Flag should stay true after repeated true calls");
        assertSame(builder, r1, "First call must return the original builder");
        assertSame(builder, r2, "Second call must also return the original builder");
    }

    @Test
    void setAddPropertiesSources_noSideEffectsOnOtherFlags() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: manipulate several independent flags
        builder.setAddPropertiesSources(true);
        builder.setAddDefaultInterceptors(true);
        builder.setAddSystemSources(false);
        // then
        assertTrue(builder.isAddPropertiesSources(), "addPropertiesSources should be true");
        assertTrue(builder.isAddDefaultInterceptors(), "addDefaultInterceptors should be true");
        assertFalse(builder.isAddSystemSources(), "addSystemSources should be false");
    }

    @Test
    void setAddPropertiesSources_alternatingSequence() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: true → false → true
        builder.setAddPropertiesSources(true);
        builder.setAddPropertiesSources(false);
        SmallRyeConfigBuilder r = builder.setAddPropertiesSources(true);
        // then
        assertTrue(builder.isAddPropertiesSources(), "The final call with true must leave the flag true");
        assertSame(builder, r, "Each call must return the same builder instance");
    }

    @Test
    void setAddPropertiesSources_chainAfterWithSources() {
        // given: a mock ConfigSource
        ConfigSource mockSource = mock(ConfigSource.class);
        when(mockSource.getOrdinal()).thenReturn(100);
        when(mockSource.getProperties()).thenReturn(Collections.emptyMap());
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: withSources then setAddPropertiesSources
        SmallRyeConfigBuilder r = builder.withSources(mockSource).setAddPropertiesSources(true);
        // then
        assertTrue(builder.isAddPropertiesSources(), "Flag must be true after chaining with withSources");
        assertSame(builder, r, "Method should return the original builder for fluent usage");
    }

    @Test
    void setAddPropertiesSources_afterForClassLoader() {
        // given: a custom class loader (empty URLClassLoader)
        ClassLoader customCL = new URLClassLoader(new URL[0], getClass().getClassLoader());
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: set class loader then set flag to false
        SmallRyeConfigBuilder r = builder.forClassLoader(customCL).setAddPropertiesSources(false);
        // then
        assertFalse(builder.isAddPropertiesSources(), "Flag must be false after explicit call following forClassLoader");
        assertSame(builder, r, "Chaining must preserve the original builder instance");
    }

    @Test
    void setAddPropertiesSources_idempotentFalseCalls() {
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        // when: false twice
        SmallRyeConfigBuilder r1 = builder.setAddPropertiesSources(false);
        SmallRyeConfigBuilder r2 = builder.setAddPropertiesSources(false);
        // then
        assertFalse(builder.isAddPropertiesSources(), "Flag should remain false after repeated false calls");
        assertSame(builder, r1, "First call returns original builder");
        assertSame(builder, r2, "Second call returns original builder");
    }
}
