package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfile_26_SBTest {

    @Test
    public void testWithProfile() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the internal profiles list is initially empty
        Field profilesField = SmallRyeConfigBuilder.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> profilesBefore = (List<String>) profilesField.get(builder);
        assertTrue("Profiles list should be empty before withProfile()", profilesBefore.isEmpty());

        // Call withProfile with a comma‑separated string
        builder.withProfile("dev, test");

        // Verify that the profiles have been converted and added
        @SuppressWarnings("unchecked")
        List<String> profilesAfter = (List<String>) profilesField.get(builder);
        assertEquals("Two profiles should have been added", 2, profilesAfter.size());
        assertTrue("Profile 'dev' should be present", profilesAfter.contains("dev"));
        assertTrue("Profile 'test' should be present", profilesAfter.contains("test"));

        // Build the configuration – this is when the default interceptor is added
        Config config = builder.build();
        assertNotNull("Config should have been built", config);

        // Verify that the default interceptor (ProfileConfigSourceInterceptor) has been added
        Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(builder);
        boolean hasProfileInterceptor = interceptors.stream()
                .anyMatch(i -> i instanceof ProfileConfigSourceInterceptor);
        assertTrue("ProfileConfigSourceInterceptor should be present after withProfile()", hasProfileInterceptor);
    }
}
