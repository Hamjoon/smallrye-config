package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.CoreMatchers.sameInstance;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;

public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_28_STest {

    @Test
    public void testWithSecretKeyHandlerFactories() {
        // Arrange: create a mock SecretKeysHandlerFactory
        SecretKeysHandlerFactory mockFactory = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertThat(returned, sameInstance(builder));

        // Assert: the builder now holds the supplied factory
        try {
            Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeyHandlerFactories");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<SecretKeysHandlerFactory> factories = (List<SecretKeysHandlerFactory>) field.get(builder);
            assertThat(factories, contains(mockFactory));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access secretKeyHandlerFactories field: " + e);
        }
    }
}
