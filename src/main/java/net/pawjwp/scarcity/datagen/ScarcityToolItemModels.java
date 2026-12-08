package net.pawjwp.scarcity.datagen;

import com.google.gson.JsonObject;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.pawjwp.scarcity.Scarcity;
import net.pawjwp.scarcity.compat.tinkers.TinkersCompat;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.data.AbstractToolItemModelProvider;

import java.io.IOException;

public class ScarcityToolItemModels extends AbstractToolItemModelProvider {
    public ScarcityToolItemModels(PackOutput packOutput, ExistingFileHelper existingFileHelper) {
        super(packOutput, existingFileHelper, Scarcity.MOD_ID);
    }

    @Override
    protected void addModels() throws IOException {
        JsonObject toolBlocking = readJson(TConstruct.getResource("base/tool_blocking"));
        tool(TinkersCompat.CROOK::getId, toolBlocking, "head");
        tool(TinkersCompat.CRUSHING_HAMMER::getId, toolBlocking, "head");
    }

    @Override
    public String getName() {
        return "Scarcity Tool Item Models";
    }
}
