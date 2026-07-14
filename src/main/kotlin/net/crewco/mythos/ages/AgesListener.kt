package net.crewco.mythos.ages

import net.crewco.mythos.addon.AddonContext
import net.crewco.mythos.api.Mythos
import net.crewco.mythos.api.event.EraAdvancedEvent
import net.crewco.mythos.api.event.MythosResetEvent
import net.crewco.mythos.api.role.RoleTier
import net.crewco.mythos.command.CommandContext.Companion.mm
import net.crewco.mythos.ages.AgesContent.ERA
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

class AgesListener(
    private val mythos: Mythos,
    private val context: AddonContext,
    private val state: FloodState,
) : Listener {

    /**
     * **The bronze age is measured, not declared.**
     *
     * Zeus doesn't get the flood because an admin typed a command. He gets it when mankind has
     * *actually earned it* — when enough mortals are carrying hubris deep enough that Nemesis is
     * already hunting them. The plot trigger for the destruction of the human race is the human
     * race's own behaviour, tracked by a system three addons away that this one never imports.
     *
     * If OlympianOrder isn't installed there is no favor to fall, and the objective waits for
     * `/mythos complete the_bronze_age` — which is correct: a world with no gods to offend
     * cannot offend them.
     */
    fun watchTheirBehaviour() {
        context.schedulers.globalRepeating(20 * 60, 20 * 60) {
            if (mythos.eras.currentId() != ERA) return@globalRepeating
            if (mythos.eras.isComplete(ERA, "the_bronze_age")) return@globalRepeating

            val wicked = Bukkit.getOnlinePlayers().count { player ->
                val profile = mythos.profiles.profile(player.uniqueId)
                mythos.roles.roleOf(player.uniqueId)?.tier == RoleTier.MORTAL &&
                    profile.favor.values.any { it <= -50 }
            }
            if (wicked < mythos.dev.threshold(3)) return@globalRepeating

            Bukkit.getServer().sendMessage(mm("<dark_gray>» <gray>Zeus comes down to look at us himself. <dark_gray><i>He is disguised. He does that."))
            Bukkit.getServer().sendMessage(mm("<dark_gray><i>   He does not like what he finds."))
            mythos.chronicle.record("story", "<gray>Mankind had grown wicked enough that Zeus came down to see for himself.")
            mythos.eras.complete(ERA, "the_bronze_age", "we earned it")

            mythos.roles.holders("zeus").mapNotNull { Bukkit.getPlayer(it) }.forEach { zeus ->
                context.schedulers.entity(zeus) {
                    zeus.sendMessage(mm("<yellow>You have seen enough. <white>/power flood"))
                    zeus.sendMessage(mm("<dark_gray><i>It is not a difficult decision for you. That is the frightening part."))
                }
            }
        }
    }

    /**
     * **The water actually rises, and it actually goes back down.**
     *
     * Every block it drowns is written through a `Scar` — a named change-set the engine remembers,
     * on disk, across restarts. When the nine days are up, `terraform.heal("flood")` puts every
     * single block back, spread over ticks, on each block's own region.
     *
     * This is the rule for any story that wrecks the world temporarily: *if you flood it, you can
     * put it back.* A crater from a thunderbolt is a decision. A flood that never recedes is a bug.
     *
     * The sea climbs a level every few seconds, so you can watch it come. The gods stay dry, which
     * is the entire point of being one.
     */
    fun drown() {
        context.schedulers.globalRepeating(60, 60) {
            if (!state.flooding) return@globalRepeating
            if (System.currentTimeMillis() > state.floodEnds) {
                recede()
                return@globalRepeating
            }

            val scar = mythos.terraform.scar(FLOOD_SCAR)
            val ark = state.ark

            // How high the water has climbed, as a fraction of the nine days.
            val elapsed = 1.0 - (state.floodEnds - System.currentTimeMillis()).toDouble() / FloodPower.FLOOD_MILLIS
            val waterline = (SEA_FLOOR + (HIGH_WATER - SEA_FLOOR) * elapsed.coerceIn(0.0, 1.0)).toInt()

            Bukkit.getOnlinePlayers().forEach { player ->
                if (mythos.realms.realmOf(player)?.id != "gaia") return@forEach

                context.schedulers.entity(player) {
                    val safe = ark != null && player.world == ark.world &&
                        player.location.distanceSquared(ark) <= ArkPower.ARK_RADIUS * ArkPower.ARK_RADIUS

                    // The sea comes up around everyone — the ark is a dry island in it, not an
                    // exemption from the weather.
                    val here = player.location
                    val radius = if (safe) 0 else 10
                    for (x in -radius..radius) for (z in -radius..radius) {
                        for (y in SEA_FLOOR..waterline) {
                            val block = here.clone().add(x.toDouble(), 0.0, z.toDouble()).also { it.y = y.toDouble() }.block
                            if (block.type == Material.AIR) scar.set(block, Material.WATER)
                        }
                    }

                    val role = mythos.roles.roleOf(player.uniqueId)
                    if (role != null && role.tier != RoleTier.MORTAL) return@entity // gods stay dry
                    if (safe) return@entity

                    player.damage(2.0)
                    player.sendActionBar(mm("<aqua>The water is still coming up. <dark_gray>(y $waterline)"))
                }
            }
        }
    }

    private fun recede() {
        state.flooding = false
        state.save()
        mythos.realms.world("gaia")?.setStorm(false)

        // Every block the flood touched, put back. This is the whole reason the engine has a
        // terraform service: a story is allowed to break the world, but it has to clean up.
        val drowned = mythos.terraform.size(FLOOD_SCAR)
        mythos.terraform.heal(FLOOD_SCAR)

        Bukkit.getServer().sendMessage(mm(""))
        Bukkit.getServer().sendMessage(mm("<aqua>The waters go down. <dark_gray><i>($drowned blocks of it, over the next few seconds.)"))
        Bukkit.getServer().sendMessage(mm("<dark_gray><i>The chest grounds on a mountain. Two people get out and look at an empty world."))
        Bukkit.getServer().sendMessage(mm("<gray>They are told: <white>throw your mother's bones behind you<gray>. <dark_gray><i>/power stones"))
        Bukkit.getServer().sendMessage(mm(""))
        mythos.chronicle.record("story", "<aqua>The waters went down. The world was as it had been, and empty.")
    }

    private companion object {
        const val FLOOD_SCAR = "ages:flood"
        const val SEA_FLOOR = 62
        const val HIGH_WATER = 90
    }

    @EventHandler
    fun onEra(event: EraAdvancedEvent) {
        if (event.to.id != ERA) return
        context.schedulers.globalDelayed(80) {
            mythos.roles.holders("prometheus").mapNotNull { Bukkit.getPlayer(it) }.forEach { titan ->
                context.schedulers.entity(titan) {
                    titan.sendMessage(mm("<gold>You can see what he is about to do. <gray>You always could."))
                    titan.sendMessage(mm("<white>/power warn <dark_gray>— you get to save one person. Make it your son."))
                }
            }
        }
    }

    @EventHandler
    fun onReset(event: MythosResetEvent) {
        if (event.scope == MythosResetEvent.Scope.PLAYER) return
        state.clear()
        mythos.realms.world("gaia")?.setStorm(false)
        // The engine heals every scar on a world reset anyway, but a STORY reset shouldn't leave
        // an ocean standing on top of a world where the flood never happened either.
        mythos.terraform.heal(FLOOD_SCAR)
        context.logger.info("The waters never came. Everyone is alive again.")
    }
}
