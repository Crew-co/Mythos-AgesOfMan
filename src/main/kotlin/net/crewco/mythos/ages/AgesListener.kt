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
     * While the waters are up, the world is trying to kill you — and it does it *in the world*,
     * not in a scoreboard. Water at your feet, drowning damage, and no bottom to stand on.
     *
     * The gods are unaffected. They are watching from somewhere dry, which is the point.
     */
    fun drown() {
        context.schedulers.globalRepeating(60, 60) {
            if (!state.flooding) return@globalRepeating
            if (System.currentTimeMillis() > state.floodEnds) {
                recede()
                return@globalRepeating
            }
            val ark = state.ark

            Bukkit.getOnlinePlayers().forEach { player ->
                val role = mythos.roles.roleOf(player.uniqueId)
                if (role != null && role.tier != RoleTier.MORTAL) return@forEach // gods stay dry
                if (mythos.realms.realmOf(player)?.id != "gaia") return@forEach

                context.schedulers.entity(player) {
                    val safe = ark != null && player.world == ark.world &&
                        player.location.distanceSquared(ark) <= ArkPower.ARK_RADIUS * ArkPower.ARK_RADIUS
                    if (safe) return@entity

                    val feet = player.location.block
                    if (feet.type == Material.AIR && player.location.blockY < 90) feet.type = Material.WATER
                    player.damage(2.0)
                    player.sendActionBar(mm("<aqua>The water is still coming up."))
                }
            }
        }
    }

    private fun recede() {
        state.flooding = false
        state.save()
        mythos.realms.world("gaia")?.setStorm(false)

        Bukkit.getServer().sendMessage(mm(""))
        Bukkit.getServer().sendMessage(mm("<aqua>The waters go down."))
        Bukkit.getServer().sendMessage(mm("<dark_gray><i>The chest grounds on a mountain. Two people get out and look at an empty world."))
        Bukkit.getServer().sendMessage(mm("<gray>They are told: <white>throw your mother's bones behind you<gray>. <dark_gray><i>/power stones"))
        Bukkit.getServer().sendMessage(mm(""))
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
        context.logger.info("The waters never came. Everyone is alive again.")
    }
}
