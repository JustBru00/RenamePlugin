/**
 * @author Justin "JustBru00" Brubaker
 *
 * This is licensed under the MPL Version 2.0. See license info in LICENSE.txt
 */
package com.gmail.justbru00.epic.rename.multiversion;

import com.gmail.justbru00.epic.rename.utils.v3.Messager;

public class ServerVersion {

    private final int major;
    private final int minor;
    private final int patch;

    public ServerVersion(int major, int minor, int patch) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
    }

    public boolean isAtLeast(int major, int minor, int patch) {
        if (this.major > major) return true;
        if (this.major < major) return false;
        if (this.minor > minor) return true;
        if (this.minor < minor) return false;
        return this.patch >= patch;
    }

    public boolean isLessThan(int major, int minor, int patch) {
        if (this.major < major) return true;
        if (this.major > major) return false;
        if (this.minor < minor) return true;
        if (this.minor > minor) return false;
        return this.patch < patch;
    }

    public boolean isLessThanOrEqualTo(int major, int minor, int patch) {
        if (this.major < major) return true;
        if (this.major > major) return false;
        if (this.minor < minor) return true;
        if (this.minor > minor) return false;
        return this.patch <= patch;
    }

    public static ServerVersion parseVersion(String version) {
        try {
            String[] parts = version.split("\\.");
            int[] nums = new int[3];
            int count = 0;
            for (int i = 0; i < parts.length; i++) {
                if (count == 3 || !isNumeric(parts[i])) {
                    break;
                }
                nums[count] = Integer.parseInt(parts[i]);
                count++;
            }
            if (count == 0) {
                throw new NumberFormatException(version);
            }
            return new ServerVersion(nums[0], nums[1], nums[2]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            Messager.msgConsole("&c[CheckServerVersion] Failed to parse the MC version from '" + version + "'.  Assuming 1.20.5 or newer.");
            return new ServerVersion(1, 20, 5);
        }
    }

    private static boolean isNumeric(String part) {
        if (part == null || part.length() == 0) {
            return false;
        }
        for (int i = 0; i < part.length(); i++) {
            if (!Character.isDigit(part.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
