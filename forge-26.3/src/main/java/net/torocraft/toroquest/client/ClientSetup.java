package net.torocraft.toroquest.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.gui.screens.MenuScreens;
import net.torocraft.toroquest.civilization.CivilizationType;
import net.torocraft.toroquest.ModEntities;
import net.torocraft.toroquest.ModMenus;
import net.torocraft.toroquest.ToroQuest;
import net.torocraft.toroquest.entity.ToroEntity;
import net.torocraft.toroquest.network.ClientCivState;
import net.torocraft.toroquest.network.ModNetwork;

@Mod.EventBusSubscriber(modid = ToroQuest.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private static final Identifier GUARD = Identifier.fromNamespaceAndPath(ToroQuest.MODID, "textures/entity/guard/guard.png");
    private static final Identifier SENTRY = Identifier.fromNamespaceAndPath(ToroQuest.MODID, "textures/entity/sentry/sentry.png");
    private static final Identifier MAGE = Identifier.fromNamespaceAndPath(ToroQuest.MODID, "textures/entity/mage/mage.png");
    private static final Identifier EYE_TEX = Identifier.fromNamespaceAndPath(ToroQuest.MODID, "textures/entity/monolitheye.png");
    private static final Identifier BAT = Identifier.withDefaultNamespace("textures/entity/bat.png");
    private static final Identifier SKELETON = Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
    private static final Identifier VILLAGER = Identifier.withDefaultNamespace("textures/entity/villager/villager.png");

    private static boolean jumpWasDown;

    private ClientSetup() {}

    @SubscribeEvent
    public static void client(FMLClientSetupEvent event) {
        TickEvent.ClientTickEvent.Pre.BUS.addListener(ClientSetup::rideTick);
        event.enqueueWork(() -> MenuScreens.register(ModMenus.LORD.get(), LordScreen::new));
    }

    private static void rideTick(TickEvent.ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean jump = mc.options.keyJump.isDown();
        if (jump && !jumpWasDown && mc.player.getVehicle() instanceof ToroEntity toro) {
            toro.tryMountedCharge();
            ModNetwork.sendCharge();
        }
        jumpWasDown = jump;
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ToroRenderer.LAYER, ToroModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GUARD.get(), ctx -> new TqRenderer<>(ctx, GUARD));
        event.registerEntityRenderer(ModEntities.LORD.get(), ctx -> new TqRenderer<>(ctx, GUARD));
        event.registerEntityRenderer(ModEntities.SENTRY.get(), ctx -> new TqRenderer<>(ctx, SENTRY));
        event.registerEntityRenderer(ModEntities.FUGITIVE.get(), ctx -> new TqRenderer<>(ctx, GUARD));
        event.registerEntityRenderer(ModEntities.RAINBOW_GUARD.get(), ctx -> new TqRenderer<>(ctx, GUARD));
        event.registerEntityRenderer(ModEntities.RAINBOW_KING.get(), ctx -> new TqRenderer<>(ctx, GUARD));
        event.registerEntityRenderer(ModEntities.MAGE.get(), ctx -> new TqRenderer<>(ctx, MAGE));
        event.registerEntityRenderer(ModEntities.BAS.get(), ctx -> new TqRenderer<>(ctx, SKELETON));
        event.registerEntityRenderer(ModEntities.TORO.get(), ToroRenderer::new);
        event.registerEntityRenderer(ModEntities.MONOLITH_EYE.get(), ctx -> new TqRenderer<>(ctx, EYE_TEX));
        event.registerEntityRenderer(ModEntities.VAMPIRE_BAT.get(), ctx -> new TqRenderer<>(ctx, BAT));
        event.registerEntityRenderer(ModEntities.SHOPKEEPER.get(), ctx -> new TqRenderer<>(ctx, VILLAGER));
    }

    public static final class TqState extends HumanoidRenderState {
        public Identifier texture = Identifier.parse("minecraft:missingno");
    }

    public static final class TqRenderer<T extends Mob> extends HumanoidMobRenderer<T, TqState, HumanoidModel<TqState>> {
        private final Identifier texture;

        public TqRenderer(EntityRendererProvider.Context context, Identifier texture) {
            super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
            this.texture = texture;
            this.addLayer(new HumanoidArmorLayer<>(
                    this,
                    ArmorModelSet.bake(ModelLayers.PLAYER_ARMOR, context.getModelSet(), HumanoidModel::new),
                    context.getEquipmentRenderer()));
        }

        @Override
        public TqState createRenderState() {
            return new TqState();
        }

        @Override
        public void extractRenderState(T entity, TqState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            state.texture = texture;
        }

        @Override
        public Identifier getTextureLocation(TqState state) {
            return state.texture;
        }
    }

    @SubscribeEvent
    public static void overlay(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().addAbove(
                Identifier.fromNamespaceAndPath(ToroQuest.MODID, "civ"),
                ForgeLayeredDraw.HOTBAR_AND_DECOS,
                (graphics, tracker) -> {
                    if (!ClientCivState.inside || ClientCivState.province == null || ClientCivState.province.isEmpty()) return;
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null) return;
                    int screenWidth = mc.getWindow().getGuiScaledWidth();
                    int screenHeight = mc.getWindow().getGuiScaledHeight();
                    int badgeX = screenWidth - 20;
                    int badgeY = screenHeight - 5 - 27;
                    int textRight = screenWidth - 5 - 20;
                    net.minecraft.network.chat.Component rep = net.minecraft.network.chat.Component.literal(ClientCivState.rep + " Rep");
                    net.minecraft.network.chat.Component level = ClientCivState.level().displayName();
                    net.minecraft.network.chat.Component province = net.minecraft.network.chat.Component.literal(ClientCivState.province);
                    graphics.text(mc.font, rep, textRight - mc.font.width(rep), badgeY, 0xFFFFFF, true);
                    graphics.text(mc.font, level, textRight - mc.font.width(level), badgeY + 10, 0xFFFFFF, true);
                    graphics.text(mc.font, province, textRight - mc.font.width(province), badgeY + 20, 0xFFFFFF, true);
                    CivilizationType civ = ClientCivState.civ();
                    if (civ == null) return;
                    Identifier icons = Identifier.fromNamespaceAndPath(ToroQuest.MODID, "textures/gui/icons.png");
                    graphics.blit(icons, badgeX - 2, badgeY, 0, 96, 20, 27, 256, 256);
                    graphics.blit(icons, badgeX, badgeY + 3, civ.badgeColumn() * 16, 0, 16, 16, 256, 256);
                });
    }
}
