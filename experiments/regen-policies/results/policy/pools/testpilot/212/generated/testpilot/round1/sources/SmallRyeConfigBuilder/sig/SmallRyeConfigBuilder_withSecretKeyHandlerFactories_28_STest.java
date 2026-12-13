package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigBuilder#withSecretKeyHandlerFactories(SecretKeysHandlerFactory...)}.
 */
public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_28_STest {

    @Test
    public void testWithSecretKeyHandlerFactories() throws Exception {
        // Arrange: create a builder and two mock factories
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandlerFactory factory1 = Mockito.mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act: register the factories via the method under test
        builder.withSecretKeyHandlerFactories(factory1, factory2);

        // Assert: the builder now holds the factories in the order supplied.
        // The field name used by SmallRyeConfigBuilder is "secretKeyHandlerFactories".
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeyHandlerFactories");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SecretKeysHandlerFactory> factories = (List<SecretKeysHandlerFactory>) field.get(builder);

        assertNotNull("The secretKeyHandlerFactories list should not be null", factories);
        assertThat("The factories list should contain the supplied factories in order",
                factories, Matchers.contains(factory1, factory2));
    }
}
