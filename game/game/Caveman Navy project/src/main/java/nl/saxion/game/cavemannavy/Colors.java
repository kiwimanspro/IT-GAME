package nl.saxion.game.cavemannavy;

import nl.saxion.gameapp.GameApp;

/**
 * Alle kleuren van Caveman Navy op één plek (dezelfde kleuren als in het logo).
 * Gebruik ze in de code met hun naam, bijvoorbeeld GameApp.drawRect(..., "wood").
 */
public class Colors {
    private static boolean loaded = false;

    public static void load() {
        if (loaded) {
            return;
        }
        loaded = true;

        // Algemeen
        add("outline", "#3B1F0C");
        add("cream", "#FFF1D2");
        add("gold", "#FFC93C");
        add("gold-dark", "#8A5A00");
        add("text-dark", "#2B1A0C");
        add("white", "#FFFFFF");
        add("sun", "#FFE07A");
        add("cloud", "#FFFFFF");
        add("wave", "#CDEFFF");
        add("panel", "#5C3A1A");
        add("panel-dark", "#3B1F0C");
        add("button", "#FFF1D2");
        add("button-off", "#B8A88E");
        add("button-gold", "#FFD25E");
        add("hp-green", "#5DBB4A");
        add("hp-red", "#D9483B");
        add("hp-bg", "#3B1F0C");
        add("xp-blue", "#4AA3DF");
        GameApp.addColor("overlay", 0, 0, 0, 160);

        // Holbewoners en andere poppetjes
        add("skin", "#F0B985");
        add("skin-shade", "#D99A66");
        add("beard-blond", "#E8C15A");
        add("beard-red", "#B5532A");
        add("paint-blue", "#3D6FD8");
        add("brass", "#C9A13B");
        add("wetsuit", "#2A2F36");
        add("metal-light", "#C7D0D6");
        add("hair", "#3B2414");
        add("wood", "#8C5426");
        add("wood-light", "#B9773A");
        add("wood-dark", "#5C3A1A");
        add("sail", "#D8B48A");
        add("sail-white", "#F4EEDC");
        add("sail-red", "#C0392B");
        add("bone", "#E9E2D0");
        add("metal", "#8A99A3");
        add("metal-dark", "#4F5B63");
        add("window", "#9EE6FF");
        add("player-band", "#FFD25E");
        add("enemy-band", "#D9483B");
        add("enemy-body", "#6F8FA8");
        add("enemy-body-dark", "#4E6A80");

        // Lichaamskleuren van troepen
        add("body-orange", "#D9862E");
        add("body-tan", "#C9A36A");
        add("body-brown", "#8B5A2B");
        add("body-red", "#B8432F");
        add("body-green", "#5E7D3A");
        add("body-darkred", "#7A2318");
        add("body-blue", "#3D6FA8");
        add("body-navy", "#22375A");
        add("body-black", "#3A3A3A");
        add("body-yellow", "#E8B830");
        add("body-steel", "#7D8C96");
        add("body-sub", "#F2A531");

        // Projectielen van de special abilities
        add("stone", "#9A9690");
        add("fire", "#FF7A1A");
        add("cannonball", "#262626");
        add("torpedo", "#E04A3A");

        // Eilandje met kampvuur
        add("sand", "#E8CF8F");
        add("grass", "#6DAA45");
        add("grass-dark", "#4F8A33");
        add("palm", "#8A5A2B");
        add("leaf", "#3F8A3A");
        add("flame-red", "#E04A1A");
        add("smoke", "#C9CDD1");

        // Zee in de verte (lichter, achter het eilandje)
        add("farsea0", "#7CC3E8");
        add("farsea1", "#7FA3BC");
        add("farsea2", "#5B8DB3");
        add("farsea3", "#3A9BB8");
        add("farsea4", "#24496B");

        // Per tijdperk: lucht, zee, donkere zee en vlotjes
        add("sky0", "#9ED8F2");
        add("sea0", "#3B8FCB");
        add("seadark0", "#2A6F9E");
        add("raft0", "#8C5426");

        add("sky1", "#B7C9D6");
        add("sea1", "#2F6E95");
        add("seadark1", "#1F5276");
        add("raft1", "#6B4423");

        add("sky2", "#FFCF96");
        add("sea2", "#2A5F8A");
        add("seadark2", "#1C4566");
        add("raft2", "#4A2E17");

        add("sky3", "#4D91C2");
        add("sea3", "#087EA8");
        add("seadark3", "#096785");
        add("raft3", "#5F6B73");

        add("sky4", "#2B4E6E");
        add("sea4", "#163A5C");
        add("seadark4", "#0E2840");
        add("raft4", "#5F6B73");
    }

    /** Voegt een kleur toe op basis van een hex-code zoals "#FFC93C". */
    private static void add(String name, String hex) {
        int r = Integer.parseInt(hex.substring(1, 3), 16);
        int g = Integer.parseInt(hex.substring(3, 5), 16);
        int b = Integer.parseInt(hex.substring(5, 7), 16);
        GameApp.addColor(name, r, g, b);
    }
}
