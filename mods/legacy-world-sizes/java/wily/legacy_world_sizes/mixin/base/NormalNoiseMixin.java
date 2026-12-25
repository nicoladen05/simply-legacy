package wily.legacy_world_sizes.mixin.base;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import wily.legacy_world_sizes.util.LegacyBiomeScale;

/**
 * 26.3 computes the octaves once, when the registry entry is decoded, so the biome scale can't be changed through
 * the first octave getter anymore. The noise is created from a copy with the adjusted base octave instead.
 */
@Mixin(NormalNoise.class)
public class NormalNoiseMixin implements LegacyBiomeScale.OctaveFunctionHolder {
    @Shadow @Final private NormalNoise.Parameters parameters;

    @Unique
    private volatile LegacyBiomeScale.OctaveFunction lws$octaveFunction = i -> i;

    @Override
    public LegacyBiomeScale.OctaveFunction getOctaveFunction() {
        return lws$octaveFunction;
    }

    @Override
    public void setOctaveFunction(LegacyBiomeScale.OctaveFunction octaveFunction) {
        this.lws$octaveFunction = octaveFunction;
    }

    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private void createWithAdjustedOctave(RandomSource random, CallbackInfoReturnable<Noise> cir) {
        int octave = lws$octaveFunction.apply(parameters.baseOctave());
        if (octave != parameters.baseOctave())
            cir.setReturnValue(new NormalNoise(new NormalNoise.Parameters(parameters.baseAmplitude(), octave, parameters.octaveCount(), parameters.normalize(), parameters.amplitudeModifiers())).create(random));
    }
}
