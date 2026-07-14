package net.crewco.mythos.ages

import net.crewco.mythos.addon.AddonBase
import net.crewco.mythos.api.Mythos
import java.io.File

/**
 * Story #6 — the flood.
 *
 * Two things worth knowing about how this one is wired:
 *
 *  1. **The trigger is other addons' data.** Zeus doesn't get `/power flood` until enough
 *     mortals have driven their favor below −50 — a number kept by OlympianOrder's hubris
 *     system, which this addon never imports and never talks to. The human race earns its own
 *     destruction, measured by a jar that has no idea this one exists.
 *
 *  2. **It spends the spirit queue.** Everyone drowns at once and goes back into the dark, in
 *     order; then two survivors throw stones over their shoulders and pull them out one at a
 *     time, longest-waiting first. Every system in the engine — the queue, essence, epithets,
 *     the default role, sealing — is load-bearing in that one scene.
 */
class AgesOfManAddon : AddonBase() {

    override fun onEnable() {
        val mythos = Mythos.from(context)
        val state = FloodState(File(context.dataFolder, "flood.yml"))

        mythos.eras.register(AgesContent.ERA_OF_MAN)
        mythos.roles.register(AgesContent.DEUCALION)
        mythos.roles.register(AgesContent.PYRRHA)

        mythos.powers.register(ArkPower(mythos, context, state))
        mythos.powers.register(FloodPower(mythos, context, state))
        mythos.powers.register(RecedePower(mythos, state))
        mythos.powers.register(StonesPower(mythos, context, state))
        mythos.powers.register(WarnPower(mythos, context))

        val listener = AgesListener(mythos, context, state)
        context.registerListener(listener)
        listener.watchTheirBehaviour()
        listener.drown()

        // Zeus ends the world; Prometheus, from a rock, saves exactly one person from it.
        // Both roles belong to other jars, and neither jar had any reason to give them these.
        context.schedulers.globalDelayed(1) {
            mythos.roles.extend("zeus") { it.copy(powers = (it.powers + listOf("flood", "recede")).distinct()) }
            mythos.roles.extend("prometheus") { it.copy(powers = (it.powers + "warn").distinct()) }
        }

        context.logger.info("The Ages of Man. They are going to get worse, and he is going to notice.")
    }
}
