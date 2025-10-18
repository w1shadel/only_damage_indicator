package com.Maxwell.damage_indicator.Misc;

import com.Maxwell.damage_indicator.Damage_indicator;
import com.Maxwell.damage_indicator.Config.ModConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Mod.EventBusSubscriber(modid = Damage_indicator.MODID, value = Dist.CLIENT)
public class ClientEvents {
    private static class DamageIndicator {
        private final Vec3 sourcePos;
        private final float relativeAngle;
        private final long creationTime;
        public DamageIndicator(Vec3 sourcePos, float relativeAngle) {
            this.sourcePos = sourcePos;
            this.relativeAngle = relativeAngle;
            this.creationTime = System.currentTimeMillis();
        }
    }
    private static final List<DamageIndicator> activeIndicators = new CopyOnWriteArrayList<>();
    private static int lastHurtTime = 0;
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        int currentHurtTime = mc.player.hurtTime;
        if (currentHurtTime > lastHurtTime) {
            findAttackerAndAddIndicator(mc.player);
        }
        lastHurtTime = currentHurtTime;
    }
    private static void findAttackerAndAddIndicator(Player player) {
        double searchRadius = 999.0;
        Optional<Entity> attackerCandidate = player.level().getEntities(player, player.getBoundingBox().inflate(searchRadius))
                .stream()
                .filter(entity -> entity instanceof LivingEntity && entity != player && !entity.isAlliedTo(player))
                .min((e1, e2) -> Float.compare((float) player.distanceToSqr(e1), (float) player.distanceToSqr(e2)));
        attackerCandidate.ifPresent(ClientEvents::addDamageIndicator);
    }


    public static void addDamageIndicator(Entity attacker) {
        if (Minecraft.getInstance().player == null) return;
        Player player = Minecraft.getInstance().player;
        Vec3 attackerPos = attacker.getEyePosition();

        float relativeAngle = calculateRelativeAngle(player, attackerPos);
        activeIndicators.add(new DamageIndicator(attackerPos, relativeAngle));
    }

    private static float calculateRelativeAngle(Player player, Vec3 attackerPos) {
        Vec3 vectorToAttacker = attackerPos.subtract(player.getEyePosition());
        float playerYaw = player.getYRot();
        float attackAngle = (float) Math.toDegrees(Mth.atan2(vectorToAttacker.z, vectorToAttacker.x)) - 90.0f;
        return Mth.wrapDegrees(attackAngle - playerYaw);
    }
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (!ModConfig.Client.ENABLE_3D_DAMAGE_INDICATOR.get() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || activeIndicators.isEmpty())
            return;
        render3dDamageIndicators(event.getPoseStack());
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (activeIndicators.isEmpty() || !ModConfig.Client.ENABLE_2D_DAMAGE_INDICATOR.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;
        GuiGraphics guiGraphics = event.getGuiGraphics();
        PoseStack poseStack = guiGraphics.pose();
        long currentTime = System.currentTimeMillis();
        int duration = 20 * 50;
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        float centerX = screenWidth / 2.0f;
        float centerY = screenHeight / 2.0f;
        float radius = ModConfig.Client.DAMAGE_2D_INDICATOR_DISTANCE.get().floatValue();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        activeIndicators.removeIf(indicator -> (currentTime - indicator.creationTime) > duration);
        activeIndicators.forEach(indicator -> {
            long age = currentTime - indicator.creationTime;
            poseStack.pushPose();
            float angleRad = (float) Math.toRadians(indicator.relativeAngle);
            float indicatorX = centerX + (float) Math.sin(angleRad) * radius;
            float indicatorY = centerY - (float) Math.cos(angleRad) * radius;
            poseStack.translate(indicatorX, indicatorY, 0);
            poseStack.mulPose(Axis.ZP.rotation(angleRad));
            Matrix4f matrix = poseStack.last().pose();
            float alpha = 1.0F - ((float) age / duration);
            int a = (int) (Mth.clamp(alpha, 0, 1) * 200);
            int r = 255, g = 20, b = 20;
            float size = ModConfig.Client.DAMAGE_2D_INDICATOR_SIZE.get().floatValue();
            Vec3 p1_top = new Vec3(0, -size, 0);
            Vec3 p2_left = new Vec3(-size * 0.7f, size * 0.7f, 0);
            Vec3 p3_right = new Vec3(size * 0.7f, size * 0.7f, 0);
            drawTriangle(bufferBuilder, matrix, p1_top, p2_left, p3_right, r, g, b, a);

            poseStack.popPose();
        });
        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void render3dDamageIndicators(PoseStack poseStack) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        Vec3 cameraPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        long currentTime = System.currentTimeMillis();
        int duration = 20 * 50;
        VertexConsumer vertexConsumer = buffer.getBuffer(EXRenderType.SPOT_MARKER_TRIANGLE);
        activeIndicators.forEach(indicator -> {
            long age = currentTime - indicator.creationTime;
            if (age > duration) return;
            poseStack.pushPose();
            poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            Vec3 offsetFromConfig = new Vec3(
                    ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_X.get(),
                    ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_Y.get(),
                    ModConfig.Client.DAMAGE_3D_INDICATOR_OFFSET_Z.get()
            );
            Vec3 indicatorOriginPos = player.position().add(offsetFromConfig);
            Vec3 direction = indicator.sourcePos.subtract(indicatorOriginPos);
            float indicatorDistance = ModConfig.Client.DAMAGE_3D_INDICATOR_DISTANCE.get().floatValue();
            Vec3 indicatorPos = indicatorOriginPos.add(direction.normalize().scale(indicatorDistance));
            poseStack.translate(indicatorPos.x, indicatorPos.y, indicatorPos.z);
            float yaw = (float) Mth.atan2(direction.x, direction.z);
            poseStack.mulPose(Axis.YP.rotation(yaw));
            double horizontalDistance = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
            float pitch = (float) Mth.atan2(-direction.y, horizontalDistance);
            poseStack.mulPose(Axis.XP.rotation(pitch));
            Matrix4f matrix = poseStack.last().pose();
            float alpha = 1.0F - ((float) age / duration);
            int r = 255, g = 20, b = 20;
            int a = (int) (alpha * 200);
            float size = ModConfig.Client.DAMAGE_3D_INDICATOR_SIZE.get().floatValue();
            float width = size * 0.4f;
            Vec3 p1 = new Vec3(0, 0, size / 2);
            Vec3 p2 = new Vec3(-width, 0, -size / 2);
            Vec3 p3 = new Vec3(width, 0, -size / 2);
            drawTriangle(vertexConsumer, matrix, p1, p2, p3, r, g, b, a);
            poseStack.popPose();
        });
    }

    private static void drawTriangle(VertexConsumer c, Matrix4f m, Vec3 p1, Vec3 p2, Vec3 p3, int r, int g, int b, int a) {
        c.vertex(m, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, a).endVertex();
        c.vertex(m, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, a).endVertex();
        c.vertex(m, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, a).endVertex();
    }
}