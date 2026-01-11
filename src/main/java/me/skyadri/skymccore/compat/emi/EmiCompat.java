package me.skyadri.skymccore.compat.emi;


import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

@EmiEntrypoint
public class EmiCompat implements EmiPlugin {

    @Override
    public void register(EmiRegistry emiRegistry) {
            EmiSmithingRecipe.addEnchantments(emiRegistry);
        }
    }

