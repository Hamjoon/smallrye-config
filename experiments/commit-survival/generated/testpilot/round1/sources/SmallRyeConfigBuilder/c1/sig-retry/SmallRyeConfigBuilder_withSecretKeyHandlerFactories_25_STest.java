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

        // Use reflection to locate the private list that stores the factories.
        // The exact field name may differ between SmallRye Config versions, so we look for a
        // List field whose name contains both "secret" and "factory".
        Field factoriesField = null;
        for (Field f : SmallRyeConfigBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                String name = f.getName().toLowerCase();
                if (name.contains("secret") && name.contains("factory")) {
                    factoriesField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate the internal factories list field in SmallRyeConfigBuilder", factoriesField);
        factoriesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<SecretKeysHandlerFactory> factories = (List<SecretKeysHandlerFactory>) factoriesField.get(builder);

        // Verify that the list contains exactly the mock we supplied
        assertNotNull("The internal factories list must not be null", factories);
        assertThat("The factories list should contain exactly one element", factories, hasSize(1));
        assertThat("The factories list should contain the supplied mock factory", factories, contains(mockFactory));
    }
}
