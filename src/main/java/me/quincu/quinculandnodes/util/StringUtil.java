package me.quincu.quinculandnodes.util;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtil {

    private static final Pattern HEX_PATTERN = Pattern.compile( "&#([A-Fa-f0-9]{6})");
    private static final char COLOR_CHAR = ChatColor.COLOR_CHAR;

    private static String translateHexColorCodes(String message) {
        //Sourced from this post by imDaniX: https://github.com/SpigotMC/BungeeCord/pull/2883#issuecomment-653955600
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer(message.length() + 4 * 8);
        while (matcher.find()) {
            String group = matcher.group(1);
            matcher.appendReplacement(buffer, COLOR_CHAR + "x"
                    + COLOR_CHAR + group.charAt(0) + COLOR_CHAR + group.charAt(1)
                    + COLOR_CHAR + group.charAt(2) + COLOR_CHAR + group.charAt(3)
                    + COLOR_CHAR + group.charAt(4) + COLOR_CHAR + group.charAt(5)
            );
        }
        return matcher.appendTail(buffer).toString();
    }

    public static String color(String old){
        String t = ChatColor.translateAlternateColorCodes('&', old);
        return translateHexColorCodes(t);
    }

    private static final String[] letters = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "a", "b", "c", "d", "e", "f", "g", "h", "A", "B", "C", "D", "E", "F", "G", "H"};
    public static String generateTwelveCharID(){
        String build = "";
        int i = 0;
        while (i < 12){

            int randomIndex = (int) (Math.random() * letters.length);
            String charString = letters[randomIndex];
            build = build + charString;

            i++;
        }

        return build;
    }

    public static Location fromString(String input){

        String[] data = input.split(":");

        String worldName = data[0];
        int x = Integer.parseInt(data[1]);
        int y = Integer.parseInt(data[2]);
        int z = Integer.parseInt(data[3]);

        return new Location(Bukkit.getWorld(worldName), x, y ,z);

    }

    public static String fromLocation(Location location){

        String build = "";

        build = build + location.getWorld().getName();
        build = build + ":" + location.getBlockX();
        build = build + ":" + location.getBlockY();
        build = build + ":" + location.getBlockZ();

        return build;
    }

}
