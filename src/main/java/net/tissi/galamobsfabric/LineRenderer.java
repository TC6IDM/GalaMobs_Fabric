package net.tissi.galamobsfabric;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public class LineRenderer {
    public static void drawLine(MatrixStack matrixStack, VertexConsumerProvider vertexConsumers, Vec3d from, Vec3d to, Vec3d cameraPos, RGBAColour colour) {

        VertexConsumer builder = vertexConsumers.getBuffer(RenderLayer.LINES);
        Matrix4f matrix = matrixStack.peek().getPositionMatrix();

        builder.vertex(matrix,
                        (float) (from.x - cameraPos.x),
                        (float) (from.y - cameraPos.y),
                        (float) (from.z - cameraPos.z))
                .color(colour.r, colour.g, colour.b, colour.a)
                .normal(0, 1, 0);

        builder.vertex(matrix,
                        (float) (to.x - cameraPos.x),
                        (float) (to.y - cameraPos.y),
                        (float) (to.z - cameraPos.z))
                .color(colour.r, colour.g, colour.b, colour.a)
                .normal(0, 1, 0);
    }

    public static void drawBox(MatrixStack matrices, VertexConsumerProvider consumers, Vec3d middle, Vec3d cameraPos, Vec3d boxVec, RGBAColour colour) {

        double xlen = boxVec.x;
        double ylen = boxVec.y;
        double zlen = boxVec.z;

        // Back bottom left corner
        Vec3d backBottomLeft = new Vec3d(middle.x - xlen / 2, middle.y, middle.z - zlen / 2);
        // Opposite front top right corner
        Vec3d frontTopRight = new Vec3d(backBottomLeft.x + xlen, backBottomLeft.y + ylen, backBottomLeft.z + zlen);

        Vec3d backBottomRight = new Vec3d(backBottomLeft.x, backBottomLeft.y, backBottomLeft.z + zlen);
        Vec3d backTopLeft = new Vec3d(backBottomLeft.x, backBottomLeft.y + ylen, backBottomLeft.z);
        Vec3d frontBottomLeft = new Vec3d(backBottomLeft.x + xlen, backBottomLeft.y, backBottomLeft.z);

        Vec3d frontTopLeft = new Vec3d(frontTopRight.x, frontTopRight.y, frontTopRight.z - zlen);
        Vec3d frontBottomRight = new Vec3d(frontTopRight.x, frontTopRight.y - ylen, frontTopRight.z);
        Vec3d backTopRight = new Vec3d(frontTopRight.x - xlen, frontTopRight.y, frontTopRight.z);

        drawLine(matrices, consumers, backBottomLeft, backBottomRight, cameraPos,colour);
        drawLine(matrices, consumers, backBottomLeft, backTopLeft, cameraPos, colour);
        drawLine(matrices, consumers, backBottomLeft, frontBottomLeft, cameraPos, colour);

        drawLine(matrices, consumers, frontTopRight, frontTopLeft, cameraPos, colour);
        drawLine(matrices, consumers, frontTopRight, frontBottomRight, cameraPos, colour);
        drawLine(matrices, consumers, frontTopRight, backTopRight, cameraPos, colour);

        drawLine(matrices, consumers, frontBottomLeft, frontTopLeft, cameraPos, colour);
        drawLine(matrices, consumers, frontTopLeft, backTopLeft, cameraPos, colour);
        drawLine(matrices, consumers, backTopLeft, backTopRight, cameraPos, colour);
        drawLine(matrices, consumers, backTopRight, backBottomRight, cameraPos, colour);
        drawLine(matrices, consumers, backBottomRight, frontBottomRight, cameraPos, colour);
        drawLine(matrices, consumers, frontBottomRight, frontBottomLeft, cameraPos, colour);
    }

}
