package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeysHandlers_27_SBTest {

    @Test
    public void testWithSecretKeysHandlers() throws Exception {
        // Arrange – create a builder and two mock SecretKeysHandler instances
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandler handler1 = Mockito.mock(SecretKeysHandler.class);
        SecretKeysHandler handler2 = Mockito.mock(SecretKeysHandler.class);

        // Act – register the handlers
        builder.withSecretKeysHandlers(handler1, handler2);

        // Use reflection to obtain the private list that stores the wrapped handlers
        Field listField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> storedHandlers = (List<Object>) listField.get(builder);

        // Assert – the list contains exactly two elements
        assertEquals("The builder should contain two secret‑key handlers", 2, storedHandlers.size());

        // Each element must be an instance of the private wrapper class
        Class<?> wrapperClass = Class.forName(
                "io.smallrye.config.SmallRyeConfigBuilder$SecretKeysHandlerWithName");

        for (int i = 0; i < storedHandlers.size(); i++) {
            Object wrapper = storedHandlers.get(i);
            assertTrue("Element " + i + " must be a SecretKeysHandlerWithName",
                    wrapperClass.isInstance(wrapper));

            // The wrapper must delegate to the original handler we passed
            Field delegateField = null;
            for (Field f : wrapperClass.getDeclaredFields()) {
                if (SecretKeysHandler.class.isAssignableFrom(f.getType())) {
                    delegateField = f;
                    break;
                }
            }
            assertNotNull("Could not locate delegate field inside wrapper", delegateField);
            delegateField.setAccessible(true);
            Object delegate = delegateField.get(wrapper);
            if (i == 0) {
                assertSame("First wrapper should delegate to handler1", handler1, delegate);
            } else {
                assertSame("Second wrapper should delegate to handler2", handler2, delegate);
            }
        }
    }
}
