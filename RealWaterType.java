package ru.shabanin.realwater;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import org.joml.Vector3f;

import java.util.function.Consumer;

public class RealWaterType extends FluidType {
    // Альфа 0xB3 служит меткой для шейдера волн (rendertype_translucent.vsh)
    private static final int TINT = 0xB32A86C8;

    public RealWaterType() {
        super(Properties.create()
                .canSwim(true)
                .canDrown(true)
                .canExtinguish(true)
                .canHydrate(true)
                .supportsBoating(true)
                .fallDistanceModifier(0F)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY));
    }

    @Override
    public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
        consumer.accept(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return new ResourceLocation("minecraft", "block/water_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return new ResourceLocation("minecraft", "block/water_flow");
            }

            @Override
            public ResourceLocation getOverlayTexture() {
                return new ResourceLocation("minecraft", "block/water_overlay");
            }

            @Override
            public ResourceLocation getRenderOverlayTexture(Minecraft mc) {
                return new ResourceLocation("minecraft", "textures/misc/underwater.png");
            }

            @Override
            public int getTintColor() {
                return TINT;
            }

            @Override
            public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level,
                                           int renderDistance, float darkenWorldAmount, Vector3f color) {
                return new Vector3f(0.03F, 0.18F, 0.28F);
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance,
                                        float partialTick, float nearDistance, float farDistance, FogShape shape) {
                RenderSystem.setShaderFogStart(-4F);
                RenderSystem.setShaderFogEnd(32F);
            }
        });
    }
}
