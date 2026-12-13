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
        // given
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandlerFactory factory1 = Mockito.mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = Mockito.mock(SecretKeysHandlerFactory.class);

        // when
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(factory1, factory2);

        // then – the method must be fluent
        assertSame("withSecretKeyHandlerFactories should return the same builder instance", builder, returned);

        // then – the internal list must contain two entries
        Field secretHandlersField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        secretHandlersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> secretHandlers = (List<?>) secretHandlersField.get(builder);
        assertNotNull("secretKeysHandlers list should have been initialised", secretHandlers);
        assertEquals("secretKeysHandlers should contain exactly the factories supplied", 2, secretHandlers.size());

        // then – each entry must be a SecretKeysHandlerWithName wrapping the supplied factory
        // The wrapper class is a private inner class; we inspect its single field that holds the delegate.
        Class<?> wrapperClass = secretHandlers.get(0).getClass(); // same class for both entries
        Field delegateField = wrapperClass.getDeclaredField("factory");
        delegateField.setAccessible(true);
        Object delegate0 = delegateField.get(secretHandlers.get(0));
        Object delegate1 = delegateField.get(secretHandlers.get(1));

        assertSame("First wrapper must contain the first factory", factory1, delegate0);
        assertSame("Second wrapper must contain the second factory", factory2, delegate1);
    }
}
