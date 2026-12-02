package seg3x02.carhms.domain.hike

import seg3x02.carhms.domain.common.*
import java.time.*
data class History(val status:String,val actor:String,val at:LocalDateTime)
data class Hike(override val id:String,val organizerId:String,val trailId:String,val title:String,val description:String,val start:LocalDateTime,val duration:Duration,val deadline:LocalDate,val capacity:Int,var status:String="OUVERTE",val history:MutableList<History> = mutableListOf()):Entity { fun transition(status:String,actor:String,at:LocalDateTime){ this.status=status; history.add(History(status,actor,at)) } }
interface HikeFactory { fun create(id:String,organizerId:String,trailId:String,title:String,description:String,start:LocalDateTime,duration:Duration,deadline:LocalDate,capacity:Int):Hike }
class HikeFacade(val hikes:Repository<Hike>,val factory:HikeFactory){ fun get(id:String)=hikes.get(id) }

