package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_28_SBTest {

    @Test
    public void testWithSecretKeyHandlerFactories() throws Exception {
        // Arrange – create a builder and two mock factories
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandlerFactory factory1 = Mockito.mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act – register the factories
        builder.withSecretKeyHandlerFactories(factory1, factory2);

        // Assert – the builder must contain two SecretKeysHandlerWithName instances
        Field handlersField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeysHandlers");
        handlersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> handlers = (List<Object>) handlersField.get(builder);

        // there should be exactly two handlers
        assertThat(handlers, hasSize(2));

        // each handler must be an instance of the private wrapper class
        for (Object handler : handlers) {
            String className = handler.getClass().getSimpleName();
            assertThat(className, containsString("SecretKeysHandlerWithName"));
        }

        // Verify that the wrapped factories are the ones we supplied.
        // The wrapper class may name the field differently, so we locate it
        // by type rather than by a hard‑coded name.
        Class<?> wrapperClass = handlers.get(0).getClass();
        Field factoryField = null;
        for (Field f : wrapperClass.getDeclaredFields()) {
            if (SecretKeysHandlerFactory.class.isAssignableFrom(f.getType())) {
                factoryField = f;
                break;
            }
        }
        assertThat("Could not locate the SecretKeysHandlerFactory field in the wrapper class",
                factoryField, notNullValue());
        factoryField.setAccessible(true);

        Object wrappedFactory1 = factoryField.get(handlers.get(0));
        Object wrappedFactory2 = factoryField.get(handlers.get(1));

        assertThat(wrappedFactory1, sameInstance(factory1));
        assertThat(wrappedFactory2, sameInstance(factory2));
    }
}
