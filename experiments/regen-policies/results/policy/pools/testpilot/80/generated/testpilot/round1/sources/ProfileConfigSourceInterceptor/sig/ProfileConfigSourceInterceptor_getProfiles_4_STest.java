package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

public class ProfileConfigSourceInterceptor_getProfiles_4_STest {

    @Test
    public void testGetProfiles() {
        // ----- Scenario 1: explicit profile list defined via smallrye.profile -----
        Config configWithProfile = mock(Config.class);
        when(configWithProfile.getOptionalValue("smallrye.profile", String.class))
                .thenReturn(Optional.of("dev, test"));
        when(configWithProfile.getOptionalValue("mp.profile", String.class))
                .thenReturn(Optional.empty());
        when(configWithProfile.getOptionalValue("quarkus.profile", String.class))
                .thenReturn(Optional.empty());

        ProfileConfigSourceInterceptor interceptor1 = new ProfileConfigSourceInterceptor(configWithProfile);
        List<String> profiles1 = interceptor1.getProfiles();

        // Expect the defined profiles plus the implicit default profile
        assertThat(profiles1, contains("dev", "test", "default"));
        assertThat(profiles1.size(), is(3));

        // ----- Scenario 2: no profile property set, only the default profile should be present -----
        Config configWithoutProfile = mock(Config.class);
        when(configWithoutProfile.getOptionalValue("smallrye.profile", String.class))
                .thenReturn(Optional.empty());
        when(configWithoutProfile.getOptionalValue("mp.profile", String.class))
                .thenReturn(Optional.empty());
        when(configWithoutProfile.getOptionalValue("quarkus.profile", String.class))
                .thenReturn(Optional.empty());

        ProfileConfigSourceInterceptor interceptor2 = new ProfileConfigSourceInterceptor(configWithoutProfile);
        List<String> profiles2 = interceptor2.getProfiles();

        // Only the default profile should be returned
        assertThat(profiles2, contains("default"));
        assertThat(profiles2.size(), is(1));
    }
}
