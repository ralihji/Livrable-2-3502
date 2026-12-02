package seg3x02.carhms
import org.junit.platform.suite.api.*
import io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("seg3x02/carhms/contracts")
@ConfigurationParameter(key=GLUE_PROPERTY_NAME,value="seg3x02.carhms")
class ContractSuite
