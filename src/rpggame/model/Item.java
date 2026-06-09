package rpggame.model;

/**
 * ================================================================
 *  Class: Item  (Model Layer)
 *  Implementasi: ENCAPSULATION
 *
 *  SOLID SRP: hanya menyimpan data item dan menerapkan efeknya.
 *
 *  Perubahan v4:
 *  - Potion sekarang memulihkan HP sekaligus MP (manaAmount)
 *  - Item biasa (manaAmount=0) tetap hanya heal HP
 * ================================================================
 */
public class Item {

    // ENCAPSULATION: private
    private final String itemName;
    private final int    healAmount;
    private final int    manaAmount;   // bonus MP — 0 jika bukan potion
    private final String description;  // untuk item narasi seperti "The Primordial Blood"

    /** Constructor potion — memulihkan HP dan MP. */
    public Item(String itemName, int healAmount, int manaAmount) {
        this.itemName    = itemName;
        this.healAmount  = Math.max(0, healAmount);
        this.manaAmount  = Math.max(0, manaAmount);
        this.description = "";
    }

    /** Constructor item HP-only (kompatibel ke belakang). */
    public Item(String itemName, int healAmount) {
        this(itemName, healAmount, 0);
    }

    /** Constructor item narasi (seperti The Primordial Blood). */
    public Item(String itemName, String description) {
        this.itemName    = itemName;
        this.healAmount  = 0;
        this.manaAmount  = 0;
        this.description = description;
    }

    public String getItemName()   { return itemName; }
    public int    getHealAmount() { return healAmount; }
    public int    getManaAmount() { return manaAmount; }
    public String getDescription(){ return description; }

    /**
     * Terapkan efek item ke Player.
     * Jika manaAmount > 0, MP juga dipulihkan.
     */
    public String useItem(Player target) {
        int hpBefore  = target.getHealth();
        int mpBefore  = target.getMana();

        target.setHealth(hpBefore + healAmount);
        if (manaAmount > 0) target.setMana(mpBefore + manaAmount);

        int actualHp = target.getHealth() - hpBefore;
        int actualMp = target.getMana()   - mpBefore;

        if (actualMp > 0) {
            return String.format(
                "[ITEM] %s menggunakan [%s]! HP +%d (%d) | MP +%d (%d)",
                target.getName(), itemName,
                actualHp, target.getHealth(),
                actualMp, target.getMana()
            );
        }
        return String.format(
            "[ITEM] %s menggunakan [%s]! HP +%d | HP sekarang: %d",
            target.getName(), itemName, actualHp, target.getHealth()
        );
    }
}
