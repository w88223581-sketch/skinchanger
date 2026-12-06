package com.skinchanger;

import net.minecraft.util.Identifier;

public final class Net {
    public static final Identifier HEIGHT = new Identifier(SkinChangerMod.MOD_ID, "height");
    /** ไคลเอนต์ -> เซิร์ฟเวอร์ : int total, int index, boolean slim, byte[] data */
    public static final Identifier SKIN_UP = new Identifier(SkinChangerMod.MOD_ID, "skin_up");
    /** เซิร์ฟเวอร์ -> ไคลเอนต์ : UUID owner, int total, int index, boolean slim, byte[] data */
    public static final Identifier SKIN_DOWN = new Identifier(SkinChangerMod.MOD_ID, "skin_down");

    private Net() {}
}
