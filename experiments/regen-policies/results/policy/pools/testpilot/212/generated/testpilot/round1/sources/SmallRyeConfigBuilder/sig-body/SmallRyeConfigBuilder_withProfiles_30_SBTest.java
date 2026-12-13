package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfiles_30_SBTest {

    @Test
    public void testWithProfiles() throws Exception {
        // Arrange
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> expectedProfiles = Arrays.asList("dev", "test");

        // Act
        SmallRyeConfigBuilder returned = builder.withProfiles(expectedProfiles);

        // Assert fluent API
        assertSame("withProfiles should return the same builder instance", builder, returned);

        // Verify that the internal profiles list contains the supplied profiles
        Field profilesField = SmallRyeConfigBuilder.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> actualProfiles = (List<String>) profilesField.get(builder);
        assertEquals("Builder should store the supplied profiles", expectedProfiles, actualProfiles);

        // Verify that default interceptors have been added (at least one interceptor)
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(builder);
        assertFalse("Default interceptors should have been added", interceptors.isEmpty());

        // Optionally, ensure that a ProfileConfigSourceInterceptor.Factory is present
        boolean hasProfileInterceptor = interceptors.stream()
                .anyMatch(i -> i instanceof ProfileConfigSourceInterceptor.Factory);
        assertTrue("A ProfileConfigSourceInterceptor.Factory should be present among interceptors", hasProfileInterceptor);
    }
}
