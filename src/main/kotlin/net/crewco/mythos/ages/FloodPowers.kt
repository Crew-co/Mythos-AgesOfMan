package net.crewco.mythos.ages

import net.crewco.mythos.addon.AddonContext
import net.crewco.mythos.api.Mythos
import net.crewco.mythos.api.power.Power
import net.crewco.mythos.api.power.PowerContext
import net.crewco.mythos.api.role.RoleTier
import net.crewco.mythos.api.story.Beat
import net.crewco.mythos.command.CommandContext.Companion.mm
import net.crewco.mythos.ages.AgesContent.ERA
import net.crewco.mythos.ages.AgesContent.SURVIVOR
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.entity.Player

/** Prometheus's last act of defiance is a whisper to his son. */
class WarnPower(private val mythos: Mythos, private val context: AddonContext) : Power {
    override val id = "warn"
    override val displayName = "Warn Him"
    override val description = "Tell your son what is coming. Nobody else gets told. /power warn"
    override val cooldownSeconds = 0

    override fun use(ctx: PowerContext): Boolean {
        val prometheus = ctx.player
        val son = mythos.roles.holders("deucalion").mapNotNull { Bukkit.getPlayer(it) }.firstOrNull()
            ?: return false.also { prometheus.sendMessage(mm("<red>He isn't here. <gray>Nobody is going to survive this.")) }

        context.schedulers.entity(son) {
            son.sendMessage(mm(""))
            son.sendMessage(mm("<gold>Your father gets a message to you, from a rock at the edge of the world."))
            son.sendMessage(mm("<gray>He says: <white>build a chest. Provision it. Get in it, and take her with you."))
            son.sendMessage(mm("<dark_gray><i>He does not say why. He is not allowed to say why. <white>/power ark"))
            son.sendMessage(mm(""))
        }
        mythos.chronicle.record("story", "<gold>Prometheus <gray>warned his son, and nobody else, and that is the only reason anyone survives.")
        mythos.eras.complete(ERA, "the_warning", "the only man who ever liked us told his son to build a boat")
        return true
    }
}

/** A wooden box. Everyone is going to laugh at you for about a week. */
class ArkPower(
    private val mythos: Mythos,
    private val context: AddonContext,
    private val state: FloodState,
) : Power {
    override val id = "ark"
    override val displayName = "Build the Chest"
    override val description = "Here. Now. It is the only thing that will be left. /power ark"
    override val cooldownSeconds = 0

    override fun use(ctx: PowerContext): Boolean {
        val deucalion = ctx.player
        if (state.ark != null) {
            deucalion.sendMessage(mm("<red>It's built. <gray>Get in it."))
            return false
        }
        val here = deucalion.location.clone()
        state.ark = here
        state.save()

        // A real object, in the real world, that people can stand next to and mock.
        here.block.type = Material.CHEST
        deucalion.sendMessage(mm("<aqua>You build it, and it looks ridiculous, and it is going to be the only thing left."))
        deucalion.sendMessage(mm("<dark_gray><i>Everything within <white>${ARK_RADIUS}</white> blocks of it will survive. Choose who you tell."))

        Bukkit.getServer().sendMessage(
            mm("<dark_gray>» <aqua>Deucalion <gray>is building a large wooden chest at <white>${here.blockX}, ${here.blockY}, ${here.blockZ}<gray>."),
        )
        Bukkit.getServer().sendMessage(mm("<dark_gray><i>   Everyone finds this extremely funny."))

        mythos.chronicle.record("story", "<aqua>Deucalion <gray>built a chest at ${here.blockX}, ${here.blockY}, ${here.blockZ}, and was laughed at.")
        mythos.eras.complete(ERA, "the_ark", "a chest was built, and provisioned, and mocked")
        return true
    }

    companion object {
        const val ARK_RADIUS = 16.0
    }
}

/**
 * **Zeus drowns the world.**
 *
 * Every mortal on the server who isn't within sixteen blocks of a wooden box is dissolved back
 * into the spirit queue, in one moment, quietly — one line of narration for all of them,
 * because sixty separate death messages would be a *list*, and this is not a list.
 *
 * The `mortal` role is then SEALED, which is what makes it stick: the engine's reincarnation
 * rule ("a mortal dies, a mortal is born") checks whether the default role is still open, and
 * it isn't, because there is no such thing as a human being any more.
 */
