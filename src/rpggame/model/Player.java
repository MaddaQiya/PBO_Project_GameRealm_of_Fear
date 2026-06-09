package rpggame.model;

/**
 * ================================================================
 *  Class: Player  (Model Layer — extends Character)
 *  Implementasi: INHERITANCE + POLYMORPHISM + ENCAPSULATION
 *
 *  INHERITANCE   : mewarisi name, health, isDead(), attack() dari Character
 *  POLYMORPHISM  : Overriding attack(Character) + Overloading attack(Character,boolean)
 *  ENCAPSULATION : semua atribut private + getter/setter
 *
 *  Sistem Relic (buff permanen):
 *  - Khorn     (Wrath)    : tambah damage +5 per stack
 *  - Beelzebub (Gluttony) : tambah Max HP +10 per stack
 *  - Lucifer   (Pride)    : tambah Max MP +8 per stack
 *  Masing-masing max 4 stack.
 * ================================================================
 */
public class Player extends Character {

    // ── Atribut dasar (ENCAPSULATION) ────────────────────────────
    private int mana;

    private static final int BASE_MANA        = 50;
    private static final int BASE_DMG          = 15;
    private static final int BASE_SPECIAL_DMG  = 35;
    private static final int SPECIAL_MANA_COST = 20;

    // Bonus per stack relic
    private static final int KHORN_DMG_BONUS    = 5;
    private static final int BEELZEBUB_HP_BONUS = 10;
    private static final int LUCIFER_MP_BONUS   = 8;
    private static final int MAX_RELIC_STACK    = 4;

    // ── Relic stack counter ───────────────────────────────────────
    private int khornCount     = 0;
    private int beelzebubCount = 0;
    private int luciferCount   = 0;

    // ── Max HP/MP dinamis (naik seiring relic Beelzebub/Lucifer) ─
    private int currentMaxHp;
    private int currentMaxMana;

    /**
     * Constructor.
     * INHERITANCE: super() mendelegasikan ke Character.
     */
    public Player(String name, int mana) {
        super(name, Character.MAX_HEALTH);
        this.currentMaxHp   = Character.MAX_HEALTH;
        this.currentMaxMana = BASE_MANA;
        this.mana = Math.max(0, Math.min(mana, currentMaxMana));
    }

    // ── Getter / Setter ───────────────────────────────────────────

    public int getMana()    { return mana; }
    public int getMaxMana() { return currentMaxMana; }
    public int getMaxHp()   { return currentMaxHp; }

    public void setMana(int m) {
        this.mana = Math.max(0, Math.min(m, currentMaxMana));
    }

    /**
     * Override setHealth agar batas atas menggunakan currentMaxHp
     * (yang bisa naik karena relic Beelzebub).
     */
    @Override
    public void setHealth(int h) {
        super.setHealth(Math.max(0, Math.min(h, currentMaxHp)));
    }

    public void restoreMana(int amount) { setMana(mana + amount); }

    // ── Getter relic ──────────────────────────────────────────────
    public int getKhornCount()     { return khornCount; }
    public int getBeelzebubCount() { return beelzebubCount; }
    public int getLuciferCount()   { return luciferCount; }

    // ── Sistem Relic ──────────────────────────────────────────────

    /**
     * Menambahkan satu stack relic. Buff diterapkan langsung dan permanen.
     *
     * @param relicType "khorn" | "beelzebub" | "lucifer"
     * @return Teks buff untuk ditampilkan di log, null jika sudah max stack
     */
    public String addRelic(String relicType) {
        return switch (relicType.toLowerCase()) {

            case "khorn" -> {
                if (khornCount >= MAX_RELIC_STACK) yield null;
                khornCount++;
                yield String.format(
                    "[RELIC] Relic of Khorn! Stack %d/%d | Semua DMG +%d",
                    khornCount, MAX_RELIC_STACK, KHORN_DMG_BONUS);
            }

            case "beelzebub" -> {
                if (beelzebubCount >= MAX_RELIC_STACK) yield null;
                beelzebubCount++;
                currentMaxHp += BEELZEBUB_HP_BONUS;
                setHealth(getHealth() + BEELZEBUB_HP_BONUS); // HP ikut naik
                yield String.format(
                    "[RELIC] Relic of Beelzebub! Stack %d/%d | Max HP +%d → %d",
                    beelzebubCount, MAX_RELIC_STACK, BEELZEBUB_HP_BONUS, currentMaxHp);
            }

            case "lucifer" -> {
                if (luciferCount >= MAX_RELIC_STACK) yield null;
                luciferCount++;
                currentMaxMana += LUCIFER_MP_BONUS;
                setMana(mana + LUCIFER_MP_BONUS);
                yield String.format(
                    "[RELIC] Relic of Lucifer! Stack %d/%d | Max MP +%d → %d",
                    luciferCount, MAX_RELIC_STACK, LUCIFER_MP_BONUS, currentMaxMana);
            }

            default -> null;
        };
    }

    // ── Kalkulasi damage ──────────────────────────────────────────

    private int getAttackDamage()  { return BASE_DMG         + (khornCount * KHORN_DMG_BONUS); }
    private int getSpecialDamage() { return BASE_SPECIAL_DMG + (khornCount * KHORN_DMG_BONUS); }

    // ── POLYMORPHISM — Overriding ─────────────────────────────────

    /**
     * Serangan dasar. Damage dipengaruhi relic Khorn.
     * POLYMORPHISM Overriding dari abstract method Character.attack().
     */
    @Override
    public String attack(Character target) {
        int dmg = getAttackDamage();
        target.setHealth(target.getHealth() - dmg);
        return String.format(
            "[SERANG] %s menyerang %s! DMG: %d | HP %s: %d",
            getName(), target.getName(), dmg, target.getName(), target.getHealth()
        );
    }

    // ── POLYMORPHISM — Overloading ────────────────────────────────

    /**
     * Serangan spesial. Mengkonsumsi mana. Damage dipengaruhi Khorn.
     * POLYMORPHISM Overloading — signature berbeda dari attack(Character).
     */
    public String attack(Character target, boolean isSpecial) {
        if (!isSpecial) return attack(target);
        if (mana < SPECIAL_MANA_COST)
            return "[!!] MANA TIDAK CUKUP! " + attack(target);

        mana -= SPECIAL_MANA_COST;
        int dmg = getSpecialDamage();
        target.setHealth(target.getHealth() - dmg);
        return String.format(
            "[RITUAL] %s melepaskan Ritual Kegelapan ke %s! DMG: %d | Mana: %d | HP %s: %d",
            getName(), target.getName(), dmg, mana, target.getName(), target.getHealth()
        );
    }
}
