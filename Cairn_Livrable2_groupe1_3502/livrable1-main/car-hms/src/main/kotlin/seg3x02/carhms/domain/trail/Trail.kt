package seg3x02.carhms.domain.trail

import seg3x02.carhms.domain.common.*
import java.time.LocalDate
data class Trail(override val id:String,val name:String,val difficulty:String,val season:String="toute l'année",val hikingAllowed:Boolean=true,val departure:String="Point de départ"):Entity { fun open(date:LocalDate)=when(season){ "hiver" -> date.monthValue in listOf(12,1,2); "été" -> date.monthValue in 6..8; "toute l'année" -> true; else -> false } }
class TrailFacade(val trails:Repository<Trail>) { fun get(id:String)=trails.get(id) }

