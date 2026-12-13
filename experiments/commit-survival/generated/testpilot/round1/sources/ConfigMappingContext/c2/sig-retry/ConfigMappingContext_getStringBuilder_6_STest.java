package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.Config;   // fixed import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingContext#getStringBuilder()}.
 */
public class ConfigMappingContext_getStringBuilder_6_STest {

    @Test
    public void testGetStringBuilder() {
        // Arrange: create a ConfigMappingContext with a mocked Config and a concrete NamingStrategy
        Config mockConfig = Mockito.mock(Config.class);
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.IDENTITY;
        ConfigMappingContext context = new ConfigMappingContext(mockConfig, namingStrategy);

        // Act: obtain the first StringBuilder and manipulate it
        StringBuilder sb1 = context.getStringBuilder();
        assertNotNull("StringBuilder should not be null", sb1);
        sb1.append("firstCall");

        // Verify the content we just added
        assertEquals("firstCall", sb1.toString());

        // Act: obtain the StringBuilder a second time
        StringBuilder sb2 = context.getStringBuilder();

        // Assert: the same instance is returned
        assertSame("Subsequent calls should return the same StringBuilder instance", sb1, sb2);
        // Assert: the builder has been cleared (length reset to 0)
        assertEquals("StringBuilder should be cleared on each call", 0, sb2.length());
        assertEquals("StringBuilder should be empty after clearing", "", sb2.toString());

        // Act: reuse the builder after it has been cleared
        sb2.append("secondCall");
        assertEquals("secondCall", sb2.toString());

        // Final check: a third call again returns the same cleared builder
        StringBuilder sb3 = context.getStringBuilder();
        assertSame("All calls should return the same StringBuilder instance", sb1, sb3);
        assertEquals("StringBuilder should be cleared again on third call", "", sb3.toString());
    }
}
