package net.torocraft.toroquest.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.BipedRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.BipedArmorLayer;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.entity.model.VillagerModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ModMenus;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.entity.BasEntity;
import net.torocraft.toroquest.entity.FugitiveEntity;
import net.torocraft.toroquest.entity.GuardEntity;
import net.torocraft.toroquest.entity.LordEntity;
import net.torocraft.toroquest.entity.MageEntity;
import net.torocraft.toroquest.entity.MonolithEyeEntity;
import net.torocraft.toroquest.entity.RainbowGuardEntity;
import net.torocraft.toroquest.entity.RainbowKingEntity;
import net.torocraft.toroquest.entity.SentryEntity;
import net.torocraft.toroquest.entity.ShopkeeperEntity;
import net.torocraft.toroquest.entity.ToroEntity;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.entity.VampireBatEntity;
import net.torocraft.toroquest.network.ClientCivState;
import net.torocraft.toroquest.network.ModNetwork;

@Mod.EventBusSubscriber(modid = ToroQuest.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static final ResourceLocation GUARD = new ResourceLocation(ToroQuest.MODID, "textures/entity/guard/guard.png");
    private static final ResourceLocation SENTRY = new ResourceLocation(ToroQuest.MODID, "textures/entity/sentry/sentry.png");
    private static final ResourceLocation MAGE = new ResourceLocation(ToroQuest.MODID, "textures/entity/mage/mage.png");
    private static final ResourceLocation TORO_TEX = new ResourceLocation(ToroQuest.MODID, "textures/entity/toro/toro.png");
    private static final ResourceLocation EYE_TEX = new ResourceLocation(ToroQuest.MODID, "textures/entity/monolitheye.png");
    private static final ResourceLocation BAT = new ResourceLocation("textures/entity/bat.png");
    private static final ResourceLocation SKELETON = new ResourceLocation("textures/entity/skeleton/skeleton.png");
    private static final ResourceLocation VILLAGER = new ResourceLocation("textures/entity/villager/villager.png");

    private ClientSetup() {}

    @SubscribeEvent
    public static void client(FMLClientSetupEvent event) {
        // Forge copies RenderingRegistry into the render dispatcher before enqueueWork runs.
        // A renderer registered inside enqueueWork is absent, and drawing that entity NPEs.
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.GUARD.get(), GuardRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.LORD.get(), m -> new BipedTex<>(m, new SizedBiped<>(64), GUARD, 1F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.SENTRY.get(), m -> new BipedTex<>(m, new SizedBiped<>(64), SENTRY, 1F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.FUGITIVE.get(), FugitiveRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.RAINBOW_GUARD.get(), m -> new BipedTex<>(m, new RainbowModel<>(), GUARD, 1F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.RAINBOW_KING.get(), m -> new BipedTex<>(m, new RainbowModel<>(), GUARD, 2F));
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.MAGE.get(), MageRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.BAS.get(), BasRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.TORO.get(), ToroRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.MONOLITH_EYE.get(), EyeRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.VAMPIRE_BAT.get(), BatRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.SHOPKEEPER.get(), ShopRenderer::new);
        RenderingRegistry.registerEntityRenderingHandler(ModEntities.TORCH_ARROW.get(), manager -> new ArrowRenderer<net.torocraft.toroquest.entity.TorchArrow>(manager) {
            private final ResourceLocation texture = new ResourceLocation(ToroQuest.MODID, "textures/entity/projectiles/torch_arrow.png");
            @Override public ResourceLocation getTextureLocation(net.torocraft.toroquest.entity.TorchArrow entity) { return texture; }
        });
        event.enqueueWork(() -> ScreenManager.register(ModMenus.LORD.get(), LordScreen::new));
    }

    public static final class BipedTex<T extends net.minecraft.entity.MobEntity, M extends BipedModel<T>> extends BipedRenderer<T, M> {
        private final ResourceLocation texture;
        private final float scale;

        public BipedTex(EntityRendererManager manager, M model, ResourceLocation texture, float scale) {
            super(manager, model, 0.5F);
            this.texture = texture;
            this.scale = scale;
            addLayer(new BipedArmorLayer<>(this, new BipedModel<>(0.5F), new BipedModel<>(1.0F)));
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }

        @Override
        protected void scale(T entity, MatrixStack pose, float partial) {
            pose.scale(scale, scale, scale);
        }
    }

    public static final class GuardRenderer extends BipedRenderer<GuardEntity, GuardModel> {
        public GuardRenderer(EntityRendererManager manager) {
            super(manager, new GuardModel(), 0.5F);
            addLayer(new BipedArmorLayer<>(this, new BipedModel<>(0.5F), new BipedModel<>(1.0F)));
        }

        @Override
        public ResourceLocation getTextureLocation(GuardEntity entity) {
            return GUARD;
        }
    }

    public static final class MageRenderer extends BipedRenderer<MageEntity, MageModel> {
        public MageRenderer(EntityRendererManager manager) {
            super(manager, new MageModel(), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(MageEntity entity) {
            return MAGE;
        }

        @Override
        protected void scale(MageEntity entity, MatrixStack pose, float partial) {
            pose.scale(0.9375F, 0.9375F, 0.9375F);
        }
    }

    public static final class BasRenderer extends BipedRenderer<BasEntity, BipedModel<BasEntity>> {
        public BasRenderer(EntityRendererManager manager) {
            super(manager, new SkeletonBiped<>(), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(BasEntity entity) {
            return SKELETON;
        }

        @Override
        protected void scale(BasEntity entity, MatrixStack pose, float partial) {
            pose.scale(2.5F, 3F, 2.5F);
        }
    }

    public static final class ToroRenderer extends MobRenderer<ToroEntity, ToroModel> {
        public ToroRenderer(EntityRendererManager manager) {
            super(manager, new ToroModel(), 0.8F);
        }

        @Override
        public ResourceLocation getTextureLocation(ToroEntity entity) {
            return TORO_TEX;
        }

        @Override
        protected void scale(ToroEntity entity, MatrixStack pose, float partial) {
            float size = entity.isBaby() ? 0.675F : 1.35F;
            pose.scale(size, size, size);
        }
    }

    public static final class EyeRenderer extends MobRenderer<MonolithEyeEntity, MonolithEyeModel> {
        public EyeRenderer(EntityRendererManager manager) {
            super(manager, new MonolithEyeModel(), 0.6F);
        }

        @Override
        public ResourceLocation getTextureLocation(MonolithEyeEntity entity) {
            return EYE_TEX;
        }
    }

    public static final class BatRenderer extends MobRenderer<VampireBatEntity, VampireBatModel<VampireBatEntity>> {
        public BatRenderer(EntityRendererManager manager) {
            super(manager, new VampireBatModel<>(), 0.25F);
        }

        @Override
        public ResourceLocation getTextureLocation(VampireBatEntity entity) {
            return BAT;
        }

        @Override
        protected void scale(VampireBatEntity entity, MatrixStack pose, float partial) {
            pose.scale(0.5F, 0.5F, 0.5F);
        }

        @Override
        protected void setupRotations(VampireBatEntity entity, MatrixStack pose, float age, float yaw, float partial) {
            pose.translate(0, net.minecraft.util.math.MathHelper.cos(age * 0.3F) * 0.1F, 0);
            super.setupRotations(entity, pose, age, yaw, partial);
        }
    }

    public static final class FugitiveRenderer extends MobRenderer<FugitiveEntity, VillagerModel<FugitiveEntity>> {
        public FugitiveRenderer(EntityRendererManager manager) {
            super(manager, new VillagerModel<>(0.0F), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(FugitiveEntity entity) {
            return VILLAGER;
        }

        @Override
        protected void scale(FugitiveEntity entity, MatrixStack pose, float partial) {
            pose.scale(0.9375F, 0.9375F, 0.9375F);
        }
    }

    public static final class ShopRenderer extends MobRenderer<ShopkeeperEntity, VillagerModel<ShopkeeperEntity>> {
        public ShopRenderer(EntityRendererManager manager) {
            super(manager, new VillagerModel<>(0.0F), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(ShopkeeperEntity entity) {
            return VILLAGER;
        }

        @Override
        protected void scale(ShopkeeperEntity entity, MatrixStack pose, float partial) {
            pose.scale(0.9375F, 0.9375F, 0.9375F);
        }
    }

    @Mod.EventBusSubscriber(modid = ToroQuest.MODID, value = Dist.CLIENT)
    public static class Ride {
        private static boolean jumpWasDown;

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.START) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            boolean jump = mc.options.keyJump.isDown();
            if (jump && !jumpWasDown && mc.player.getVehicle() instanceof ToroEntity) {
                ((ToroEntity) mc.player.getVehicle()).tryMountedCharge();
                ModNetwork.sendCharge();
            }
            jumpWasDown = jump;
        }
    }

    @Mod.EventBusSubscriber(modid = ToroQuest.MODID, value = Dist.CLIENT)
    public static class Overlay {
        private static final ResourceLocation ICONS = new ResourceLocation("toroquest", "textures/gui/icons.png");
        private static final int BADGE_WIDTH = 20;
        private static final int BADGE_HEIGHT = 27;

        @SubscribeEvent
        public static void render(RenderGameOverlayEvent.Post event) {
            if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
            if (!ClientCivState.inside || ClientCivState.province == null || ClientCivState.province.isEmpty()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            MatrixStack pose = event.getMatrixStack();
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            int badgeX = screenWidth - BADGE_WIDTH;
            int badgeY = screenHeight - 5 - BADGE_HEIGHT;
            int textRight = screenWidth - 5 - BADGE_WIDTH;
            int textY = badgeY;
            drawRight(mc, pose, new net.minecraft.util.text.StringTextComponent(ClientCivState.rep + " Rep"), textRight, textY, 0xFFFFFF);
            drawRight(mc, pose, ClientCivState.level().displayName(), textRight, textY + 10, 0xFFFFFF);
            drawRight(mc, pose, new net.minecraft.util.text.StringTextComponent(ClientCivState.province), textRight, textY + 20, 0xFFFFFF);
            CivilizationType civ = ClientCivState.civ();
            if (civ == null) return;
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            mc.getTextureManager().bind(ICONS);
            AbstractGui.blit(pose, badgeX - 2, badgeY, 0.0F, 96.0F, 20, 27, 256, 256);
            AbstractGui.blit(pose, badgeX, badgeY + 3, civ.badgeColumn() * 16.0F, 0.0F, 16, 16, 256, 256);
            RenderSystem.disableBlend();
        }

        private static void drawRight(Minecraft mc, MatrixStack pose, ITextComponent text, int right, int y, int color) {
            mc.font.drawShadow(pose, text, right - mc.font.width(text), y, color);
        }
    }
}
