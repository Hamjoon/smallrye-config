package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_equals_26_SBTest {

    private ConfigValue cv(String name,
                           String value,
                           String rawValue,
                           String profile,
                           String configSourceName,
                           int configSourceOrdinal,
                           int configSourcePosition) {
        return ConfigValue.builder()
                .name(name)
                .value(value)
                .rawValue(rawValue)
                .profile(profile)
                .configSourceName(configSourceName)
                .configSourceOrdinal(configSourceOrdinal)
                .configSourcePosition(configSourcePosition)
                .build();
    }

    @Test
    public void testEquals() {
        // two identical ConfigValue instances
        ConfigValue cv1 = cv("my.name", "value", "rawValue", "dev", "mySource", 100, 1);
        ConfigValue cv2 = cv("my.name", "value", "rawValue", "dev", "mySource", 100, 1);

        // reflexive
        assertTrue(cv1.equals(cv1));

        // symmetric and logical equality
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // equality with null must be false
        assertFalse(cv1.equals(null));

        // equality with a different type must be false
        assertFalse(cv1.equals(new Object()));

        // change each field one by one and verify inequality
        ConfigValue differentName = cv("other.name", "value", "rawValue", "dev", "mySource", 100, 1);
        assertFalse(cv1.equals(differentName));

        ConfigValue differentValue = cv("my.name", "other", "rawValue", "dev", "mySource", 100, 1);
        assertFalse(cv1.equals(differentValue));

        ConfigValue differentRaw = cv("my.name", "value", "otherRaw", "dev", "mySource", 100, 1);
        assertFalse(cv1.equals(differentRaw));

        ConfigValue differentProfile = cv("my.name", "value", "rawValue", "prod", "mySource", 100, 1);
        assertFalse(cv1.equals(differentProfile));

        ConfigValue differentSourceName = cv("my.name", "value", "rawValue", "dev", "otherSource", 100, 1);
        assertFalse(cv1.equals(differentSourceName));

        ConfigValue differentOrdinal = cv("my.name", "value", "rawValue", "dev", "mySource", 200, 1);
        assertFalse(cv1.equals(differentOrdinal));

        ConfigValue differentPosition = cv("my.name", "value", "rawValue", "dev", "mySource", 100, 2);
        assertFalse(cv1.equals(differentPosition));
    }
}
