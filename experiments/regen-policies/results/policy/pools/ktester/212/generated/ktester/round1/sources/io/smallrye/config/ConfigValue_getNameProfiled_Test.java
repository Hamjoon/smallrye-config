package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getNameProfiled_Test {

    @Test
    void getNameProfiled_withoutProfile_returnsNameOnly() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.property").build();
        // when
        String result = configValue.getNameProfiled();
        // then
        assertEquals("my.property", result, "When profile is null, getNameProfiled() should return the original name");
    }

    @Test
    void getNameProfiled_withProfile_returnsProfilePrefixedName() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.property").withProfile("dev").build();
        // when
        String result = configValue.getNameProfiled();
        // then
        assertEquals("%dev.my.property", result, "When a profile is set, getNameProfiled() should prefix the name with \"%<profile>.\"");
    }

    @Test
    void getNameProfiled_withEmptyProfile_returnsDotPrefixedName() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withProfile("").build();
        // when
        String result = configValue.getNameProfiled();
        // then
        // An empty profile still triggers the ternary branch, resulting in "%." + name
        assertEquals("% .my.prop".replace(" ", ""), result, "An empty profile should still be considered non‑null and produce a \"%\" prefix");
    }

    @Test
    void getNameProfiled_multipleCalls_areConsistent() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.property").withProfile("test").build();
        // when / then
        assertAll(() -> assertEquals("%test.my.property", configValue.getNameProfiled()), () -> assertEquals("%test.my.property", configValue.getNameProfiled()), () -> assertEquals("%test.my.property", configValue.getNameProfiled()));
    }
}
