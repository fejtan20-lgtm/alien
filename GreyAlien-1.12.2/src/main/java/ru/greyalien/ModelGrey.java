package ru.greyalien;

import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;

public class ModelGrey extends ModelPlayer {
    public ModelGrey() {
        super(0.0F, false);

        bipedHead = part(0, 0, 0, 0, 0);
        box(bipedHead, -5, -11, -4.5F, 10, 6, 9);
        box(bipedHead, -4, -12, -3.5F, 8, 1, 7);
        box(bipedHead, -4, -5, -4.0F, 8, 2, 7);
        box(bipedHead, -3, -3, -3.5F, 6, 2, 6);
        box(bipedHead, -2, -1, -3.0F, 4, 1, 4);
        eye(-2.4F, 0.45F);
        eye(2.4F, -0.45F);
        ModelRenderer mouth = part(44, 56, 0, 0, 0);
        mouth.addBox(-1.0F, -2.2F, -3.7F, 2, 1, 1, -0.2F);
        bipedHead.addChild(mouth);

        bipedBody = part(0, 16, 0, 0, 0);
        box(bipedBody, -3, 0, -1.5F, 6, 6, 3);
        box(bipedBody, -2, 6, -1.0F, 4, 6, 2);

        bipedRightArm = arm(-5, 0);
        bipedLeftArm = arm(5, -2);
        bipedRightLeg = leg(-1.9F);
        bipedLeftLeg = leg(1.9F);

        bipedHeadwear = part(0, 0, 0, 0, 0);
        bipedBodyWear = part(0, 0, 0, 0, 0);
        bipedRightArmwear = part(0, 0, 0, 0, 0);
        bipedLeftArmwear = part(0, 0, 0, 0, 0);
        bipedRightLegwear = part(0, 0, 0, 0, 0);
        bipedLeftLegwear = part(0, 0, 0, 0, 0);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z) {
        ModelRenderer r = new ModelRenderer(this, u, v);
        r.setRotationPoint(x, y, z);
        return r;
    }

    private void box(ModelRenderer r, float x, float y, float z, int w, int h, int d) {
        r.addBox(x, y, z, w, h, d);
    }

    private void eye(float x, float angle) {
        ModelRenderer eye = part(44, 44, x, -5.5F, -4.6F);
        eye.addBox(-2.0F, -1.0F, -0.5F, 4, 2, 1);
        eye.addBox(-1.0F, -1.5F, -0.4F, 2, 3, 1);
        eye.rotateAngleZ = angle;
        bipedHead.addChild(eye);
    }

    private ModelRenderer arm(float pivot, float offset) {
        ModelRenderer r = part(24, 16, pivot, 2, 0);
        box(r, offset, -2, -1, 2, 14, 2);
        box(r, offset - 0.5F, 12, -0.5F, 1, 3, 1);
        box(r, offset + 1.5F, 12, -0.5F, 1, 3, 1);
        box(r, offset + 0.5F, 12, -0.5F, 1, 4, 1);
        return r;
    }

    private ModelRenderer leg(float pivot) {
        ModelRenderer r = part(0, 32, pivot, 12, 0);
        box(r, -1, 0, -1, 2, 12, 2);
        box(r, -1, 11, -3, 2, 1, 2);
        return r;
    }
}
