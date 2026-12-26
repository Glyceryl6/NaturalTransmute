package com.zg.natural_transmute.common.blocks.state.properties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.StringRepresentable;

@AllArgsConstructor
@Getter
@MethodsReturnNonnullByDefault
public enum HCStovePart implements StringRepresentable {

    /*
    Facing to north,
    Left to right is west to east.

    Top layer (y=1)
    TL TC TR

    Bottom layer (y=0)
    BL BC BR

    B2 is the main part.
     */
    BOTTOM_LEFT(-1, 0, "bottom_left"),
    BOTTOM_CENTER(0, 0, "bottom_center", true),
    BOTTOM_RIGHT(1, 0, "bottom_right"),
    TOP_LEFT(-1, 1, "top_left"),
    TOP_CENTER(0, 1, "top_center"),
    TOP_RIGHT(1, 1, "top_right"),
    ;

    public static final HCStovePart MAIN_BLOCK = BOTTOM_CENTER;

    private final int x;
    private final int y;
    private final String name;
    private final boolean isMainBlock;

    HCStovePart(int x, int y, String name) {
        this(x, y, name, false);
    }

    public String toString() {
        return this.name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public Vec3i getRelativePos(Direction facing) {
        Direction right = facing.getClockWise();
        return new Vec3i(right.getStepX() * this.x, this.y, right.getStepZ() * this.x);
    }

    public Vec3i getRelativeMainPos(Direction facing) {
        return this.getRelativePos(facing).multiply(-1);
    }
}
