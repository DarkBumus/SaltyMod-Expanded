package darkbum.saltymod.common.config;

import net.minecraftforge.common.config.Configuration;

/**
 * Handles configuration settings for vanilla Minecraft content changes in SaltyMod Expanded.
 * <p>
 * This class manages configuration options that adjust the properties, recipes, and stack sizes
 * of vanilla Minecraft items, particularly foods. These changes are intended to align with
 * the new balancing introduced by SaltyMod.
 * <p>
 * This class is initialized during the pre-initialization stage of the mod lifecycle.
 *
 * @author DarkBum
 * @since 2.0.0
 */
public class ModConfigurationVanillaChanges {

    // Category Strings
    private static final String categoryNameVan = "vanilla changes";
    private static final String categoryDescriptionVan = "All the Vanilla Changes configuration that does not touch Mixins";
    private static final String categoryNameVanBon = "vanilla changes | bone meal";
    private static final String categoryDescriptionVanBon = "All the Bone Meal Changes configuration";
    private static final String categoryNameVanVin = "vanilla changes | vines";
    private static final String categoryDescriptionVanVin = "All the Vines Changes configuration";
    private static final String categoryNameVanMix = "vanilla changes | mixins";
    private static final String categoryDescriptionVanMix = "All the Vanilla Changes configuration that touches Mixins";

    // Replacement Strings
    @SuppressWarnings("unused")
    private static final String enableFeatures = "Enables the following features:";
    @SuppressWarnings("unused")
    private static final String compatibilityString1 = "Notes: This is for when you have Et Futurum Requiem installed, but for some reason, don't want ";
    @SuppressWarnings("unused")
    private static final String compatibilityString2 = " to be present";

    // Mixins Strings
    private static final String changedClasses = "Classes changed: ";
    private static final String changedMethods = "Methods changed: ";

    // Config Options VanillaChanges
    public static boolean enableVanillaFoodValueChanges;

    public static boolean enableRecipeChanges;

    public static boolean enableMushroomStewStacksize16;

    public static boolean enableHoeHarvesting;
    public static boolean enableDispenserHarvesting;
    public static int[] dispenserHarvestingArea;

    // Config Options VanillaChanges Bone Meal
    public static boolean enableBoneMealCactus;
    public static boolean enableBoneMealSugarCane;
    public static boolean enableBoneMealNetherWart;
    public static boolean enableBoneMealVines;
    public static boolean enableBoneMealMelons;
    public static boolean enableBoneMealPumpkin;
    public static boolean enableBoneMealLilyPads;
    public static boolean enableBoneMealFlowers;
    public static boolean enableBoneMealSandClay;
    public static boolean enableBoneMealMycelium;
    public static boolean enableBoneMealStone;
    public static boolean enableDispenserBonemealing;

    // Config Options VanillaChanges Vines
    public static boolean enableVineClimbing;

    // Config Options VanillaChanges Mixins
    public static boolean changeSaltGrassParticles;

