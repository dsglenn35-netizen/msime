package app.msime.android;

/**
 * 14 键两字母键的「分半定字」：点左半边取键面左字母、点右半边取右字母。
 *
 * <p>返回值走现有的 gridKey 入口：大写字母是共享引擎的精确码，只接受该组里的这一个字母；
 * 小写仍是整组码，所以单字母键、五笔和其他不适用分半的方案保持原行为。关闭分半时也走原行为。
 * 判定只依赖键面字母、触点横坐标（相对按键宽度）和当前方案，不持有输入内容，便于 JVM 回归。
 */
public final class FourteenKeyExactTapPolicy {
    private FourteenKeyExactTapPolicy() {}

    /**
     * 一次点按送给引擎的字母。
     *
     * @param letters 键上印的小写字母（{@link FourteenKeyLayout.Key#letters()}）
     * @param downX 按下点相对按键左边的横坐标（px）
     * @param keyWidth 按键宽度（px）；尚未量宽（0）时不分半
     * @param exactHalfTap 用户是否打开「双键分半定字」
     * @param scheme 当前视图的引擎方案号（{@link InputSchemeTraits}）
     * @return 分半生效时是大写精确码（左半原字母、右半第二个字母）；否则是该组原来的小写首字母
     */
    public static char input(String letters, float downX, float keyWidth, boolean exactHalfTap, int scheme) {
        if (letters == null || letters.isEmpty()) throw new IllegalArgumentException("a key has at least one letter");
        char group = letters.charAt(0);
        if (!exactHalfTap || keyWidth <= 0f || letters.length() != 2) return group;
        if (scheme != InputSchemeTraits.QUANPIN && scheme != InputSchemeTraits.SHUANGPIN) return group;
        char left = letters.charAt(0);
        char right = letters.charAt(1);
        if (left < 'a' || left > 'z' || right < 'a' || right > 'z') return group;
        return Character.toUpperCase(downX <= keyWidth / 2f ? left : right);
    }
}
