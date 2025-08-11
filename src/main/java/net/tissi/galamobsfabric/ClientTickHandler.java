package net.tissi.galamobsfabric;

import com.mojang.datafixers.types.Type;
import net.fabricmc.fabric.api.client.rendering.v1.*;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.particle.EmitterParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ShulkerEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.text.Text;
import net.minecraft.entity.passive.TurtleEntity;
import net.minecraft.client.MinecraftClient;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.tissi.galamobsfabric.mixin.ParticleAccessor;
import net.tissi.galamobsfabric.mixin.ParticleManagerAccessor;
import java.util.Queue;
import java.util.ArrayList;

import static net.tissi.galamobsfabric.LineRenderer.drawBox;
import static net.tissi.galamobsfabric.LineRenderer.drawLine;

public class ClientTickHandler {

    private static boolean shellwiseWarpLoopEnabled = false;
    private static long lastWarpTime = 0;
    private static boolean inGalatea = false;
    public static int upper = 7000;
    public static int lower = 5000;
    private static int r = 6000;
    public static final ConcurrentHashMap<UUID, Vec3d> trackedShellwise = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<UUID, Vec3d> trackedHideonleaf = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<UUID, Vec3d> trackedJawbus = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<UUID, Vec3d> trackedInvibisug = new ConcurrentHashMap<>();
    public static final ArrayList<EmitterParticle> newEmitters = new ArrayList<>();
    public static final ArrayList<String> particles  = new ArrayList<>();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ClientTickHandler::onClientTick);
        WorldRenderEvents.LAST.register(ClientTickHandler::onRenderLevel);
        HudLayerRegistrationCallback.EVENT.register(ClientTickHandler::onRenderHud);
    }

    private static void onRenderHud(LayeredDrawerWrapper layeredDrawer) {
        layeredDrawer.attachLayerAfter(
                IdentifiedLayer.CROSSHAIR,
                Identifier.of("galamobs", "jawbus_layer"),
                (drawContext, tickCounter) -> {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc.player == null || mc.world == null || trackedJawbus.isEmpty() || !GalaMobsClient.jawbusEspEnabled) return;

                    TextRenderer font = mc.textRenderer;
                    String text = "LORD JAWBUS";
                    int screenW = mc.getWindow().getScaledWidth();
                    int screenH = mc.getWindow().getScaledHeight();

                    // Scale factor
                    float scale = 4.0f;

                    // Calculate scaled position so it still appears centered
                    int textWidth = font.getWidth(text);
                    float x = (screenW - (textWidth * scale)) / 2f;
                    float y = screenH / 4f;

                    // Push, scale, draw, pop
                    drawContext.getMatrices().push();
                    drawContext.getMatrices().scale(scale, scale, 1.0f);
                    drawContext.drawTextWithShadow(
                            font,
                            Text.literal(text),
                            (int)(x / scale), // divide coords by scale so scaling centers properly
                            (int)(y / scale),
                            0xFF55FF
                    );
                    drawContext.getMatrices().pop();
                }
        );
    }

    private static void onClientTick(MinecraftClient client) {
        ClientWorld world = client.world;

        if (client.player == null || world == null) return;

        ClientTickHandler.trackedShellwise.clear(); // Clear old positions
        ClientTickHandler.trackedHideonleaf.clear(); // Clear old positions
        ClientTickHandler.trackedJawbus.clear(); // Clear old positions
        ClientTickHandler.trackedInvibisug.clear(); // Clear old positions

        for (Entity e : world.getEntities()) {
            if (e instanceof TurtleEntity le) {
                ClientTickHandler.trackedShellwise.put(le.getUuid(), le.getPos());
            }
            if (e instanceof ShulkerEntity le) {
                ClientTickHandler.trackedHideonleaf.put(le.getUuid(), le.getPos());
            }
            if (e instanceof IronGolemEntity le) {
                ClientTickHandler.trackedJawbus.put(le.getUuid(), le.getPos());
            }
        }

        ParticleManagerAccessor accessor = (ParticleManagerAccessor) MinecraftClient.getInstance().particleManager;
        Map<ParticleTextureSheet, Queue<Particle>> particleMap = accessor.getParticlesMap();

        for (Queue<Particle> queue : particleMap.values()) {
            for (Particle p : queue) {
                particles.add(p.getClass().toString());
                if (p.getClass().getSimpleName().equals("class_657")) {
                    ParticleAccessor particleAcc = (ParticleAccessor) p;
                    Vec3d target = new Vec3d(particleAcc.getX(), particleAcc.getY(), particleAcc.getZ());
                    trackedInvibisug.put(UUID.randomUUID(),target);
                }
            }
        }

        //Particle: class_657 pet particle
//        Vec3d playerPos = client.player.getPos();
//
//        for (Queue<Particle> queue : particleMap.values()) {
//            for (Particle p : queue) {
//                ParticleAccessor particleAcc = (ParticleAccessor) p;
//                Vec3d particlePos = new Vec3d(particleAcc.getX(), particleAcc.getY(), particleAcc.getZ());
//
//                // Distance check: 2 blocks radius
//                if (particlePos.isInRange(playerPos, 1.0)) {
//                    String name = p.getClass().getSimpleName();
//                    client.player.sendMessage(Text.literal("Particle: " + name + " at " + particlePos), false);
//                }
//
//                // Keep your DamageParticle tracking
//                if (p.getClass().getSimpleName().equals("DamageParticle")) {
//                    trackedInvibisug.put(UUID.randomUUID(), particlePos);
//                }
//            }
//        }

    }

    private static void onRenderLevel(WorldRenderContext context) {
        // Your render logic here
        if (!GalaMobsClient.shellwiseEspEnabled && !GalaMobsClient.hideonleafEspEnabled && !GalaMobsClient.jawbusEspEnabled && !GalaMobsClient.invisibugEspEnabled) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        MatrixStack matrixStack = context.matrixStack();

        if (mc.player == null || mc.world == null || matrixStack == null) return;

        VertexConsumerProvider.Immediate buffer = mc.getBufferBuilders().getEntityVertexConsumers();
        Vec3d cameraPos = context.camera().getPos();

        if (GalaMobsClient.shellwiseEspEnabled) {
            for (Vec3d target : trackedShellwise.values()) {
                Vec3d lookStart = mc.player.getCameraPosVec(1.0f).add(mc.player.getRotationVec(1.0f).multiply(0.1));
                RGBAColour colour = new RGBAColour(0.8f, 0.0f,1.0f, 1.0f);
                drawLine(matrixStack, buffer, lookStart, target, cameraPos, colour);
                Vec3d boxVec = new Vec3d(1.2, 0.4, 1.2);
                if (GalaMobsClient.boxesEnabled) drawBox(matrixStack, buffer, target, cameraPos, boxVec, colour);
            }
        }

        if (GalaMobsClient.hideonleafEspEnabled) {
            for (Vec3d target : trackedHideonleaf.values()) {
                Vec3d lookStart = mc.player.getCameraPosVec(1.0f).add(mc.player.getRotationVec(1.0f).multiply(0.1));
                RGBAColour colour = new RGBAColour(0.66f, 1.0f,0.0f, 1.0f);
                drawLine(matrixStack, buffer, lookStart, target, cameraPos, colour);
                Vec3d boxVec = new Vec3d(1,1,1);
                if (GalaMobsClient.boxesEnabled) drawBox(matrixStack, buffer, target, cameraPos, boxVec, colour);
            }
        }

        if (GalaMobsClient.jawbusEspEnabled) {
            for (Vec3d target : trackedJawbus.values()) {
                Vec3d lookStart = mc.player.getCameraPosVec(1.0f).add(mc.player.getRotationVec(1.0f).multiply(0.1));
                RGBAColour colour = new RGBAColour(1.0f, 0.33f,1.0f, 1.0f);
                drawLine(matrixStack, buffer, lookStart, target, cameraPos, colour);
                Vec3d boxVec = new Vec3d(1.4,2.7,1.4);
                if (GalaMobsClient.boxesEnabled) drawBox(matrixStack, buffer, target, cameraPos, boxVec, colour);
            }
        }

        if (GalaMobsClient.invisibugEspEnabled) {
            for (Vec3d target : trackedInvibisug.values()) {
                Vec3d lookStart = mc.player.getCameraPosVec(1.0f).add(mc.player.getRotationVec(1.0f).multiply(0.1));
                RGBAColour colour = new RGBAColour(0.0f, 0.0f, 1.0f, 1.0f);
                drawLine(matrixStack, buffer, lookStart, target, cameraPos, colour);
                Vec3d boxVec = new Vec3d(0.5, 0.5, 0.5);
                if (GalaMobsClient.boxesEnabled) drawBox(matrixStack, buffer, target, cameraPos, boxVec, colour);
            }
        }
        // Important: finish drawing
        buffer.draw();
    }
}