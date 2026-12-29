
package com.jaehjunior.finance_ledger_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI financeLedgerOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Finance Ledger Service API")
                        .description(
                            "A financial management API providing "
                            + "double-entry accounting, invoices, "
                            + "payments, reconciliation, suspense "
                            + "management and daily balance reporting."
                        )
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Finance Ledger API")
                        )
                );
    }
}
