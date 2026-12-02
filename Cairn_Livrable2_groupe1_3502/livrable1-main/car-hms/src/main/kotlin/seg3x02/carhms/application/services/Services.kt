package seg3x02.carhms.application.services

import java.time.LocalDate
interface EmailService { fun send(recipient:String,body:String) }
interface WeatherService { fun precipitation(departure:String,date:LocalDate):Boolean }