class FloodPower(
    private val mythos: Mythos,
    private val context: AddonContext,
    private val state: FloodState,
) : Power {
    override val id = "flood"
    override val displayName = "Drown Them"
    override val description = "Start again. It is not a difficult decision for you. /power flood"
    override val cooldownSeconds = 0

    override fun use(ctx: PowerContext): Boolean {
        val zeus = ctx.player
        if (!mythos.eras.isComplete(ERA, "the_bronze_age")) {
            zeus.sendMessage(mm("<red>They have not earned it yet. <gray>Wait. They will."))
            return false
        }
        if (state.flooding || mythos.eras.isComplete(ERA, "the_flood")) {
            zeus.sendMessage(mm("<red>You have already done this."))
            return false
        }

        /*
         * "mortal" is a role belonging to OlympianOrder — a different jar. Asking the engine what it
         * calls a person means this chapter works on a server whose humans are called something else
         * entirely, and breaks on none of them.
         */
        val human = mythos.roles.defaultRole() ?: "mortal"

        val ark = state.ark
        state.flooding = true
        state.floodEnds = System.currentTimeMillis() + FLOOD_MILLIS
        state.save()

        context.schedulers.global {
            val drowned = ArrayList<String>()
            val saved = ArrayList<String>()

            mythos.roles.holders(human).toList().forEach { uuid ->
                val mortal = Bukkit.getPlayer(uuid)
                val profile = mythos.profiles.profile(uuid)

                val inTheArk = mortal != null && ark != null &&
                    mortal.world == ark.world &&
                    mortal.location.distanceSquared(ark) <= ArkPower.ARK_RADIUS * ArkPower.ARK_RADIUS

                if (inTheArk) {
                    profile.setFlag(SURVIVOR, true)
                    saved += profile.name
                    return@forEach
                }
                // quiet: sixty broadcasts is a list. This is not a list.
                mythos.roles.release(uuid, "drowned", quiet = true)
                drowned += profile.name
            }

            mythos.roles.seal(human, "there is no such thing as a human being any more")

            mythos.narrator.tell(
                listOf(
                    Beat(20, title = "<aqua>The Flood", subtitle = "<gray>it rains for nine days", sound = "minecraft:entity.lightning_bolt.thunder"),
                    Beat(70, text = "<gray>It rains for nine days. The rivers come up. The sea comes in to meet them."),
                    Beat(60, text = "<dark_gray><i>${drowned.size} people drown. Everyone you have ever spoken to is in that number."),
                    Beat(60, text = if (saved.isEmpty()) "<dark_gray><i>Nobody was in the chest. Nobody at all." else "<gray>In a wooden box, floating: <white>${saved.joinToString()}<gray>."),
                    Beat(70, text = "<dark_gray><i>The world is empty. It stays empty for a while."),
                ),
            )
            mythos.chronicle.record(
                "story",
                "<yellow>Zeus <gray>drowned the world. ${drowned.size} died. Survivors: ${saved.joinToString().ifBlank { "none" }}.",
            )
            mythos.eras.complete(ERA, "the_flood", "he started again")

            // The world itself, for as long as it lasts.
            mythos.realms.world("gaia")?.let { world ->
                world.setStorm(true)
                world.isThundering = true
                world.weatherDuration = (FLOOD_MILLIS / 50).toInt()
            }

            // It does not end on a timer unless he lets it. He has to look at what's left and stop.
            context.schedulers.entity(zeus) {
                zeus.sendMessage(mm(""))
                zeus.sendMessage(mm("<aqua>It is raining, and it will not stop until you stop it. <white>/power recede"))
                zeus.sendMessage(mm("<dark_gray><i>There is a wooden box down there. You could go and look at it."))
                zeus.sendMessage(mm(""))
            }
        }
        return true
    }

    companion object {
        const val FLOOD_MILLIS = 5 * 60 * 1000L
    }
}

