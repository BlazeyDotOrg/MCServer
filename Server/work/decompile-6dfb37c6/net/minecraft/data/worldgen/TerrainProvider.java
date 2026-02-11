package net.minecraft.data.worldgen;

import net.minecraft.util.BoundedFloatFunction;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.NoiseRouterData;

public class TerrainProvider {

    private static final float DEEP_OCEAN_CONTINENTALNESS = -0.51F;
    private static final float OCEAN_CONTINENTALNESS = -0.4F;
    private static final float PLAINS_CONTINENTALNESS = 0.1F;
    private static final float BEACH_CONTINENTALNESS = -0.15F;
    private static final BoundedFloatFunction<Float> NO_TRANSFORM = BoundedFloatFunction.IDENTITY;
    private static final BoundedFloatFunction<Float> AMPLIFIED_OFFSET = BoundedFloatFunction.createUnlimited((f) -> {
        return f < 0.0F ? f : f * 2.0F;
    });
    private static final BoundedFloatFunction<Float> AMPLIFIED_FACTOR = BoundedFloatFunction.createUnlimited((f) -> {
        return 1.25F - 6.25F / (f + 5.0F);
    });
    private static final BoundedFloatFunction<Float> AMPLIFIED_JAGGEDNESS = BoundedFloatFunction.createUnlimited((f) -> {
        return f * 2.0F;
    });

