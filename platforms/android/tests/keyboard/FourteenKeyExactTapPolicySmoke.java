import app.msime.android.FourteenKeyExactTapPolicy;
import app.msime.android.FourteenKeyLayout;
import app.msime.android.InputSchemeTraits;

/** 本地「双键分半定字」策略：左半/右半取精确字母，单字母键、关闭开关、五笔和未量宽时保持整组码。 */
public final class FourteenKeyExactTapPolicySmoke {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        FourteenKeyLayout.Key qw = FourteenKeyLayout.rows().get(0).get(0);
        FourteenKeyLayout.Key ty = FourteenKeyLayout.rows().get(0).get(2);
        FourteenKeyLayout.Key l = FourteenKeyLayout.rows().get(1).get(4);
        check(FourteenKeyExactTapPolicy.input(qw.letters(), 10f, 200f, true, InputSchemeTraits.QUANPIN) == 'Q',
            "左半边送出大写 Q 精确码");
        check(FourteenKeyExactTapPolicy.input(qw.letters(), 190f, 200f, true, InputSchemeTraits.QUANPIN) == 'W',
            "右半边送出大写 W 精确码");
        check(FourteenKeyExactTapPolicy.input(ty.letters(), 100f, 200f, true, InputSchemeTraits.QUANPIN) == 'T',
            "正好落在中线按左半算，键面左字母是 T");
        check(FourteenKeyExactTapPolicy.input(ty.letters(), 100.5f, 200f, true, InputSchemeTraits.SHUANGPIN) == 'Y',
            "双拼两字母键同样分半，越过中线取右字母");
        check(FourteenKeyExactTapPolicy.input(l.letters(), 190f, 200f, true, InputSchemeTraits.QUANPIN) == 'l',
            "单字母键仍送原来的小写整组码");
        check(FourteenKeyExactTapPolicy.input(qw.letters(), 190f, 200f, false, InputSchemeTraits.QUANPIN) == 'q',
            "关闭分半后恢复整键组码");
        check(FourteenKeyExactTapPolicy.input(qw.letters(), 190f, 200f, true, InputSchemeTraits.WUBI) == 'q',
            "五笔等不支持的方案保持整组码");
        check(FourteenKeyExactTapPolicy.input(qw.letters(), 190f, 0f, true, InputSchemeTraits.QUANPIN) == 'q',
            "尚未量到宽度时不分半");
        check(FourteenKeyExactTapPolicy.input("l;", 190f, 200f, true, InputSchemeTraits.SHUANGPIN) == 'l',
            "双拼 L; 的非字母右半不送精确码");
        check(FourteenKeyExactTapPolicy.input("l;", 10f, 200f, true, InputSchemeTraits.SHUANGPIN) == 'l',
            "双拼 L; 含分号时整键仍按原组码");
        boolean threw = false;
        try { FourteenKeyExactTapPolicy.input("", 1f, 2f, true, InputSchemeTraits.QUANPIN); }
        catch (IllegalArgumentException expected) { threw = true; }
        check(threw, "空键面被拒绝");
        System.out.println("Android fourteen-key exact half tap: left/right, boundary, fallback and guards passed");
    }
}
