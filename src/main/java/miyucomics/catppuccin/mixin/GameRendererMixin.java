package miyucomics.catppuccin.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Shadow
	@Final
	MinecraftClient client;

	@Unique
	private PostEffectProcessor shader;

	@Inject(method = "onResized", at = @At("TAIL"))
	private void onResized(int width, int height, CallbackInfo ci) {
		if (shader != null)
			shader.setupDimensions(width, height);
	}

	@Inject(method = "render", at = @At(value = "RETURN"))
	private void modifyColors(float tickDelta, long startTime, boolean tick, CallbackInfo ci) {
		if (shader == null) {
			try {
				shader = new PostEffectProcessor(client.getTextureManager(), client.getResourceManager(), client.getFramebuffer(), new Identifier("catppuccin", "shaders/post/catppuccin.json"));
				shader.setupDimensions(client.getWindow().getFramebufferWidth(), client.getWindow().getFramebufferHeight());
			} catch (IOException e) {
				throw new RuntimeException("Failed to load post effect", e);
			}
		}

		shader.render(tickDelta);
		client.getFramebuffer().beginWrite(false);
	}
}