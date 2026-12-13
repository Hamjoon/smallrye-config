package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigMappingContext_applyNameBuilder_7_SBTest {

    @Test
    public void testApplyNameBuilder() {
        // Arrange: create a context with mocked dependencies
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);
        ConfigMapping.NamingStrategy naming = Mockito.mock(ConfigMapping.NamingStrategy.class);
        ConfigMappingContext ctx = new ConfigMappingContext(mapping, naming);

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
