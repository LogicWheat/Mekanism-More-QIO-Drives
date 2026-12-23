package dev.qiodrive.gametest;

import dev.qiodrive.QIODrive;
import dev.qiodrive.config.QIODrivesConfig;
import dev.qiodrive.port.FluidFilter;
import dev.qiodrive.port.FluidFilterHolder;
import dev.qiodrive.port.FluidPortSpeedAccess;
import dev.qiodrive.qio.FluidFrequencyStorage;
import dev.qiodrive.qio.FluidQIO;
import dev.qiodrive.qio.SingleStoredFluidHandler;
import dev.qiodrive.qio.ChemicalFrequencyStorage;
import dev.qiodrive.qio.ChemicalQIO;
import dev.qiodrive.port.ChemicalFilter;
import dev.qiodrive.port.ChemicalFilterHolder;
import dev.qiodrive.port.ChemicalPortRouting;
import dev.qiodrive.storage.ChemicalDriveContents;
import dev.qiodrive.storage.ChemicalDriveItem;
import dev.qiodrive.storage.ChemicalDriveTier;
import dev.qiodrive.storage.ChemicalStoragePolicy;
import dev.qiodrive.storage.StoredChemical;
import dev.qiodrive.storage.RadioactiveDriveItem;
import dev.qiodrive.upgrade.ChemicalDriveUpgradeRecipe;
import dev.qiodrive.redstone.RedstoneAdapterFilterDisplay;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.tile.TileEntityChemicalTank;
import mekanism.common.attachments.FilterAware;
import mekanism.common.content.qio.filter.QIOItemStackFilter;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.capabilities.Capabilities;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import dev.qiodrive.registry.ModDataComponents;
import dev.qiodrive.registry.ModCreativeTabs;
import dev.qiodrive.registry.ModItems;
import dev.qiodrive.registry.ModRecipes;
import dev.qiodrive.storage.FluidDriveContents;
import dev.qiodrive.storage.FluidDriveItem;
import dev.qiodrive.storage.FluidDriveTier;
import dev.qiodrive.storage.FluidKey;
import dev.qiodrive.storage.StoredFluid;
import dev.qiodrive.upgrade.FluidDriveUpgradeRecipe;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Locale;
import mekanism.api.Action;
import mekanism.api.Upgrade;
import mekanism.api.security.SecurityMode;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.lib.frequency.Frequency.FrequencyIdentity;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tile.TileEntityFluidTank;
import mekanism.common.tile.qio.TileEntityQIOExporter;
import mekanism.common.tile.qio.TileEntityQIOImporter;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
import mekanism.common.tile.qio.TileEntityQIORedstoneAdapter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import mekanism.api.RelativeSide;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

@GameTestHolder(QIODrive.MOD_ID)
@PrefixGameTestTemplate(false)
public final class QIODriveGameTests {
    private static final UUID TEST_PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000021");
    private static final BlockPos ARRAY_POS = new BlockPos(0, 1, 0);

    private QIODriveGameTests() {
    }

    private static FrequencyIdentity identity(String name) {
        return new FrequencyIdentity(name, SecurityMode.PUBLIC, null);
    }

