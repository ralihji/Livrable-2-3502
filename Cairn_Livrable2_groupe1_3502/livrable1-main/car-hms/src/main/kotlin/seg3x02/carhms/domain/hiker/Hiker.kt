package seg3x02.carhms.domain.hiker

import seg3x02.carhms.domain.common.*
import java.time.LocalDate
data class Address(val street:String,val city:String,val province:String,val postalCode:String,val unit:String?)
data class EmergencyContact(val name:String,val phone:String)
data class Certification(val number:String,val issue:LocalDate,val expiry:LocalDate,val level:String)
data class Hiker(override val id:String,val email:String,var firstName:String,var lastName:String,var phone:String,var address:Address,val birth:LocalDate,var emergency:EmergencyContact,var skill:String,val guardian:String?,var membership:String="ACTIVE",var certification:Certification?=null):Entity
interface HikerFactory { fun create(id:String,email:String,firstName:String,lastName:String,phone:String,address:Address,birth:LocalDate,emergency:EmergencyContact,skill:String,guardian:String?):Hiker }
class HikerFacade(val hikers:Repository<Hiker>,val factory:HikerFactory) { fun get(id:String)=hikers.get(id) }

