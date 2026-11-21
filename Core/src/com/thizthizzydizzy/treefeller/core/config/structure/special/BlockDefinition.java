package com.thizthizzydizzy.treefeller.core.config.structure.special;
import com.thizthizzydizzy.treefeller.core.config.ConfigComment;
import com.thizthizzydizzy.treefeller.core.identifier.Identifier;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
/** Shared block-state filters; platforms supply native state values. */
public abstract class BlockDefinition extends com.thizthizzydizzy.treefeller.core.nbt.NbtDefinition implements IBlockDefinition{
    @Identifier(IdentifierType.BLOCK)
    @ConfigComment("A block resource identifier; omitted namespaces default to minecraft. Native platform aliases are accepted.")
    public String material;
    @ConfigComment("Required leaf persistent state: false for natural leaves, true for player-placed leaves, omitted/null for either. Ignored on blocks without this state.")
    public Boolean persistent;

    @Override public void validate(){
        if(material!=null&&material.indexOf('[')>=0)throw new IllegalArgumentException("Block definitions require material identifiers; block-state suffixes are only supported in particle payloads");
    }

    protected final Object simplify(String material){
        material=Identifiers.resolve(IdentifierType.BLOCK,material);
        if(persistent==null&&nbt==null)return material;
        java.util.Map<String,Object> definition=new java.util.LinkedHashMap<>();
        if(material!=null)definition.put("material",material);
        if(persistent!=null)definition.put("persistent",persistent);
        if(nbt!=null)definition.put("nbt",nbt);
        return definition;
    }

    public final boolean matchesPersistent(Boolean state){
        return persistent==null||state==null||persistent.equals(state);
    }
}
