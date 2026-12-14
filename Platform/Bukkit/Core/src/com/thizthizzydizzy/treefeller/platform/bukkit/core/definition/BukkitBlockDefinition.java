package com.thizthizzydizzy.treefeller.platform.bukkit.core.definition;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import com.thizthizzydizzy.treefeller.platform.bukkit.core.connector.BukkitConnector;
import org.bukkit.Material;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import org.bukkit.block.Block;
public class BukkitBlockDefinition extends BlockDefinition{
    public BukkitBlockDefinition(){
    }
    public BukkitBlockDefinition(String str){
        material=Identifiers.resolve(IdentifierType.BLOCK,readMaterial(str));
        validate();
    }
    public BukkitBlockDefinition(Material material){
        this.material=Identifiers.name(IdentifierType.BLOCK,material);
    }
    public Material type(){
        if(material==null)return null;
        Material type=(Material)Identifiers.nativeValue(IdentifierType.BLOCK,material);
        if(type==null)throw new IllegalArgumentException("Unknown block material: "+material);
        return type;
    }
    @Override public void validate(){super.validate();type();}
    @Override
    public Object asSimplified(){
        return simplify(material==null?null:Identifiers.resolve(IdentifierType.BLOCK,material));
    }
    public boolean matches(Block block){
        if(material!=null&&!BukkitConnector.blockData.matchesMaterial(block,type(),material))return false;
        return matchesPersistent(BukkitConnector.blockData.getPersistent(block))
                &&(nbt==null||matchesNbt(BukkitConnector.nbt,BukkitConnector.nbt.block(block)));
    }
}
