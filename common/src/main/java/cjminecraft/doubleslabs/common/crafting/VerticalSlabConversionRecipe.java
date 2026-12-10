package cjminecraft.doubleslabs.common.crafting;

import cjminecraft.doubleslabs.common.Internal;
import cjminecraft.doubleslabs.common.init.DSItems;
import cjminecraft.doubleslabs.common.init.DSRecipes;
import cjminecraft.doubleslabs.common.item.VerticalSlabItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class VerticalSlabConversionRecipe extends CustomRecipe {

    private static final Ingredient VERTICAL_SLAB = Ingredient.of(DSItems.VERTICAL_SLAB.get());

    public VerticalSlabConversionRecipe(CraftingBookCategory category) {
        super(category);
    }

    private Optional<ItemStack> getMatch(CraftingInput craftingInput) {
        if (craftingInput.ingredientCount() != 1) {
            return Optional.empty();
        }

        ItemStack stack = ItemStack.EMPTY;
        for (int i = 0; i < craftingInput.size(); i++) {
            final var item = craftingInput.getItem(i);
            if (!item.isEmpty()) {
                if (!stack.isEmpty()) {
                    return Optional.empty();
                }
                stack = item;
            }
        }

        if (stack.isEmpty()) {
            return Optional.empty();
        }

        if (VERTICAL_SLAB.test(stack)) {
            final var content = stack.get(DSItems.VERTICAL_SLAB_CONTENT.get());
            return content != null && !content.isEmpty() ? Optional.of(stack) : Optional.empty();
        }

        return Internal.getSlabHelper().isHorizontalSlab(stack) ? Optional.of(stack) : Optional.empty();
    }

    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        return getMatch(craftingInput).isPresent();
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput, HolderLookup.Provider provider) {
        return getMatch(craftingInput).map(stack -> {
            if (VERTICAL_SLAB.test(stack)) {
                final var content = stack.get(DSItems.VERTICAL_SLAB_CONTENT.get());
                return content != null && !content.isEmpty() ? content.getItem().copy() : ItemStack.EMPTY;
            } else {
                return VerticalSlabItem.of(stack);
            }
        }).orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return DSRecipes.VERTICAL_SLAB_CONVERSION_SERIALIZER.get();
    }
}
