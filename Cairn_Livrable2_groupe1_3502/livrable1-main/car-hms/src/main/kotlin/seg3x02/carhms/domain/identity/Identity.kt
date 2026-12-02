package seg3x02.carhms.domain.identity

import seg3x02.carhms.domain.common.*
data class Invitation(override val id:String,var used:Boolean=false,val valid:Boolean=true):Entity
data class Account(override val id:String,val email:String,val passwordHash:String,val roles:Set<String>):Entity
interface PasswordEncoder { fun encode(raw:String):String }
interface AccountFactory { fun create(id:String,email:String,passwordHash:String):Account }
interface CurrentActor { fun id():String?; fun isAdmin(id:String):Boolean }
class IdentityFacade(val invitations:Repository<Invitation>,val accounts:Repository<Account>,val actor:CurrentActor,val encoder:PasswordEncoder,val factory:AccountFactory)

