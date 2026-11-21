package com.thizthizzydizzy.treefeller.core.control;
import java.util.Locale;
/** Command defaults shared with native permission registrations. */
public enum CommandPermission{
    HELP(true),TOGGLE(true),RELOAD(false),DEBUG(false),CONFIG(false);
    public final boolean publicByDefault;
    CommandPermission(boolean publicByDefault){this.publicByDefault=publicByDefault;}
    public String node(){return "treefeller."+name().toLowerCase(Locale.ROOT);}
}