    public TerrainProvider() {}

    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> overworldOffset(I continents, I erosion, I ridges, boolean amplified) {
        BoundedFloatFunction<Float> boundedfloatfunction = amplified ? TerrainProvider.AMPLIFIED_OFFSET : TerrainProvider.NO_TRANSFORM;
        CubicSpline<C, I> cubicspline = buildErosionOffsetSpline(erosion, ridges, -0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, boundedfloatfunction);
        CubicSpline<C, I> cubicspline1 = buildErosionOffsetSpline(erosion, ridges, -0.1F, 0.03F, 0.1F, 0.1F, 0.01F, -0.03F, false, false, boundedfloatfunction);
        CubicSpline<C, I> cubicspline2 = buildErosionOffsetSpline(erosion, ridges, -0.1F, 0.03F, 0.1F, 0.7F, 0.01F, -0.03F, true, true, boundedfloatfunction);
        CubicSpline<C, I> cubicspline3 = buildErosionOffsetSpline(erosion, ridges, -0.05F, 0.03F, 0.1F, 1.0F, 0.01F, 0.01F, true, true, boundedfloatfunction);

        return CubicSpline.<C, I>builder(continents, boundedfloatfunction).addPoint(-1.1F, 0.044F).addPoint(-1.02F, -0.2222F).addPoint(-0.51F, -0.2222F).addPoint(-0.44F, -0.12F).addPoint(-0.18F, -0.12F).addPoint(-0.16F, cubicspline).addPoint(-0.15F, cubicspline).addPoint(-0.1F, cubicspline1).addPoint(0.25F, cubicspline2).addPoint(1.0F, cubicspline3).build();
    }

    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> overworldFactor(I continents, I erosion, I weirdness, I ridges, boolean amplified) {
        BoundedFloatFunction<Float> boundedfloatfunction = amplified ? TerrainProvider.AMPLIFIED_FACTOR : TerrainProvider.NO_TRANSFORM;

        return CubicSpline.<C, I>builder(continents, TerrainProvider.NO_TRANSFORM).addPoint(-0.19F, 3.95F).addPoint(-0.15F, getErosionFactor(erosion, weirdness, ridges, 6.25F, true, TerrainProvider.NO_TRANSFORM)).addPoint(-0.1F, getErosionFactor(erosion, weirdness, ridges, 5.47F, true, boundedfloatfunction)).addPoint(0.03F, getErosionFactor(erosion, weirdness, ridges, 5.08F, true, boundedfloatfunction)).addPoint(0.06F, getErosionFactor(erosion, weirdness, ridges, 4.69F, false, boundedfloatfunction)).build();
    }

    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> overworldJaggedness(I continents, I erosion, I weirdness, I ridges, boolean amplified) {
        BoundedFloatFunction<Float> boundedfloatfunction = amplified ? TerrainProvider.AMPLIFIED_JAGGEDNESS : TerrainProvider.NO_TRANSFORM;
        float f = 0.65F;

        return CubicSpline.<C, I>builder(continents, boundedfloatfunction).addPoint(-0.11F, 0.0F).addPoint(0.03F, buildErosionJaggednessSpline(erosion, weirdness, ridges, 1.0F, 0.5F, 0.0F, 0.0F, boundedfloatfunction)).addPoint(0.65F, buildErosionJaggednessSpline(erosion, weirdness, ridges, 1.0F, 1.0F, 1.0F, 0.0F, boundedfloatfunction)).build();
    }

    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildErosionJaggednessSpline(I erosion, I weirdness, I ridges, float jaggednessFactorAtPeakRidgeAndErosionIndex0, float jaggednessFactorAtPeakRidgeAndErosionIndex1, float jaggednessFactorAtHighRidgeAndErosionIndex0, float jaggednessFactorAtHighRidgeAndErosionIndex1, BoundedFloatFunction<Float> jaggednessTransformer) {
        float f4 = -0.5775F;
        CubicSpline<C, I> cubicspline = buildRidgeJaggednessSpline(weirdness, ridges, jaggednessFactorAtPeakRidgeAndErosionIndex0, jaggednessFactorAtHighRidgeAndErosionIndex0, jaggednessTransformer);
        CubicSpline<C, I> cubicspline1 = buildRidgeJaggednessSpline(weirdness, ridges, jaggednessFactorAtPeakRidgeAndErosionIndex1, jaggednessFactorAtHighRidgeAndErosionIndex1, jaggednessTransformer);

        return CubicSpline.<C, I>builder(erosion, jaggednessTransformer).addPoint(-1.0F, cubicspline).addPoint(-0.78F, cubicspline1).addPoint(-0.5775F, cubicspline1).addPoint(-0.375F, 0.0F).build();
    }

    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildRidgeJaggednessSpline(I weirdness, I ridges, float jaggednessFactorAtPeakRidge, float jaggednessFactorAtHighRidge, BoundedFloatFunction<Float> jaggednessTransformer) {
        float f2 = NoiseRouterData.peaksAndValleys(0.4F);
        float f3 = NoiseRouterData.peaksAndValleys(0.56666666F);
        float f4 = (f2 + f3) / 2.0F;
        CubicSpline.Builder<C, I> cubicspline_builder = CubicSpline.<C, I>builder(ridges, jaggednessTransformer);

        cubicspline_builder.addPoint(f2, 0.0F);
        if (jaggednessFactorAtHighRidge > 0.0F) {
            cubicspline_builder.addPoint(f4, buildWeirdnessJaggednessSpline(weirdness, jaggednessFactorAtHighRidge, jaggednessTransformer));
        } else {
            cubicspline_builder.addPoint(f4, 0.0F);
        }

        if (jaggednessFactorAtPeakRidge > 0.0F) {
            cubicspline_builder.addPoint(1.0F, buildWeirdnessJaggednessSpline(weirdness, jaggednessFactorAtPeakRidge, jaggednessTransformer));
        } else {
            cubicspline_builder.addPoint(1.0F, 0.0F);
        }

        return cubicspline_builder.build();
    }

    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildWeirdnessJaggednessSpline(I weirdness, float jaggednessFactor, BoundedFloatFunction<Float> jaggednessTransformer) {
        float f1 = 0.63F * jaggednessFactor;
        float f2 = 0.3F * jaggednessFactor;

        return CubicSpline.<C, I>builder(weirdness, jaggednessTransformer).addPoint(-0.01F, f1).addPoint(0.01F, f2).build();
    }

    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> getErosionFactor(I erosion, I weirdness, I ridges, float baseValue, boolean shatteredTerrain, BoundedFloatFunction<Float> factorTransformer) {
        CubicSpline<C, I> cubicspline = CubicSpline.<C, I>builder(weirdness, factorTransformer).addPoint(-0.2F, 6.3F).addPoint(0.2F, baseValue).build();
        CubicSpline.Builder<C, I> cubicspline_builder = CubicSpline.<C, I>builder(erosion, factorTransformer).addPoint(-0.6F, cubicspline).addPoint(-0.5F, CubicSpline.builder(weirdness, factorTransformer).addPoint(-0.05F, 6.3F).addPoint(0.05F, 2.67F).build()).addPoint(-0.35F, cubicspline).addPoint(-0.25F, cubicspline).addPoint(-0.1F, CubicSpline.builder(weirdness, factorTransformer).addPoint(-0.05F, 2.67F).addPoint(0.05F, 6.3F).build()).addPoint(0.03F, cubicspline);

        if (shatteredTerrain) {
            CubicSpline<C, I> cubicspline1 = CubicSpline.<C, I>builder(weirdness, factorTransformer).addPoint(0.0F, baseValue).addPoint(0.1F, 0.625F).build();
            CubicSpline<C, I> cubicspline2 = CubicSpline.<C, I>builder(ridges, factorTransformer).addPoint(-0.9F, baseValue).addPoint(-0.69F, cubicspline1).build();

            cubicspline_builder.addPoint(0.35F, baseValue).addPoint(0.45F, cubicspline2).addPoint(0.55F, cubicspline2).addPoint(0.62F, baseValue);
        } else {
            CubicSpline<C, I> cubicspline3 = CubicSpline.<C, I>builder(ridges, factorTransformer).addPoint(-0.7F, cubicspline).addPoint(-0.15F, 1.37F).build();
            CubicSpline<C, I> cubicspline4 = CubicSpline.<C, I>builder(ridges, factorTransformer).addPoint(0.45F, cubicspline).addPoint(0.7F, 1.56F).build();

            cubicspline_builder.addPoint(0.05F, cubicspline4).addPoint(0.4F, cubicspline4).addPoint(0.45F, cubicspline3).addPoint(0.55F, cubicspline3).addPoint(0.58F, baseValue);
        }

        return cubicspline_builder.build();
    }

