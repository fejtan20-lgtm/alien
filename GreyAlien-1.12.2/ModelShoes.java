package ru.greyalien;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;

public class ModelShoes extends ModelBiped {
    public static final ModelShoes INSTANCE = new ModelShoes();

    private ModelShoes() {
        super(0.0F, 0.0F, 64, 64);
        bipedRightLeg = shoe(-1.9F);
        bipedLeftLeg = shoe(1.9F);
    }

    private ModelRenderer shoe(float x) {
        ModelRenderer r = new ModelRenderer(this, 0, 0);
        r.setRotationPoint(x, 12, 0);
        r.setTextureOffset(0, 0).addBox(-1.5F, 6.0F, -1.5F, 3, 5, 3, 0.2F);
        r.setTextureOffset(0, 16).addBox(-1.5F, 9.0F, -4.0F, 3, 2, 3, 0.15F);
        r.setTextureOffset(0, 32).addBox(-2.0F, 11.0F, -4.5F, 4, 1, 7);
        return r;
    }
}
