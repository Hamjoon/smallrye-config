package io.smallrye.config;

import org.junit.Test;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;

public class ProfileConfigSourceInterceptor_getProfiles_4_STest {

    @Test
    public void testGetProfiles() {
        // ----- Scenario 1: explicit profile list defined via smallrye.profile -----
        // The interceptor constructor that accepts a comma‑separated String is used.
        ProfileConfigSourceInterceptor interceptor1 = new ProfileConfigSourceInterceptor("dev, test");
        List<String> profiles1 = interceptor1.getProfiles();

        // Expect the defined profiles plus the implicit default profile
        assertThat(profiles1, contains("dev", "test", "default"));
        assertThat(profiles1.size(), is(3));

        // ----- Scenario 2: no profile property set, only the default profile should be present -----
        // An empty String means “no explicit profiles”.
        ProfileConfigSourceInterceptor interceptor2 = new ProfileConfigSourceInterceptor("");
        List<String> profiles2 = interceptor2.getProfiles();

        // Only the default profile should be returned
        assertThat(profiles2, contains("default"));
        assertThat(profiles2.size(), is(1));
    }
}
