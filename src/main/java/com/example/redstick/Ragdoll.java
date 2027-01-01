package com.example.redstick;

/** Добавляется к игроку через mixin. */
public interface Ragdoll {
    int redstick$getRagdoll();
    void redstick$setRagdoll(int ticks);
    boolean redstick$isSooty();
    void redstick$setSooty(boolean sooty);
    /** Поворот лежащего в гамаке или -1. */
    int redstick$getLie();
    void redstick$setLie(int yaw);
    boolean redstick$isScratching();
    void redstick$setScratching(boolean scratching);
}
