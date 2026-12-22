package com.cs2mobile.game

/**
 * CS2 MOBILE weapon catalogue.
 * Values are gameplay-balancing approximations for this prototype, not a claim
 * of exact official CS2 damage/economy data.
 */
enum class WeaponCategory { PISTOL, SMG, RIFLE, SNIPER, SHOTGUN, MACHINE_GUN, SPECIAL }

enum class WeaponType(
    val displayName: String,
    val category: WeaponCategory,
    val magazineSize: Int,
    val reserveAmmo: Int,
    val damage: Float,
    val fireInterval: Float,
    val reloadSeconds: Float,
    val price: Int
) {
    // Pistols
    GLOCK18("Glock-18", WeaponCategory.PISTOL, 20, 120, 27f, 0.15f, 2.2f, 200),
    USP_S("USP-S", WeaponCategory.PISTOL, 12, 24, 35f, 0.17f, 2.2f, 200),
    P2000("P2000", WeaponCategory.PISTOL, 13, 52, 35f, 0.17f, 2.2f, 200),
    DUAL_BERETTAS("Dual Berettas", WeaponCategory.PISTOL, 30, 120, 28f, 0.12f, 3.8f, 300),
    P250("P250", WeaponCategory.PISTOL, 13, 26, 38f, 0.15f, 2.2f, 300),
    FIVE_SEVEN("Five-SeveN", WeaponCategory.PISTOL, 20, 100, 32f, 0.15f, 2.2f, 500),
    TEC9("Tec-9", WeaponCategory.PISTOL, 18, 90, 33f, 0.12f, 2.5f, 500),
    CZ75_AUTO("CZ75-Auto", WeaponCategory.PISTOL, 12, 12, 31f, 0.09f, 2.7f, 500),
    DESERT_EAGLE("Desert Eagle", WeaponCategory.PISTOL, 7, 35, 55f, 0.28f, 2.2f, 700),
    R8_REVOLVER("R8 Revolver", WeaponCategory.PISTOL, 8, 8, 86f, 0.40f, 2.3f, 600),

    // SMGs
    MAC10("MAC-10", WeaponCategory.SMG, 30, 100, 29f, 0.075f, 2.6f, 1050),
    MP9("MP9", WeaponCategory.SMG, 30, 120, 26f, 0.075f, 2.1f, 1250),
    MP7("MP7", WeaponCategory.SMG, 30, 120, 29f, 0.09f, 3.1f, 1500),
    MP5_SD("MP5-SD", WeaponCategory.SMG, 30, 120, 27f, 0.09f, 2.9f, 1500),
    UMP45("UMP-45", WeaponCategory.SMG, 25, 100, 35f, 0.09f, 3.5f, 1200),
    P90("P90", WeaponCategory.SMG, 50, 100, 26f, 0.07f, 3.3f, 2350),
    PP_BIZON("PP-Bizon", WeaponCategory.SMG, 64, 120, 27f, 0.085f, 2.4f, 1400),

    // Rifles
    GALIL_AR("Galil AR", WeaponCategory.RIFLE, 35, 90, 30f, 0.09f, 3.0f, 1800),
    FAMAS("FAMAS", WeaponCategory.RIFLE, 25, 90, 30f, 0.09f, 3.3f, 2050),
    AK47("AK-47", WeaponCategory.RIFLE, 30, 90, 34f, 0.105f, 2.45f, 2700),
    M4A4("M4A4", WeaponCategory.RIFLE, 30, 90, 33f, 0.095f, 3.1f, 3000),
    M4A1("M4A1-S", WeaponCategory.RIFLE, 20, 80, 33f, 0.095f, 3.1f, 2900),
    AUG("AUG", WeaponCategory.RIFLE, 30, 90, 31f, 0.09f, 3.8f, 3300),
    SG553("SG 553", WeaponCategory.RIFLE, 30, 90, 30f, 0.09f, 2.8f, 3000),

    // Sniper rifles
    SSG08("SSG 08", WeaponCategory.SNIPER, 10, 90, 88f, 1.25f, 3.7f, 1700),
    AWP("AWP", WeaponCategory.SNIPER, 5, 30, 100f, 1.25f, 3.2f, 4750),
    G3SG1("G3SG1", WeaponCategory.SNIPER, 20, 90, 80f, 0.25f, 4.7f, 5000),
    SCAR20("SCAR-20", WeaponCategory.SNIPER, 20, 90, 80f, 0.25f, 3.1f, 5000),

    // Shotguns
    NOVA("Nova", WeaponCategory.SHOTGUN, 8, 32, 18f, 0.88f, 3.0f, 1050),
    XM1014("XM1014", WeaponCategory.SHOTGUN, 7, 32, 20f, 0.25f, 2.8f, 2000),
    MAG7("MAG-7", WeaponCategory.SHOTGUN, 5, 32, 30f, 0.85f, 2.4f, 1300),
    SAWED_OFF("Sawed-Off", WeaponCategory.SHOTGUN, 7, 32, 32f, 0.85f, 2.8f, 1100),

    // Machine guns
    M249("M249", WeaponCategory.MACHINE_GUN, 100, 200, 32f, 0.08f, 5.7f, 5200),
    NEGEV("Negev", WeaponCategory.MACHINE_GUN, 150, 300, 35f, 0.075f, 5.7f, 1700),

    // Special equipment
    ZEUS_X27("Zeus x27", WeaponCategory.SPECIAL, 1, 0, 100f, 1.0f, 0f, 200);

    companion object {
        val selectable: List<WeaponType> = entries
        fun byCategory(category: WeaponCategory): List<WeaponType> =
            entries.filter { it.category == category }
    }
}

class WeaponState(var type: WeaponType = WeaponType.AK47) {
    var magazine: Int = type.magazineSize
        private set
    var reserve: Int = type.reserveAmmo
        private set
    var cooldown = 0f
        private set
    var reloadRemaining = 0f
        private set
    val isReloading: Boolean get() = reloadRemaining > 0f

    fun update(delta: Float) {
        cooldown = (cooldown - delta).coerceAtLeast(0f)
        if (reloadRemaining > 0f) {
            reloadRemaining -= delta
            if (reloadRemaining <= 0f) {
                val needed = type.magazineSize - magazine
                val loaded = minOf(needed, reserve)
                magazine += loaded
                reserve -= loaded
                reloadRemaining = 0f
            }
        }
    }

    fun canFire(): Boolean = cooldown <= 0f && !isReloading && magazine > 0

    fun fire(): Boolean {
        if (!canFire()) return false
        magazine--
        cooldown = type.fireInterval
        return true
    }

    fun reload(): Boolean {
        if (isReloading || magazine == type.magazineSize || reserve <= 0) return false
        reloadRemaining = type.reloadSeconds
        return true
    }

    fun select(next: WeaponType) {
        type = next
        magazine = next.magazineSize
        reserve = next.reserveAmmo
        cooldown = 0f
        reloadRemaining = 0f
    }

    fun cycle(step: Int = 1) {
        val all = WeaponType.selectable
        val next = (all.indexOf(type) + step + all.size) % all.size
        select(all[next])
    }

    fun ammoText() = "$magazine / $reserve"
}
