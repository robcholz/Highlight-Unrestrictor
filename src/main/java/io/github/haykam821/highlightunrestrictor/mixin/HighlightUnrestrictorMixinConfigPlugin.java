package io.github.haykam821.highlightunrestrictor.mixin;

import com.google.common.base.Predicates;
import net.fabricmc.loader.api.*;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public class HighlightUnrestrictorMixinConfigPlugin implements IMixinConfigPlugin {
    private static final String MIXIN_CLASS_PREFIX = "io.github.haykam821.highlightunrestrictor.mixin.";

    private static final Predicate<Version> IS_1_16 = createVersionCompatibility(">=1.16");

    private static boolean isCorrectVersionAndMixin(Version version, String mixinClass) {
        if (IS_1_16.test(version)) {
            return isMixinClass("MinecraftClientMixin", mixinClass);
        }

        return false;
    }

    private static boolean isMixinClass(String expected, String actual) {
        return actual.equals(MIXIN_CLASS_PREFIX + expected);
    }

    private static Predicate<Version> createVersionCompatibility(String versionRange) {
        try {
            return VersionPredicate.parse(versionRange);
        } catch (VersionParsingException exception) {
            return Predicates.alwaysFalse();
        }
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClass, String mixinClass) {
        Optional<ModContainer> container = FabricLoader.getInstance().getModContainer("minecraft");

        if (container.isPresent()) {
            Version version = container.get().getMetadata().getVersion();
            if (version instanceof SemanticVersion) {
                if (isCorrectVersionAndMixin(version, mixinClass)) {
                    return true;
                }
            }
        }

        return isMixinClass("PlayerEntityMixin", mixinClass);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
