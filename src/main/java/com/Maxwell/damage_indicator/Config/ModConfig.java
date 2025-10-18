package com.Maxwell.damage_indicator.Config;

import net.minecraftforge.common.ForgeConfigSpec;

    public class ModConfig {

        public static class Client {
            public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
            public static final ForgeConfigSpec SPEC;
            public static final ForgeConfigSpec.BooleanValue ENABLE_3D_DAMAGE_INDICATOR;
            public static final ForgeConfigSpec.BooleanValue ENABLE_2D_DAMAGE_INDICATOR;
            public static final ForgeConfigSpec.DoubleValue DAMAGE_3D_INDICATOR_DISTANCE;
            public static final ForgeConfigSpec.DoubleValue DAMAGE_3D_INDICATOR_OFFSET_X;
            public static final ForgeConfigSpec.DoubleValue DAMAGE_3D_INDICATOR_OFFSET_Y;
            public static final ForgeConfigSpec.DoubleValue DAMAGE_3D_INDICATOR_OFFSET_Z;
            public static final ForgeConfigSpec.DoubleValue DAMAGE_3D_INDICATOR_SIZE;
            public static final ForgeConfigSpec.DoubleValue DAMAGE_2D_INDICATOR_DISTANCE;
            public static final ForgeConfigSpec.DoubleValue DAMAGE_2D_INDICATOR_SIZE;

            static {
                BUILDER.push("Settings");
                BUILDER.push("3D Damage Indicator");

                ENABLE_3D_DAMAGE_INDICATOR = BUILDER
                        .comment("Enable 3D Damage Indicator (true or false)")
                        .define("Enable_3D_Damage_Indicator", false);

                DAMAGE_3D_INDICATOR_DISTANCE = BUILDER
                        .comment("Distance of the 3D Damage Indicator from the player (in blocks).")
                        .defineInRange("Damage_3D_Indicator_Distance", 1.5, 0.0, 10.0);

                DAMAGE_3D_INDICATOR_OFFSET_X = BUILDER
                        .comment("Offset of the 3D damage indicator's origin point on the X-axis.")
                        .defineInRange("Damage_3D_Indicator_OffsetX", 0.0, -10.0, 10.0);

                DAMAGE_3D_INDICATOR_OFFSET_Y = BUILDER
                        .comment("Offset of the 3D damage indicator's origin point on the Y-axis. (Default is player's center height)")
                        .defineInRange("Damage_3D_Indicator_OffsetY", 0.8, -10.0, 10.0);

                DAMAGE_3D_INDICATOR_OFFSET_Z = BUILDER
                        .comment("Offset of the 3D damage indicator's origin point on the Z-axis.")
                        .defineInRange("Damage_3D_Indicator_OffsetZ", 0.0, -10.0, 10.0);

                DAMAGE_3D_INDICATOR_SIZE = BUILDER
                        .comment("Determines the size (length) of the 3D damage indicator arrow.")
                        .defineInRange("Damage_3D_Indicator_Size", 0.5, 0.1, 5.0);
                BUILDER.pop();
                BUILDER.push("2D Damage Indicator");

                ENABLE_2D_DAMAGE_INDICATOR = BUILDER
                        .comment("Enable 2D Damage Indicator (true or false)")
                        .define("Enable_2D_Damage_Indicator", true);

                DAMAGE_2D_INDICATOR_DISTANCE = BUILDER
                        .comment("Determines how far away the indicator is from the crosshairs.(The lower the number, the closer you are to the crosshair.)")
                        .defineInRange("Damage_2D_Indicator_Distance", 60.0, 0.0, 150.0);

                DAMAGE_2D_INDICATOR_SIZE = BUILDER
                        .comment("Determines the size of the damage indicator.")
                        .defineInRange("Damage_2D_Indicator_Size", 8.0, 0.0, 60.0);
                BUILDER.pop();
                BUILDER.pop();
                SPEC = BUILDER.build();
            }
        }
    }