    private static QIOFrequency createFrequency(GameTestHelper helper, String name) {
        FrequencyIdentity id = identity(name);
        FrequencyType.QIO.getManager(null, SecurityMode.PUBLIC).getOrCreateFrequency(id, null);
        TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
        array.getFrequencyComponent().setFrequencyFromData(FrequencyType.QIO, id, TEST_PLAYER);
        QIOFrequency frequency = array.getQIOFrequency();
        if (frequency == null) {
            helper.fail("QIO frequency was not created");
        }
        return frequency;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static void checkEquals(GameTestHelper helper, long expected, long actual, String message) {
        if (expected != actual) {
            helper.fail(message + ": expected " + expected + " but was " + actual);
        }
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void storageLifecycleAndSerialization(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_FLUID_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_lifecycle");
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            check(helper, storage != null, "fluid storage missing from QIO frequency");
            checkEquals(helper, 1, storage.getDriveCount(), "drive count");
            checkEquals(helper, FluidDriveTier.BASE.getCapacityMb(), storage.getTotalCapacity(), "base fluid capacity");
            checkEquals(helper, FluidDriveTier.BASE.getTypeCapacity(), storage.getTypeCapacity(), "base type capacity");

            FluidStack water = new FluidStack(Fluids.WATER, 1);
            FluidStack lava = new FluidStack(Fluids.LAVA, 1);
            checkEquals(helper, 1_000, storage.insert(water, 1_000, Action.EXECUTE), "insert water");
            checkEquals(helper, 1_000, storage.getStored(water), "stored water");
            checkEquals(helper, 400, storage.extract(water, 400, Action.SIMULATE), "simulate extraction");
            checkEquals(helper, 1_000, storage.getTotalAmount(), "simulation must not mutate");
            checkEquals(helper, 500, storage.insert(lava, 500, Action.EXECUTE), "insert lava");
            checkEquals(helper, 600, storage.extract(water, 600, Action.EXECUTE), "extract water");
            checkEquals(helper, 400, storage.getStored(water), "water remainder");
            checkEquals(helper, 500, storage.getStored(lava), "lava amount");
            checkEquals(helper, 2, storage.getTypeCount(), "fluid type count");

            ItemStack liveStack = array.getDriveSlots().get(0).getStack();
            FluidDriveItem liveItem = (FluidDriveItem) liveStack.getItem();
            FluidDriveContents liveContents = liveItem.getContents(liveStack);
            checkEquals(helper, 2, liveContents.uuidAmounts().size(), "fluid UUID index entry count");
            checkEquals(helper, 900, liveItem.getStoredAmount(liveStack), "contents persisted on item stack");
            CompoundTag encoded = (CompoundTag) liveStack.save(helper.getLevel().registryAccess());
            ItemStack decoded = ItemStack.parseOptional(helper.getLevel().registryAccess(), encoded);
            check(helper, decoded.getItem() instanceof FluidDriveItem, "stack codec did not preserve item");
            checkEquals(helper, 900, ((FluidDriveItem) decoded.getItem()).getStoredAmount(decoded), "stack codec round-trip");
            FluidDriveContents decodedContents = ((FluidDriveItem) decoded.getItem()).getContents(decoded);
            checkEquals(helper, 2, decodedContents.uuidAmounts().size(), "UUID index survived item serialization");
            checkEquals(helper, 400, decodedContents.asMap().get(FluidKey.of(water)).amount(),
                    "water component survived serialization");

            ItemStack removed = liveStack;
            array.getDriveSlots().get(0).setStack(ItemStack.EMPTY);
            checkEquals(helper, 0, storage.getDriveCount(), "drive removed from frequency");
            checkEquals(helper, 0, storage.getTotalCapacity(), "capacity removed with drive");
            checkEquals(helper, 900, liveItem.getStoredAmount(removed), "contents survive pulling drive out");

            array.getDriveSlots().get(0).setStack(removed);
            checkEquals(helper, 1, storage.getDriveCount(), "drive reinserted");
            checkEquals(helper, 400, storage.getStored(water), "water restored after reinsertion");
            checkEquals(helper, 500, storage.getStored(lava), "lava restored after reinsertion");
            checkEquals(helper, FluidDriveTier.BASE.getCapacityMb(), storage.getTotalCapacity(), "capacity restored with drive");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void longAmountsAndLosslessUpgrade(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.SUPERMASSIVE_QIO_FLUID_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_long");
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            checkEquals(helper, FluidDriveTier.SUPERMASSIVE.getCapacityMb(), storage.getTotalCapacity(), "supermassive capacity");
            checkEquals(helper, FluidDriveTier.SUPERMASSIVE.getTypeCapacity(), storage.getTypeCapacity(), "supermassive type capacity");
            FluidStack water = new FluidStack(Fluids.WATER, 1);
            FluidStack lava = new FluidStack(Fluids.LAVA, 1);
            checkEquals(helper, 5_000_000_000L, storage.insert(water, 5_000_000_000L, Action.EXECUTE), "multi-int water insert");
            checkEquals(helper, 3_000_000_000L, storage.insert(lava, 3_000_000_000L, Action.EXECUTE), "multi-int lava insert");
            checkEquals(helper, 2_500_000_000L, storage.extract(water, 2_500_000_000L, Action.SIMULATE), "long simulate extract");
            checkEquals(helper, 2_500_000_000L, storage.extract(water, 2_500_000_000L, Action.EXECUTE), "long execute extract");
            checkEquals(helper, 2_500_000_000L, storage.getStored(water), "remaining water long");
            checkEquals(helper, 3_000_000_000L, storage.getStored(lava), "remaining lava long");
            checkEquals(helper, 5_500_000_000L, storage.getTotalAmount(), "total long");

            // Upgrade a filled base drive using the same assemble() path as crafting.
            FluidStack baseWater = new FluidStack(Fluids.WATER, 1);
            FluidStack baseLava = new FluidStack(Fluids.LAVA, 1);
            FluidDriveContents originalContents = new FluidDriveContents(List.of(
                    new StoredFluid(FluidKey.of(baseWater), 10_000_000L),
                    new StoredFluid(FluidKey.of(baseLava), 5_500_000L)));
            ItemStack base = new ItemStack(ModItems.QIO_FLUID_DRIVE.get());
            base.set(ModDataComponents.FLUID_CONTENTS.get(), originalContents);
            Ingredient ingredient = Ingredient.of(ModItems.QIO_FLUID_DRIVE.get());
            ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of('P', ingredient), "P");
            ItemStack output = new ItemStack(ModItems.HYPER_DENSE_QIO_FLUID_DRIVE.get());
            FluidDriveUpgradeRecipe recipe = new FluidDriveUpgradeRecipe("", CraftingBookCategory.MISC, pattern, output, true);
            ItemStack upgraded = recipe.assemble(CraftingInput.of(1, 1, List.of(base)), helper.getLevel().registryAccess());
            check(helper, upgraded.getItem() == ModItems.HYPER_DENSE_QIO_FLUID_DRIVE.get(), "upgrade output item");
            FluidDriveContents after = ((FluidDriveItem) upgraded.getItem()).getContents(upgraded);
            checkEquals(helper, 15_500_000L, after.totalAmount(), "upgrade preserved total fluid");
            checkEquals(helper, 2, after.typeCount(), "upgrade preserved fluid types");
            checkEquals(helper, 10_000_000L, after.asMap().get(FluidKey.of(baseWater)).amount(), "upgrade preserved water");
            checkEquals(helper, 5_500_000L, after.asMap().get(FluidKey.of(baseLava)).amount(), "upgrade preserved lava");
            checkEquals(helper, FluidDriveTier.HYPER_DENSE.getCapacityMb(), ((FluidDriveItem) upgraded.getItem()).getFluidTier().getCapacityMb(),
                    "upgraded tier capacity");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void qioPortFluidRoutingAndFilters(GameTestHelper helper) {
        BlockPos importTankPos = new BlockPos(4, 1, 0);
        BlockPos importerPos = new BlockPos(5, 1, 0);
        BlockPos exportTankPos = new BlockPos(4, 1, 3);
        BlockPos exporterPos = new BlockPos(5, 1, 3);
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.setBlock(importTankPos, MekanismBlocks.BASIC_FLUID_TANK.get().defaultBlockState());
        helper.setBlock(importerPos, Attribute.setFacing(MekanismBlocks.QIO_IMPORTER.get().defaultBlockState(), Direction.EAST));
        helper.setBlock(exportTankPos, MekanismBlocks.BASIC_FLUID_TANK.get().defaultBlockState());
        helper.setBlock(exporterPos, Attribute.setFacing(MekanismBlocks.QIO_EXPORTER.get().defaultBlockState(), Direction.EAST));
        HolderLookup.Provider registries = helper.getLevel().registryAccess();

        helper.runAfterDelay(3, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_FLUID_DRIVE.get()));
            FrequencyIdentity id = identity("qio_drives_ports");
            FrequencyType.QIO.getManager(null, SecurityMode.PUBLIC).getOrCreateFrequency(id, null);
            array.getFrequencyComponent().setFrequencyFromData(FrequencyType.QIO, id, TEST_PLAYER);
            TileEntityQIOImporter importer = helper.getBlockEntity(importerPos);
            importer.getFrequencyComponent().setFrequencyFromData(FrequencyType.QIO, id, TEST_PLAYER);
            FluidPortSpeedAccess speed = (FluidPortSpeedAccess) importer;
            checkEquals(helper, 1_000, speed.qioFluidDrive$getFluidBudgetMb(), "unupgraded fluid budget");
            checkEquals(helper, 2, importer.getComponent().addUpgrades(Upgrade.SPEED, 2), "installed Speed upgrades");
            checkEquals(helper, 4_000, speed.qioFluidDrive$getFluidBudgetMb(), "fluid budget with 2 Speed upgrades");
            checkEquals(helper, 6, importer.getComponent().addUpgrades(Upgrade.SPEED, 6), "installed remaining Speed upgrades");
            checkEquals(helper, 256_000, speed.qioFluidDrive$getFluidBudgetMb(), "fluid budget with 8 Speed upgrades");
            // Exporter is deliberately left without a frequency for the first stage.
            TileEntityFluidTank importTank = helper.getBlockEntity(importTankPos);
            // A basic Mekanism fluid tank holds exactly one bucket.
            FluidStack remainder = importTank.insertFluid(new FluidStack(Fluids.WATER, 1_000), null, Action.EXECUTE);
            check(helper, remainder.isEmpty(), "failed to seed source tank: " + remainder);
            checkEquals(helper, 1_000, importTank.fluidTank.getFluidAmount(), "source tank seed amount");
        });

        helper.runAfterDelay(48, () -> {
            TileEntityQIOImporter importer = helper.getBlockEntity(importerPos);
            TileEntityFluidTank importTank = helper.getBlockEntity(importTankPos);
            QIOFrequency frequency = importer.getQIOFrequency();
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            check(helper, storage != null && storage.hasDrives(), "importer frequency lacks fluid drive");
            checkEquals(helper, 0, importTank.fluidTank.getFluidAmount(), "importer should drain source tank");
            checkEquals(helper, 1_000, storage.getStored(new FluidStack(Fluids.WATER, 1)), "imported water in QIO");
            // Connect the exporter but leave it without any enabled filter; exportWithoutFilter defaults false.
            TileEntityQIOExporter exporter = helper.getBlockEntity(exporterPos);
            exporter.getFrequencyComponent().setFrequencyFromData(FrequencyType.QIO,
                    identity("qio_drives_ports"), TEST_PLAYER);
        });

        helper.runAfterDelay(76, () -> {
            TileEntityQIOExporter exporter = helper.getBlockEntity(exporterPos);
            TileEntityFluidTank exportTank = helper.getBlockEntity(exportTankPos);
            checkEquals(helper, 0, exportTank.fluidTank.getFluidAmount(), "exporter with no enabled filter must not export by default");
            FluidFilterHolder holder = (FluidFilterHolder) exporter;
            // Wrong fluid filter: lava enabled must not let water through.
            holder.qioFluidDrive$setFluidFilters(List.of(new FluidFilter(new FluidStack(Fluids.LAVA, 1), true)));
            exporter.markForSave();
        });

        helper.runAfterDelay(102, () -> {
            TileEntityQIOExporter exporter = helper.getBlockEntity(exporterPos);
            TileEntityFluidTank exportTank = helper.getBlockEntity(exportTankPos);
            checkEquals(helper, 0, exportTank.fluidTank.getFluidAmount(), "lava filter must not export water");
            FluidFilterHolder holder = (FluidFilterHolder) exporter;
            holder.qioFluidDrive$setFluidFilters(List.of(new FluidFilter(new FluidStack(Fluids.WATER, 1), true),
                    new FluidFilter(new FluidStack(Fluids.LAVA, 1), false)));
            exporter.markForSave();
            // Persistence round-trip through sustained NBT used by the real block entity.
            CompoundTag saved = new CompoundTag();
            exporter.writeSustainedData(registries, saved);
            holder.qioFluidDrive$setFluidFilters(List.of());
            exporter.readSustainedData(registries, saved);
            List<FluidFilter> restored = holder.qioFluidDrive$getFluidFilters();
            check(helper, restored.size() == 2, "fluid filters did not persist through sustained NBT");
            check(helper, restored.get(0).enabled() && restored.get(0).matches(new FluidStack(Fluids.WATER, 1)), "water filter not restored");
            check(helper, !restored.get(1).enabled() && restored.get(1).matches(new FluidStack(Fluids.LAVA, 1)), "disabled lava filter not restored");
        });

        helper.runAfterDelay(138, () -> {
            TileEntityQIOExporter exporter = helper.getBlockEntity(exporterPos);
            TileEntityFluidTank exportTank = helper.getBlockEntity(exportTankPos);
            QIOFrequency frequency = exporter.getQIOFrequency();
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            long exported = exportTank.fluidTank.getFluidAmount();
            check(helper, exportTank.fluidTank.getFluid().is(Fluids.WATER), "export tank should contain water");
            check(helper, exported >= 1_000, "filtered exporter did not transfer water, got " + exported + " mB");
            checkEquals(helper, 1_000 - exported, storage.getStored(new FluidStack(Fluids.WATER, 1)), "QIO water after export");
            checkEquals(helper, 0, storage.getStored(new FluidStack(Fluids.LAVA, 1)), "lava must remain zero");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE)
    public static void recipesAreRegistered(GameTestHelper helper) {
        var manager = helper.getLevel().getServer().getRecipeManager();
        boolean fluidEnabled = QIODrivesConfig.isFluidDrivesEnabled();
        boolean chemicalEnabled = QIODrivesConfig.isChemicalDrivesEnabled();
        boolean radioactiveEnabled = QIODrivesConfig.isRadioactiveDrivesEnabled();
        boolean extras = ModItems.extrasAvailable() && QIODrivesConfig.isExtrasDrivesEnabled();
        List<String> ids = new ArrayList<>(List.of(
                "qio_fluid_drive", "qio_fluid_drive_hyper_dense",
                "qio_fluid_drive_time_dilating", "qio_fluid_drive_supermassive",
                "qio_chemical_drive", "qio_chemical_drive_hyper_dense",
                "qio_chemical_drive_time_dilating", "qio_chemical_drive_supermassive",
                "qio_radioactive_drive", "qio_radioactive_drive_hyper_dense",
                "qio_radioactive_drive_time_dilating", "qio_radioactive_drive_supermassive",
                "qio_radioactive_drive_hyper_dense_upgrade", "qio_radioactive_drive_time_dilating_upgrade",
                "qio_radioactive_drive_supermassive_upgrade"
        ));
        for (String extrasTier : List.of("collapse", "gamma", "black_hole", "singularity")) {
            ids.add("qio_fluid_drive_" + extrasTier);
            ids.add("qio_chemical_drive_" + extrasTier);
            ids.add("qio_radioactive_drive_" + extrasTier);
            ids.add("qio_radioactive_drive_" + extrasTier + "_upgrade");
        }
        for (String path : ids) {
            boolean extrasRecipe = path.contains("_collapse") || path.contains("_gamma")
                    || path.contains("_black_hole") || path.contains("_singularity");
            boolean expectedPresent;
            if (path.contains("_radioactive_drive")) {
                // Radioactive conversion recipes also need a Chemical Drive as their center ingredient.
                expectedPresent = radioactiveEnabled && (path.endsWith("_upgrade") || chemicalEnabled);
            } else if (path.contains("_fluid_drive")) {
                expectedPresent = fluidEnabled;
            } else {
                expectedPresent = chemicalEnabled;
            }
            expectedPresent &= !extrasRecipe || extras;
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(QIODrive.NAMESPACE, path);
            var holder = manager.byKey(id);
            check(helper, expectedPresent == holder.isPresent(),
                    "recipe presence for " + id + " with fluid=" + fluidEnabled + " chemical=" + chemicalEnabled + " radioactive=" + radioactiveEnabled);
            if (holder.isPresent()) {
                var recipe = holder.get().value();
                check(helper, recipe.getType() == RecipeType.CRAFTING, "recipe is not a crafting recipe: " + id);
                check(helper, holder.get().value().getSerializer() == ModRecipes.FLUID_DRIVE_UPGRADE.get()
                                || holder.get().value().getSerializer() == ModRecipes.CHEMICAL_DRIVE_UPGRADE.get()
                                || !path.endsWith("_upgrade"),
                        "unexpected recipe serializer for " + id);
            }
        }
        if (fluidEnabled || chemicalEnabled) {
            for (String baseId : List.of("qio_fluid_drive", "qio_chemical_drive")) {
                var recipe = manager.byKey(ResourceLocation.fromNamespaceAndPath(QIODrive.NAMESPACE, baseId));
                if (recipe.isPresent()) {
                    boolean hasEnderPearl = recipe.get().value().getIngredients().stream()
                            .anyMatch(ingredient -> ingredient.test(new ItemStack(Items.ENDER_PEARL)));
                    check(helper, hasEnderPearl, "base recipe is missing ender pearl: " + baseId);
                }
            }
        }
        ItemStack leadStack = new ItemStack(BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("mekanism", "block_lead")));
        ItemStack circuitStack = new ItemStack(BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("mekanism", "ultimate_control_circuit")));
        for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
            boolean available = ModItems.getChemical(tier) != null && ModItems.getRadioactive(tier) != null;
            var recipe = manager.byKey(ResourceLocation.fromNamespaceAndPath(QIODrive.NAMESPACE,
                    tier.getItemName().replace("chemical_drive", "radioactive_drive")));
            check(helper, (radioactiveEnabled && chemicalEnabled && available) == recipe.isPresent(), "radioactive conversion presence for " + tier);
            if (recipe.isPresent()) {
                var ingredients = recipe.get().value().getIngredients();
                if (tier.ordinal() < 4) {
                    checkEquals(helper, 4, ingredients.stream().filter(ingredient -> ingredient.test(leadStack)).count(),
                            "radioactive conversion lead block count for " + tier);
                    checkEquals(helper, 4, ingredients.stream().filter(ingredient -> ingredient.test(circuitStack)).count(),
                            "radioactive conversion circuit count for " + tier);
                } else {
                    String extrasMaterial = switch (tier) {
                        case COLLAPSE -> "absolute";
                        case GAMMA -> "supreme";
                        case BLACK_HOLE -> "cosmic";
                        case SINGULARITY -> "infinite";
                        default -> tier.name().toLowerCase(Locale.ROOT);
                    };
                    ItemStack extrasCircuit = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(
                            "mekanism_extras", extrasMaterial + "_control_circuit")));
                    checkEquals(helper, 4, ingredients.stream().filter(ingredient -> ingredient.test(extrasCircuit)).count(),
                            "radioactive conversion Extras control circuit count for " + tier);
                }
                check(helper, ingredients.stream().anyMatch(ingredient -> ingredient.test(new ItemStack(ModItems.getChemical(tier).get()))),
                        "radioactive conversion missing same-tier chemical drive for " + tier);
            }
        }
        for (var item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (id.getNamespace().equals(QIODrive.NAMESPACE)) {
                check(helper, net.minecraft.core.component.DataComponentPatch.EMPTY.equals(new ItemStack(item).getComponentsPatch()),
                        "default drive stack must not carry explicit custom components: " + id);
            }
        }
        // Creative tab visibility must follow the family switches and the Extras-tier switch.
        var params = new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().getServer().getWorldData().enabledFeatures(), true, helper.getLevel().registryAccess());
        ModCreativeTabs.MAIN.get().buildContents(params);
        var displayed = ModCreativeTabs.MAIN.get().getDisplayItems();
        boolean extrasEnabled = QIODrivesConfig.isExtrasDrivesEnabled();
        int expectedCount = 0;
        for (FluidDriveTier tier : ModItems.byTier().keySet()) {
            if (fluidEnabled && (extrasEnabled || !ModItems.isExtrasTier(tier))) {
                expectedCount++;
            }
        }
        for (ChemicalDriveTier tier : ModItems.chemicalByTier().keySet()) {
            if (chemicalEnabled && (extrasEnabled || !ModItems.isExtrasTier(tier))) {
                expectedCount++;
            }
        }
        for (ChemicalDriveTier tier : ModItems.radioactiveByTier().keySet()) {
            if (radioactiveEnabled && (extrasEnabled || !ModItems.isExtrasTier(tier))) {
                expectedCount++;
            }
        }
        checkEquals(helper, expectedCount, displayed.size(), "creative tab drive count");
        for (var entry : ModItems.byTier().entrySet()) {
            FluidDriveItem item = entry.getValue().get();
            boolean expectedVisible = fluidEnabled && (extrasEnabled || !ModItems.isExtrasTier(entry.getKey()));
            check(helper, expectedVisible == displayed.stream().anyMatch(stack -> stack.is(item)), "fluid creative visibility " + item);
        }
        for (var entry : ModItems.chemicalByTier().entrySet()) {
            ChemicalDriveItem item = entry.getValue().get();
            boolean expectedVisible = chemicalEnabled && (extrasEnabled || !ModItems.isExtrasTier(entry.getKey()));
            check(helper, expectedVisible == displayed.stream().anyMatch(stack -> stack.is(item)), "chemical creative visibility " + item);
        }
        for (var entry : ModItems.radioactiveByTier().entrySet()) {
            RadioactiveDriveItem item = entry.getValue().get();
            boolean expectedVisible = radioactiveEnabled && (extrasEnabled || !ModItems.isExtrasTier(entry.getKey()));
            check(helper, expectedVisible == displayed.stream().anyMatch(stack -> stack.is(item)), "radioactive creative visibility " + item);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void storedFluidFillsHeldContainer(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_FLUID_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_fill");
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            FluidStack water = new FluidStack(Fluids.WATER, 1);
            FluidStack lava = new FluidStack(Fluids.LAVA, 1);
            checkEquals(helper, 5_000, storage.insert(water, 5_000, Action.EXECUTE), "seed water");
            SingleStoredFluidHandler source = new SingleStoredFluidHandler(storage, FluidKey.of(water));
            // Wrong fluid type never drains the selected fluid.
            check(helper, source.drain(new FluidStack(Fluids.LAVA, 1_000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE).isEmpty(),
                    "single-fluid handler drained a different fluid");
            checkEquals(helper, 5_000, storage.getTotalAmount(), "wrong-fluid drain must not mutate");
            // Filling an empty vanilla bucket consumes exactly one bucket from the clicked fluid.
            FluidActionResult filled = FluidUtil.tryFillContainer(new ItemStack(Items.BUCKET), source, Integer.MAX_VALUE, null, true);
            check(helper, filled.isSuccess(), "bucket fill failed");
            check(helper, filled.getResult().is(Items.WATER_BUCKET), "expected water bucket, got " + filled.getResult());
            checkEquals(helper, 4_000, storage.getStored(water), "water after filling bucket");
            checkEquals(helper, 0, storage.getStored(lava), "lava stays empty");
            // Sub-bucket remainder is drained only up to what is actually stored.
            checkEquals(helper, 3_500, storage.extract(water, 3_500, Action.EXECUTE), "reduce water to sub-bucket remainder");
            SingleStoredFluidHandler smallSource = new SingleStoredFluidHandler(storage, FluidKey.of(water));
            checkEquals(helper, 500, smallSource.drain(10_000, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE).getAmount(),
                    "drain limited to stored remainder");
            checkEquals(helper, 0, storage.getTotalAmount(), "all stored water withdrawn");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void chemicalStorageLifecycleAndUpgrade(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_CHEMICAL_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_chemical_lifecycle");
            ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
            check(helper, storage != null, "chemical storage missing from QIO frequency");
            checkEquals(helper, 1, storage.getDriveCount(), "chemical drive count");
            checkEquals(helper, ChemicalDriveTier.BASE.getCapacityMb(), storage.getTotalCapacity(), "base chemical capacity");
            checkEquals(helper, ChemicalDriveTier.BASE.getTypeCapacity(), storage.getTypeCapacity(), "base chemical type capacity");
            Holder<Chemical> oxygen = MekanismChemicals.OXYGEN.get().getAsHolder();
            Holder<Chemical> hydrogen = MekanismChemicals.HYDROGEN.get().getAsHolder();
            ChemicalStack oxygenStack = new ChemicalStack(oxygen, 1);
            ChemicalStack hydrogenStack = new ChemicalStack(hydrogen, 1);
            checkEquals(helper, 5_000_000L, storage.insert(oxygenStack, 5_000_000L, Action.EXECUTE), "chemical insert");
            checkEquals(helper, 2_500_000L, storage.extract(oxygenStack, 2_500_000L, Action.SIMULATE), "chemical simulate");
            checkEquals(helper, 5_000_000L, storage.getTotalAmount(), "simulation must not mutate chemicals");
            checkEquals(helper, 1_000, storage.insert(hydrogenStack, 1_000, Action.EXECUTE), "second chemical insert");
            checkEquals(helper, 2, storage.getTypeCount(), "chemical type count");
            ItemStack liveStack = array.getDriveSlots().get(0).getStack();
            ChemicalDriveItem liveItem = (ChemicalDriveItem) liveStack.getItem();
            ChemicalDriveContents liveContents = liveItem.getContents(liveStack);
            checkEquals(helper, 2, liveContents.uuidAmounts().size(), "chemical UUID index entry count");
            checkEquals(helper, 5_001_000L, liveItem.getStoredAmount(liveStack), "chemical contents on item");
            CompoundTag encoded = (CompoundTag) liveStack.save(helper.getLevel().registryAccess());
            ItemStack decoded = ItemStack.parseOptional(helper.getLevel().registryAccess(), encoded);
            check(helper, decoded.getItem() instanceof ChemicalDriveItem, "chemical item stack codec");
            checkEquals(helper, 5_001_000L, ((ChemicalDriveItem) decoded.getItem()).getStoredAmount(decoded), "chemical stack codec round-trip");
            ChemicalDriveContents decodedContents = ((ChemicalDriveItem) decoded.getItem()).getContents(decoded);
            checkEquals(helper, 2, decodedContents.uuidAmounts().size(), "chemical UUID index survived item serialization");
            checkEquals(helper, 5_000_000L, decodedContents.asMap().get(oxygen).amount(), "oxygen resolved from UUID after decode");
            // Pulling out removes live capacity but preserves exact long contents on the item.
            array.getDriveSlots().get(0).setStack(ItemStack.EMPTY);
            checkEquals(helper, 0, storage.getDriveCount(), "chemical drive removed from frequency");
            checkEquals(helper, 5_001_000L, liveItem.getStoredAmount(liveStack), "chemical contents survive pull-out");
            // Upgrade-craft copies the chemical component without loss.
            Ingredient ingredient = Ingredient.of(ModItems.QIO_CHEMICAL_DRIVE.get());
            ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of('P', ingredient), "P");
            ItemStack output = new ItemStack(ModItems.HYPER_DENSE_QIO_CHEMICAL_DRIVE.get());
            ChemicalDriveUpgradeRecipe recipe = new ChemicalDriveUpgradeRecipe("", CraftingBookCategory.MISC, pattern, output, true);
            ItemStack upgraded = recipe.assemble(CraftingInput.of(1, 1, List.of(liveStack)), helper.getLevel().registryAccess());
            check(helper, upgraded.getItem() == ModItems.HYPER_DENSE_QIO_CHEMICAL_DRIVE.get(), "chemical upgrade output");
            ChemicalDriveContents after = ((ChemicalDriveItem) upgraded.getItem()).getContents(upgraded);
            checkEquals(helper, 5_001_000L, after.totalAmount(), "chemical upgrade preserved total");
            checkEquals(helper, 2, after.typeCount(), "chemical upgrade preserved types");
            array.getDriveSlots().get(0).setStack(upgraded);
            checkEquals(helper, ChemicalDriveTier.HYPER_DENSE.getCapacityMb(), storage.getTotalCapacity(), "upgraded chemical capacity");
            checkEquals(helper, 5_000_000L, storage.getStored(oxygenStack), "oxygen preserved");
            checkEquals(helper, 1_000, storage.getStored(hydrogenStack), "hydrogen preserved");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void qioPortChemicalRoutingAndFilters(GameTestHelper helper) {
        BlockPos exporterPos = new BlockPos(3, 1, 0);
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.setBlock(exporterPos, MekanismBlocks.QIO_EXPORTER.get().defaultBlockState());
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        Holder<Chemical> oxygen = MekanismChemicals.OXYGEN.get().getAsHolder();
        Holder<Chemical> hydrogen = MekanismChemicals.HYDROGEN.get().getAsHolder();
        ChemicalStack oxygenStack = new ChemicalStack(oxygen, 1);
        ChemicalStack hydrogenStack = new ChemicalStack(hydrogen, 1);
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_CHEMICAL_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_chemical_ports");
            ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
            check(helper, storage != null && storage.hasDrives(), "chemical routing frequency lacks chemical drive");
            ChemicalFilterHolder holder = (ChemicalFilterHolder) helper.getBlockEntity(exporterPos);
            TestChemicalHandler source = new TestChemicalHandler(oxygen, 20_000, 64_000);
            // Import loop transfers from a real-compatible chemical handler into QIO using the 8-upgrade budget (256 B).
            ChemicalPortRouting.importChemicals(source, storage, holder, true, 256_000);
            checkEquals(helper, 0, source.amount(), "chemical import should drain source handler");
            checkEquals(helper, 20_000, storage.getStored(oxygenStack), "imported oxygen in QIO");
            TestChemicalHandler target = new TestChemicalHandler(oxygen, 0, 64_000);
            // Wrong enabled filter blocks export; disabled right filter still works.
            holder.qioDrives$setChemicalFilters(List.of(new ChemicalFilter(new ChemicalStack(hydrogen, 1), true)));
            ChemicalPortRouting.exportChemicals(target, storage, holder, false, 256_000);
            checkEquals(helper, 0, target.amount(), "wrong chemical filter must block export");
            checkEquals(helper, 20_000, storage.getStored(oxygenStack), "blocked export must not consume QIO stock");
            holder.qioDrives$setChemicalFilters(List.of(new ChemicalFilter(new ChemicalStack(oxygen, 1), true),
                    new ChemicalFilter(new ChemicalStack(hydrogen, 1), false)));
            ChemicalPortRouting.exportChemicals(target, storage, holder, false, 256_000);
            check(helper, ChemicalStack.isSameChemical(target.stack(), oxygenStack), "target should receive oxygen");
            checkEquals(helper, 20_000, target.amount(), "filtered chemical export amount");
            checkEquals(helper, 0, storage.getStored(oxygenStack), "oxygen fully exported");
            // Persistence round-trip through the exporter's sustained data uses the same holder as real ports.
            TileEntityQIOExporter exporter = helper.getBlockEntity(exporterPos);
            CompoundTag saved = new CompoundTag();
            exporter.writeSustainedData(registries, saved);
            holder.qioDrives$setChemicalFilters(List.of());
            exporter.readSustainedData(registries, saved);
            List<ChemicalFilter> restored = holder.qioDrives$getChemicalFilters();
            check(helper, restored.size() == 2, "chemical filters did not persist through sustained NBT");
            check(helper, restored.get(0).enabled() && restored.get(0).matches(oxygenStack), "oxygen filter not restored");
            check(helper, !restored.get(1).enabled() && restored.get(1).matches(hydrogenStack), "disabled hydrogen filter not restored");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void qioPortPickBlockPersistsAllFilters(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(2, 1, 0);
        BlockPos placedPos = new BlockPos(4, 1, 0);
        helper.setBlock(sourcePos, MekanismBlocks.QIO_EXPORTER.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIOExporter source = helper.getBlockEntity(sourcePos);
            QIOItemStackFilter itemFilter = new QIOItemStackFilter();
            itemFilter.setItemStack(new ItemStack(Items.WATER_BUCKET));
            itemFilter.setEnabled(true);
            source.getFilterManager().tryAddFilter(itemFilter, true);
            FluidFilterHolder fluidHolder = (FluidFilterHolder) source;
            fluidHolder.qioFluidDrive$setFluidFilters(List.of(new FluidFilter(new FluidStack(Fluids.WATER, 1), true)));
            ChemicalFilterHolder chemicalHolder = (ChemicalFilterHolder) source;
            Holder<Chemical> oxygen = MekanismChemicals.OXYGEN.get().getAsHolder();
            Holder<Chemical> hydrogen = MekanismChemicals.HYDROGEN.get().getAsHolder();
            chemicalHolder.qioDrives$setChemicalFilters(List.of(
                    new ChemicalFilter(new ChemicalStack(oxygen, 1), true),
                    new ChemicalFilter(new ChemicalStack(hydrogen, 1), false)));

            // Exactly what Mekanism's BlockMekanism#getCloneItemStack does when picking a QIO port.
            DataComponentMap pickedComponents = source.collectComponents();
            FilterAware nativeAware = pickedComponents.get(MekanismDataComponents.FILTER_AWARE.get());
            check(helper, nativeAware != null && nativeAware.filters().size() == 1, "pick-block missing native item filter component");
            check(helper, nativeAware.filters().getFirst().isEnabled(), "picked native item filter unexpectedly disabled");
            check(helper, pickedComponents.get(ModDataComponents.FLUID_FILTERS.get()) != null,
                    "pick-block missing fluid filter component");
            check(helper, pickedComponents.get(ModDataComponents.CHEMICAL_FILTERS.get()) != null,
                    "pick-block missing chemical filter component");
            ItemStack picked = new ItemStack(MekanismBlocks.QIO_EXPORTER.get());
            picked.applyComponents(pickedComponents);
            CompoundTag encoded = (CompoundTag) picked.save(helper.getLevel().registryAccess());
            ItemStack restoredStack = ItemStack.parseOptional(helper.getLevel().registryAccess(), encoded);

            // Place the copied item and apply its components as BlockItem placement does.
            helper.setBlock(placedPos, MekanismBlocks.QIO_EXPORTER.get().defaultBlockState());
            TileEntityQIOExporter placed = helper.getBlockEntity(placedPos);
            placed.applyComponentsFromItemStack(restoredStack);
            check(helper, placed.getFilterManager().getFilters().size() == 1, "placed port lost native item filter");
            check(helper, placed.getFilterManager().getFilters().getFirst().isEnabled(),
                    "placed native item filter was changed to disabled");
            check(helper, placed.getFilterManager().getFilters().getFirst() instanceof QIOItemStackFilter,
                    "placed native filter is not an item filter");
            List<FluidFilter> placedFluid = ((FluidFilterHolder) placed).qioFluidDrive$getFluidFilters();
            check(helper, placedFluid.size() == 1 && placedFluid.getFirst().enabled()
                            && placedFluid.getFirst().matches(new FluidStack(Fluids.WATER, 1)),
                    "placed port lost fluid filter: " + placedFluid);
            List<ChemicalFilter> placedChemical = ((ChemicalFilterHolder) placed).qioDrives$getChemicalFilters();
            check(helper, placedChemical.size() == 2, "placed port lost chemical filters: " + placedChemical);
            check(helper, placedChemical.get(0).enabled() && placedChemical.get(0).matches(new ChemicalStack(oxygen, 1)),
                    "placed port oxygen filter wrong state");
            check(helper, !placedChemical.get(1).enabled() && placedChemical.get(1).matches(new ChemicalStack(hydrogen, 1)),
                    "placed port disabled hydrogen filter wrong state");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void chemicalDrivesRejectRadioactiveChemicals(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_CHEMICAL_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_radioactive_reject");
            ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
            Holder<Chemical> waste = MekanismChemicals.NUCLEAR_WASTE.get().getAsHolder();
            Holder<Chemical> oxygen = MekanismChemicals.OXYGEN.get().getAsHolder();
            check(helper, !ChemicalStoragePolicy.isAllowed(waste), "nuclear waste must be rejected by Mekanism default validation");
            check(helper, ChemicalStoragePolicy.isAllowed(oxygen), "ordinary oxygen should remain allowed");
            ChemicalStack wasteStack = new ChemicalStack(waste, 1);
            checkEquals(helper, 0, storage.insert(wasteStack, 1_000, Action.SIMULATE), "radioactive simulate must be rejected");
            checkEquals(helper, 0, storage.insert(wasteStack, 1_000, Action.EXECUTE), "radioactive execute must be rejected");
            checkEquals(helper, 0, storage.getTotalAmount(), "radioactive chemical must not enter chemical drives");
            // Existing bad UUID entries are pruned when the drive component is accessed; valid entries survive.
            ChemicalDriveContents contaminated = new ChemicalDriveContents(List.of(
                    new StoredChemical(waste, 2_000L), new StoredChemical(oxygen, 1_000L)));
            checkEquals(helper, 2, contaminated.typeCount(), "contaminated fixture setup");
            ItemStack oldDrive = new ItemStack(ModItems.QIO_CHEMICAL_DRIVE.get());
            oldDrive.set(ModDataComponents.CHEMICAL_CONTENTS.get(), contaminated);
            ChemicalDriveItem driveItem = (ChemicalDriveItem) oldDrive.getItem();
            ChemicalDriveContents sanitized = driveItem.getContents(oldDrive);
            checkEquals(helper, 1, sanitized.typeCount(), "contaminated drive should be pruned to allowed entries only");
            check(helper, oxygen.equals(sanitized.resolveChemicals().getFirst().chemical()), "oxygen should survive sanitizing");
            check(helper, sanitized.equals(oldDrive.get(ModDataComponents.CHEMICAL_CONTENTS.get())), "sanitized component not written back");
            checkEquals(helper, 1_000, storage.insert(new ChemicalStack(oxygen, 1), 1_000, Action.EXECUTE), "non-radioactive chemical insert");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void radioactiveDrivesCapacityPolicyAndUpgrade(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            // Same-tier 1/16 capacity and type limit for all registered tiers.
            long[] expectedMb = {1_000_000L, 8_000_000L, 65_500_000L, 1_000_000_000_000L};
            int[] expectedTypes = {8, 16, 64, 512};
            ChemicalDriveTier[] tiers = ChemicalDriveTier.values();
            for (int i = 0; i < tiers.length; i++) {
                var holder = ModItems.getRadioactive(tiers[i]);
                if (holder == null) {
                    continue;
                }
                RadioactiveDriveItem item = (RadioactiveDriveItem) holder.get();
                if (i < expectedMb.length) {
                    checkEquals(helper, expectedMb[i], item.getCapacityMb(), "radioactive capacity " + tiers[i]);
                    checkEquals(helper, expectedTypes[i], item.getTypeCapacity(), "radioactive type limit " + tiers[i]);
                } else {
                    checkEquals(helper, QIODrivesConfig.radioactiveCapacityMb(tiers[i]), item.getCapacityMb(), "Extras radioactive capacity " + tiers[i]);
                    checkEquals(helper, QIODrivesConfig.radioactiveTypeLimit(tiers[i]), item.getTypeCapacity(), "Extras radioactive type limit " + tiers[i]);
                }
            }
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_RADIOACTIVE_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_radioactive_store");
            ChemicalFrequencyStorage storage = ChemicalQIO.getStorage(frequency);
            checkEquals(helper, 1_000_000L, storage.getTotalCapacity(), "base radioactive drive capacity");
            checkEquals(helper, 8, storage.getTypeCapacity(), "base radioactive drive type capacity");
            Holder<Chemical> waste = MekanismChemicals.NUCLEAR_WASTE.get().getAsHolder();
            Holder<Chemical> spentWaste = MekanismChemicals.SPENT_NUCLEAR_WASTE.get().getAsHolder();
            Holder<Chemical> oxygen = MekanismChemicals.OXYGEN.get().getAsHolder();
            ChemicalStack wasteStack = new ChemicalStack(waste, 1);
            ChemicalStack spentStack = new ChemicalStack(spentWaste, 1);
            ChemicalStack oxygenStack = new ChemicalStack(oxygen, 1);
            // Radioactive drives reject ordinary chemicals, while accepting radioactive chemicals.
            checkEquals(helper, 0, storage.insert(oxygenStack, 1_000, Action.SIMULATE), "radioactive drive must reject oxygen simulate");
            checkEquals(helper, 0, storage.insert(oxygenStack, 1_000, Action.EXECUTE), "radioactive drive must reject oxygen execute");
            checkEquals(helper, 0, storage.getTotalAmount(), "ordinary chemical must not enter radioactive drive");
            checkEquals(helper, 500_000L, storage.insert(wasteStack, 500_000L, Action.EXECUTE), "accept nuclear waste");
            checkEquals(helper, 500_000L, storage.insert(spentStack, 600_000L, Action.EXECUTE), "accept spent nuclear waste up to remaining capacity");
            checkEquals(helper, 1_000_000L, storage.getTotalAmount(), "radioactive drive reaches 1,000B capacity");
            checkEquals(helper, 2, storage.getTypeCount(), "two radioactive types stored");
            checkEquals(helper, 0L, storage.insert(wasteStack, 1L, Action.EXECUTE), "full radioactive drive rejects more");
            // Legacy/mixed content is filtered to radioactive entries only.
            ChemicalDriveContents mixed = new ChemicalDriveContents(List.of(
                    new StoredChemical(waste, 500L), new StoredChemical(oxygen, 500L)));
            ItemStack testDrive = new ItemStack(ModItems.QIO_RADIOACTIVE_DRIVE.get());
            testDrive.set(ModDataComponents.CHEMICAL_CONTENTS.get(), mixed);
            ChemicalDriveContents sanitized = ((RadioactiveDriveItem) testDrive.getItem()).getContents(testDrive);
            checkEquals(helper, 1, sanitized.typeCount(), "radioactive drive should retain only radioactive entries");
            check(helper, ChemicalStoragePolicy.isRadioactive(sanitized.resolveChemicals().getFirst().chemical()),
                    "radioactive drive sanitized entry must be radioactive");
            // Radioactive drives upgrade along the same chemical upgrade recipe path and keep their contents.
            ItemStack baseDrive = array.getDriveSlots().get(0).getStack();
            Ingredient ingredient = Ingredient.of(ModItems.QIO_RADIOACTIVE_DRIVE.get());
            ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of('P', ingredient), "P");
            ItemStack output = new ItemStack(ModItems.HYPER_DENSE_QIO_RADIOACTIVE_DRIVE.get());
            ChemicalDriveUpgradeRecipe upgrade = new ChemicalDriveUpgradeRecipe("", CraftingBookCategory.MISC, pattern, output, true);
            ItemStack upgraded = upgrade.assemble(CraftingInput.of(1, 1, List.of(baseDrive)), helper.getLevel().registryAccess());
            check(helper, upgraded.getItem() == ModItems.HYPER_DENSE_QIO_RADIOACTIVE_DRIVE.get(), "radioactive upgrade output");
            RadioactiveDriveItem upgradedItem = (RadioactiveDriveItem) upgraded.getItem();
            checkEquals(helper, 8_000_000L, upgradedItem.getCapacityMb(), "upgraded radioactive capacity");
            checkEquals(helper, 16, upgradedItem.getTypeCapacity(), "upgraded radioactive type limit");
            checkEquals(helper, 1_000_000L, upgradedItem.getContents(upgraded).totalAmount(), "radioactive upgrade preserved contents");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 200)
    public static void extrasTiersCapacitiesSaturationAndUpgrade(GameTestHelper helper) {
        if (!ModItems.extrasAvailable()) {
            checkEquals(helper, 4, ModItems.byTier().size(), "fluid tiers without Mekanism Extras");
            checkEquals(helper, 4, ModItems.chemicalByTier().size(), "chemical tiers without Mekanism Extras");
            checkEquals(helper, 4, ModItems.radioactiveByTier().size(), "radioactive tiers without Mekanism Extras");
            check(helper, ModItems.COLLAPSE_QIO_FLUID_DRIVE == null, "Extras items must not exist without Mekanism Extras");
            helper.succeed();
            return;
        }
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            checkEquals(helper, 8, ModItems.byTier().size(), "registered fluid tiers with Mekanism Extras");
            checkEquals(helper, 8, ModItems.chemicalByTier().size(), "registered chemical tiers with Mekanism Extras");
            checkEquals(helper, 8, ModItems.radioactiveByTier().size(), "registered radioactive tiers with Mekanism Extras");
            for (FluidDriveTier tier : FluidDriveTier.values()) {
                var holder = ModItems.get(tier);
                check(helper, holder != null, "missing fluid drive " + tier);
                if (holder != null) {
                    FluidDriveItem item = holder.get();
                    checkEquals(helper, QIODrivesConfig.fluidCapacityMb(tier),
                            ((FluidDriveItem) item).getFluidTier().getCapacityMb(), "fluid capacity " + tier);
                    checkEquals(helper, QIODrivesConfig.fluidTypeLimit(tier),
                            ((FluidDriveItem) item).getFluidTier().getTypeCapacity(), "fluid type limit " + tier);
                }
            }
            for (ChemicalDriveTier tier : ChemicalDriveTier.values()) {
                var chemical = ModItems.getChemical(tier);
                var radioactive = ModItems.getRadioactive(tier);
                check(helper, chemical != null && radioactive != null, "missing chemical/radioactive drive " + tier);
                if (chemical != null && radioactive != null) {
                    checkEquals(helper, QIODrivesConfig.chemicalCapacityMb(tier),
                            ((ChemicalDriveItem) chemical.get()).getCapacityMb(), "chemical capacity " + tier);
                    checkEquals(helper, QIODrivesConfig.radioactiveCapacityMb(tier),
                            ((RadioactiveDriveItem) radioactive.get()).getCapacityMb(), "radioactive capacity " + tier);
                }
            }
            // Two saturated-capacity drives must not overflow the aggregate into a negative capacity.
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.SINGULARITY_QIO_FLUID_DRIVE.get()));
            array.getDriveSlots().get(1).setStack(new ItemStack(ModItems.SINGULARITY_QIO_FLUID_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_drives_extras_capacity");
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            check(helper, storage != null, "missing fluid storage for Extras test");
            if (storage != null) {
                long singleCapacity = FluidDriveTier.SINGULARITY.getCapacityMb();
                checkEquals(helper, Long.MAX_VALUE, storage.getTotalCapacity(), "two infinite drives must saturate aggregate capacity");
                checkEquals(helper, 2L * Integer.MAX_VALUE, storage.getTypeCapacity(), "two infinite drives type capacity");
                array.getDriveSlots().get(1).setStack(ItemStack.EMPTY);
                checkEquals(helper, singleCapacity, storage.getTotalCapacity(), "capacity after removing one infinite drive");
                checkEquals(helper, (long) Integer.MAX_VALUE, storage.getTypeCapacity(), "type capacity after removing one infinite drive");
                FluidStack water = new FluidStack(Fluids.WATER, 1);
                checkEquals(helper, 1_000_000L, storage.insert(water, 1_000_000L, Action.EXECUTE), "insert with infinite capacity");
                checkEquals(helper, 1_000_000L, storage.getStored(water), "stored amount with infinite capacity");
            }
            // Extras upgrade recipe path preserves contents into the next tier.
            ItemStack absolute = new ItemStack(ModItems.COLLAPSE_QIO_FLUID_DRIVE.get());
            absolute.set(ModDataComponents.FLUID_CONTENTS.get(), new FluidDriveContents(List.of(
                    new StoredFluid(FluidKey.of(new FluidStack(Fluids.WATER, 1)), 123_456L))));
            Ingredient ingredient = Ingredient.of(absolute.getItem());
            ShapedRecipePattern pattern = ShapedRecipePattern.of(Map.of('P', ingredient), "P");
            ItemStack output = new ItemStack(ModItems.GAMMA_QIO_FLUID_DRIVE.get());
            FluidDriveUpgradeRecipe upgradeRecipe = new FluidDriveUpgradeRecipe("", CraftingBookCategory.MISC, pattern, output, true);
            ItemStack upgraded = upgradeRecipe.assemble(CraftingInput.of(1, 1, List.of(absolute)), helper.getLevel().registryAccess());
            check(helper, upgraded.getItem() == ModItems.GAMMA_QIO_FLUID_DRIVE.get(), "Extras upgrade output item");
            checkEquals(helper, 123_456L, ((FluidDriveItem) upgraded.getItem()).getStoredAmount(upgraded), "Extras upgrade preserved contents");
            // Chemical and radioactive Extras upgrades follow the same content-preserving path.
            ItemStack absoluteChemical = new ItemStack(ModItems.COLLAPSE_QIO_CHEMICAL_DRIVE.get());
            absoluteChemical.set(ModDataComponents.CHEMICAL_CONTENTS.get(), new ChemicalDriveContents(List.of(
                    new StoredChemical(MekanismChemicals.OXYGEN.get().getAsHolder(), 54_321L))));
            Ingredient chemicalIngredient = Ingredient.of(absoluteChemical.getItem());
            ChemicalDriveUpgradeRecipe chemicalUpgrade = new ChemicalDriveUpgradeRecipe("", CraftingBookCategory.MISC,
                    ShapedRecipePattern.of(Map.of('P', chemicalIngredient), "P"),
                    new ItemStack(ModItems.GAMMA_QIO_CHEMICAL_DRIVE.get()), true);
            ItemStack upgradedChemical = chemicalUpgrade.assemble(CraftingInput.of(1, 1, List.of(absoluteChemical)), helper.getLevel().registryAccess());
            check(helper, upgradedChemical.getItem() == ModItems.GAMMA_QIO_CHEMICAL_DRIVE.get(), "Extras chemical upgrade output");
            checkEquals(helper, 54_321L, ((ChemicalDriveItem) upgradedChemical.getItem()).getStoredAmount(upgradedChemical), "Extras chemical upgrade preserved contents");
            ItemStack absoluteRadioactive = new ItemStack(ModItems.COLLAPSE_QIO_RADIOACTIVE_DRIVE.get());
            absoluteRadioactive.set(ModDataComponents.CHEMICAL_CONTENTS.get(), new ChemicalDriveContents(List.of(
                    new StoredChemical(MekanismChemicals.NUCLEAR_WASTE.get().getAsHolder(), 4_321L))));
            Ingredient radioactiveIngredient = Ingredient.of(absoluteRadioactive.getItem());
            ChemicalDriveUpgradeRecipe radioactiveUpgrade = new ChemicalDriveUpgradeRecipe("", CraftingBookCategory.MISC,
                    ShapedRecipePattern.of(Map.of('P', radioactiveIngredient), "P"),
                    new ItemStack(ModItems.GAMMA_QIO_RADIOACTIVE_DRIVE.get()), true);
            ItemStack upgradedRadioactive = radioactiveUpgrade.assemble(CraftingInput.of(1, 1, List.of(absoluteRadioactive)), helper.getLevel().registryAccess());
            check(helper, upgradedRadioactive.getItem() == ModItems.GAMMA_QIO_RADIOACTIVE_DRIVE.get(), "Extras radioactive upgrade output");
            checkEquals(helper, 4_321L, ((RadioactiveDriveItem) upgradedRadioactive.getItem()).getStoredAmount(upgradedRadioactive), "Extras radioactive upgrade preserved contents");
            helper.succeed();
        });
    }

    /** Minimal IChemicalHandler used to exercise the real port transfer loop with long amounts. */
    private static final class TestChemicalHandler implements IChemicalHandler {
        private ChemicalStack contents;
        private final long capacity;

        private TestChemicalHandler(Holder<Chemical> chemical, long amount, long capacity) {
            this.contents = amount > 0 ? new ChemicalStack(chemical, amount) : ChemicalStack.EMPTY;
            this.capacity = capacity;
        }

        private long amount() {
            return contents.isEmpty() ? 0 : contents.getAmount();
        }

        private ChemicalStack stack() {
            return contents.copy();
        }

        @Override
        public int getChemicalTanks() {
            return 1;
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return tank == 0 ? contents.copy() : ChemicalStack.EMPTY;
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {
            if (tank == 0) {
                contents = stack.copy();
            }
        }

        @Override
        public long getChemicalTankCapacity(int tank) {
            return tank == 0 ? capacity : 0;
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return tank == 0 && !stack.isEmpty();
        }

        @Override
        public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
            if (tank != 0 || stack.isEmpty()) {
                return stack;
            }
            if (!contents.isEmpty() && !ChemicalStack.isSameChemical(contents, stack)) {
                return stack;
            }
            long free = Math.max(0, capacity - amount());
            long accepted = Math.min(free, stack.getAmount());
            if (action.execute() && accepted > 0) {
                contents = contents.isEmpty() ? new ChemicalStack(stack.getChemicalHolder(), accepted)
                        : contents.copyWithAmount(contents.getAmount() + accepted);
            }
            return stack.copyWithAmount(stack.getAmount() - accepted);
        }

        @Override
        public ChemicalStack extractChemical(int tank, long amount, Action action) {
            if (tank != 0 || contents.isEmpty() || amount <= 0) {
                return ChemicalStack.EMPTY;
            }
            long removed = Math.min(amount, contents.getAmount());
            ChemicalStack result = contents.copyWithAmount(removed);
            if (action.execute()) {
                contents = removed == contents.getAmount() ? ChemicalStack.EMPTY : contents.copyWithAmount(contents.getAmount() - removed);
            }
            return result;
        }
    }

    @GameTest(template = "empty", templateNamespace = QIODrive.NAMESPACE, timeoutTicks = 300)
    public static void qioRedstoneAdapterFluidAndChemicalFilters(GameTestHelper helper) {
        BlockPos adapterPos = new BlockPos(3, 1, 0);
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.setBlock(adapterPos, MekanismBlocks.QIO_REDSTONE_ADAPTER.get().defaultBlockState());
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        Holder<Chemical> oxygen = MekanismChemicals.OXYGEN.get().getAsHolder();
        ChemicalStack oxygenStack = new ChemicalStack(oxygen, 1);
        FluidKey waterKey = FluidKey.of(new FluidStack(Fluids.WATER, 1));
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_FLUID_DRIVE.get()));
            array.getDriveSlots().get(1).setStack(new ItemStack(ModItems.QIO_CHEMICAL_DRIVE.get()));
            FrequencyIdentity id = identity("qio_drives_redstone_adapter");
            FrequencyType.QIO.getManager(null, SecurityMode.PUBLIC).getOrCreateFrequency(id, null);
            array.getFrequencyComponent().setFrequencyFromData(FrequencyType.QIO, id, TEST_PLAYER);
            QIOFrequency frequency = array.getQIOFrequency();
            FluidFrequencyStorage fluidStorage = FluidQIO.getStorage(frequency);
            ChemicalFrequencyStorage chemicalStorage = ChemicalQIO.getStorage(frequency);
            checkEquals(helper, 5_000, fluidStorage.insert(waterKey.createStack(), 5_000, Action.EXECUTE), "redstone seed water");
            checkEquals(helper, 5_000, chemicalStorage.insert(oxygenStack, 5_000, Action.EXECUTE), "redstone seed oxygen");
            TileEntityQIORedstoneAdapter adapter = helper.getBlockEntity(adapterPos);
            adapter.getFrequencyComponent().setFrequencyFromData(FrequencyType.QIO, id, TEST_PLAYER);
            adapter.handleStackChange(RedstoneAdapterFilterDisplay.forFluid(waterKey));
            adapter.handleCountChange(4_000);
        });
        helper.runAfterDelay(30, () -> {
            TileEntityQIORedstoneAdapter adapter = helper.getBlockEntity(adapterPos);
            check(helper, maxRedstone(adapter) > 0, "fluid filter should emit when stored water reaches trigger");
            // Native sustained NBT must retain the synthetic fluid target component.
            CompoundTag saved = new CompoundTag();
            adapter.writeSustainedData(registries, saved);
            adapter.handleStackChange(ItemStack.EMPTY);
            adapter.handleCountChange(0);
            adapter.readSustainedData(registries, saved);
            FluidKey restored = RedstoneAdapterFilterDisplay.fluidKey(adapter.getItemType());
            check(helper, waterKey.equals(restored), "fluid filter target did not survive sustained NBT");
            checkEquals(helper, 4_000, adapter.getCount(), "redstone trigger count after NBT restore");
            // Above the stored amount -> signal turns off.
            adapter.handleCountChange(6_000);
        });
        helper.runAfterDelay(55, () -> {
            TileEntityQIORedstoneAdapter adapter = helper.getBlockEntity(adapterPos);
            checkEquals(helper, 0, maxRedstone(adapter), "fluid filter should stop emitting below trigger");
            adapter.handleStackChange(RedstoneAdapterFilterDisplay.forChemical(oxygen));
            adapter.handleCountChange(4_000);
        });
        helper.runAfterDelay(85, () -> {
            TileEntityQIORedstoneAdapter adapter = helper.getBlockEntity(adapterPos);
            check(helper, maxRedstone(adapter) > 0, "chemical filter should emit when stored oxygen reaches trigger");
            // Block-pick implicit components must also carry the synthetic chemical target.
            DataComponentMap components = adapter.collectComponents();
            var target = components.get(MekanismDataComponents.ITEM_TARGET.get());
            check(helper, target != null && target.isPresent(), "redstone adapter pick components missing target");
            check(helper, oxygen.equals(RedstoneAdapterFilterDisplay.chemicalKey(target.get().getInternalStack())),
                    "chemical filter target missing from implicit block-pick components");
            adapter.handleCountChange(6_000);
        });
        helper.runAfterDelay(110, () -> {
            TileEntityQIORedstoneAdapter adapter = helper.getBlockEntity(adapterPos);
            checkEquals(helper, 0, maxRedstone(adapter), "chemical filter should stop emitting below trigger");
            helper.succeed();
        });
    }

    private static int maxRedstone(TileEntityQIORedstoneAdapter adapter) {
        int max = 0;
        for (Direction side : Direction.values()) {
            max = Math.max(max, adapter.getRedstoneLevel(side));
        }
        return max;
    }
}
