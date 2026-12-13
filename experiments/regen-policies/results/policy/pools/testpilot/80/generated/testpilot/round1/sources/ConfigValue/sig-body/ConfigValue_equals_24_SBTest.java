package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_equals_24_SBTest {

    @Test
    public void testEquals() {
        // identical values
        ConfigValue cv1 = new ConfigValue(
                "my.prop",               // name
                "value1",                // value
                "raw1",                  // rawValue
                "dev",                   // profile
                "sourceA",               // configSourceName
                100,                     // configSourceOrdinal
                1                        // configSourcePosition
        );

        ConfigValue cv2 = new ConfigValue(
                "my.prop",
                "value1",
                "raw1",
                "dev",
                "sourceA",
                100,
                1
        );

        // reflexive
        assertTrue(cv1.equals(cv1));

        // symmetric and logical equality
        assertTrue(cv1.equals(cv2));
        assertTrue(cv2.equals(cv1));

        // inequality when a single field differs (name)
        ConfigValue cvDiffName = new ConfigValue(
                "other.prop",
                "value1",
                "raw1",
                "dev",
                "sourceA",
                100,
                1
        );
        assertFalse(cv1.equals(cvDiffName));

        // inequality when a single field differs (value)
        ConfigValue cvDiffValue = new ConfigValue(
                "my.prop",
                "different",
                "raw1",
                "dev",
                "sourceA",
                100,
                1
        );
        assertFalse(cv1.equals(cvDiffValue));

        // inequality when a single field differs (profile)
        ConfigValue cvDiffProfile = new ConfigValue(
                "my.prop",
                "value1",
                "raw1",
                "prod",
                "sourceA",
                100,
                1
        );
        assertFalse(cv1.equals(cvDiffProfile));

        // inequality when a single field differs (config source name)
        ConfigValue cvDiffSourceName = new ConfigValue(
                "my.prop",
                "value1",
                "raw1",
                "dev",
                "sourceB",
                100,
                1
        );
        assertFalse(cv1.equals(cvDiffSourceName));

        // inequality when a single field differs (ordinal)
        ConfigValue cvDiffOrdinal = new ConfigValue(
                "my.prop",
                "value1",
                "raw1",
                "dev",
                "sourceA",
                200,
                1
        );
        assertFalse(cv1.equals(cvDiffOrdinal));

        // inequality when a single field differs (position)
        ConfigValue cvDiffPosition = new ConfigValue(
                "my.prop",
                "value1",
                "raw1",
                "dev",
                "sourceA",
                100,
                2
        );
        assertFalse(cv1.equals(cvDiffPosition));

        // not equal to null
        assertFalse(cv1.equals(null));

        // not equal to an object of a different type
        assertFalse(cv1.equals("some string"));
    }
}
