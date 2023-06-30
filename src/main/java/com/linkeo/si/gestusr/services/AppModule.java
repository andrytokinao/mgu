package com.linkeo.si.gestusr.services;


import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.GenericEntity;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.security.SecurityServiceImpl;
import com.linkeo.si.gestusr.utils.tapestry.ActionEncoder;
import com.linkeo.si.gestusr.utils.tapestry.DeclarationEncoder;
import com.linkeo.si.gestusr.utils.tapestry.JobsEncoder;
import com.linkeo.si.gestusr.utils.tapestry.LocaleSessionRequestFilter;
import com.linkeo.si.utils.date.DateUtils;


import com.linkeo.si.gestusr.services.security.SecurityService;

import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.ioc.Configuration;
import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.OrderedConfiguration;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Local;
import org.apache.tapestry5.services.*;
import org.got5.tapestry5.jquery.JQuerySymbolConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Date;
import java.util.ResourceBundle;

/**
 * This module is automatically included as part of the Tapestry IoC Registry, it's a good place to
 * configure and extend Tapestry, or to place your own service definitions.
 */
public class AppModule {

    /**
     * The log.
     */
    private static Logger log = LoggerFactory.getLogger(AppModule.class);

    /**
     * The web app properties.
     */
    private static ResourceBundle webAppProperties = ResourceBundle.getBundle("webapp");

    /**
     * Bind.
     *
     * @param binder the binder
     */
    public static void bind(ServiceBinder binder) {

        binder.bind(SecurityService.class, SecurityServiceImpl.class);
        binder.bind(LocaleSessionService.class, LocaleSessionServiceImpl.class);
        // Make bind() calls on the binder object to define most IoC services.
        // Use service builder methods (example below) when the implementation
        // is provided inline, or requires more initialization than simply
        // invoking the constructor.
    }

    /**
     * Contribute factory defaults.
     *
     * @param configuration the configuration
     */
    public static void contributeFactoryDefaults(MappedConfiguration<String, Object> configuration) {
    }

    /**
     * Contribute application defaults.
     *
     * @param configuration the configuration
     */
    public static void contributeApplicationDefaults(MappedConfiguration<String, Object> configuration) {
        // Contributions to ApplicationDefaults will override any contributions to
        // FactoryDefaults (with the same key). Here we're restricting the supported
        // locales to just "en" (English). As you add localised message catalogs and other assets,
        // you can extend this list of locales (it's a comma separated series of locale names;
        // the first locale name is the default when there's no reasonable match).

        // The application version number is incorprated into URLs for some
        // assets. Web browsers will cache assets because of the far future expires
        // header. If existing assets are changed, the version number should also
        // change, to force the browser to download new versions. This overrides Tapesty's default
        // (a random hexadecimal number), but may be further overriden by DevelopmentModule or
        // QaModule.
        String appVersion = webAppProperties.getString("application.version");
        boolean isSnapshot = StringUtils.endsWith(appVersion, "-SNAPSHOT");
        if (isSnapshot) {
            appVersion = appVersion + DateUtils.formatDate(new Date(), "-yyyyMMdd-HHmmss");
        }
        if (log.isDebugEnabled()) {
            log.debug("Setting " + SymbolConstants.APPLICATION_VERSION + " to " + appVersion);
        }
        configuration.add(SymbolConstants.APPLICATION_VERSION, appVersion);

        // seems to bring more problems that it solves (and there was nothng to solve, actually...)
        configuration.add(SymbolConstants.MINIFICATION_ENABLED, false);

        // The factory default is true but during the early stages of an application
        // overriding to false is a good idea. In addition, this is often overridden
        // on the command line as -Dtapestry.production-mode=false
        String productionMode = Boolean.toString(!isSnapshot);
        if (log.isDebugEnabled()) {
            log.debug("Setting " + SymbolConstants.PRODUCTION_MODE + " to " + productionMode);
        }
        configuration.add(SymbolConstants.PRODUCTION_MODE, productionMode);

        // A comma-separated list of supported locales. Incoming requests as "narrowed" to one of these locales,
        // based on closest match. If no match can be found, the first locale in the list is treated as the default.
        configuration.add(SymbolConstants.SUPPORTED_LOCALES, "fr,en");

        // A passphrase used as the basis of hash-based message authentication (HMAC) for any object stream data stored on
        // the client. The default phrase is the empty string, which will result in a logged runtime error.
        // You should configure this to a reasonable value (longer is better) and ensure that all servers in your cluster
        // share the same value (configuring this in code, rather than the command line, is preferred).
        String appName = webAppProperties.getString("webapp.name");
        configuration.add(SymbolConstants.HMAC_PASSPHRASE, appName);

        // We don't use $j in our javascript - instead we use function scoping (see
        // http://api.jquery.com/jQuery.noConflict/)
        // but we need this next line to keep Tapestry happy (since Tapestry 5.3.4).
        configuration.add(JQuerySymbolConstants.JQUERY_ALIAS, "$j");

        configuration.add(JQuerySymbolConstants.SUPPRESS_PROTOTYPE, "false");
    }

