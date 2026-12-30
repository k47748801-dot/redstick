package com.example.redstick;

/** Добавляется к игроку через mixin. */
public interface Ragdoll {
    int redstick$getRagdoll();
    void redstick$setRagdoll(int ticks);
    boolean redstick$isSooty();
    void redstick$setSooty(boolean sooty);
}
