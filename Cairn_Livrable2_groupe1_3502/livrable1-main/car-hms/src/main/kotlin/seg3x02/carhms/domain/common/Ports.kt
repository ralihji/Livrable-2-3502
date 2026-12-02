package seg3x02.carhms.domain.common

import java.time.LocalDateTime
interface Entity { val id: String }
interface Repository<T: Entity> { fun find(id: String): T?; fun all(): List<T>; fun save(entity: T) }
fun <T: Entity> Repository<T>.get(id: String): T = find(id) ?: error("introuvable: $id")
interface Factory { fun nextId(): String }
data class DomainEvent(val type: String, val aggregateId: String, val actor: String, val at: LocalDateTime)
interface EventPublisher { fun publish(event: DomainEvent) }
fun checkRule(ok: Boolean, message: String) { if (!ok) throw IllegalArgumentException(message) }
fun level(s: String): Int = when(s.lowercase()) { "débutant", "facile" -> 0; "intermédiaire", "modéré" -> 1; "avancé", "difficile" -> 2; "expert", "très difficile" -> 3; else -> error("niveau inconnu: $s") }

