package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeysHandlers_24_SBTest {

    @Test
    public void testWithSecretKeysHandlers() throws Exception {
        // Arrange – create a builder and two mock SecretKeysHandler instances
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandler handler1 = Mockito.mock(SecretKeysHandler.class);
        SecretKeysHandler handler2 = Mockito.mock(SecretKeysHandler.class);

        // Act – register the handlers via the method under test
        builder.withSecretKeysHandlers(handler1, handler2);

        // Assert – the builder must have stored two SecretKeysHandlerWithName wrappers
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> stored = (List<Object>) field.get(builder);

        assertEquals("Two handlers should have been stored", 2, stored.size());

        // The wrapper class is a private inner class; we only know its simple name
        Object wrapper1 = stored.get(0);
        Object wrapper2 = stored.get(1);
        assertTrue("First element should be a SecretKeysHandlerWithName wrapper",
                wrapper1.getClass().getSimpleName().contains("SecretKeysHandlerWithName"));
        assertTrue("Second element should be a SecretKeysHandlerWithName wrapper",
                wrapper2.getClass().getSimpleName().contains("SecretKeysHandlerWithName"));

        // Verify that each wrapper actually contains the original handler instance.
        // The inner field name is not part of the public API, so we locate it by type.
        SecretKeysHandler inner1 = extractHandlerFromWrapper(wrapper1);
        SecretKeysHandler inner2 = extractHandlerFromWrapper(wrapper2);

        assertSame("First wrapper must contain the first handler", handler1, inner1);
        assertSame("Second wrapper must contain the second handler", handler2, inner2);
    }

    /**
     * Uses reflection to find the field inside the wrapper that holds the original
     * {@link SecretKeysHandler}. The field name may differ between versions, so we
     * locate it by its type.
     *
     * @param wrapper the wrapper instance created by {@link SmallRyeConfigBuilder}
     * @return the delegate {@link SecretKeysHandler}
     * @throws Exception if the field cannot be found or accessed
     */
    private static SecretKeysHandler extractHandlerFromWrapper(Object wrapper) throws Exception {
        Class<?> wrapperClass = wrapper.getClass();
        Field[] fields = wrapperClass.getDeclaredFields();

        for (Field f : fields) {
            if (SecretKeysHandler.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (SecretKeysHandler) f.get(wrapper);
            }
        }

        fail("Could not find a field of type SecretKeysHandler inside wrapper class "
                + wrapperClass.getName());
        return null; // unreachable
    }
}
