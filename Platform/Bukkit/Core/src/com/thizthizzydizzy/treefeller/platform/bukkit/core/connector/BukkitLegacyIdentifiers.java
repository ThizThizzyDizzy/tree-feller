package com.thizthizzydizzy.treefeller.platform.bukkit.core.connector;
import com.thizthizzydizzy.treefeller.core.identifier.Identifiers;
import com.thizthizzydizzy.treefeller.core.identifier.IdentifierType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
/** Registry metadata missing from the pre-Keyed Bukkit effect APIs. */
public final class BukkitLegacyIdentifiers{
    private BukkitLegacyIdentifiers(){}
    private static String craft(String type){return Bukkit.getServer().getClass().getPackage().getName()+"."+type;}
    public static void sounds(){
        try{
            Method key=Class.forName(craft("CraftSound")).getMethod("getSound",Sound.class);
            for(Sound sound:Sound.values())Identifiers.register(IdentifierType.SOUND,(String)key.invoke(null,sound),sound,sound.name());
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot read legacy Bukkit sound keys",ex);}
    }
    public static void particles(){
        try{
            Class<?> particles=Class.forName(craft("CraftParticle"));
            Field registry=particles.getDeclaredField("particles");registry.setAccessible(true);
            for(Map.Entry<?,?> entry:((Map<?,?>)registry.get(null)).entrySet()){
                Enum<?> particle=(Enum<?>)entry.getKey();
                Identifiers.register(IdentifierType.PARTICLE,entry.getValue().toString(),particle,particle.name());
            }
            Field aliases=particles.getDeclaredField("aliases");aliases.setAccessible(true);
            for(Map.Entry<?,?> entry:((Map<?,?>)aliases.get(null)).entrySet()){
                Enum<?> alias=(Enum<?>)entry.getKey();
                // MaterialData payloads were not supported by the previous playback parser.
                if(alias.name().startsWith("LEGACY_"))continue;
                Identifiers.alias(IdentifierType.PARTICLE,alias.name(),((Enum<?>)entry.getValue()).name());
            }
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Cannot read legacy Bukkit particle keys",ex);}
    }
}
