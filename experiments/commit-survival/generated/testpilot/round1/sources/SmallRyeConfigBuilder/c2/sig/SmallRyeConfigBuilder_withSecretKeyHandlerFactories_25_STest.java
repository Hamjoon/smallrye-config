package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_25_STest {

    @Test
    public void testWithSecretKeyHandlerFactories() throws Exception {
        // Arrange – create two mock factories
        SecretKeysHandlerFactory factory1 = Mockito.mock(SecretKeysHandlerFactory.class);
        SecretKeysHandlerFactory factory2 = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act – configure the builder with the factories
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSecretKeyHandlerFactories(factory1, factory2);

        // Use reflection to obtain the private field that stores the factories
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("secretKeyHandlerFactories");
        field.setAccessible(true);
        SecretKeysHandlerFactory[] storedFactories = (SecretKeysHandlerFactory[]) field.get(builder);

        // Assert – the builder should contain exactly the two factories we supplied
        assertNotNull("The secretKeyHandlerFactories field must not be null", storedFactories);
        assertThat("Exactly two factories should be stored", storedFactories.length, is(2));
        assertThat("Stored factories must match the supplied ones (any order)",
                storedFactories, arrayContainingInAnyOrder(factory1, factory2));
    }
}
