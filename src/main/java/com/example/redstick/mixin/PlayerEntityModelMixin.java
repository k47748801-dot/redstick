package com.example.redstick.mixin;

import com.example.redstick.Ragdoll;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin<T extends LivingEntity> extends BipedEntityModel<T> {
    @Shadow @Final public ModelPart leftSleeve;
    @Shadow @Final public ModelPart rightSleeve;
    @Shadow @Final public ModelPart leftPants;
    @Shadow @Final public ModelPart rightPants;

    private PlayerEntityModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void redstick$flail(T entity, float a, float b, float age, float c, float d, CallbackInfo ci) {
        if (!(entity instanceof Ragdoll r) || r.redstick$getRagdoll() <= 0) {
            // Чешем затылок: обе руки за головой, пальцы двигаются
            if (entity instanceof Ragdoll s && s.redstick$isScratching()) {
                float move = MathHelper.sin(age * 1.6F);
                head.pitch = Math.max(head.pitch, 0.3F);
                hat.copyTransform(head);
                rightArm.pitch = -3.45F + move * 0.16F;
                leftArm.pitch = -3.45F - move * 0.16F;
                rightArm.yaw = 0;
                leftArm.yaw = 0;
                rightArm.roll = 0.36F + move * 0.06F;
                leftArm.roll = -0.36F + move * 0.06F;
                rightSleeve.copyTransform(rightArm);
                leftSleeve.copyTransform(leftArm);
                return;
            }
            // Пистолет держим двумя руками
            if (entity.getMainHandStack().isOf(com.example.redstick.RedStickMod.PISTOL)) {
                boolean right = entity.getMainArm() == net.minecraft.util.Arm.RIGHT;
                float side = right ? 1.0F : -1.0F;
                ModelPart main = right ? rightArm : leftArm;
                ModelPart support = right ? leftArm : rightArm;
                main.pitch = head.pitch - MathHelper.HALF_PI;
                main.yaw = head.yaw - side * 0.1F;
                main.roll = 0;
                support.pitch = head.pitch - MathHelper.HALF_PI + 0.1F;
                support.yaw = head.yaw + side * 0.55F;
                support.roll = 0;
                rightSleeve.copyTransform(rightArm);
                leftSleeve.copyTransform(leftArm);
            }
            return;
        }
        float s = MathHelper.sin(age * 2.1F);
        float k = MathHelper.cos(age * 1.7F);
        rightArm.pitch = -1.5F + s * 1.2F;
        leftArm.pitch = -1.5F - k * 1.2F;
        rightArm.roll = 0.8F + k * 0.5F;
        leftArm.roll = -0.8F - s * 0.5F;
        rightLeg.pitch = k * 0.7F;
        leftLeg.pitch = -s * 0.7F;
        rightLeg.roll = 0.3F;
        leftLeg.roll = -0.3F;
        rightSleeve.copyTransform(rightArm);
        leftSleeve.copyTransform(leftArm);
        rightPants.copyTransform(rightLeg);
        leftPants.copyTransform(leftLeg);
    }
}
