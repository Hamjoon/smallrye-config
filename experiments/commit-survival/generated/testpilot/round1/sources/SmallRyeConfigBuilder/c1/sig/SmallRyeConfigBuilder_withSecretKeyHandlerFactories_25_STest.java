package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_withSecretKeyHandlerFactories_25_STest {

    @Test
    public void testWithSecretKeyHandlerFactories() throws Exception {
        // Arrange: create a builder and a mock factory
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SecretKeysHandlerFactory mockFactory = Mockito.mock(SecretKeysHandlerFactory.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.withSecretKeyHandlerFactories(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("withSecretKeyHandlerFactories should return the same builder instance", builder, returned);

        // Use reflection to inspect the private list that stores the factories
        Field factoriesField = SmallRyeConfigBuilder.class.getDeclaredField("secretKeyHandlerFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SecretKeysHandlerFactory> factories = (List<SecretKeysHandlerFactory>) factoriesField.get(builder);

        // Verify that the list contains exactly the mock we supplied
        assertNotNull("The internal factories list must not be null", factories);
        assertThat("The factories list should contain exactly one element", factories, hasSize(1));
        assertThat("The factories list should contain the supplied mock factory", factories, contains(mockFactory));
    }
}
