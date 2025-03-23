package com.galka.hid;

import com.galka.service.GsonProvider;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class KeyMapper {
    private static final Map<Integer, String> keyMap = new HashMap<>();
    private static final Map<Integer, String> shiftKeyMap = new HashMap<>();
    private static final Map<Integer, String> altKeyMap = new HashMap<>();
    public static final String UNKNOWN = "Unknown";
    public static final Gson GSON = GsonProvider.getInstance();

    static {
        shiftKeyMap.put(2, "!");
        shiftKeyMap.put(3, "@");
        shiftKeyMap.put(4, "#");
        shiftKeyMap.put(5, "$");
        shiftKeyMap.put(6, "%");
        shiftKeyMap.put(7, "^");
        shiftKeyMap.put(8, "&");
        shiftKeyMap.put(9, "*");
        shiftKeyMap.put(10, "(");
        shiftKeyMap.put(11, ")");
        shiftKeyMap.put(12, "_");
        shiftKeyMap.put(13, "+");
        shiftKeyMap.put(16, "Q");
        shiftKeyMap.put(17, "W");
        shiftKeyMap.put(18, "E");
        shiftKeyMap.put(19, "R");
        shiftKeyMap.put(20, "T");
        shiftKeyMap.put(21, "Y");
        shiftKeyMap.put(22, "U");
        shiftKeyMap.put(23, "I");
        shiftKeyMap.put(24, "O");
        shiftKeyMap.put(25, "P");
        shiftKeyMap.put(26, "{");
        shiftKeyMap.put(27, "}");
        shiftKeyMap.put(30, "A");
        shiftKeyMap.put(31, "S");
        shiftKeyMap.put(32, "D");
        shiftKeyMap.put(33, "F");
        shiftKeyMap.put(34, "G");
        shiftKeyMap.put(35, "H");
        shiftKeyMap.put(36, "J");
        shiftKeyMap.put(37, "K");
        shiftKeyMap.put(38, "L");
        shiftKeyMap.put(39, ":");
        shiftKeyMap.put(40, "\"");
        shiftKeyMap.put(41, "~");
        shiftKeyMap.put(43, "|");
        shiftKeyMap.put(44, "Z");
        shiftKeyMap.put(45, "X");
        shiftKeyMap.put(46, "C");
        shiftKeyMap.put(47, "V");
        shiftKeyMap.put(48, "B");
        shiftKeyMap.put(49, "N");
        shiftKeyMap.put(50, "M");
        shiftKeyMap.put(51, "<");
        shiftKeyMap.put(52, ">");
        shiftKeyMap.put(53, "?");
    }

    static {
        keyMap.put(2, "1");
        keyMap.put(3, "2");
        keyMap.put(4, "3");
        keyMap.put(5, "4");
        keyMap.put(6, "5");
        keyMap.put(7, "6");
        keyMap.put(8, "7");
        keyMap.put(9, "8");
        keyMap.put(10, "9");
        keyMap.put(11, "0");
        keyMap.put(12, "-");
        keyMap.put(13, "=");
        keyMap.put(14, "Backspace");
        keyMap.put(15, "Tab");
        keyMap.put(16, "q");
        keyMap.put(17, "w");
        keyMap.put(18, "e");
        keyMap.put(19, "r");
        keyMap.put(20, "t");
        keyMap.put(21, "y");
        keyMap.put(22, "u");
        keyMap.put(23, "i");
        keyMap.put(24, "o");
        keyMap.put(25, "p");
        keyMap.put(26, "[");
        keyMap.put(27, "]");
        keyMap.put(28, "Enter");
        keyMap.put(29, "Left Ctrl");
        keyMap.put(30, "a");
        keyMap.put(31, "s");
        keyMap.put(32, "d");
        keyMap.put(33, "f");
        keyMap.put(34, "g");
        keyMap.put(35, "h");
        keyMap.put(36, "j");
        keyMap.put(37, "k");
        keyMap.put(38, "l");
        keyMap.put(39, ";");
        keyMap.put(40, "'");
        keyMap.put(41, "`");
        keyMap.put(42, "Left Shift");
        keyMap.put(43, "\\");
        keyMap.put(44, "z");
        keyMap.put(45, "x");
        keyMap.put(46, "c");
        keyMap.put(47, "v");
        keyMap.put(48, "b");
        keyMap.put(49, "n");
        keyMap.put(50, "m");
        keyMap.put(51, ",");
        keyMap.put(52, ".");
        keyMap.put(53, "/");
        keyMap.put(54, "Right Shift");
        keyMap.put(55, "*");
        keyMap.put(56, "Left Alt");
        keyMap.put(57, "Space");
        keyMap.put(58, "Caps Lock");
        keyMap.put(59, "F1");
        keyMap.put(60, "F2");
        keyMap.put(61, "F3");
        keyMap.put(62, "F4");
        keyMap.put(63, "F5");
        keyMap.put(64, "F6");
        keyMap.put(65, "F7");
        keyMap.put(66, "F8");
        keyMap.put(67, "F9");
        keyMap.put(68, "F10");
        keyMap.put(69, "Num Lock");
        keyMap.put(70, "Scroll Lock");
        keyMap.put(71, "Num 7");
        keyMap.put(72, "Num 8");
        keyMap.put(73, "Num 9");
        keyMap.put(74, "Num -");
        keyMap.put(75, "Num 4");
        keyMap.put(76, "Num 5");
        keyMap.put(77, "Num 6");
        keyMap.put(78, "Num +");
        keyMap.put(79, "Num 1");
        keyMap.put(80, "Num 2");
        keyMap.put(81, "Num 3");
        keyMap.put(82, "Num 0");
        keyMap.put(83, "Num .");
    }

    public static String map(final Event event) {
        log.trace(event.toString());
        if (event.getAdditionalEvents().isEmpty()) {
            return keyMap.getOrDefault(event.getEvent().getKeyCode(), UNKNOWN);
        }

        List<String> additionalKeysMapped = event.getAdditionalEvents().stream()
                .map(e -> keyMap.getOrDefault(e.getKeyCode(), UNKNOWN))
                .filter(e -> !UNKNOWN.equals(e))
                .collect(Collectors.toSet())
                .stream()
                .toList();
        if (additionalKeysMapped.size() == 1) {
            final String additionalMapped = additionalKeysMapped.get(0);
            if (additionalMapped.toLowerCase().contains("shift")) {
                return shiftKeyMap.getOrDefault(event.getEvent().getKeyCode(), UNKNOWN);
            }
            if (additionalMapped.toLowerCase().contains("alt")) {
                log.debug("not implemented: "+ additionalMapped);
                //                throw new UnsupportedOperationException("'Alt' not implemented");
            }

        }//todo double shift returns UNKNOWN

       log.error("not mapped !!! {}", event);
        return "";
    }
}
