package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigProviderResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link SmallRyeConfigProviderResolver#getBuilder()}.
 */
public class SmallRyeConfigProviderResolver_getBuilder_4_SBTest {

    @Test
    public void testGetBuilder() {
        // Arrange
        SmallRyeConfigProviderResolver resolver = new SmallRyeConfigProviderResolver();

        // Act
        SmallRyeConfigBuilder builder1 = resolver.getBuilder();
        SmallRyeConfigBuilder builder2 = resolver.getBuilder();

        // Assert – non‑null and correct type
        assertNotNull("Builder should not be null", builder1);
        assertTrue("Builder should be an instance of SmallRyeConfigBuilder",
                builder1 instanceof SmallRyeConfigBuilder);

        // Assert – each call returns a fresh builder instance
        assertNotSame("Each call to getBuilder() should return a new instance",
                builder1, builder2);

        // The default interceptors are not added automatically; they have to be
        // added explicitly via the builder API.  This mirrors the actual behaviour
        // of SmallRyeConfigBuilder.
        builder1.addDefaultInterceptors();

        // Assert – default interceptors have been added.
        // SmallRyeConfigBuilder keeps its interceptors in a private List field named "interceptors".
        // We use reflection to verify that the list is populated.
        try {
            Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
            interceptorsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Object> interceptors = (List<Object>) interceptorsField.get(builder1);
            assertThat("Default interceptors should be present",
                    interceptors, Matchers.not(Matchers.empty()));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify default interceptors via reflection: " + e);
        }
    }
}
