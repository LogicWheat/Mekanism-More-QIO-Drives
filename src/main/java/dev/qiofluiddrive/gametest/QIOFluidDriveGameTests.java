package dev.qiofluiddrive.gametest;

import dev.qiofluiddrive.QIOFluidDrive;
import dev.qiofluiddrive.port.FluidFilter;
import dev.qiofluiddrive.port.FluidFilterHolder;
import dev.qiofluiddrive.port.FluidPortSpeedAccess;
import dev.qiofluiddrive.qio.FluidFrequencyStorage;
import dev.qiofluiddrive.qio.FluidQIO;
import dev.qiofluiddrive.qio.SingleStoredFluidHandler;
import dev.qiofluiddrive.registry.ModDataComponents;
import dev.qiofluiddrive.registry.ModItems;
import dev.qiofluiddrive.registry.ModRecipes;
import dev.qiofluiddrive.storage.FluidDriveContents;
import dev.qiofluiddrive.storage.FluidDriveItem;
import dev.qiofluiddrive.storage.FluidDriveTier;
import dev.qiofluiddrive.storage.FluidKey;
import dev.qiofluiddrive.storage.StoredFluid;
import dev.qiofluiddrive.upgrade.FluidDriveUpgradeRecipe;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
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
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

@GameTestHolder(QIOFluidDrive.MOD_ID)
@PrefixGameTestTemplate(false)
public final class QIOFluidDriveGameTests {
    private static final UUID TEST_PLAYER = UUID.fromString("00000000-0000-0000-0000-000000000021");
    private static final BlockPos ARRAY_POS = new BlockPos(0, 1, 0);

    private QIOFluidDriveGameTests() {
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

    @GameTest(template = "empty", templateNamespace = QIOFluidDrive.NAMESPACE, timeoutTicks = 200)
    public static void storageLifecycleAndSerialization(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_FLUID_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_fluid_drive_lifecycle");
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
            checkEquals(helper, 900, liveItem.getStoredAmount(liveStack), "contents persisted on item stack");
            CompoundTag encoded = (CompoundTag) liveStack.save(helper.getLevel().registryAccess());
            ItemStack decoded = ItemStack.parseOptional(helper.getLevel().registryAccess(), encoded);
            check(helper, decoded.getItem() instanceof FluidDriveItem, "stack codec did not preserve item");
            checkEquals(helper, 900, ((FluidDriveItem) decoded.getItem()).getStoredAmount(decoded), "stack codec round-trip");
            checkEquals(helper, 400, ((FluidDriveItem) decoded.getItem()).getContents(decoded).asMap().get(FluidKey.of(water)).amount(),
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

    @GameTest(template = "empty", templateNamespace = QIOFluidDrive.NAMESPACE, timeoutTicks = 200)
    public static void longAmountsAndLosslessUpgrade(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.SUPERMASSIVE_QIO_FLUID_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_fluid_drive_long");
            FluidFrequencyStorage storage = FluidQIO.getStorage(frequency);
            checkEquals(helper, FluidDriveTier.SUPERMASSIVE.getCapacityMb(), storage.getTotalCapacity(), "supermassive capacity");
            checkEquals(helper, 8_192, storage.getTypeCapacity(), "supermassive type capacity");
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

    @GameTest(template = "empty", templateNamespace = QIOFluidDrive.NAMESPACE, timeoutTicks = 200)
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
            FrequencyIdentity id = identity("qio_fluid_drive_ports");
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
                    identity("qio_fluid_drive_ports"), TEST_PLAYER);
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

    @GameTest(template = "empty", templateNamespace = QIOFluidDrive.NAMESPACE)
    public static void recipesAreRegistered(GameTestHelper helper) {
        var manager = helper.getLevel().getServer().getRecipeManager();
        String[] ids = {
                "qio_fluid_drive", "hyper_dense_qio_fluid_drive",
                "time_dilating_qio_fluid_drive", "supermassive_qio_fluid_drive"
        };
        for (String path : ids) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(QIOFluidDrive.NAMESPACE, path);
            var holder = manager.byKey(id);
            check(helper, holder.isPresent(), "missing recipe " + id);
            if (holder.isPresent()) {
                var recipe = holder.get().value();
                check(helper, recipe.getType() == RecipeType.CRAFTING, "recipe is not a crafting recipe: " + id);
                check(helper, holder.get().value().getSerializer() == ModRecipes.FLUID_DRIVE_UPGRADE.get() || path.equals("qio_fluid_drive"),
                        "unexpected recipe serializer for " + id);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = QIOFluidDrive.NAMESPACE, timeoutTicks = 200)
    public static void storedFluidFillsHeldContainer(GameTestHelper helper) {
        helper.setBlock(ARRAY_POS, MekanismBlocks.QIO_DRIVE_ARRAY.get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            TileEntityQIODriveArray array = helper.getBlockEntity(ARRAY_POS);
            array.getDriveSlots().get(0).setStack(new ItemStack(ModItems.QIO_FLUID_DRIVE.get()));
            QIOFrequency frequency = createFrequency(helper, "qio_fluid_drive_fill");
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
}
