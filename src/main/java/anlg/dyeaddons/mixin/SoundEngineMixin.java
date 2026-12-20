package anlg.dyeaddons.mixin;

import anlg.dyeaddons.events.EventBus;
import anlg.dyeaddons.events.models.SoundPlayEvent;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
	@Inject(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/sounds/SoundInstance;getVolume()F"), cancellable = true)
	private void dyeaddons$onPlay(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		SoundPlayEvent event = new SoundPlayEvent(
				instance,
				instance.getVolume(),
				instance.getPitch(),
				instance.getX(),
				instance.getY(),
				instance.getZ(),
				false);
		EventBus.INSTANCE.publish(event);
		if (event.isCanceled()) {
			cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
		}
	}
}