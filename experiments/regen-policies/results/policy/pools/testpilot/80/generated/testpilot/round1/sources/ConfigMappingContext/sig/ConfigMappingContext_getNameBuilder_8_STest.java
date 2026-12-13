package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class ConfigMappingContext_getNameBuilder_8_STest {

    @Test
    public void testGetNameBuilder() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the minimal objects required to build a
        // ConfigMappingContext instance.  The real class expects a Config and a
        // ConfigMapping, both of which we can safely mock because the test only
        // exercises getNameBuilder(), which does not touch the mocks.
        // -----------------------------------------------------------------
        Config mockConfig = org.mockito.Mockito.mock(Config.class);
        ConfigMapping mockMapping = org.mockito.Mockito.mock(ConfigMapping.class);

        // Find a constructor that takes (Config, ConfigMapping).  The exact
        // signature may vary between SmallRye Config versions, so we locate it
        // reflectively instead of hard‑coding it.
        Constructor<?> ctor = null;
        for (Constructor<?> c : ConfigMappingContext.class.getDeclaredConstructors()) {
            if (c.getParameterCount() == 2 &&
                Config.class.isAssignableFrom(c.getParameterTypes()[0]) &&
                ConfigMapping.class.isAssignableFrom(c.getParameterTypes()[1])) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable ConfigMappingContext constructor", ctor);
        ctor.setAccessible(true);
        ConfigMappingContext context = (ConfigMappingContext) ctor.newInstance(mockConfig, mockMapping);

        // -----------------------------------------------------------------
        // Act – obtain the StringBuilder from the context.
        // -----------------------------------------------------------------
        StringBuilder firstBuilder = context.getNameBuilder();

        // -----------------------------------------------------------------
        // Assert – the builder must be non‑null, initially empty and the same
        // instance on subsequent calls.
        // -----------------------------------------------------------------
        assertNotNull("getNameBuilder() returned null", firstBuilder);
        assertEquals("New builder should be empty", 0, firstBuilder.length());

        // Subsequent call should return the *same* StringBuilder instance.
        StringBuilder secondBuilder = context.getNameBuilder();
        assertSame("Subsequent calls must return the same StringBuilder instance", firstBuilder, secondBuilder);

        // Mutating the builder should be reflected on the context.
        firstBuilder.append("test-value");
        assertEquals("Builder content should be reflected in the context",
                "test-value", context.getNameBuilder().toString());
    }
}
