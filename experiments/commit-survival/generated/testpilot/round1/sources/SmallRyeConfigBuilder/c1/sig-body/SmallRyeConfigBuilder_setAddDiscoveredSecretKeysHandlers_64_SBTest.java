package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSecretKeysHandlers_64_SBTest {

    @Test
    public void testSetAddDiscoveredSecretKeysHandlers() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // set the flag to false and verify via reflection
        builder.setAddDiscoveredSecretKeysHandlers(false);
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredSecretKeysHandlers");
        flagField.setAccessible(true);
        boolean flagValue = (boolean) flagField.get(builder);
        assertFalse("Flag should be false after setting to false", flagValue);

        // set the flag to true and verify again
        builder.setAddDiscoveredSecretKeysHandlers(true);
        boolean flagValue2 = (boolean) flagField.get(builder);
        assertTrue("Flag should be true after setting to true", flagValue2);
    }
}