    private static float calculateSlope(float y1, float y2, float x1, float x2) {
        return (y2 - y1) / (x2 - x1);
    }

    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildMountainRidgeSplineWithPoints(I ridges, float modulation, boolean saddle, BoundedFloatFunction<Float> offsetTransformer) {
        CubicSpline.Builder<C, I> cubicspline_builder = CubicSpline.<C, I>builder(ridges, offsetTransformer);
        float f1 = -0.7F;
        float f2 = -1.0F;
        float f3 = mountainContinentalness(-1.0F, modulation, -0.7F);
        float f4 = 1.0F;
        float f5 = mountainContinentalness(1.0F, modulation, -0.7F);
        float f6 = calculateMountainRidgeZeroContinentalnessPoint(modulation);
        float f7 = -0.65F;

        if (-0.65F < f6 && f6 < 1.0F) {
            float f8 = mountainContinentalness(-0.65F, modulation, -0.7F);
            float f9 = -0.75F;
            float f10 = mountainContinentalness(-0.75F, modulation, -0.7F);
            float f11 = calculateSlope(f3, f10, -1.0F, -0.75F);

            cubicspline_builder.addPoint(-1.0F, f3, f11);
            cubicspline_builder.addPoint(-0.75F, f10);
            cubicspline_builder.addPoint(-0.65F, f8);
            float f12 = mountainContinentalness(f6, modulation, -0.7F);
            float f13 = calculateSlope(f12, f5, f6, 1.0F);
            float f14 = 0.01F;

            cubicspline_builder.addPoint(f6 - 0.01F, f12);
            cubicspline_builder.addPoint(f6, f12, f13);
            cubicspline_builder.addPoint(1.0F, f5, f13);
        } else {
            float f15 = calculateSlope(f3, f5, -1.0F, 1.0F);

            if (saddle) {
                cubicspline_builder.addPoint(-1.0F, Math.max(0.2F, f3));
                cubicspline_builder.addPoint(0.0F, Mth.lerp(0.5F, f3, f5), f15);
            } else {
                cubicspline_builder.addPoint(-1.0F, f3, f15);
            }

            cubicspline_builder.addPoint(1.0F, f5, f15);
        }

        return cubicspline_builder.build();
    }

    private static float mountainContinentalness(float ridge, float modulation, float allowRiversBelow) {
        float f3 = 1.17F;
        float f4 = 0.46082947F;
        float f5 = 1.0F - (1.0F - modulation) * 0.5F;
        float f6 = 0.5F * (1.0F - modulation);
        float f7 = (ridge + 1.17F) * 0.46082947F;
        float f8 = f7 * f5 - f6;

        return ridge < allowRiversBelow ? Math.max(f8, -0.2222F) : Math.max(f8, 0.0F);
    }

