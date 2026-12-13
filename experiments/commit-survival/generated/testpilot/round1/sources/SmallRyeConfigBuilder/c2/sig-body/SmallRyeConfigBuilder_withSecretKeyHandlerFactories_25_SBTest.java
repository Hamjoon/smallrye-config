package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_25_SBTest {

    @Test
    public void testWithSecretKeyHandlerFactories() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private List that stores the handlers
        Field handlersField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        handlersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> handlersBefore = (List<Object>) handlersField.get(builder);
        int sizeBefore = handlersBefore.size();

        // Prepare two mock factories
        SecretKeysHandlerFactory factory1 = Mockito.mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = Mockito.mock(SecretKeysHandlerFactory.class);

        // Invoke the method under test
        builder.withSecretKeyHandlerFactories(factory1, factory2);

        // Retrieve the list again and verify the size increased by 2
        @SuppressWarnings("unchecked")
        List<Object> handlersAfter = (List<Object>) handlersField.get(builder);
        assertEquals("Two handlers should have been added", sizeBefore + 2, handlersAfter.size());

        // Verify that each added element is an instance of the private inner class
        // SmallRyeConfigBuilder.SecretKeysHandlerWithName
        Class<?> innerClass = Class.forName("io.smallrye.config.SmallRyeConfigBuilder$SecretKeysHandlerWithName");
        Object firstHandler = handlersAfter.get(sizeBefore);   // first newly added
        Object secondHandler = handlersAfter.get(sizeBefore + 1); // second newly added

        assertTrue("First handler should be a SecretKeysHandlerWithName",
                innerClass.isInstance(firstHandler));
        assertTrue("Second handler should be a SecretKeysHandlerWithName",
                innerClass.isInstance(secondHandler));

        // Verify that the inner wrapper really stores the supplied factory
        Field factoryField = innerClass.getDeclaredField("factory");
        factoryField.setAccessible(true);
        Object storedFactory1 = factoryField.get(firstHandler);
        Object storedFactory2 = factoryField.get(secondHandler);
        assertSame("First wrapper must contain the first factory", factory1, storedFactory1);
        assertSame("Second wrapper must contain the second factory", factory2, storedFactory2);
    }
}
