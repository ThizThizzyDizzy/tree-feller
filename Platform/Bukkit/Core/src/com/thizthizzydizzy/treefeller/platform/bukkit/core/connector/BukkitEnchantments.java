package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import org.bukkit.enchantments.Enchantment;
import java.util.Locale;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
/** Translate Minecraft enchantment keys through the selected Bukkit API. */
public final class BukkitEnchantments {
    private BukkitEnchantments() {}
    public static Enchantment find(String name) {
        if(name==null)return null;
        Enchantment registered=(Enchantment)Identifiers.nativeValue(IdentifierType.ENCHANTMENT,name);
        if(registered!=null)return registered;
        // Plugins may register legacy enchantments after the initial catalog is built.
        String nativeName=name.startsWith("minecraft:")?name.substring(10):name;
        Enchantment nativeValue=Enchantment.getByName(nativeName);
        return nativeValue!=null?nativeValue:Enchantment.getByName(nativeName.toUpperCase(Locale.ROOT));
    }
}
