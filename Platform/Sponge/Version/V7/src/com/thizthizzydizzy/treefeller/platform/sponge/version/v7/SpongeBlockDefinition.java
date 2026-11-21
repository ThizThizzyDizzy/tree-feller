package com.thizthizzydizzy.treefeller.platform.sponge.version.v7;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import com.thizthizzydizzy.treefeller.core.config.structure.special.BlockDefinition;
import org.spongepowered.api.block.BlockState;
import org.spongepowered.api.block.BlockType;
import org.spongepowered.api.data.key.Keys;
public class SpongeBlockDefinition extends BlockDefinition{
    public SpongeBlockDefinition(){}
    public SpongeBlockDefinition(String value){material=Identifiers.resolve(IdentifierType.BLOCK,readMaterial(value));validate();}
    public BlockType type(){return material==null?null:SpongeMaterials.block(material).getType();}
    public boolean matches(BlockState state){
        if(material!=null){
            BlockState expected=SpongeMaterials.block(material);
            if(!expected.getType().equals(state.getType())||!SpongeMaterials.name(expected).equals(SpongeMaterials.name(state)))return false;
        }
        return matchesPersistent(state.get(Keys.DECAYABLE).map(v -> !v).orElse(null));
    }
    @Override public void validate(){super.validate();type();}
    @Override public Object asSimplified(){return simplify(material);}
}
