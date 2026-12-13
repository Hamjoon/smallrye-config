package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – not strictly required but keeps the pattern clear
        builder = null;
    }

    @Test
    void isAddDiscoveredSecretKeysHandlers_defaultIsFalse() {
        // given – a newly created builder (handled in @BeforeEach)
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertFalse(result, "By default addDiscoveredSecretKeysHandlers should be false");
    }

    @Test
    void isAddDiscoveredSecretKeysHandlers_afterSettingTrue_returnsTrue() {
        // given
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertTrue(result, "After setting true, isAddDiscoveredSecretKeysHandlers should return true");
    }

    @Test
    void isAddDiscoveredSecretKeysHandlers_afterSettingFalse_returnsFalse() {
        // given
        // first set true to ensure change
        builder.setAddDiscoveredSecretKeysHandlers(true);
        // then set false
        builder.setAddDiscoveredSecretKeysHandlers(false);
        // when
        boolean result = builder.isAddDiscoveredSecretKeysHandlers();
        // then
        assertFalse(result, "After setting false, isAddDiscoveredSecretKeysHandlers should return false");
    }
}