/**
 * **He stops it when he decides to.**
 *
 * The flood used to end on a timer, which meant the most consequential act in the mythology was
 * undone by a `System.currentTimeMillis()` check. Now Zeus looks down, sees a wooden box with two
 * people in it, and *chooses* to stop — and the waters go back down because a player said so.
 *
 * The timer is still there, and it is a coward's mercy: if he never comes back, the rain stops on
 * its own eventually. But the story wants him to have to do it.
 */
class RecedePower(
    private val mythos: Mythos,
    private val state: FloodState,
) : Power {
    override val id = "recede"
    override val displayName = "Enough"
    override val description = "Look at what is left, and stop. /power recede"
    override val cooldownSeconds = 0

    override fun use(ctx: PowerContext): Boolean {
        val zeus = ctx.player
        if (!state.flooding) {
            zeus.sendMessage(mm("<red>It is not raining. <gray>Whatever you are feeling, it is not that."))
            return false
        }
        // Ending it early — the waters go down the moment he says so.
        state.floodEnds = System.currentTimeMillis()
        state.save()

        zeus.sendMessage(mm("<aqua>You stop."))
        zeus.sendMessage(mm("<dark_gray><i>There is a wooden box down there with two people in it, and you find that you are relieved."))
        mythos.chronicle.record("story", "<yellow>Zeus <gray>stopped the rain himself. He did not have to. He is not <i>only</i> that.")
        return true
    }
}

/**
 * **The stones.**
 *
 * "Throw your mother's bones behind you." It takes them a while to work out that their mother
 * is the Earth and her bones are the stones — and then every rock that lands gets up and walks.
 *
 * Mechanically: **each stone pulls the player at the front of the spirit queue back into a
 * body.** A server that has been running for months has a queue full of people who were once
 * somebody, waiting in order, and this is the moment they get to be a person again. There is no
 * other mechanic in the plugin that the spirit system pays off this hard.
 */
class StonesPower(
    private val mythos: Mythos,
    private val context: AddonContext,
    private val state: FloodState,
) : Power {
    override val id = "stones"
    override val displayName = "Throw the Stones"
    override val description = "Your mother's bones, over your shoulder, without looking. /power stones"
    override val cooldownSeconds = 5

    override fun use(ctx: PowerContext): Boolean {
        val thrower = ctx.player
        if (!mythos.eras.isComplete(ERA, "the_flood")) {
            thrower.sendMessage(mm("<red>There are still people. <gray>You have nothing to fix yet."))
            return false
        }
        if (thrower.inventory.itemInMainHand.type != Material.COBBLESTONE) {
            thrower.sendMessage(mm("<red>You need a stone. <gray>Cobblestone. <dark_gray><i>Her bones, as it turns out."))
            return false
        }

        // The queue. In order. The person who has waited longest gets a body first, and
        // everybody can see it happen.
        val next = mythos.spirits.queue().firstOrNull()
            ?: return false.also { thrower.sendMessage(mm("<gray>There is nobody left in the dark to call back.")) }

        val stone = thrower.inventory.itemInMainHand.clone()
        stone.amount -= 1
        thrower.inventory.setItemInMainHand(if (stone.amount <= 0) null else stone)

        // Open the role on the first throw — there are humans again, and the engine needs to
        // know before it can hand one out.
        val human = mythos.roles.defaultRole() ?: "mortal"
        if (mythos.roles.isSealed(human)) mythos.roles.open(human, "there are people again")

        context.schedulers.global {
            mythos.roles.assign(next, human, "thrown over a shoulder, without looking")
            val born = mythos.profiles.profile(next).name
            val count = state.throwStone()
            state.save()

            Bukkit.getServer().sendMessage(
                mm("<dark_gray>» <gray>A stone lands, and gets up, and it is <white>$born<gray>."),
            )
            mythos.chronicle.record("story", "<white>$born <gray>was made out of a rock thrown over a shoulder. Everyone is, now.")

            if (count >= mythos.dev.threshold(5)) {
                mythos.eras.complete(ERA, "the_stones", "the world was repopulated by two people not looking behind them")
            }
        }
        return true
    }
}

/** Everyone who was in the box. */
fun Player.isSurvivor(mythos: Mythos): Boolean =
    mythos.profiles.profile(uniqueId).hasFlag(SURVIVOR) ||
        mythos.roles.roleOf(uniqueId)?.tier != RoleTier.MORTAL
