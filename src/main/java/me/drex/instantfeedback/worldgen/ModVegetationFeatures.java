package me.drex.instantfeedback.worldgen;

import com.google.common.collect.ImmutableList;
import me.drex.instantfeedback.InstantFeedback;
import me.drex.instantfeedback.block.CarvedPalePumpkinBlock;
import me.drex.instantfeedback.block.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.TreePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.BlockPileFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.RandomSelectorFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.DarkOakFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.CreakingHeartDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.PaleMossDecorator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.OptionalInt;

public class ModVegetationFeatures {

    public static final ResourceKey<Feature> PATCH_PALE_PUMPKIN = ResourceKey.create(Registries.FEATURE, InstantFeedback.id("patch_pale_pumpkin"));
    public static final ResourceKey<Feature> PALE_VEGETATION = ResourceKey.create(Registries.FEATURE, InstantFeedback.id("pale_vegetation"));
    public static final ResourceKey<Feature> FALLEN_PALE_OAK_CREAKING = ResourceKey.create(Registries.FEATURE, InstantFeedback.id("fallen_pale_oak_creaking"));
    public static final ResourceKey<Feature> PALE_GARDEN_VEGETATION = ResourceKey.create(Registries.FEATURE, InstantFeedback.id("pale_garden_vegetation"));
    public static final ResourceKey<Feature> LEAF_LITTER = ResourceKey.create(Registries.FEATURE, InstantFeedback.id("leaf_litter"));

    public static void bootstrap(BootstrapContext<Feature> bootstrapContext) {
        HolderGetter<PlacedFeature> placedFeatures = bootstrapContext.lookup(Registries.PLACED_FEATURE);
        Holder<PlacedFeature> paleOakChecked = placedFeatures.getOrThrow(TreePlacements.PALE_OAK_CHECKED);
        Holder<PlacedFeature> paleOakCreakingChecked = placedFeatures.getOrThrow(TreePlacements.PALE_OAK_CREAKING_CHECKED);
        Holder<PlacedFeature> fallenPaleOakCreakingChecked = placedFeatures.getOrThrow(ModVegetationPlacements.FALLEN_PALE_OAK_CREAKING);

        bootstrapContext.register(
            PATCH_PALE_PUMPKIN,
            new BlockPileFeature(
                Holder.direct(new WeightedStateProvider(
                    WeightedList.<BlockState>builder()
                        .add(ModBlocks.PALE_PUMPKIN.defaultBlockState(), 20)
                        .add(ModBlocks.CARVED_PALE_PUMPKIN.defaultBlockState().setValue(CarvedPalePumpkinBlock.FACING, Direction.NORTH), 1)
                        .add(ModBlocks.CARVED_PALE_PUMPKIN.defaultBlockState().setValue(CarvedPalePumpkinBlock.FACING, Direction.EAST), 1)
                        .add(ModBlocks.CARVED_PALE_PUMPKIN.defaultBlockState().setValue(CarvedPalePumpkinBlock.FACING, Direction.SOUTH), 1)
                        .add(ModBlocks.CARVED_PALE_PUMPKIN.defaultBlockState().setValue(CarvedPalePumpkinBlock.FACING, Direction.WEST), 1)
                ))
            )
        );

        var belowTrunkProvider = bootstrapContext.lookup(Registries.BLOCK_STATE_PROVIDER).getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
        bootstrapContext.register(
            PALE_VEGETATION,
            new SimpleBlockFeature(
                new WeightedStateProvider(
                    WeightedList.<BlockState>builder()
                        .add(ModBlocks.PALE_ROSE.defaultBlockState(), 1)
                        .add(ModBlocks.PALE_BUSH.defaultBlockState(), 5)
                        .add(ModBlocks.TALL_PALE_BUSH.defaultBlockState(), 5)
                        .add(Blocks.PALE_MOSS_CARPET.defaultBlockState(), 10)
                )
            )
        );

        bootstrapContext.register(
            FALLEN_PALE_OAK_CREAKING,
            new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.PALE_OAK_LOG),
                new FallenDarkOakTrunkPlacer(6, 2, 1),
                BlockStateProvider.of(Blocks.PALE_OAK_LEAVES),
                new DarkOakFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty()),
                belowTrunkProvider
            )
                .decorators(ImmutableList.of(new PaleMossDecorator(0.25F, 0.8F, 0.8F), new CreakingHeartDecorator(1.0F)))
                .ignoreVines()
                .build()
        );

        bootstrapContext.register(
            PALE_GARDEN_VEGETATION,
            new RandomSelectorFeature(
                List.of(
                    new WeightedPlacedFeature(paleOakCreakingChecked, 0.2F),
                    new WeightedPlacedFeature(paleOakChecked, 0.8F),
                    new WeightedPlacedFeature(fallenPaleOakCreakingChecked, 0.8F)
                ),
                paleOakChecked
            )
        );

        bootstrapContext.register(
            LEAF_LITTER,
            new SimpleBlockFeature(new WeightedStateProvider(VegetationFeatures.leafLitterPatchBuilder(1, 3)))
        );
    }

}
