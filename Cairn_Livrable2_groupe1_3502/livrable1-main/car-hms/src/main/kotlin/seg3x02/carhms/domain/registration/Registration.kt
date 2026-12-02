package seg3x02.carhms.domain.registration

import seg3x02.carhms.domain.common.*
import java.time.LocalDateTime
data class Registration(override val id:String,val hikerId:String,val hikeId:String,val created:LocalDateTime,var status:String):Entity
interface RegistrationFactory { fun create(id:String,hikerId:String,hikeId:String,created:LocalDateTime,status:String):Registration }
class RegistrationFacade(val registrations:Repository<Registration>,val factory:RegistrationFactory){ fun forHike(id:String)=registrations.all().filter{it.hikeId==id}; fun waiting(id:String)=forHike(id).filter{it.status=="EN_ATTENTE"}.sortedBy{it.created}; fun confirmed(id:String)=forHike(id).count{it.status=="CONFIRMÉE"} }

