package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SecretKeysHandlerFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;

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

        // --------------------------------------------------------------------
        // Retrieve the private field that stores the factories.
        // The field may be declared in a superclass or may be a Collection
        // rather than an array, so we walk the class hierarchy and handle both
        // possible representations.
        // --------------------------------------------------------------------
        Field field = null;
        Class<?> clazz = SmallRyeConfigBuilder.class;
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField("secretKeyHandlerFactories");
                break;
            } catch (NoSuchFieldException ignored) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Field 'secretKeyHandlerFactories' not found in class hierarchy", field);
        field.setAccessible(true);
        Object rawValue = field.get(builder);
        assertNotNull("The secretKeyHandlerFactories field must not be null", rawValue);

        SecretKeysHandlerFactory[] storedFactories;
        if (rawValue instanceof SecretKeysHandlerFactory[]) {
            storedFactories = (SecretKeysHandlerFactory[]) rawValue;
        } else if (rawValue instanceof Collection) {
            @SuppressWarnings("unchecked")
            Collection<SecretKeysHandlerFactory> coll = (Collection<SecretKeysHandlerFactory>) rawValue;
            storedFactories = coll.toArray(new SecretKeysHandlerFactory[0]);
        } else {
            fail("Unexpected type for secretKeyHandlerFactories field: " + rawValue.getClass());
            return; // never reached
        }

        // Assert – the builder should contain exactly the two factories we supplied
        assertThat("Exactly two factories should be stored", storedFactories.length, is(2));
        assertThat("Stored factories must match the supplied ones (any order)",
                storedFactories, arrayContainingInAnyOrder(factory1, factory2));
    }
}
