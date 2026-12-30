
package com.jaehjunior.finance_ledger_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.media.IntegerSchema;

import org.springdoc.core.customizers.OpenApiCustomizer;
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

    @Bean
    public OpenApiCustomizer problemDetailsCustomizer() {

        return openApi -> {

            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }

            Schema<Object> problemSchema = new Schema<>();
            problemSchema.setType("object");

            problemSchema.addProperty(
                    "type",
                    new StringSchema()
                            .format("uri")
                            .description("URI identifying the problem type.")
            );

            problemSchema.addProperty(
                    "title",
                    new StringSchema()
                            .description("Short description of the problem.")
            );

            problemSchema.addProperty(
                    "status",
                    new IntegerSchema()
                            .description("HTTP status code.")
            );

            problemSchema.addProperty(
                    "detail",
                    new StringSchema()
                            .description("Explanation of the specific error.")
            );

            problemSchema.addProperty(
                    "instance",
                    new StringSchema()
                            .format("uri")
                            .description("Request path where the error occurred.")
            );

            openApi.getComponents()
                    .addSchemas("ProblemDetail", problemSchema);

            openApi.getComponents().addResponses(
                    "BadRequest",
                    createProblemResponse(
                            "Invalid request or missing required header."
                    )
            );

            openApi.getComponents().addResponses(
                    "NotFound",
                    createProblemResponse(
                            "The requested resource was not found."
                    )
            );

            openApi.getComponents().addResponses(
                    "Conflict",
                    createProblemResponse(
                            "The request conflicts with existing records."
                    )
            );

            openApi.getComponents().addResponses(
                    "InternalServerError",
                    createProblemResponse(
                            "An unexpected application error occurred."
                    )
            );

            openApi.getPaths().values().forEach(pathItem -> {

                pathItem.readOperations().forEach(operation -> {

                    ApiResponses responses = operation.getResponses();

                    responses.addApiResponse(
                            "400",
                            new ApiResponse()
                                    .$ref("#/components/responses/BadRequest")
                    );

                    responses.addApiResponse(
                            "404",
                            new ApiResponse()
                                    .$ref("#/components/responses/NotFound")
                    );

                    responses.addApiResponse(
                            "409",
                            new ApiResponse()
                                    .$ref("#/components/responses/Conflict")
                    );

                    responses.addApiResponse(
                            "500",
                            new ApiResponse()
                                    .$ref("#/components/responses/InternalServerError")
                    );
                });
            });
        };
    }

    private ApiResponse createProblemResponse(String description) {

        Schema<Object> schema = new Schema<>();
        schema.set$ref("#/components/schemas/ProblemDetail");

        return new ApiResponse()
                .description(description)
                .content(
                        new Content().addMediaType(
                                "application/problem+json",
                                new MediaType().schema(schema)
                        )
                );
    }
}
