package seg3x02.carhms.domain.notification

import seg3x02.carhms.domain.common.*
data class Notification(override val id:String,val recipient:String,val body:String):Entity
interface NotificationGateway { fun deliver(recipient:String,body:String) }
class NotificationFacade(val pending:Repository<Notification>,val ids:Factory,val gateway:NotificationGateway){ fun send(recipient:String,body:String){ try { gateway.deliver(recipient,body) } catch(e:Exception){ pending.save(Notification(ids.nextId(),recipient,body)) } } }

