package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_28_SBTest {

    @Test
    public void testWithSecretKeyHandlerFactories() throws Exception {
        // Arrange – create two mock factories
        SecretKeysHandlerFactory factory1 = Mockito.mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act – add the factories to the builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSecretKeyHandlerFactories(factory1, factory2);

        // Assert – the internal list `secretKeysHandlers` must contain two entries,
        // each wrapping the corresponding factory.
        Field handlersField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        handlersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> handlers = (List<Object>) handlersField.get(builder);

        assertEquals("The builder should contain exactly two secret‑key handlers", 2, handlers.size());

        // Verify each entry is an instance of the private inner class
        // `SmallRyeConfigBuilder.SecretKeysHandlerWithName` and holds the correct factory.
        for (int i = 0; i < handlers.size(); i++) {
            Object wrapper = handlers.get(i);
            Class<?> wrapperClass = wrapper.getClass();

            // The wrapper class name should end with the expected inner‑class name.
            assertTrue("Handler should be an instance of SecretKeysHandlerWithName",
                    wrapperClass.getName().endsWith("SmallRyeConfigBuilder$SecretKeysHandlerWithName"));

            // The wrapper stores the original factory in a field (most likely named
            // `secretKeyHandlerFactory`). Use reflection to read it.
            Field factoryField = wrapperClass.getDeclaredField("secretKeyHandlerFactory");
            factoryField.setAccessible(true);
            Object storedFactory = factoryField.get(wrapper);

            // The stored factory must be the same instance we passed in.
            SecretKeysHandlerFactory expectedFactory = (i == 0) ? factory1 : factory2;
            assertSame("Stored factory should match the one supplied to the builder", expectedFactory, storedFactory);
        }
    }
}
