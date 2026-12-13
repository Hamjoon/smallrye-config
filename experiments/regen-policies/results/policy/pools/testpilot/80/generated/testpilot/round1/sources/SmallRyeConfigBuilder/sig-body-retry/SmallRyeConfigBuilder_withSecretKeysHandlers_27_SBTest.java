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

        // Use reflection to obtain the private list that stores the handlers
        Field listField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> storedHandlers = (List<Object>) listField.get(builder);

        // Assert – the list contains exactly two elements
        assertEquals("The builder should contain two secret‑key handlers", 2, storedHandlers.size());

        // The builder may store the handlers directly or wrap them in a private
        // inner class (SecretKeysHandlerWithName).  The test works for both cases.
        for (int i = 0; i < storedHandlers.size(); i++) {
            Object stored = storedHandlers.get(i);
            SecretKeysHandler expected = (i == 0) ? handler1 : handler2;

            // If the stored object is the original handler, we are done.
            if (expected == stored) {
                // direct match – nothing more to check
                continue;
            }

            // Otherwise we expect a wrapper.  Verify the wrapper type and then
            // extract the delegate via reflection.
            Class<?> wrapperClass = Class.forName(
                    "io.smallrye.config.SmallRyeConfigBuilder$SecretKeysHandlerWithName");
            assertTrue("Element " + i + " must be a SecretKeysHandlerWithName",
                    wrapperClass.isInstance(stored));

            // Locate the field that holds the delegate (type assignable from SecretKeysHandler)
            Field delegateField = null;
            for (Field f : wrapperClass.getDeclaredFields()) {
                if (SecretKeysHandler.class.isAssignableFrom(f.getType())) {
                    delegateField = f;
                    break;
                }
            }
            assertNotNull("Could not locate delegate field inside wrapper", delegateField);
            delegateField.setAccessible(true);
            Object delegate = delegateField.get(stored);
            assertSame("Wrapper element " + i + " should delegate to the original handler", expected, delegate);
        }
    }
}
