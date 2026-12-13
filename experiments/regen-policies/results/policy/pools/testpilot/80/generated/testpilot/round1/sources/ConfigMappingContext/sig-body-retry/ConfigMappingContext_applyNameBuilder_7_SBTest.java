package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ConfigMappingContext#applyNameBuilder(String)}.
 *
 * The original test tried to instantiate {@code ConfigMappingContext} with a
 * {@code ConfigMappingInterface} mock, but the constructor expects a
 * {@code SmallRyeConfig} instance. This version supplies a proper mock of
 * {@code SmallRyeConfig} and verifies that the same {@link StringBuilder}
 * instance is reused and its content is fully replaced on subsequent calls.
 */
public class ConfigMappingContext_applyNameBuilder_7_SBTest {

    @Test
    public void testApplyNameBuilder() {
        // Arrange: create a context with mocked dependencies
        // The first argument must be a SmallRyeConfig, not a ConfigMappingInterface.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        ConfigMapping.NamingStrategy naming = Mockito.mock(ConfigMapping.NamingStrategy.class);
        ConfigMappingContext ctx = new ConfigMappingContext(config, naming);

        // Act & Assert: first call replaces the (empty) builder content
        StringBuilder sb1 = ctx.applyNameBuilder("root.path");
        assertEquals("root.path", sb1.toString());

        // Mutate the builder to ensure the next call really replaces the content
        sb1.append(".extra");
        assertEquals("root.path.extra", sb1.toString());

        // Act: second call with a different root path
        StringBuilder sb2 = ctx.applyNameBuilder("new.root");

        // Assert: the same StringBuilder instance is returned
        assertSame(sb1, sb2);
        // and its content has been fully replaced
        assertEquals("new.root", sb2.toString());
    }
}
