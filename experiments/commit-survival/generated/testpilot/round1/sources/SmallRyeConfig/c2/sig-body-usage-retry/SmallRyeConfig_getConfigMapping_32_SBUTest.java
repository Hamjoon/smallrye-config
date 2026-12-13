package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfig#getConfigMapping(Class, String)}.
 */
public class SmallRyeConfig_getConfigMapping_32_SBUTest {

    // a simple config‑mapping interface – the actual content is irrelevant for the test
    @io.smallrye.config.ConfigMapping(prefix = "my")
    interface Dummy {
        // no methods needed
    }

    // another type that is *not* registered as a mapping
    interface Other {
    }

    @Test
    public void testGetConfigMapping() {
        // --------------------------------------------------------------------
        // 1️⃣  Successful lookup – a mapping for Dummy with prefix "my" is registered
        // --------------------------------------------------------------------
        SmallRyeConfig configWithMapping = new SmallRyeConfigBuilder()
                .withMapping(Dummy.class, "my")   // registers the mapping
                .build();

        Dummy dummy = configWithMapping.getConfigMapping(Dummy.class, "my");
        assertNotNull("The mapping should be returned", dummy);
        assertTrue("Returned object must implement Dummy", dummy instanceof Dummy);

        // --------------------------------------------------------------------
        // 2️⃣  Prefix not found – the class is known but the supplied prefix does not exist
        // --------------------------------------------------------------------
        try {
            configWithMapping.getConfigMapping(Dummy.class, "unknown");
            fail("Expected a ConfigException because the prefix is not registered");
        } catch (Exception e) {
            // SmallRyeConfig throws a ConfigException (a RuntimeException) with a clear message
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString(Dummy.class.getName()),
                            Matchers.containsString("unknown")));
        }

        // --------------------------------------------------------------------
        // 3️⃣  Mapping not found – the class has never been registered as a mapping
        // --------------------------------------------------------------------
        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder().build();

        try {
            emptyConfig.getConfigMapping(Other.class, "any");
            fail("Expected a ConfigException because the mapping for Other is not registered");
        } catch (Exception e) {
            // The actual message is: "SRCFG00027: Could not find a mapping for <class>"
            // Adjust the assertion to match the real wording.
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString(Other.class.getName()),
                            Matchers.containsString("Could not find")));
        }

        // --------------------------------------------------------------------
        // 4️⃣  Null prefix – should delegate to getConfigMapping(Class) and behave like case 1
        // --------------------------------------------------------------------
        Dummy dummyViaNull = configWithMapping.getConfigMapping(Dummy.class, null);
        assertNotNull("Null prefix should delegate to the no‑prefix overload", dummyViaNull);
        assertTrue(dummyViaNull instanceof Dummy);
    }
}