    public void contributeComponentRequestHandler(OrderedConfiguration<ComponentRequestFilter> configuration) {
        configuration.addInstance("LocaleSessionFilter", LocaleSessionRequestFilter.class);
    }

    /**
     * Contribute value encoder source.
     *
     * @param configuration the configuration
     */
    public void contributeValueEncoderSource(MappedConfiguration<Class<? extends GenericEntity>, ValueEncoderFactory<? extends GenericEntity>> configuration) {
        configuration.overrideInstance(com.linkeo.si.gestusr.hibernate.gestusrEntities.Action.class, ActionEncoder.class);
        configuration.overrideInstance(Declaration.class, DeclarationEncoder.class);
        configuration.overrideInstance(Job.class, JobsEncoder.class);


    }

    /**
     * This is a service definition, the service will be named "TimingFilter". The interface,
     * RequestFilter, is used within the RequestHandler service pipeline, which is built from the
     * RequestHandler service configuration. Tapestry IoC is responsible for passing in an
     * appropriate Logger instance. Requests for static resources are handled at a higher level, so
     * this filter will only be invoked for Tapestry related requests.
     * <p/>
     * <p/>
     * Service builder methods are useful when the implementation is inline as an inner class (as here) or require some other kind of special initialization. In most cases, use the
     * static bind() method instead.
     * <p/>
     * <p/>
     * If this method was named "build", then the service id would be taken from the service interface and would be "RequestFilter". Since Tapestry already defines a service named
     * "RequestFilter" we use an explicit service id that we can reference inside the contribution method.
     *
     * @param log the log
     * @return the request filter
     */
    public RequestFilter buildTimingFilter(final Logger log) {
        return new RequestFilter() {
            public boolean service(Request request, Response response, RequestHandler handler) throws IOException {
                long startTime = System.currentTimeMillis();
                try {
                    // The responsibility of a filter is to invoke the corresponding method
                    // in the handler. When you chain multiple filters together, each filter
                    // received a handler that is a bridge to the next filter.
                    return handler.service(request, response);
                } finally {
                    long elapsed = System.currentTimeMillis() - startTime;
                    if (elapsed > REQUEST_DURATION_LOG_INFO) {
                        log.info(String.format("Request time: %d ms", elapsed));
                    } else {
                        log.trace(String.format("Request time: %d ms", elapsed));
                    }
                }
            }
        };
    }

    /**
     * The Constant REQUEST_DURATION_LOG_INFO.
     */
    private final static long REQUEST_DURATION_LOG_INFO = 500L;

    /**
     * This is a contribution to the RequestHandler service configuration. This is how we extend
     * Tapestry using the timing filter. A common use for this kind of filter is transaction
     * management or security. The @Local annotation selects the desired service by type, but only
     * from the same module. Without @Local, there would be an error due to the other service(s)
     * that implement RequestFilter (defined in other modules).
     *
     * @param configuration the configuration
     * @param filter        the filter
     */
    public void contributeRequestHandler(OrderedConfiguration<RequestFilter> configuration, @Local RequestFilter filter) {
        // Each contribution to an ordered configuration has a name, When necessary, you may
        // set constraints to precisely control the invocation order of the contributed filter
        // within the pipeline.

        configuration.add("Timing", filter);
    }

    /**
     * Contribute ignored paths filter.
     * <p>
     * Paths specified here will be ignored by the Tapestry filter, allowing them to be served by other servlets.
     *
     * @param configuration the configuration
     */
    public void contributeIgnoredPathsFilter(Configuration<String> configuration) {
        configuration.add(".*[.]do");
        configuration.add(".*[.]jsp");
        configuration.add("/ws/.*");
    }

    public static void contributeHibernateEntityPackageManager(Configuration<String> configuration) {
        configuration.add("com.linkeo.si.gestusr.hibernate.gestusrEntities");
    }
}
