package seg3x02.carhms
import io.cucumber.java8.En
import org.junit.jupiter.api.Assertions.*
import seg3x02.carhms.application.dtos.queries.*
import java.time.*
import seg3x02.carhms.domain.hiker.*
import seg3x02.carhms.domain.identity.*
import seg3x02.carhms.domain.trail.*
import seg3x02.carhms.application.dtos.responses.*
import io.cucumber.datatable.DataTable
class ContractSteps:En {
 private val f=Fixture();private var failure:String?=null;private var lastHike="h-1"
 private fun execute(action:()->Unit){failure=null;try{action()}catch(e:IllegalArgumentException){failure=e.message}}
 private var membershipCommandExecuted=false; private var created=""; private var result:SignUpResultDto?=null; private var summaries=listOf<HikeSummaryDto>(); private var selectedHiker:String?=null
 private val address=AddressDto("Rue", "Ottawa", "ON", "K1A")
 private fun register(code:String,email:String="new@example.ca",birth:String="1995-04-12",guardian:String?=null){execute{created=f.commands.registerHiker(HikerRegistrationDto(code,email,"password","Marie","Test","613",address,LocalDate.parse(birth),EmergencyContactDto("Contact","613"),"débutant",true,guardian))}}
 private fun create(trail:String="Sentier Wolf",date:String="2026-11-14",deadline:String?=null,title:String="Randonnée",time:String="09:00",duration:Long=3,capacity:Int=12){execute{val d=LocalDate.parse(date);created=f.commands.createHike(HikeCreateDto("org-1",f.trails.all().single{it.name==trail}.id,title,"",d.atTime(LocalTime.parse(time)),Duration.ofHours(duration),deadline?.let{LocalDate.parse(it)}?:d.minusDays(7),capacity));lastHike=created}}
 private fun reg(person:String)=f.registrations.all().single{it.hikerId==person && it.hikeId==lastHike}
 private fun mail(person:String)=f.emails.filter{it.first==f.person(person).email}.map{it.second}
 private fun cancel(person:String,id:String){lastHike=id;execute{f.commands.cancelSignUp(CancelSignUpDto(person,reg(person).id))}}
 init {
 Given("une randonnée {string} au statut {string} dont la date limite d'inscription est passée") { id:String,status:String -> f.hike(id,status,deadline=LocalDate.of(2026,10,31));if(status=="COMPLÈTE")f.registration("waiting",id,"EN_ATTENTE") }
 Given("une randonnée {string} au statut {string}") {id:String,status:String -> f.hike(id,status)}
 When("le système ferme la randonnée {string}"){id:String -> lastHike=id;f.commands.closeHike(id)}
 Then("son statut est {string}"){status:String -> assertEquals(status,f.hikes.find(lastHike)!!.status)}
 Then("son statut reste {string}"){status:String -> assertEquals(status,f.hikes.find(lastHike)!!.status)}
 Then("l'historique indique que {string} l'a fermée"){actor:String -> assertEquals(actor,f.hikes.find(lastHike)!!.history.last().actor)}
 Then("les inscriptions en liste d'attente restent {string}"){status:String -> assertTrue(f.registrations.all().isNotEmpty());assertTrue(f.registrations.all().all{it.status==status})}
 Given("une randonnée {string} organisée par {string}, qui n'a pas commencé"){id:String,org:String -> f.hike(id);f.person(org)}
 Given("{string} a une inscription {string} à {string}"){person:String,status:String,id:String -> f.registration(person,id,status)}
 When("{string} annule la randonnée {string} avec le motif {string}"){actor:String,id:String,reason:String -> execute{f.commands.cancelHike(HikeCancelDto(actor,id,reason))}}
 When("l'administrateur {string} annule la randonnée {string} avec le motif {string}"){actor:String,id:String,reason:String -> execute{f.commands.cancelHike(HikeCancelDto(actor,id,reason))}}
 When("{string} annule la randonnée {string} sans motif"){actor:String,id:String -> execute{f.commands.cancelHike(HikeCancelDto(actor,id,""))}}
 Given("la randonnée {string} a commencé"){id:String -> val h=f.hikes.find(id)!!;f.hikes.save(h.copy(start=java.time.LocalDateTime.now(f.clock).minusHours(1)))}
 Then("le statut de {string} est {string}"){id:String,status:String -> assertEquals(status,f.hikes.find(id)!!.status)}
 Then("l'historique indique que {string} l'a annulée"){actor:String -> assertEquals(actor,f.hikes.find(lastHike)!!.history.last().actor)}
 Then("les inscriptions de {string} et {string} sont {string}"){a:String,b:String,status:String -> for(id in listOf(a,b))assertEquals(status,f.registrations.all().single{it.hikerId==id}.status)}
 Then("{string} et {string} reçoivent un courriel avec le motif {string}"){a:String,b:String,reason:String -> for(id in listOf(a,b))assertTrue(f.emails.any{it.first==f.person(id).email && it.second.contains(reason)})}
 Then("l'annulation est refusée avec le motif {string}"){reason:String -> assertEquals(reason,failure)}
 Given("les randonnées suivantes :"){table:DataTable -> table.asMaps().forEach{r-> val id=r.getValue("id");val h=f.hike(id,r.getValue("statut"),r.getValue("places restantes").toInt(),r.getValue("difficulté"));f.hikes.save(h.copy(start=LocalDate.parse(r.getValue("date")).atTime(9,0)));f.trails.save(f.trails.find(h.trailId)!!.copy(name=r.getValue("sentier")))}}
 When("un visiteur consulte les randonnées sans critère"){summaries=f.commands.browseOpenHikes(HikeSearchDto())}
 When("un visiteur cherche les randonnées du sentier {string}"){name:String->summaries=f.commands.browseOpenHikes(HikeSearchDto(trailName=name))}
 Given("un randonneur connecté de niveau {string}"){skill:String->selectedHiker=f.person("visitor",skill).id}
 When("il consulte les randonnées sans critère"){summaries=f.commands.browseOpenHikes(HikeSearchDto(hikerId=selectedHiker))}
 Then("il voit {string} puis {string}, triées par date"){a:String,b:String->assertEquals(listOf(a,b),summaries.map{it.hikeId})}
 Then("il ne voit pas {string}"){id:String->assertFalse(summaries.any{it.hikeId==id})}
 Then("chaque randonnée affiche l'organisateur et le nombre de places restantes"){assertEquals(listOf(10,4),summaries.map{it.remainingPlaces});assertTrue(summaries.all{it.organizerName.isNotBlank()})}
 Then("il voit seulement {string}"){id:String->assertEquals(listOf(id),summaries.map{it.hikeId})}
 Then("{string} et {string} sont marquées comme accessibles à son niveau"){a:String,b:String->assertEquals(setOf(a,b),summaries.filter{it.matchesSkillLevel==true}.map{it.hikeId}.toSet())}
 Given("un code d'invitation {string} valide et jamais utilisé"){code:String->f.invitations.save(Invitation(code))}
 Given("le code {string} a déjà été utilisé"){code:String->f.invitations.find(code)!!.used=true}
 Given("un randonneur existant avec le courriel {string}"){email:String->f.hikers.save(f.person("existing").copy(email=email))}
 When("un visiteur s'enregistre avec le code {string}, le courriel {string}, né le {string}, et accepte la décharge"){code:String,email:String,birth:String->register(code,email,birth)}
 When("un visiteur né le {string} s'enregistre avec le code {string} et son tuteur {string} accepte la décharge"){birth:String,code:String,guardian:String->register(code,birth=birth,guardian=guardian)}
 When("un visiteur né le {string} s'enregistre avec le code {string} sans tuteur légal"){birth:String,code:String->register(code,birth=birth)}
 When("un visiteur s'enregistre avec le code {string}"){code:String->register(code)}
 When("un visiteur s'enregistre avec le code {string} et le courriel {string}"){code:String,email:String->register(code,email)}
 Then("un randonneur est créé avec le courriel {string}"){email:String->assertEquals(email,f.hikers.find(created)!!.email)}
 Then("son adhésion est {string}"){status:String->assertEquals(status,f.hikers.find(created)!!.membership)}
 Then("le code {string} est marqué comme utilisé"){code:String->assertTrue(f.invitations.find(code)!!.used)}
 Then("un randonneur est créé"){assertNotNull(f.hikers.find(created))}
 Then("le nom du tuteur {string} est consigné"){name:String->assertEquals(name,f.hikers.find(created)!!.guardian)}
 Then("l'enregistrement est refusé avec le motif {string}"){reason:String->assertEquals(reason,failure)}
 Given("un administrateur connecté {string}"){id:String->f.actorId=id}
 Given("un randonneur {string} qui n'est pas organisateur"){id:String->f.person(id)}
 When("{string} enregistre pour {string} le certificat {string}, délivré le {string}, expirant le {string}, avec le niveau d'organisateur {string}"){admin:String,id:String,number:String,issue:String,expiry:String,level:String->execute{f.commands.recordLeaderCertification(LeaderCertificationDto(admin,id,number,LocalDate.parse(issue),LocalDate.parse(expiry),level))};selectedHiker=id}
 When("{string} enregistre un certificat délivré le {string} et expirant le {string}"){admin:String,issue:String,expiry:String->f.person("rando-1");execute{f.commands.recordLeaderCertification(LeaderCertificationDto(admin,"rando-1","CERT",LocalDate.parse(issue),LocalDate.parse(expiry),"difficile"))}}
 Then("{string} est organisateur de randonnée"){id:String->assertNotNull(f.hikers.find(id)!!.certification)}
 Then("sa certification {string} expire le {string}"){number:String,date:String->val c=f.hikers.find(selectedHiker!!)!!.certification!!;assertEquals(number,c.number);assertEquals(LocalDate.parse(date),c.expiry)}
 Given("un organisateur {string} avec une adhésion active"){id:String->f.person(id);selectedHiker=id}
 Given("une certification valide jusqu'au {string} et un niveau d'organisateur {string}"){expiry:String,level:String->f.person(selectedHiker!!).certification=Certification("CERT",LocalDate.of(2026,1,1),LocalDate.parse(expiry),level)}
 Given("le sentier {string} de difficulté {string}, ouvert {string}, où la randonnée est permise"){name:String,difficulty:String,season:String->f.trails.save(Trail(name,name,difficulty,season))}
 Given("le sentier {string} de difficulté {string}"){name:String,difficulty:String->f.trails.save(Trail(name,name,difficulty))}
 Given("le sentier {string} ouvert seulement en {string}"){name:String,season:String->f.trails.save(Trail(name,name,"facile",season))}
 When("l'organisateur crée la randonnée {string} sur {string} le {string} à {string}, d'une durée de {string}, avec une date limite d'inscription le {string} et une capacité de {int}"){title:String,trail:String,date:String,time:String,duration:String,deadline:String,capacity:Int->create(trail,date,deadline,title,time,duration.removeSuffix("h").toLong(),capacity)}
 When("l'organisateur crée une randonnée le {string} avec une date limite d'inscription le {string}"){date:String,deadline:String->create(date=date,deadline=deadline)}
 When("l'organisateur crée une randonnée sur {string} le {string}"){trail:String,date:String->create(trail,date)}
 When("l'organisateur crée une randonnée sur {string}"){trail:String->create(trail)}
 Then("une nouvelle randonnée est enregistrée avec un identifiant unique"){assertTrue(created.isNotBlank());assertEquals(1,f.hikes.all().count{it.id==created})}
 Then("l'historique indique que {string} l'a ouverte"){actor:String->assertEquals(actor,f.hikes.find(created)!!.history.last().actor)}
 Then("la création est refusée avec le motif {string}"){reason:String->assertEquals(reason,failure)}
 Then("aucune randonnée n'est enregistrée"){assertTrue(f.hikes.all().isEmpty())}
 Given("un randonneur connecté {string}"){id:String->f.person(id);f.actorId=id}
 When("{string} change son téléphone pour {string} et sa personne-ressource pour {string}"){id:String,phone:String,contact:String->val parts=contact.split(", ");execute{f.commands.updateHikerInfo(HikerUpdateDto(id,id,"Test",phone,address,EmergencyContactDto(parts[0],parts[1]),"intermédiaire"))};selectedHiker=id}
 When("{string} tente de modifier le profil de {string}"){actor:String,id:String->f.actorId=actor;f.person(id);execute{f.commands.updateHikerInfo(HikerUpdateDto(id,id,"Test","613",address,EmergencyContactDto("Contact","613"),"intermédiaire"))}}
 Then("le profil de {string} contient le téléphone {string}"){id:String,phone:String->assertEquals(phone,f.person(id).phone)}
 Then("la personne-ressource {string}"){contact:String->val e=f.person(selectedHiker!!).emergency;assertEquals(contact,"${e.name}, ${e.phone}")}
 Then("la modification est refusée avec le motif {string}"){reason:String->assertEquals(reason,failure)}
 Given("un randonneur {string} dont l'adhésion est {string}"){id:String,status:String->f.person(id).membership=status}
 When("{string} met l'adhésion de {string} à {string}"){admin:String,id:String,status:String->execute{f.commands.updateMembershipStatus(MembershipStatusUpdateDto(admin,id,status))};membershipCommandExecuted=true}
 When("{string} tente de changer l'adhésion de {string}"){actor:String,id:String->f.person(id);execute{f.commands.updateMembershipStatus(MembershipStatusUpdateDto(actor,id,"SUSPENDUE"))}}
 
 Then("{string} ne peut plus s'inscrire à une randonnée"){id:String->f.hike();execute{f.commands.signUpForHike(SignUpDto(id,"h-1"))};assertEquals("adhésion non active",failure)}
 Given("un randonneur {string} de niveau {string} avec une adhésion active"){id:String,skill:String->f.person(id,skill)}
 Given("une randonnée {string} de difficulté {string} au statut {string} avec une capacité de {int}"){id:String,difficulty:String,status:String,capacity:Int->f.hike(id,status,capacity,difficulty)}
 Given("une randonnée {string} de difficulté {string} au statut {string}"){id:String,difficulty:String,status:String->f.hike(id,status,difficulty=difficulty)}
 Given("la randonnée {string} a {int} inscription confirmée"){id:String,count:Int->repeat(count){f.registration("existing-$it",id,"CONFIRMÉE")}}
 Given("la randonnée {string} est {string} avec {int} inscription en liste d'attente"){id:String,status:String,count:Int->val h=f.hikes.find(id)!!;f.hikes.save(h.copy(status=status));repeat(h.capacity){f.registration("confirmed-$it",id,"CONFIRMÉE")};repeat(count){f.registration("waiting-$it",id,"EN_ATTENTE")}}
 Given("l'adhésion de {string} est {string}"){id:String,status:String->if(membershipCommandExecuted) assertEquals(status,f.person(id).membership) else f.person(id).membership=status}
 Given("{string} a déjà une inscription {string} à la randonnée {string}"){person:String,status:String,id:String->f.registration(person,id,status)}
 When("{string} s'inscrit à la randonnée {string}"){person:String,id:String->lastHike=id;selectedHiker=person;execute{result=f.commands.signUpForHike(SignUpDto(person,id))}}
 Then("une inscription {string} est créée pour {string}"){status:String,person:String->assertEquals(status,reg(person).status);assertEquals(reg(person).id,result!!.registrationId)}
 Then("une inscription {string} est créée pour {string} avec l'heure de l'inscription"){status:String,person:String->assertEquals(status,reg(person).status);assertEquals(LocalDateTime.now(f.clock),reg(person).created)}
 Then("la randonnée {string} reste {string}"){id:String,status:String->assertEquals(status,f.hikes.find(id)!!.status)}
 Then("la randonnée {string} devient {string}"){id:String,status:String->assertEquals(status,f.hikes.find(id)!!.status)}
 Then("la randonnée {string} redevient {string}"){id:String,status:String->assertEquals(status,f.hikes.find(id)!!.status)}
 Then("un courriel de confirmation est envoyé à {string}"){id:String->assertTrue(mail(id).any{it.contains("Confirmation")})}
 Then("l'historique indique que {string} l'a rendue complète"){id:String->assertEquals(id,f.hikes.find(lastHike)!!.history.last().actor)}
 Then("une inscription {string} est créée en position {int}"){status:String,pos:Int->assertEquals(status,reg(selectedHiker!!).status);assertEquals(pos,result!!.waitlistPosition)}
 Then("un courriel indiquant la position {int} est envoyé à {string}"){pos:Int,id:String->assertTrue(mail(id).any{it.contains("position $pos")})}
 Then("l'inscription est refusée avec le motif {string}"){reason:String->assertEquals(reason,failure)}
 Given("une randonnée {string} au statut {string} dont la date limite n'est pas passée"){id:String,status:String->f.hike(id,status,capacity=1)}
 Given("une randonnée {string} au statut {string} sans liste d'attente"){id:String,status:String->f.hike(id,status,capacity=1)}
 Given("{string} est premier en liste d'attente pour {string}"){person:String,id:String->f.registration(person,id,"EN_ATTENTE")}
 Given("{string} est deuxième en liste d'attente pour {string}"){person:String,id:String->f.hike(id,"COMPLÈTE",capacity=1);f.registration("confirmed",id,"CONFIRMÉE");f.registration("first",id,"EN_ATTENTE");f.registration(person,id,"EN_ATTENTE");f.registration("following",id,"EN_ATTENTE")}
 When("{string} annule son inscription à {string}"){person:String,id:String->cancel(person,id)}
 Then("l'inscription de {string} est {string}"){person:String,status:String->assertEquals(status,reg(person).status)}
 Then("l'inscription de {string} devient {string}"){person:String,status:String->assertEquals(status,reg(person).status)}
 Then("un courriel est envoyé à {string} pour l'informer"){id:String->assertTrue(mail(id).any{it.contains("Promotion")})}
 Then("les positions des suivants avancent d'un rang"){assertEquals(listOf("first","following"),f.registrations.all().filter{it.hikeId==lastHike && it.status=="EN_ATTENTE"}.sortedBy{it.created}.map{it.hikerId})}
 Given("une randonnée {string} non annulée qui a lieu demain sur {string}"){id:String,name:String->val h=f.hike(id);f.hikes.save(h.copy(start=LocalDate.now(f.clock).plusDays(1).atTime(9,0)));f.trails.save(f.trails.find(h.trailId)!!.copy(name=name))}
 Given("le service météo prévoit du soleil au point de départ"){f.rain=false}
 Given("le service météo prévoit de la pluie au point de départ"){f.rain=true}
 Given("le service météo est indisponible"){f.unavailable=true}
 When("le système envoie le rappel de la randonnée {string}"){id:String->lastHike=id;f.commands.sendHikeReminder(id)}
 Then("{string} reçoit un courriel avec la date, l'heure de début, le sentier et le point de départ"){id:String->val h=f.hikes.find(lastHike)!!;val t=f.trails.find(h.trailId)!!;assertTrue(mail(id).any{m->listOf(h.start.toLocalDate().toString(),h.start.toLocalTime().toString(),t.name,t.departure).all{m.contains(it)}})}
 Then("le courriel ne contient pas d'avertissement météo"){assertTrue(f.emails.isNotEmpty());assertTrue(f.emails.none{it.second.contains("Avertissement météo")})}
 Then("{string} ne reçoit pas de rappel"){id:String->assertTrue(mail(id).isEmpty())}
 Then("le courriel de {string} contient un avertissement météo"){id:String->assertTrue(mail(id).any{it.contains("Avertissement météo")})}
 Then("{string} reçoit quand même son rappel, sans avertissement météo"){id:String->assertTrue(mail(id).any{!it.contains("Avertissement météo")})}
 }
}
