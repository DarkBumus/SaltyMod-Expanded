package darkbum.saltymod.mixins.late.minecraftforge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import darkbum.saltymod.block.BlockSaltGrass;
import net.minecraft.block.Block;
import net.minecraft.client.particle.EntityDiggingFX;

import static darkbum.saltymod.common.config.ModConfigurationVanillaChanges.*;

@Mixin(EntityDiggingFX.class)
public abstract class MixinEntityDiggingFX {

    @Redirect(
        method = "applyRenderColor",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;getRenderColor(I)I"
        ),
        require = 1
    )
    private int applyRenderColor(Block block, int metadata) {
        if (changeSaltGrassParticles && block instanceof BlockSaltGrass) {
            return 0xFFFFFF;
        }

        return block.getRenderColor(metadata);
    }
}
