package seg3x02.carhms
import seg3x02.carhms.domain.common.*
import seg3x02.carhms.domain.hiker.*
import seg3x02.carhms.domain.hike.*
import seg3x02.carhms.domain.identity.*
import seg3x02.carhms.domain.trail.*
import seg3x02.carhms.domain.registration.*
import seg3x02.carhms.domain.notification.*
import seg3x02.carhms.application.services.*
import seg3x02.carhms.application.usecases.implementation.Commands
import java.time.*
class MemoryRepository<T:Entity>:Repository<T>{private val data=linkedMapOf<String,T>();override fun find(id:String)=data[id];override fun all()=data.values.toList();override fun save(entity:T){data[entity.id]=entity}}
class Fixture {
 val clock=Clock.fixed(Instant.parse("2026-11-01T12:00:00Z"),ZoneOffset.UTC)
 val hikers=MemoryRepository<Hiker>();val hikes=MemoryRepository<Hike>();val trails=MemoryRepository<Trail>();val registrations=MemoryRepository<Registration>();val invitations=MemoryRepository<Invitation>();val accounts=MemoryRepository<Account>();val pending=MemoryRepository<Notification>();val events=mutableListOf<DomainEvent>();val emails=mutableListOf<Pair<String,String>>()
 var actorId:String?=null;var rain=false;var unavailable=false;private var counter=0
 val ids=object:Factory{override fun nextId()="generated-${++counter}"}
 val commands=Commands(HikerFacade(hikers,object:HikerFactory{override fun create(id:String,email:String,firstName:String,lastName:String,phone:String,address:Address,birth:LocalDate,emergency:EmergencyContact,skill:String,guardian:String?)=Hiker(id,email,firstName,lastName,phone,address,birth,emergency,skill,guardian)}),IdentityFacade(invitations,accounts,object:CurrentActor{override fun id()=actorId;override fun isAdmin(id:String)=id=="admin-1"},object:PasswordEncoder{override fun encode(raw:String)="test-only-hash"},object:AccountFactory{override fun create(id:String,email:String,passwordHash:String)=Account(id,email,passwordHash,setOf("HIKER"))}),TrailFacade(trails),HikeFacade(hikes,object:HikeFactory{override fun create(id:String,organizerId:String,trailId:String,title:String,description:String,start:LocalDateTime,duration:Duration,deadline:LocalDate,capacity:Int)=Hike(id,organizerId,trailId,title,description,start,duration,deadline,capacity)}),RegistrationFacade(registrations,object:RegistrationFactory{override fun create(id:String,hikerId:String,hikeId:String,created:LocalDateTime,status:String)=Registration(id,hikerId,hikeId,created,status)}),NotificationFacade(pending,ids,object:NotificationGateway{override fun deliver(recipient:String,body:String){emails.add(recipient to body)}}),object:WeatherService{override fun precipitation(departure:String,date:LocalDate):Boolean{if(unavailable)error("offline");return rain}},ids,object:EventPublisher{override fun publish(event:DomainEvent){events.add(event)}},clock)
 fun person(id:String,skill:String="intermédiaire"):Hiker= hikers.find(id) ?: Hiker(id,"$id@example.ca",id,"Test","613",Address("rue","Ottawa","ON","K1A",null),LocalDate.of(1990,1,1),EmergencyContact("Contact","613"),skill,null).also{hikers.save(it)}
 fun hike(id:String="h-1",status:String="OUVERTE",capacity:Int=2,difficulty:String="difficile",deadline:LocalDate=LocalDate.of(2026,11,7)):Hike {person("org-1");val t=Trail("trail-$id","Sentier Wolf",difficulty);trails.save(t);return Hike(id,"org-1",t.id,"Randonnée","",LocalDateTime.of(2026,11,14,9,0),Duration.ofHours(3),deadline,capacity,status).also{hikes.save(it)}}
 fun registration(personId:String,hikeId:String,status:String):Registration {person(personId);return Registration(ids.nextId(),personId,hikeId,LocalDateTime.now(clock).minusDays(1).plusSeconds(counter.toLong()),status).also{registrations.save(it)}}
}
