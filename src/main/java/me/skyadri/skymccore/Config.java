package me.skyadri.skymccore;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {

    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        COMMON = new Common(builder);
        COMMON_SPEC = builder.build();
    }

    public static class Common {
        public final ForgeConfigSpec.ConfigValue<String> diamondPortalMessage;

        public Common(ForgeConfigSpec.Builder builder) {
            builder.comment("General settings for SkyMC Core")
                    .push("general");

            diamondPortalMessage = builder
                    .comment("Message shown when player tries to throw diamond near Twilight Forest portal")
                    .define("diamondPortalMessage", "You need a Tier 4 Rocket to fly to the Twilight Forest planet");

            builder.pop();
        }
    }
}