    /**
     * Initializes the configuration settings for vanilla Minecraft changes by reading values from the provided configuration file.
     * <p>
     *
     * @param config The configuration file object to read from.
     */
    public static void init(Configuration config) {
        config.setCategoryComment(categoryNameVan, categoryDescriptionVan);

        enableVanillaFoodValueChanges = config.getBoolean(
            "01-enableVanillaFoodValueChanges",
            categoryNameVan,
            true,
            "Changes the food values of the vanilla Foods, to better fit the new balancing:"
            + "\nApple - 2 | 0.3f (Has a chance to give Speed for 5 seconds)"
            + "\nMushroom Stew - 5 | 0.7f (Has a chance to give Strength for 15 seconds)"
            + "\nBread - 3 | 0.5f"
            + "\nPorkchop - 2 | 0.6f"
            + "\nCooked Porkchop - 4 | 0.6f (Has a chance to give Health Boost for 5 seconds)"
            + "\nGolden Apple - 4 | 0.6f (Gives Speed for 45 seconds)"
            + "\nFish (All Fish) - 1 | 0.5f (Has a chance to give Water Breathing for 5 seconds)"
            + "\nCooked Fish (All Fish) - 3 | 0.5f (Has a chance to give Water Breathing for 5 seconds)"
            + "\nCookie - 2 | 0.1f (Has a chance to give Haste for 5 seconds)"
            + "\nMelon Slice - 1 | 0.3f (Added Fire Resistance for 5 seconds)"
            + "\nBeef - 2 | 0.6f"
            + "\nSteak - 4 | 0.6f (Has a chance to give Health Boost for 5 seconds)"
            + "\nChicken - 1 | 0.6f"
            + "\nCooked Chicken - 3 | 0.6f (Has a chance to give Health Boost for 5 seconds)"
            + "\nRotten Flesh - 1 | 0.3f"
            + "\nSpider Eye - 1 | 0.3f"
            + "\nCarrot - 1 | 0.3f (Has a achance to give Night Vision for 5 seconds)"
            + "\nPotato - 2 | 0.3f"
            + "\nBaked Potato - 3 | 0.5f"
            + "\nPoisonous Potato - 1 | 0.3f"
            + "\nGolden Carrot - 4 | 1.2f (Has a chance to give Night Vision for 45 seconds)"
            + "\nPumpkin Pie - 7 | 0.9f (Has a chance to give resistance for 90 seconds)"
            + "\nNotes: The first value refers to the number of half hunger shanks the respective item returns. The second value refers to the saturation. For a more detailed understanding, refer to this table and halve the \"Saturation Ratio\" values depicted there: https://minecraft.wiki/w/Food#Foods"
            + "\n");

        enableRecipeChanges = config.getBoolean(
            "02-enableRecipeChanges",
            categoryNameVan,
            true,
            "Changes the following vanilla Crafting Recipes:"
            + "\nMushroom Stew - Now gets crafted with an Ore Dictionary, allowing you to use either two Mushrooms to craft it"
            + "\nBread - Now gets crafted by burning Dough in a Furnace (or a Smoker, if Et Futurum Requiem is installed)"
            + "\nCake - Now gets crafted with only one Milk Bucket in the upper row and one Dough in the lower row, instead of three pieces of Wheat"
            + "\nCookie - Now gets crafted with Dough and Cocoa Beans, instead of two pieces of Wheat"
            + "\nPumpkin Pie - Now also needs Dough in addition to Pumpkin, Sugar and an Egg"
            + "\n");

        enableMushroomStewStacksize16 = config.getBoolean(
            "03-enableItemSoupStacksize16",
            categoryNameVan,
            true,
            "Changes the maximum stacksize of Mushroom Stew to 16."
            + "\nThis only changes the stacksize of Mushroom Stew. For modded food items that extends from ItemSoup, see mod_compatibility.cfg."
            + "\n");

        enableHoeHarvesting = config.getBoolean(
            "04-enableHoeHarvesting",
            categoryNameVan,
            true,
            "Enables harvesting Crops with a Hoe."
            + "\n");

        enableDispenserHarvesting = config.getBoolean(
            "05-enableDispenserHarvesting",
            categoryNameVan,
            true,
            "Enables harvesting Crops with a Dispenser with a Hoe inside."
            + "\n");

        dispenserHarvestingArea = config.get(
            categoryNameVan,
            "06-dispenserHarvestingArea",
            new int[] {5, 2, 5},
            "Defines the dimensions of the area harvested by Dispensers."
            + "\nThe values represent width, height and depth, respectively."
            + "\n [range: 1 ~ 15, default: 5, 2, 5]")
            .setMinValue(1).setMaxValue(15).getIntList();

        config.setCategoryComment(categoryNameVanBon, categoryDescriptionVanBon);

        enableBoneMealCactus = config.getBoolean(
            "01-enableBoneMealCactus",
            categoryNameVanBon,
            true,
            "Allows growing Cactus with Bone Meal."
            + "\n");
        enableBoneMealSugarCane = config.getBoolean(
            "02-enableBoneMealSugarCane",
            categoryNameVanBon,
            true,
            "Allows growing Sugar Cane with Bone Meal."
            + "\n");
        enableBoneMealNetherWart = config.getBoolean(
            "03-enableBoneMealNetherWart",
            categoryNameVanBon,
            true,
            "Allows growing Nether Wart with Bone Meal."
            + "\n");
        enableBoneMealVines = config.getBoolean(
            "04-enableBoneMealVines",
            categoryNameVanBon,
            true,
            "Allows growing Vines with Bone Meal."
            + "\n");
        enableBoneMealMelons = config.getBoolean(
            "05-enableBoneMealMelons",
            categoryNameVanBon,
            true,
            "Allows growing Melons with Bone Meal."
            + "\n");
        enableBoneMealPumpkin = config.getBoolean(
            "06-enableBoneMealPumpkin",
            categoryNameVanBon,
            true,
            "Allows growing Pumpkin with Bone Meal."
            + "\n");
        enableBoneMealLilyPads = config.getBoolean(
            "07-enableBoneMealLilyPads",
            categoryNameVanBon,
            true,
            "Allows growing Lily Pads with Bone Meal."
            + "\n");
        enableBoneMealFlowers = config.getBoolean(
            "08-enableBoneMealFlowers",
            categoryNameVanBon,
            true,
            "Allows growing Flowers with Bone Meal."
            + "\n");
        enableBoneMealSandClay = config.getBoolean(
            "09-enableBoneMealSandClay",
            categoryNameVanBon,
            true,
            "Allows growing Dead Bushes on Sand and Hardened Clay with Bone Meal."
            + "\n");
        enableBoneMealMycelium = config.getBoolean(
            "10-enableBoneMealMycelium",
            categoryNameVanBon,
            true,
            "Allows growing Mushrooms on Mycelium with Bone Meal."
            + "\n");
        enableBoneMealStone = config.getBoolean(
            "11-enableBoneMealStone",
            categoryNameVanBon,
            true,
            "Allows turning Stones into their Mossy variants with Bone Meal."
            + "\n");

        config.setCategoryComment(categoryNameVanVin, categoryDescriptionVanVin);

        enableVineClimbing = config.getBoolean(
            "01-enableVineClimbing",
            categoryNameVanVin,
            true,
            "Allows climbing up Vines with the Jump button."
            + "\n");

        config.setCategoryComment(categoryNameVanMix, categoryDescriptionVanMix);

        changeSaltGrassParticles = config.getBoolean(
            "01-changeSaltGrassParticles",
            categoryNameVanMix,
            true,
            "Changes the particle render color for Salt Grass blocks"
            + "\n false sets the value to the vanilla value of BlockGrass's getRenderColor, which makes the particles green"
            + "\n" + changedClasses + "EntityDiggingFX.class"
            + "\n" + changedMethods + "getRenderColor()"
            + "\n");
    }
}