    private static float calculateMountainRidgeZeroContinentalnessPoint(float modulation) {
        float f1 = 1.17F;
        float f2 = 0.46082947F;
        float f3 = 1.0F - (1.0F - modulation) * 0.5F;
        float f4 = 0.5F * (1.0F - modulation);

        return f4 / (0.46082947F * f3) - 1.17F;
    }

    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildErosionOffsetSpline(I erosion, I ridges, float lowValley, float hill, float tallHill, float mountainFactor, float plain, float swamp, boolean includeExtremeHills, boolean saddle, BoundedFloatFunction<Float> offsetTransformer) {
        float f6 = 0.6F;
        float f7 = 0.5F;
        float f8 = 0.5F;
        CubicSpline<C, I> cubicspline = buildMountainRidgeSplineWithPoints(ridges, Mth.lerp(mountainFactor, 0.6F, 1.5F), saddle, offsetTransformer);
        CubicSpline<C, I> cubicspline1 = buildMountainRidgeSplineWithPoints(ridges, Mth.lerp(mountainFactor, 0.6F, 1.0F), saddle, offsetTransformer);
        CubicSpline<C, I> cubicspline2 = buildMountainRidgeSplineWithPoints(ridges, mountainFactor, saddle, offsetTransformer);
        CubicSpline<C, I> cubicspline3 = ridgeSpline(ridges, lowValley - 0.15F, 0.5F * mountainFactor, Mth.lerp(0.5F, 0.5F, 0.5F) * mountainFactor, 0.5F * mountainFactor, 0.6F * mountainFactor, 0.5F, offsetTransformer);
        CubicSpline<C, I> cubicspline4 = ridgeSpline(ridges, lowValley, plain * mountainFactor, hill * mountainFactor, 0.5F * mountainFactor, 0.6F * mountainFactor, 0.5F, offsetTransformer);
        CubicSpline<C, I> cubicspline5 = ridgeSpline(ridges, lowValley, plain, plain, hill, tallHill, 0.5F, offsetTransformer);
        CubicSpline<C, I> cubicspline6 = ridgeSpline(ridges, lowValley, plain, plain, hill, tallHill, 0.5F, offsetTransformer);
        CubicSpline<C, I> cubicspline7 = CubicSpline.<C, I>builder(ridges, offsetTransformer).addPoint(-1.0F, lowValley).addPoint(-0.4F, cubicspline5).addPoint(0.0F, tallHill + 0.07F).build();
        CubicSpline<C, I> cubicspline8 = ridgeSpline(ridges, -0.02F, swamp, swamp, hill, tallHill, 0.0F, offsetTransformer);
        CubicSpline.Builder<C, I> cubicspline_builder = CubicSpline.<C, I>builder(erosion, offsetTransformer).addPoint(-0.85F, cubicspline).addPoint(-0.7F, cubicspline1).addPoint(-0.4F, cubicspline2).addPoint(-0.35F, cubicspline3).addPoint(-0.1F, cubicspline4).addPoint(0.2F, cubicspline5);

        if (includeExtremeHills) {
            cubicspline_builder.addPoint(0.4F, cubicspline6).addPoint(0.45F, cubicspline7).addPoint(0.55F, cubicspline7).addPoint(0.58F, cubicspline6);
        }

        cubicspline_builder.addPoint(0.7F, cubicspline8);
        return cubicspline_builder.build();
    }

    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> ridgeSpline(I ridges, float valley, float low, float mid, float high, float peaks, float minValleySteepness, BoundedFloatFunction<Float> offsetTransformer) {
        float f6 = Math.max(0.5F * (low - valley), minValleySteepness);
        float f7 = 5.0F * (mid - low);

        return CubicSpline.<C, I>builder(ridges, offsetTransformer).addPoint(-1.0F, valley, f6).addPoint(-0.4F, low, Math.min(f6, f7)).addPoint(0.0F, mid, f7).addPoint(0.4F, high, 2.0F * (high - mid)).addPoint(1.0F, peaks, 0.7F * (peaks - high)).build();
    }
}
