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
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandler mockHandler = Mockito.mock(SecretKeysHandler.class);

        // Act
        builder.withSecretKeysHandlers(mockHandler);

        // Assert – use reflection to inspect the private list that stores the handlers
        Field listField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        listField.setAccessible(true);
        Object listObj = listField.get(builder);
        assertTrue("secretKeysHandlers field should be a List", listObj instanceof List);

        @SuppressWarnings("unchecked")
        List<Object> handlersList = (List<Object>) listObj;
        assertEquals("Exactly one handler should have been added", 1, handlersList.size());

        Object wrapper = handlersList.get(0);
        // The wrapper class is a private inner class named SecretKeysHandlerWithName (or similar)
        assertTrue("Wrapper should be an instance of SecretKeysHandlerWithName",
                wrapper.getClass().getSimpleName().endsWith("SecretKeysHandlerWithName"));

        // Verify that the wrapper actually contains the original handler.
        // The field name may differ between versions, so locate it by type instead of by name.
        Field innerField = null;
        for (Field f : wrapper.getClass().getDeclaredFields()) {
            if (SecretKeysHandler.class.isAssignableFrom(f.getType())) {
                innerField = f;
                break;
            }
        }
        assertNotNull("Wrapper should contain a field of type SecretKeysHandler", innerField);
        innerField.setAccessible(true);
        Object innerHandler = innerField.get(wrapper);
        assertSame("The wrapped handler should be the same instance that was supplied",
                mockHandler, innerHandler);
    }
}
