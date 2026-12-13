package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeysHandlers_24_STest {

    @Test
    public void testWithSecretKeysHandlers() throws Exception {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Create a mock SecretKeysHandler
        SecretKeysHandler mockHandler = Mockito.mock(SecretKeysHandler.class);

        // Register the mock handler using the method under test
        builder.withSecretKeysHandlers(mockHandler);

        // Use reflection to access the private field that stores the handlers
        Field handlersField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        handlersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SecretKeysHandler> handlers = (List<SecretKeysHandler>) handlersField.get(builder);

        // Verify that the internal list contains exactly one handler
        assertNotNull("The secret keys handlers list should not be null", handlers);
        assertEquals("There should be exactly one secret keys handler registered", 1, handlers.size());

        // The builder wraps the supplied handler in a private inner class
        SecretKeysHandler wrapper = handlers.get(0);
        assertNotNull("The stored handler wrapper should not be null", wrapper);
        assertTrue("The stored handler should be an instance of the internal wrapper",
                wrapper.getClass().getSimpleName().equals("SecretKeysHandlerWithName"));

        // Extract the original mock from the wrapper via reflection
        Field delegateField = wrapper.getClass().getDeclaredField("handler");
        delegateField.setAccessible(true);
        Object delegate = delegateField.get(wrapper);

        // Verify that the delegate is the mock we supplied
        assertSame("The registered handler should be the mock we supplied", mockHandler, delegate);
    }
}
