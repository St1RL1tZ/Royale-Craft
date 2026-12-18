package royalecraft.client;

import royalecraft.RoyaleCraftMod;
import royalecraft.entity.ModEntityTypes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.api.distmarker.Dist;

/**
 * Клиентская часть мода: рендеры сущностей (простые кубики с текстурами)
 * и HUD эликсира на экране. Всё регистрируется через события (мод- и
 * Forge-шина), только на клиенте.
 */
public class ModClientSetup {

    private static ModelLayerLocation layer(String name) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(RoyaleCraftMod.MOD_ID, name), "main");
    }

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(RoyaleCraftMod.MOD_ID, "textures/" + path);
    }

    private static LayerDefinition box(float width, float height, float depth) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("box",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-width * 8.0F, 0.0F, -depth * 8.0F,
                                width * 16.0F, height * 16.0F, depth * 16.0F, new CubeDeformation(0.0F)),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    /** Регистрация рендереров и моделей — мод-шина, только клиент. */
    @EventBusSubscriber(modid = RoyaleCraftMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class RenderSetup {

        @SubscribeEvent
        public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(layer("knight"), () -> box(0.6F, 1.8F, 0.6F));
            event.registerLayerDefinition(layer("archer"), () -> box(0.6F, 1.8F, 0.6F));
            event.registerLayerDefinition(layer("giant"), () -> box(1.4F, 3.2F, 1.4F));
            event.registerLayerDefinition(layer("goblin"), () -> box(0.5F, 1.6F, 0.5F));
            event.registerLayerDefinition(layer("spear_goblin"), () -> box(0.5F, 1.6F, 0.5F));
            event.registerLayerDefinition(layer("minion"), () -> box(0.4F, 0.8F, 0.4F));
            event.registerLayerDefinition(layer("mini_pekka"), () -> box(0.8F, 2.2F, 0.8F));
            event.registerLayerDefinition(layer("valkyrie"), () -> box(0.7F, 2.0F, 0.7F));
            event.registerLayerDefinition(layer("skeleton"), () -> box(0.4F, 0.8F, 0.4F));
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            regMob(event, ModEntityTypes.KNIGHT.get(), "knight", "entity/knight.png", 0.6F);
            regMob(event, ModEntityTypes.ARCHER.get(), "archer", "entity/archer.png", 0.6F);
            regMob(event, ModEntityTypes.GIANT.get(), "giant", "entity/giant.png", 1.4F);
            regMob(event, ModEntityTypes.GOBLIN.get(), "goblin", "entity/goblin.png", 0.5F);
            regMob(event, ModEntityTypes.SPEAR_GOBLIN.get(), "spear_goblin", "entity/spear_goblin.png", 0.5F);
            regMob(event, ModEntityTypes.MINION.get(), "minion", "entity/minion.png", 0.4F);
            regMob(event, ModEntityTypes.MINI_PEKKA.get(), "mini_pekka", "entity/mini_pekka.png", 0.8F);
            regMob(event, ModEntityTypes.VALKYRIE.get(), "valkyrie", "entity/valkyrie.png", 0.7F);
            regMob(event, ModEntityTypes.SKELETON_ROYALE.get(), "skeleton", "entity/skeleton.png", 0.4F);

            // Снаряды рендерятся ванильным способом как предметы
            event.registerEntityRenderer(ModEntityTypes.CANNONBALL.get(), ThrownItemRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.FIREBALL.get(), ThrownItemRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SPELL_ARROW.get(), ThrownItemRenderer::new);
        }

        private static <T extends Mob> void regMob(EntityRenderersEvent.RegisterRenderers event,
                                                   EntityType<T> type, String layerName, String texturePath,
                                                   float shadowRadius) {
            event.registerEntityRenderer(type, ctx -> new BoxEntityRenderer<>(ctx,
                    ctx.bakeLayer(layer(layerName)), tex(texturePath), shadowRadius));
        }
    }

    /** Простая кубическая модель для любой сущности (MVP). */
    public static class BoxModel<T extends Entity> extends EntityModel<T> {
        private final ModelPart root;

        public BoxModel(ModelPart root) {
            this.root = root;
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                                   int color) {
            this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
        }
    }

    /** Рендер живой сущности-кубика. */
    public static class BoxEntityRenderer<T extends Mob> extends MobRenderer<T, BoxModel<T>> {
        private final ResourceLocation texture;

        public BoxEntityRenderer(EntityRendererProvider.Context context, ModelPart part,
                                 ResourceLocation texture, float shadowRadius) {
            super(context, new BoxModel<>(part), shadowRadius);
            this.texture = texture;
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }
    }

    /**
     * HUD эликсира над инвентарной панелью.
     * Временно отключён: нужно подтвердить точное имя события рендера HUD
     * в этой сборке Forge (см. tools/ci_probe.sh, секция «События рендера оверлеев»).
     */
    @EventBusSubscriber(modid = RoyaleCraftMod.MOD_ID, bus = EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ElixirHud {

        @SubscribeEvent
        public static void onRenderGui(RenderGuiOverlayEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.font == null) {
                return;
            }

            int elixir = royalecraft.util.ElixirHelper.getElixir(mc.player);
            int max = royalecraft.util.ElixirHelper.MAX_ELIXIR;

            int x = 10;
            int y = mc.getWindow().getGuiScaledHeight() - 60;
            int width = 44;
            int height = 8;

            GuiGraphics g = event.getGuiGraphics();
            g.fill(x, y, x + width, y + height, 0x7F000000);
            int fill = (int) ((double) elixir / max * width);
            if (fill > 0) {
                g.fill(x, y, x + fill, y + height, 0xFFFF4080);
            }
            g.drawString(mc.font, Component.literal("Эликсир: " + elixir + "/" + max),
                    x, y - 10, 0xFFFFFF, false);
        }
    }
}
