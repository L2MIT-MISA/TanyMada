package mg.tanymada.agriculture.api.service;

import java.sql.SQLException;

import jakarta.servlet.ServletContext;

public final class ApiServiceProvider {

    private static final String SERVICE_ATTRIBUTE =
            AnalyseApiService.class.getName();

    private ApiServiceProvider() {
    }

    public static AnalyseApiService obtenir(
            ServletContext context)
            throws SQLException {

        Object existant = context.getAttribute(SERVICE_ATTRIBUTE);

        if (existant instanceof AnalyseApiService) {
            return (AnalyseApiService) existant;
        }

        synchronized (context) {

            existant = context.getAttribute(SERVICE_ATTRIBUTE);

            if (existant instanceof AnalyseApiService) {
                return (AnalyseApiService) existant;
            }

            AnalyseApiService service =
                    new AnalyseApiService();

            context.setAttribute(
                    SERVICE_ATTRIBUTE,
                    service
            );

            return service;
        }
    }
}