package rpggame.model;

import java.util.Random;

/**
 * ================================================================
 *  Class: Enemy  (Model Layer — extends Character)
 *  Implementasi: INHERITANCE + POLYMORPHISM
 *
 *  INHERITANCE  : mewarisi semua dari Character
 *  POLYMORPHISM : Overriding attack() dengan damage acak per tipe
 *
 *  Rebalancing v4 (sesuai permintaan):
 *  Undead   :  35 HP | DMG  5–10
 *  Knight   :  70 HP | DMG 10–20
 *  Dragon   : 100 HP | DMG 20–30
 *  Angel    :  75 HP | DMG 30–40
 *  Boss     : 150 HP | DMG 40–50
 * ================================================================
 */
public class Enemy extends Character {

    // ENCAPSULATION: private
    private final String enemyType;
    private final int    minDmg;
    private final int    maxDmg;

    public Enemy(String name, int health, String enemyType) {
        super(name, health);
        this.enemyType = enemyType;

        // Rentang damage per tipe — sesuai rebalancing
        int[] range = switch (enemyType) {
            case "Undead"  -> new int[]{ 5, 10};
            case "Knight"  -> new int[]{10, 20};
            case "Dragon"  -> new int[]{20, 30};
            case "Angel"   -> new int[]{30, 40};
            case "Boss"    -> new int[]{40, 50};
            default        -> new int[]{ 8, 15};
        };
        this.minDmg = range[0];
        this.maxDmg = range[1];
    }

    public String getEnemyType() { return enemyType; }

    /**
     * POLYMORPHISM — Method Overriding:
     * Damage acak dalam rentang tipe musuh.
     * Narasi berbeda dari Player untuk membedakan "pihak" yang menyerang.
     */
    @Override
    public String attack(Character target) {
        int damage = minDmg + new Random().nextInt(maxDmg - minDmg + 1);
        target.setHealth(target.getHealth() - damage);

        String verb = switch (enemyType) {
            case "Undead"  -> "mencabik-cabik";
            case "Knight"  -> "menghantam dengan pedangnya";
            case "Dragon"  -> "membakar dengan nafas apinya";
            case "Angel"   -> "menghujam dengan sayap sucinya";
            case "Boss"    -> "meremukkan dengan cakar abyss-nya";
            default        -> "menyerang";
        };

        return String.format(
            "[MUSUH] %s (%s) %s %s! DMG: %d | HP %s: %d",
            getName(), enemyType, verb, target.getName(),
            damage, target.getName(), target.getHealth()
        );
    }
}
