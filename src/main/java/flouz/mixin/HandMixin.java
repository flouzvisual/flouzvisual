package flouz.mixin;
import com.llamalad7.mixinextras.sugar.Local;
import flouz.Visual;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HeldItemRenderer.class)
public class HandMixin {
  @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
  private void flouzPush(CallbackInfo ci, @Local(argsOnly = true) MatrixStack m, @Local(argsOnly = true) Hand hand,
      @Local(argsOnly = true, ordinal = 2) float progress) {
    m.push();
    if (!Visual.HAND.on) return;
    int side = hand == Hand.MAIN_HAND ? 1 : -1;
    float s = Visual.HAND.val[3] / 100f, k = (float) Math.sin(Math.sqrt(progress) * Math.PI);
    m.translate(side * (0.56f + Visual.HAND.val[0] / 20f), -0.52f + Visual.HAND.val[1] / 20f, -0.72f + Visual.HAND.val[2] / 20f);
    if (Visual.HAND.val[4] == 1) m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * k * 60));
    if (Visual.HAND.val[4] == 2) m.translate(0, 0, -k * 0.5f);
    if (Visual.HAND.val[4] == 3) m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * progress * 360));
    m.scale(s, s, s);
    m.translate(side * -0.56f, 0.52f, 0.72f);
  }
  @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
  private void flouzPop(CallbackInfo ci, @Local(argsOnly = true) MatrixStack m) {
    m.pop();
  }
}
