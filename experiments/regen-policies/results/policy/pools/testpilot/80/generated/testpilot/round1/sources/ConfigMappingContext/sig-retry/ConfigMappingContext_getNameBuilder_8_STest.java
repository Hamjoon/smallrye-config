package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import org.mockito.Mockito;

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
        Config mockConfig = Mockito.mock(Config.class);
        ConfigMapping mockMapping = Mockito.mock(ConfigMapping.class);

        // Find a constructor whose first two parameters are (Config, ConfigMapping).
        // The actual constructor may have additional parameters (e.g., Class,
        // boolean, etc.).  We locate it reflectively and fill any extra arguments
        // with nulls (or default primitive values) – they are not used by
        // getNameBuilder().
        Constructor<?> suitableCtor = null;
        for (Constructor<?> c : ConfigMappingContext.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length >= 2 &&
                Config.class.isAssignableFrom(params[0]) &&
                ConfigMapping.class.isAssignableFrom(params[1])) {
                suitableCtor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable ConfigMappingContext constructor", suitableCtor);
        suitableCtor.setAccessible(true);

        // Prepare arguments: first two are the mocks, the rest are null (or 0 for primitives).
        Object[] args = new Object[suitableCtor.getParameterCount()];
        args[0] = mockConfig;
        args[1] = mockMapping;
        for (int i = 2; i < args.length; i++) {
            Class<?> type = suitableCtor.getParameterTypes()[i];
            if (type.isPrimitive()) {
                // primitive defaults
                if (type == boolean.class) {
                    args[i] = false;
                } else if (type == byte.class) {
                    args[i] = (byte) 0;
                } else if (type == short.class) {
                    args[i] = (short) 0;
                } else if (type == int.class) {
                    args[i] = 0;
                } else if (type == long.class) {
                    args[i] = 0L;
                } else if (type == float.class) {
                    args[i] = 0f;
                } else if (type == double.class) {
                    args[i] = 0d;
                } else if (type == char.class) {
                    args[i] = '\0';
                }
            } else {
                args[i] = null;
            }
        }

        ConfigMappingContext context = (ConfigMappingContext) suitableCtor.newInstance(args);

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
