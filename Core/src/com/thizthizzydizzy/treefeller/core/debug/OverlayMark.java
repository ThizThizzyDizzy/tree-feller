package com.thizthizzydizzy.treefeller.core.debug;
/** Semantic world markers. Platforms translate these to their visualization mechanism. */
public enum OverlayMark {
    ROOT, TRUNK, SECONDARY_TRUNK, SECTION_TRUNK, LEAVES, SECONDARY_LEAVES, SECTION_LEAVES,
    OWNED_LEAVES, SECTION_OWNED_LEAVES, EXTENDED_LEAVES, DECORATION, SECTION_DECORATION,
    CANDIDATE, REJECTED, ACCEPTED, SELECTED, RETAINED, REMOVED, CONVERTED, LANDING, DROP, REPLANT, EFFECT, CASCADE;
    /** Default palette shared by platform renderers. */
    public String material(){
        switch(this){
            case ROOT:case RETAINED:return "coal_block";
            case TRUNK:case LANDING:return "gold_block";
            case SECONDARY_TRUNK:return "redstone_block";
            case SECTION_TRUNK:return "gold_ore";
            case LEAVES:return "iron_block";
            case SECONDARY_LEAVES:return "stone";
            case SECTION_LEAVES:return "iron_ore";
            case OWNED_LEAVES:case ACCEPTED:case SELECTED:return "emerald_block";
            case SECTION_OWNED_LEAVES:case REPLANT:return "emerald_ore";
            case EXTENDED_LEAVES:return "obsidian";
            case DECORATION:case CASCADE:return "diamond_block";
            case SECTION_DECORATION:return "diamond_ore";
            case CANDIDATE:return "glass";
            case REJECTED:return "red_stained_glass";
            case REMOVED:return "air";
            case CONVERTED:return "lapis_block";
            case DROP:return "lapis_ore";
            case EFFECT:return "glowstone";
            default:throw new AssertionError(this);
        }
    }
}
