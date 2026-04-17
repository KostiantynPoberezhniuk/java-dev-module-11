import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import servlet.TimeServlet;

import java.io.File;

public class Main {
    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector();
        Context ctx = tomcat.addContext("", new File(".").getAbsolutePath());
        Tomcat.addServlet(ctx, "timeServlet", new TimeServlet());
        ctx.addServletMappingDecoded("/time", "timeServlet");

        FilterDef filterDef = new FilterDef();
        filterDef.setFilterName("timezoneValidateFilter");
        filterDef.setFilterClass("servlet.TimezoneValidateFilter");
        ctx.addFilterDef(filterDef);

        FilterMap filterMap = new FilterMap();
        filterMap.setFilterName("timezoneValidateFilter");
        filterMap.addURLPattern("/time");
        ctx.addFilterMap(filterMap);

        tomcat.start();
        tomcat.getServer().await();
    }
}


// localhost:8080/time
// localhost:8080/time?timezone=UTC+2
