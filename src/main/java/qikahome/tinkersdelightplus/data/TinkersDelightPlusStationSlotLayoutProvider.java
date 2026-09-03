package qikahome.tinkersdelightplus.data;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.ArmorItem;
import qikahome.tinkersdelightplus.ModRegistry;
import slimeknights.tconstruct.library.data.tinkering.AbstractStationSlotLayoutProvider;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.tools.TinkerToolParts;

/** 工匠站布局：工匠厨锅的三部件槽（maille / potBody / helmet plating） */
public class TinkersDelightPlusStationSlotLayoutProvider extends AbstractStationSlotLayoutProvider {

    public TinkersDelightPlusStationSlotLayoutProvider(PackOutput packOutput) {
        super(packOutput);
    }
    public static StationSlotLayout cookingPot;
    @Override
    protected void addLayouts() {
        cookingPot = defineModifiable(ModRegistry.cookingPot)
                .sortIndex(150)
                .addInputItem(TinkerToolParts.maille, 33, 23)
                .addInputItem(ModRegistry.potBody, 33, 43)
                .addInputItem(TinkerToolParts.plating.get(ArmorItem.Type.HELMET), 33, 63)
                .build();
    }

    @Override
    public String getName() {
        return "Tinkers Delight Plus Tinker Station Slot Layouts";
    }
}
