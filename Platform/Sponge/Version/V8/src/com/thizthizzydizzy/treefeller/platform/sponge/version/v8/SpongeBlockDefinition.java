package com.thizthizzydizzy.treefeller.platform.sponge.version.v8;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.block.BlockType;
import org.spongepowered.api.data.Keys;
public class SpongeBlockDefinition extends BlockDefinition{
    public SpongeBlockDefinition(){}
    public SpongeBlockDefinition(String value){material=Identifiers.resolve(IdentifierType.BLOCK,readMaterial(value));validate();}
    public BlockType type(){return material==null?null:SpongeMaterials.block(material).type();}
    public boolean matches(BlockState state){return (material==null||SpongeMaterials.name(SpongeMaterials.block(material)).equals(SpongeMaterials.name(state)))&&matchesPersistent(state.get(Keys.IS_PERSISTENT).orElse(null));}
    @Override public void validate(){super.validate();type();}
    @Override public Object asSimplified(){return simplify(material);}
}
