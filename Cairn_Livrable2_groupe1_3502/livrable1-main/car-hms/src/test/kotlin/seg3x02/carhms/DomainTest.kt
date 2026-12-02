package seg3x02.carhms
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import seg3x02.carhms.application.dtos.queries.*
class DomainTest {
 @Test fun `last place and promotion`() {val f=Fixture();f.hike(capacity=1);f.person("a");f.person("b");val a=f.commands.signUpForHike(SignUpDto("a","h-1"));assertEquals("CONFIRMEE",a.status);assertEquals("COMPLÈTE",f.hikes.find("h-1")!!.status);val b=f.commands.signUpForHike(SignUpDto("b","h-1"));assertEquals(1,b.waitlistPosition);f.commands.cancelSignUp(CancelSignUpDto("a",a.registrationId));assertEquals("CONFIRMÉE",f.registrations.find(b.registrationId)!!.status);assertTrue(f.events.any{it.type=="RegistrationPromoted"})}
 @Test fun `cancel hike notifies participants`() {val f=Fixture();f.hike();f.registration("a","h-1","CONFIRMÉE");f.registration("b","h-1","EN_ATTENTE");f.commands.cancelHike(HikeCancelDto("org-1","h-1","Tempête"));assertEquals("ANNULÉE",f.hikes.find("h-1")!!.status);assertTrue(f.registrations.all().all{it.status=="ANNULÉE"});assertEquals(2,f.emails.size)}
 @Test fun `suspended membership rejected`() {val f=Fixture();f.hike();f.person("a").membership="SUSPENDUE";assertEquals("adhésion non active",assertThrows(IllegalArgumentException::class.java){f.commands.signUpForHike(SignUpDto("a","h-1"))}.message)}
}
