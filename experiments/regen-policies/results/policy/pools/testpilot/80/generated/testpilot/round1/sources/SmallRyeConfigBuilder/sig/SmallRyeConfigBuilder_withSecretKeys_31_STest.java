package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

public class SmallRyeConfigBuilder_withSecretKeys_31_STest {

    @Test
    public void testWithSecretKeys() {
        // Arrange: create a builder and define secret keys
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        String[] secretKeys = { "my.secret", "api.key" };

        // Act: configure the builder with the secret keys and build the config
        builder.withSecretKeys(secretKeys);
        SmallRyeConfig config = builder.build(); // building forces the secret‑key registration

        // Assert: the ConfigMessages singleton must now contain the supplied keys
        Set<String> registeredKeys = ConfigMessages.getSecretKeys();
        assertNotNull("ConfigMessages should have a non‑null secret‑keys set", registeredKeys);
        assertThat("Registered secret keys must match the supplied ones",
                registeredKeys, Matchers.containsInAnyOrder(secretKeys));
    }
}
