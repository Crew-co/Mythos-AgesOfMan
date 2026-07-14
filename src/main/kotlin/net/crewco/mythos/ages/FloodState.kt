package net.crewco.mythos.ages

import org.bukkit.Location
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

class FloodState(private val file: File) {

    private val yaml = if (file.exists()) YamlConfiguration.loadConfiguration(file) else YamlConfiguration()

    @Volatile var ark: Location? = yaml.getLocation("ark")
    @Volatile var flooding: Boolean = yaml.getBoolean("flooding", false)
    @Volatile var floodEnds: Long = yaml.getLong("flood-ends", 0)

    private val stones = AtomicInteger(yaml.getInt("stones", 0))
    val thrown: Int get() = stones.get()
    fun throwStone(): Int = stones.incrementAndGet()

    @Synchronized
    fun save() {
        yaml.set("ark", ark)
        yaml.set("flooding", flooding)
        yaml.set("flood-ends", floodEnds)
        yaml.set("stones", stones.get())
        runCatching { yaml.save(file) }
    }

    fun clear() {
        ark = null
        flooding = false
        floodEnds = 0
        stones.set(0)
        save()
    }
}
