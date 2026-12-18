package royalecraft.client;

import royalecraft.RoyaleCraftMod;
import royalecraft.entity.ModEntityTypes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.model.CuboidDeformation;
import net.minecraft.client.renderer.model.ModelPart;
import net.minecraft.client.renderer.model.ModelPartBuilder;
import net.minecraft.client.renderer.model.PartDefinition;
import net.minecraft.client.renderer.model.PartPose;
import net.minecraft.core.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.entity.EntityRenderers;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.api.distmarker.Dist;

import org.joml.Matrix4f;

/**
 * Клиентская часть мода: рендеры сущностей (простые кубики с текстурами)
 * и HUD эликсира на экране.
 */
@OnlyIn(Dist.CLIENT)
public class ModClientSetup {
    public static void init() {
        ResourceLocation knightTex = tex("entity/knight.png");
        ResourceLocation archerTex = tex("entity/archer.png");
        ResourceLocation giantTex = tex("entity/giant.png");
        ResourceLocation goblinTex = tex("entity/goblin.png");
        ResourceLocation spearGoblinTex = tex("entity/spear_goblin.png");
        ResourceLocation minionTex = tex("entity/minion.png");
        ResourceLocation miniPekkaTex = tex("entity/mini_pekka.png");
        ResourceLocation valkyrieTex = tex("entity/valkyrie.png");
        ResourceLocation skeletonTex = tex("entity/skeleton.png");
        ResourceLocation cannonballTex = tex("entity/cannonball.png");
        ResourceLocation fireballTex = tex("entity/fireball.png");
        ResourceLocation arrowTex = tex("entity/arrow.png");

        EntityRenderers.register(ModEntityTypes.KNIGHT.get(),
                ctx -> new BoxEntityRenderer<>(ctx, knightTex, 0.6F));
        EntityRenderers.register(ModEntityTypes.ARCHER.get(),
                ctx -> new BoxEntityRenderer<>(ctx, archerTex, 0.6F));
        EntityRenderers.register(ModEntityTypes.GIANT.get(),
                ctx -> new BoxEntityRenderer<>(ctx, giantTex, 1.4F));
        EntityRenderers.register(ModEntityTypes.GOBLIN.get(),
                ctx -> new BoxEntityRenderer<>(ctx, goblinTex, 0.5F));
        EntityRenderers.register(ModEntityTypes.SPEAR_GOBLIN.get(),
                ctx -> new BoxEntityRenderer<>(ctx, spearGoblinTex, 0.5F));
        EntityRenderers.register(ModEntityTypes.MINION.get(),
                ctx -> new BoxEntityRenderer<>(ctx, minionTex, 0.4F));
        EntityRenderers.register(ModEntityTypes.MINI_PEKKA.get(),
                ctx -> new BoxEntityRenderer<>(ctx, miniPekkaTex, 0.8F));
        EntityRenderers.register(ModEntityTypes.VALKYRIE.get(),
                ctx -> new BoxEntityRenderer<>(ctx, valkyrieTex, 0.7F));
        EntityRenderers.register(ModEntityTypes.SKELETON_ROYALE.get(),
                ctx -> new BoxEntityRenderer<>(ctx, skeletonTex, 0.4F));

        EntityRenderers.register(ModEntityTypes.CANNONBALL.get(),
                ctx -> new ProjectileRenderer<>(ctx, cannonballTex, 0.25F));
        EntityRenderers.register(ModEntityTypes.FIREBALL.get(),
                ctx -> new ProjectileRenderer<>(ctx, fireballTex, 0.3F));
        EntityRenderers.register(ModEntityTypes.SPELL_ARROW.get(),
                ctx -> new ProjectileRenderer<>(ctx, arrowTex, 0.2F));

        MinecraftForge.EVENT_BUS.register(new ElixirHud());
    }

    private static ResourceLocation tex(String path) {
        return new ResourceLocation(RoyaleCraftMod.MOD_ID, "textures/" + path);
    }

    /** Простая кубическая модель для любой сущности (MVP). */
    public static class BoxModel<T extends Entity> extends net.minecraft.client.renderer.entity.EntityModel<T> {
        private final ModelPart part;
        private final ResourceLocation texture;

        public BoxModel(float width, float height, float depth, ResourceLocation texture) {
            PartDefinition root = PartDefinition.empty();
            PartDefinition box = root.addOrReplaceChild("box",
                    ModelPartBuilder.create()
                            .addCuboid("mesh", -width / 2.0F, 0.0F, -depth / 2.0F,
                                    width, height, depth, 0.0F, 0.0F, CuboidDeformation.NONE),
                    PartPose.ZERO);
            this.part = box;
            this.texture = texture;
        }

        @Override
        public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                              float netHeadYaw, float headPitch) {
        }

        @Override
        public void renderToBuffer(net.minecraft.world.level.renderer.PoseStack stack,
                                   MultiBufferSource buffer, int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
            this.part.render(stack, buffer.getBuffer(RenderType.entityCutout(this.texture)),
                    packedLight, packedOverlay, red, green, blue, alpha);
        }
    }

    /** Рендер живой сущности-кубика. */
    public static class BoxEntityRenderer<T extends LivingEntity> extends MobRenderer<T, BoxModel<T>> {
        private final ResourceLocation texture;

        public BoxEntityRenderer(EntityRendererProvider.Context context, ResourceLocation texture, float shadowRadius) {
            super(context, new BoxModel<>(shadowRadius, shadowRadius * 2.5F, shadowRadius, texture), shadowRadius);
            this.texture = texture;
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }
    }

    /** Рендер снаряда-кубика. */
    public static class ProjectileRenderer<T extends Entity> extends EntityRenderer<T> {
        private final BoxModel<T> model;
        private final ResourceLocation texture;

        public ProjectileRenderer(EntityRendererProvider.Context context, ResourceLocation texture, float shadowRadius) {
            super(context);
            this.texture = texture;
            this.shadowRadius = shadowRadius;
            this.model = new BoxModel<>(shadowRadius, shadowRadius, shadowRadius, texture);
        }

        @Override
        public void render(T entity, float yaw, float partialTicks,
                           net.minecraft.world.level.renderer.PoseStack stack,
                           MultiBufferSource buffer, int packedLight) {
            stack.pushPose();
            this.model.renderToBuffer(stack, buffer, packedLight, OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, 1.0F);
            stack.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return texture;
        }
    }

    /** HUD эликсира над инвентарной панелью. */
    public static class ElixirHud {
        @SubscribeEvent
        public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.font == null) {
                return;
            }

            int elixir = royalecraft.util.ElixirHelper.getElixir(mc.player);
            int max = royalecraft.util.ElixirHelper.MAX_ELIXIR;

            int x = 10;
            int y = mc.getWindow().getHeight() - 60;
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
