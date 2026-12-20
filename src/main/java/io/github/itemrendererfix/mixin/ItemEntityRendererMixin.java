package io.github.itemrendererfix.mixin;

import io.github.itemrendererfix.StockItemRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {

    // Constructor descriptor confirmed by Brazilian Expansion's ItemWith2DBeamRenderer.<init>
    // (invokespecial ItemEntityRenderer.<init>(EntityRendererProvider$Context)V) and by Fast Items' mixin source.
    @Inject(method = "<init>", at = @At("RETURN"))
    private void irf$onConstructed(EntityRendererProvider.Context context, CallbackInfo ci) {
        Class<?> c = ((Object) this).getClass();
        if (c != ItemEntityRenderer.class) {
            StockItemRenderer.onSubclassConstructed(context, c);
        }
    }
}
