package net.torocraft.toroquest.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.torocraft.toroquest.civilization.CivilizationType;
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
import net.torocraft.toroquest.entity.VampireBatEntity;
import net.torocraft.toroquest.network.ClientCivState;
import net.torocraft.toroquest.network.ModNetwork;

@Mod.EventBusSubscriber(modid = ToroQuest.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final ModelLayerLocation TORO = new ModelLayerLocation(new ResourceLocation(ToroQuest.MODID, "toro"), "main");
    public static final ModelLayerLocation EYE = new ModelLayerLocation(new ResourceLocation(ToroQuest.MODID, "monolith_eye"), "main");
    public static final ModelLayerLocation GUARD_LAYER = new ModelLayerLocation(new ResourceLocation(ToroQuest.MODID, "guard"), "main");
    public static final ModelLayerLocation MAGE_LAYER = new ModelLayerLocation(new ResourceLocation(ToroQuest.MODID, "mage"), "main");
    public static final ModelLayerLocation RAINBOW_LAYER = new ModelLayerLocation(new ResourceLocation(ToroQuest.MODID, "rainbow"), "main");
    public static final ModelLayerLocation BAT_LAYER = new ModelLayerLocation(new ResourceLocation(ToroQuest.MODID, "vampire_bat"), "main");
    public static final ModelLayerLocation BIPED_LAYER = new ModelLayerLocation(new ResourceLocation(ToroQuest.MODID, "biped"), "main");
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
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TORO, ToroModel::createBodyLayer);
        event.registerLayerDefinition(EYE, MonolithEyeModel::createBodyLayer);
        event.registerLayerDefinition(GUARD_LAYER, GuardModel::createBodyLayer);
        event.registerLayerDefinition(MAGE_LAYER, MageModel::createBodyLayer);
        event.registerLayerDefinition(RAINBOW_LAYER, RainbowModel::createBodyLayer);
        event.registerLayerDefinition(BAT_LAYER, VampireBatModel::createBodyLayer);
        event.registerLayerDefinition(BIPED_LAYER, () -> LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0), 64, 64));
    }

    @SubscribeEvent
    public static void client(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModMenus.LORD.get(), LordScreen::new));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GUARD.get(), ctx -> armored(ctx, new GuardModel(ctx.bakeLayer(GUARD_LAYER)), GUARD, 0.5f));
        event.registerEntityRenderer(ModEntities.LORD.get(), ctx -> armored(ctx, new HumanoidModel<LordEntity>(ctx.bakeLayer(BIPED_LAYER)), GUARD, 0.5f));
        event.registerEntityRenderer(ModEntities.SENTRY.get(), ctx -> armored(ctx, new HumanoidModel<SentryEntity>(ctx.bakeLayer(BIPED_LAYER)), SENTRY, 0.5f));
        event.registerEntityRenderer(ModEntities.RAINBOW_GUARD.get(), ctx -> armored(ctx, new RainbowModel<RainbowGuardEntity>(ctx.bakeLayer(RAINBOW_LAYER)), GUARD, 0.5f));
        event.registerEntityRenderer(ModEntities.RAINBOW_KING.get(), ctx -> new HumanoidMobRenderer<RainbowKingEntity, RainbowModel<RainbowKingEntity>>(ctx, new RainbowModel<>(ctx.bakeLayer(RAINBOW_LAYER)), 0.5f) {
            { addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)), new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)))); }
            @Override public ResourceLocation getTextureLocation(RainbowKingEntity entity) { return GUARD; }
            @Override protected void scale(RainbowKingEntity entity, PoseStack pose, float partial) { pose.scale(2f, 2f, 2f); }
        });
        event.registerEntityRenderer(ModEntities.MAGE.get(), ctx -> new HumanoidMobRenderer<MageEntity, MageModel>(ctx, new MageModel(ctx.bakeLayer(MAGE_LAYER)), 0.5f) {
            { addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR)), new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR)))); }
            @Override public ResourceLocation getTextureLocation(MageEntity entity) { return MAGE; }
            @Override protected void scale(MageEntity entity, PoseStack pose, float partial) { pose.scale(0.9375f, 0.9375f, 0.9375f); }
        });
        event.registerEntityRenderer(ModEntities.BAS.get(), ctx -> new HumanoidMobRenderer<BasEntity, HumanoidModel<BasEntity>>(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.SKELETON)), 0.5f) {
            @Override public ResourceLocation getTextureLocation(BasEntity entity) { return SKELETON; }
            @Override protected void scale(BasEntity entity, PoseStack pose, float partial) { pose.scale(2.5f, 3f, 2.5f); }
        });
        event.registerEntityRenderer(ModEntities.TORO.get(), ctx -> new MobRenderer<>(ctx, new ToroModel(ctx.bakeLayer(TORO)), 0.8f) {
            @Override public ResourceLocation getTextureLocation(ToroEntity entity) { return TORO_TEX; }
            @Override protected void scale(ToroEntity entity, PoseStack pose, float partial) {
                float size = entity.isBaby() ? 0.675f : 1.35f;
                pose.scale(size, size, size);
            }
        });
        event.registerEntityRenderer(ModEntities.MONOLITH_EYE.get(), ctx -> new MobRenderer<>(ctx, new MonolithEyeModel(ctx.bakeLayer(EYE)), 0.6f) {
            @Override public ResourceLocation getTextureLocation(MonolithEyeEntity entity) { return EYE_TEX; }
        });
        event.registerEntityRenderer(ModEntities.VAMPIRE_BAT.get(), ctx -> new MobRenderer<>(ctx, new VampireBatModel<VampireBatEntity>(ctx.bakeLayer(BAT_LAYER)), 0.25f) {
            @Override public ResourceLocation getTextureLocation(VampireBatEntity entity) { return BAT; }
            @Override protected void scale(VampireBatEntity entity, PoseStack pose, float partial) { pose.scale(0.5f, 0.5f, 0.5f); }
            @Override protected void setupRotations(VampireBatEntity entity, PoseStack pose, float age, float yaw, float partial) {
                pose.translate(0, Mth.cos(age * 0.3f) * 0.1f, 0);
                super.setupRotations(entity, pose, age, yaw, partial);
            }
        });
        event.registerEntityRenderer(ModEntities.FUGITIVE.get(), ctx -> new MobRenderer<>(ctx, new VillagerModel<FugitiveEntity>(ctx.bakeLayer(ModelLayers.VILLAGER)), 0.5f) {
            @Override public ResourceLocation getTextureLocation(FugitiveEntity entity) { return VILLAGER; }
            @Override protected void scale(FugitiveEntity entity, PoseStack pose, float partial) { pose.scale(0.9375f, 0.9375f, 0.9375f); }
        });
        event.registerEntityRenderer(ModEntities.TORCH_ARROW.get(), ctx -> new ArrowRenderer<net.torocraft.toroquest.entity.TorchArrow>(ctx) {
            private final ResourceLocation texture = new ResourceLocation(ToroQuest.MODID, "textures/entity/projectiles/torch_arrow.png");
            @Override public ResourceLocation getTextureLocation(net.torocraft.toroquest.entity.TorchArrow entity) { return texture; }
        });
        event.registerEntityRenderer(ModEntities.SHOPKEEPER.get(), ctx -> new MobRenderer<>(ctx, new VillagerModel<>(ctx.bakeLayer(ModelLayers.VILLAGER)), 0.5f) {
            @Override public ResourceLocation getTextureLocation(ShopkeeperEntity entity) { return VILLAGER; }
        });
    }

    private static <T extends Mob, M extends HumanoidModel<T>> HumanoidMobRenderer<T, M> armored(net.minecraft.client.renderer.entity.EntityRendererProvider.Context ctx, M model, ResourceLocation texture, float shadow) {
        HumanoidModel<T> inner = new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_INNER_ARMOR));
        HumanoidModel<T> outer = new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE_OUTER_ARMOR));
        return new HumanoidMobRenderer<>(ctx, model, shadow) {
            {
                addLayer(new HumanoidArmorLayer<>(this, inner, outer));
            }
            @Override
            public ResourceLocation getTextureLocation(T entity) {
                return texture;
            }
        };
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

        @SubscribeEvent
        public static void render(RenderGameOverlayEvent.Post event) {
            if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
            if (!ClientCivState.inside || ClientCivState.province == null || ClientCivState.province.isEmpty()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui) return;
            PoseStack pose = event.getMatrixStack();
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            int screenHeight = mc.getWindow().getGuiScaledHeight();
            int badgeX = screenWidth - 20;
            int badgeY = screenHeight - 5 - 27;
            int textRight = screenWidth - 5 - 20;
            drawRight(mc, pose, new net.minecraft.network.chat.TextComponent(ClientCivState.rep + " Rep"), textRight, badgeY, 0xFFFFFF);
            drawRight(mc, pose, ClientCivState.level().displayName(), textRight, badgeY + 10, 0xFFFFFF);
            drawRight(mc, pose, new net.minecraft.network.chat.TextComponent(ClientCivState.province), textRight, badgeY + 20, 0xFFFFFF);
            CivilizationType civ = ClientCivState.civ();
            if (civ == null) return;
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.setShaderTexture(0, ICONS);
            GuiComponent.blit(pose, badgeX - 2, badgeY, 0.0F, 96.0F, 20, 27, 256, 256);
            GuiComponent.blit(pose, badgeX, badgeY + 3, civ.badgeColumn() * 16.0F, 0.0F, 16, 16, 256, 256);
        }

        private static void drawRight(Minecraft mc, PoseStack pose, Component text, int right, int y, int color) {
            mc.font.drawShadow(pose, text, right - mc.font.width(text), y, color);
        }
    }
}
