package net.crewco.mythos.ages

import net.crewco.mythos.api.era.EraDefinition
import net.crewco.mythos.api.era.Objective
import net.crewco.mythos.api.role.ClaimRules
import net.crewco.mythos.api.role.Endurance
import net.crewco.mythos.api.role.RoleDefinition
import net.crewco.mythos.api.role.RoleTier
import net.crewco.mythos.api.story.beats
import net.crewco.mythos.api.story.line
import net.crewco.mythos.api.story.pause
import net.crewco.mythos.api.story.title

/**
 * Story #6 — **and the one the whole spirit system was built for.**
 *
 * Everybody dies. Not a boss fight, not a raid: the entire mortal population of the server
 * is dissolved back into the queue in a single moment, because a god decided they weren't
 * worth keeping. And then two people stand on a mountain and throw rocks over their shoulders,
 * and every rock pulls one spirit back out of the dark and gives it a body.
 *
 * A server that has been playing for months has a queue full of people who were *once*
 * somebody — a Titan, a sworn soldier, an Olympian who got deposed. The flood empties the
 * world and the stones refill it, in order, and everyone can see whose turn it is.
 *
 * That is what the queue was always for. This is the chapter that spends it.
 */
object AgesContent {

    const val ERA = "ages-of-man"
    const val SURVIVOR = "ages.in-the-ark"

    val ERA_OF_MAN = EraDefinition(
        id = ERA,
        displayName = "The Ages of Man",
        order = 4,
        next = "the-heroic-age",
        subtitle = "they got worse, and he noticed",
        lore = listOf(
            "The first men lived without toil and died like falling asleep.",
            "Each generation since has been a little worse, and this one eats at the wrong tables.",
        ),
        prologue = beats {
            pause(20)
            title("<gray>The Ages of Man", "<dark_gray>they got worse, and he noticed", sound = "minecraft:block.bell.resonate")
            pause(50)
            line("<gray>The first men lived without work, and died the way you fall asleep.", delayTicks = 50)
            line("<dark_gray><i>Then silver. Then bronze — and bronze men liked bronze weapons.", delayTicks = 55)
            pause(45)
            line("<gray>Zeus has been watching. He came down to see for himself, disguised, the way he does,", delayTicks = 55)
            line("<gray>and a king served him something at dinner that he should not have been served.", delayTicks = 55)
            pause(50)
            line("<white>He is thinking about starting again. <dark_gray><i>He is a god; it is not a difficult decision for him.", delayTicks = 55)
            pause(40)
            line("<white>/claim deucalion <dark_gray>· <white>/claim pyrrha <dark_gray>— <gray>somebody should build a boat.", delayTicks = 30)
        },
        epilogue = beats {
            pause(30)
            title("<aqua>The Waters Go Down", "<gray>and there are two people left", delayTicks = 20, sound = "minecraft:ambient.underwater.exit")
            pause(60)
            line("<gray>The chest grounds on a mountain. Two people get out and look at an empty world.", delayTicks = 55)
            line("<dark_gray><i>They ask what they are supposed to do now. They are told: throw your mother's bones behind you.", delayTicks = 60)
            pause(50)
            line("<gray>It takes them a while to work out that their mother is the Earth,", delayTicks = 50)
            line("<gray>and her bones are the stones, and every stone that lands gets up and walks.", delayTicks = 55)
            pause(60)
        },
        objectives = listOf(
            Objective("the_bronze_age", "Mankind turns on itself, and on the gods"),
            Objective("the_warning", "Somebody tells Deucalion what is coming", optional = true),
            Objective("the_ark", "A chest is built, and provisioned, and nobody laughs any more"),
            Objective("the_flood", "The world is drowned"),
            Objective("the_stones", "Two people repopulate the earth by throwing rocks over their shoulders"),
        ),
    )

    /**
     * Deucalion is Prometheus's son — which is why he gets warned, and why nobody else does.
     * Being the child of the only god who ever liked us turns out to be the single most useful
     * thing about him.
     */
    val DEUCALION = RoleDefinition(
        id = "deucalion",
        displayName = "Deucalion",
        tier = RoleTier.MORTAL,
        era = ERA,
        domains = listOf("the ark", "survival", "starting over"),
        color = "<aqua>",
        lore = listOf(
            "Son of the Titan who gave us fire. He is going to be warned, and nobody else is.",
            "You will spend nine days in a wooden box while everyone you know drowns, and then you will have to start again.",
        ),
        powers = listOf("ark", "stones"),
        claimRules = listOf(ClaimRules.sinceEra(ERA)),
        endurance = Endurance.ETERNAL,
    )

    val PYRRHA = RoleDefinition(
        id = "pyrrha",
        displayName = "Pyrrha",
        tier = RoleTier.MORTAL,
        era = ERA,
        domains = listOf("the ark", "the stones"),
        color = "<light_purple>",
        lore = listOf(
            "Daughter of Pandora, and therefore of the jar. She has heard all the jokes.",
            "Half the human race is going to be descended from stones you threw over your shoulder without looking.",
        ),
        powers = listOf("stones"),
        claimRules = listOf(ClaimRules.sinceEra(ERA)),
        endurance = Endurance.ETERNAL,
    )
}
