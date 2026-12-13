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
        // Arrange: create a builder and a mock SecretKeysHandler
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandler mockHandler = Mockito.mock(SecretKeysHandler.class);

        // Act: register the mock handler via the method under test
        builder.withSecretKeysHandlers(mockHandler);

        // Assert: the builder must have stored the handler internally.
        // The internal field name is "secretKeysHandlers" in SmallRyeConfigBuilder.
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SecretKeysHandler> handlers = (List<SecretKeysHandler>) field.get(builder);

        assertNotNull("The internal secretKeysHandlers list should not be null", handlers);
        assertEquals("Exactly one handler should have been registered", 1, handlers.size());

        SecretKeysHandler registered = handlers.get(0);

        // SmallRyeConfigBuilder may wrap the supplied handler into an internal
        // SecretKeysHandlerWithName implementation.  In that case we need to
        // unwrap it to compare with the mock we supplied.
        if (registered == mockHandler) {
            // direct registration – nothing more to check
            return;
        }

        // If we reach here the builder wrapped the handler.  The wrapper is an
        // inner class named SecretKeysHandlerWithName that holds the original
        // handler in a private field called "handler".
        Class<?> wrapperClass = registered.getClass();
        assertTrue("The registered handler should be a wrapper of type SecretKeysHandlerWithName",
                wrapperClass.getSimpleName().contains("SecretKeysHandlerWithName"));

        Field innerHandlerField = wrapperClass.getDeclaredField("handler");
        innerHandlerField.setAccessible(true);
        Object innerHandler = innerHandlerField.get(registered);

        assertSame("The underlying handler inside the wrapper should be the mock we supplied",
                mockHandler, innerHandler);
    }
}
