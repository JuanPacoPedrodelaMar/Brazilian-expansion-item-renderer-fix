package io.github.itemrendererfix.mixin;

import io.github.itemrendererfix.ItemRendererFixConfig;
import io.github.itemrendererfix.StockItemRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    // Verified against forge-1.20.1-47.4.32-client.jar: EntityRenderDispatcher has exactly one method
    // m_114382_ (getRenderer) with generic signature <T extends Entity> EntityRenderer<? super T> (T), and it is
    // what render() calls. It has two return points; RETURN covers both.
    // Runs per rendered entity, so it logs nothing and exits on the cheapest checks first.
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "getRenderer", at = @At("RETURN"), cancellable = true)
    private <T extends Entity> void irf$getRenderer(T entity, CallbackInfoReturnable<EntityRenderer<? super T>> cir) {
        if (!(entity instanceof ItemEntity itemEntity)) {
            return;
        }
        EntityRenderer<?> current = cir.getReturnValue();
        if (current == null || current.getClass() == ItemEntityRenderer.class || !(current instanceof ItemEntityRenderer)) {
            return;
        }
        EntityRenderer<?> stock = StockItemRenderer.get();
        if (stock != null && ItemRendererFixConfig.isEnabled()
                && !ItemRendererFixConfig.isAllowlisted(itemEntity.getItem().getItem())) {
            cir.setReturnValue((EntityRenderer) stock);
        }
    }
}
