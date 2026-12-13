package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.assertSame;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSecretKeysHandlers_27_STest {

    @Test
    public void testWithSecretKeysHandlers() throws Exception {
        // Arrange: create a builder and two mock SecretKeysHandler instances
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandler handler1 = Mockito.mock(SecretKeysHandler.class);
        SecretKeysHandler handler2 = Mockito.mock(SecretKeysHandler.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.withSecretKeysHandlers(handler1, handler2);

        // Assert: the method returns the same builder (fluent API)
        assertSame("withSecretKeysHandlers should return the same builder instance", builder, returned);

        // Use reflection to inspect the private field that stores the handlers
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> handlers = (List<Object>) field.get(builder);

        // The builder wraps the supplied handlers in an internal wrapper
        // Verify that we have exactly two wrappers and that each wrapper delegates to the correct mock
        assertThat("There should be exactly two SecretKeysHandler wrappers", handlers, hasSize(2));

        // Helper to extract the delegate from the wrapper
        SecretKeysHandler delegate0 = extractDelegate(handlers.get(0));
        SecretKeysHandler delegate1 = extractDelegate(handlers.get(1));

        assertSame("First wrapper should delegate to handler1", handler1, delegate0);
        assertSame("Second wrapper should delegate to handler2", handler2, delegate1);
    }

    /**
     * The builder stores handlers as instances of an internal class
     * {@code SmallRyeConfigBuilder.SecretKeysHandlerWithName}. This method extracts the original
     * {@link SecretKeysHandler} delegate from such a wrapper via reflection.
     */
    private SecretKeysHandler extractDelegate(Object wrapper) throws Exception {
        // The wrapper class contains a private field named "handler" that holds the original delegate.
        Field delegateField = wrapper.getClass().getDeclaredField("handler");
        delegateField.setAccessible(true);
        return (SecretKeysHandler) delegateField.get(wrapper);
    }
}
