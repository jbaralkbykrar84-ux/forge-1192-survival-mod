package com.hussain.gridline.blockentity;

import com.hussain.gridline.GridLineMod;
import com.hussain.gridline.ModBlocks;
import com.hussain.gridline.menu.GeneratorMenu;
import com.hussain.gridline.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GeneratorBlockEntity extends BlockEntity implements MenuProvider {
    public static final int MAX_ENERGY = 20000;
    private int energy = 0;
    private int burnTime = 0;
    private int maxBurnTime = 0;
    private int ampLimit = 20; // 10, 20, 40
    private boolean breakerOn = true;
    private int currentDraw = 0;

    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return ForgeHooks.getBurnTime(stack, null) > 0;
        }
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private LazyOptional<IItemHandler> itemHandler = LazyOptional.empty();

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energy;
                case 1 -> burnTime;
                case 2 -> maxBurnTime;
                case 3 -> ampLimit;
                case 4 -> breakerOn ? 1 : 0;
                case 5 -> currentDraw;
                default -> 0;
            };
        }
        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> energy = value;
                case 1 -> burnTime = value;
                case 2 -> maxBurnTime = value;
                case 3 -> ampLimit = value;
                case 4 -> breakerOn = value != 0;
                case 5 -> currentDraw = value;
            }
        }
        @Override
        public int getCount() { return 6; }
    };

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.GENERATOR_BE.get(), pos, state);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.rocket_mod.generator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new GeneratorMenu(id, inv, this, data);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GeneratorBlockEntity be) {
        if (level.isClientSide) return;

        boolean changed = false;
        if (be.burnTime > 0) {
            be.burnTime--;
            if (be.breakerOn && be.energy < MAX_ENERGY) {
                int gen = be.ampLimit * 2; // مثال بسيط: 20A -> 40 FE/t
                be.energy = Math.min(MAX_ENERGY, be.energy + gen);
            }
            changed = true;
        } else if (be.breakerOn && be.energy < MAX_ENERGY) {
            ItemStack fuel = be.inventory.getStackInSlot(0);
            int bt = ForgeHooks.getBurnTime(fuel, null);
            if (bt > 0) {
                be.burnTime = bt;
                be.maxBurnTime = bt;
                fuel.shrink(1);
                changed = true;
            }
        }

        // حساب حمل المصابيح القريبة (مثال مؤقت حتى نربط الشبكة بالأسلاك)
        int lamps = 0;
        for (int dx = -8; dx <= 8; dx++) {
            for (int dy = -8; dy <= 8; dy++) {
                for (int dz = -8; dz <= 8; dz++) {
                    BlockPos p = pos.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(ModBlocks.STREET_LAMP.get())) lamps++;
                }
            }
        }
        be.currentDraw = lamps * 5; // كل مصباح 5A تقريباً
        if (be.breakerOn && be.currentDraw > be.ampLimit) {
            be.breakerOn = false; // فصل الجوزة عند Overload
            changed = true;
        }

        if (changed) be.setChanged();
    }

    public void cycleAmpLimit() {
        ampLimit = (ampLimit == 10) ? 20 : (ampLimit == 20) ? 40 : 10;
        setChanged();
    }

    public void toggleBreaker() {
        breakerOn = !breakerOn;
        if (level != null && !level.isClientSide && breakerOn) { level.playSound(null, worldPosition, ModSounds.GENERATOR_START.get(), SoundSource.BLOCKS, 1.0f, 1.0f); }
        setChanged();
    }

    public boolean hasPower() {
        return breakerOn && energy >= 20;
    }

    public IItemHandler getInventory() { return inventory; }

    @Override
    public void onLoad() {
        super.onLoad();
        itemHandler = LazyOptional.of(() -> inventory);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandler.invalidate();
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable net.minecraft.core.Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemHandler.cast();
        return super.getCapability(cap, side);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inv", inventory.serializeNBT());
        tag.putInt("energy", energy);
        tag.putInt("burn", burnTime);
        tag.putInt("maxBurn", maxBurnTime);
        tag.putInt("amp", ampLimit);
        tag.putBoolean("breaker", breakerOn);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inv")) inventory.deserializeNBT(tag.getCompound("inv"));
        energy = tag.getInt("energy");
        burnTime = tag.getInt("burn");
        maxBurnTime = tag.getInt("maxBurn");
        ampLimit = tag.contains("amp") ? tag.getInt("amp") : 20;
        breakerOn = !tag.contains("breaker") || tag.getBoolean("breaker");
    }

    public boolean consumeEnergy(int amount) {
        if (!breakerOn || energy < amount) return false;
        energy -= amount;
        setChanged();
        return true;
    }
}
