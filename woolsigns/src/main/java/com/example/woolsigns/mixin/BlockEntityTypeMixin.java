package com.example.woolsigns.mixin;

import com.example.woolsigns.WoolSigns;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Разрешает ванильному «блоку с текстом» работать в наших табличках. */
@Mixin(BlockEntityType.class)
public abstract class BlockEntityTypeMixin {
    @Inject(method = "supports", at = @At("HEAD"), cancellable = true)
    private void woolsigns$supports(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == BlockEntityType.SIGN && WoolSigns.SIGNS.contains(state.getBlock())) {
            cir.setReturnValue(true);
        }
    }
}
