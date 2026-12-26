package com.macuguita.poppy_smp_tweaks.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.macuguita.poppy_smp_tweaks.client.echo.EcholocationRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
	/** Same hook Apoli's prevent_entity_render uses, so armor, held items and the name tag are hidden too. */
	@ModifyReturnValue(method = "shouldRender", at = @At("RETURN"))
	private boolean poppy$hideQuietSneakers(boolean original, Entity entity) {
		return original && !EcholocationRenderer.isUnnoticed(entity);
	}
}
