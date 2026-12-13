package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfile_29_SBTest {

    @Test
    public void testWithProfile() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Access the private 'profiles' field
        Field profilesField = SmallRyeConfigBuilder.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> profilesBefore = (Set<String>) profilesField.get(builder);
        assertTrue("profiles set should be empty before withProfile()", profilesBefore.isEmpty());

        // Access the private 'interceptorFactories' field
        Field factoriesField = SmallRyeConfigBuilder.class.getDeclaredField("interceptorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> factoriesBefore = (List<?>) factoriesField.get(builder);
        int factoriesSizeBefore = factoriesBefore.size();

        // Call withProfile with a comma‑separated list
        builder.withProfile("dev, test");

        // Verify that the profiles have been converted and added
        @SuppressWarnings("unchecked")
        Set<String> profilesAfter = (Set<String>) profilesField.get(builder);
        assertEquals("Two profiles should have been added", 2, profilesAfter.size());
        assertTrue("Profile 'dev' should be present", profilesAfter.contains("dev"));
        assertTrue("Profile 'test' should be present", profilesAfter.contains("test"));

        // Verify that the default interceptor (ProfileConfigSourceInterceptor) was added
        @SuppressWarnings("unchecked")
        List<?> factoriesAfter = (List<?>) factoriesField.get(builder);
        assertTrue("At least one interceptor factory should have been added",
                factoriesAfter.size() > factoriesSizeBefore);

        // The interceptor factory is an inner class of ProfileConfigSourceInterceptor.
        // We check the enclosing class rather than referencing the inner class name directly,
        // which makes the test robust across different library versions.
        boolean hasProfileInterceptorFactory = factoriesAfter.stream()
                .anyMatch(f -> f != null
                        && f.getClass().getEnclosingClass() != null
                        && f.getClass().getEnclosingClass().equals(ProfileConfigSourceInterceptor.class));

        assertTrue("ProfileConfigSourceInterceptor factory must be present after withProfile()", hasProfileInterceptorFactory);
    }
}
