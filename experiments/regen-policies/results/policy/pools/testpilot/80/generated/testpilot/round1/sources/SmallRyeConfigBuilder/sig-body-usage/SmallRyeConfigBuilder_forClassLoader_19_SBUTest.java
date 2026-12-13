package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_forClassLoader_19_SBUTest {

    @Test
    public void testForClassLoader() throws Exception {
        // Arrange: create a builder and a mock ClassLoader
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.forClassLoader(mockClassLoader);

        // Assert 1: the method returns the same builder instance (fluent API)
        assertSame("forClassLoader should return the same builder instance", builder, returned);

        // Assert 2: the internal classLoader field is set to the supplied ClassLoader
        Field classLoaderField = SmallRyeConfigBuilder.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualClassLoader = classLoaderField.get(builder);
        assertSame("The builder's classLoader field should be the mock instance", mockClassLoader, actualClassLoader);
    }
}
