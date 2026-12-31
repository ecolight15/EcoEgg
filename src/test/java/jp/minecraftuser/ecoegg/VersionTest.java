package jp.minecraftuser.ecoegg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * バージョン比較（Version.compare）のテスト。引数は (target, yml) で、yml が target 以上なら true。
 */
class VersionTest {

    @Test
    void minorVersions_comparedNumerically() {
        assertTrue(Version.compare("1.13", "1.14"));
        assertFalse(Version.compare("1.14", "1.13"));
    }

    @Test
    void tenAndNine_comparedNumerically_notAsText() {
        // 文字列として比べると "10" < "9" になってしまうため、数値で比べる
        assertTrue(Version.compare("1.9", "1.10"));
        assertFalse(Version.compare("1.10", "1.9"));
    }

    @Test
    void equalVersions_andMissingVersion() {
        assertTrue(Version.compare("1.13", "1.13"));
        assertFalse(Version.compare("1.13", null));
    }
}
