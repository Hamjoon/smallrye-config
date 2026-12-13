package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptorFactory;
import io.smallrye.config.SmallRyeConfig;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfiles_27_SBTest {

    @Test
    public void testWithProfiles() throws Exception {
        // Arrange – a fresh builder and a list of profiles
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<String> expectedProfiles = Arrays.asList("dev", "test");

        // Act – invoke the method under test
        builder.withProfiles(expectedProfiles);

        // -----------------------------------------------------------------
        // 1. Verify that the profiles have been stored inside the builder
        // -----------------------------------------------------------------
        Field profilesField = SmallRyeConfigBuilder.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> actualProfiles = (List<String>) profilesField.get(builder);
        assertEquals("Builder should contain exactly the supplied profiles", expectedProfiles, actualProfiles);

        // -----------------------------------------------------------------
        // 2. Verify that the default interceptors have been added.
        //    The default set includes a ProfileConfigSourceInterceptorFactory.
        // -----------------------------------------------------------------
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> interceptors = (List<?>) interceptorsField.get(builder);
        assertFalse("Interceptors list must not be empty after withProfiles()", interceptors.isEmpty());

        boolean hasProfileInterceptor = interceptors.stream()
                .anyMatch(i -> i instanceof ProfileConfigSourceInterceptorFactory);
        assertTrue("Default interceptors should contain ProfileConfigSourceInterceptorFactory", hasProfileInterceptor);

        // -----------------------------------------------------------------
        // 3. (Optional sanity check) Build a config and ensure the active
        //    profile list matches what we supplied.
        // -----------------------------------------------------------------
        SmallRyeConfig config = builder.build();
        List<String> configProfiles = config.getProfiles();
        assertEquals("Config should expose the same profile list as the builder", expectedProfiles, configProfiles);
    }
}
