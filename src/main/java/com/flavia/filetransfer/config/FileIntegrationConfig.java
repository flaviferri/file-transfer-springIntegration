package com.flavia.filetransfer.config;


import com.flavia.filetransfer.dto.UserDto;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.Pollers;
import org.springframework.integration.file.dsl.Files;
import org.springframework.messaging.Message;
import org.springframework.integration.file.filters.SimplePatternFileListFilter;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class FileIntegrationConfig {

    @Bean
    public IntegrationFlow fileFlow() {

        File inputDir = new File("data/input");

        return IntegrationFlow.from(
                        Files.inboundAdapter(inputDir)
                                .autoCreateDirectory(true)
                                .regexFilter("^(?!.*\\.tmp$).*$"),
                        e -> e.poller(Pollers.fixedDelay(3000))
                ).enrichHeaders(headers -> headers
                        .headerFunction("originalFileName",
                                message -> ((File) message.getPayload()).getName())
                        .headerFunction ("fileSize",
                                 message -> ((File) message.getPayload()).length())
                        .headerFunction ("ingestionTimestamp",
                                message -> Instant.now().toString())
                        .header("status","RECEIVED")
                )
                .log()
                .filter((File file) -> {


                    long maxSize = 200L * 1024 * 1024; //200mb

                    return file.length() <= maxSize;
                },
                        endpoint -> endpoint.discardChannel("rejectChannel")
                        )
                .route(file -> {

                    File inputFile = (File) file;

                    String filename = inputFile.getName();

                    if (filename.endsWith(".txt")) {
                        return "txtChannel";
                    }

                    if (filename.endsWith(".csv")) {
                        return "csvChannel";
                    }

                    return "otherChannel";
                })
                .get();
    }

    @Bean
    public IntegrationFlow txtFlow() {

        return IntegrationFlow.from("txtChannel")

                .enrichHeaders(headers -> headers
                        .headerFunction(
                                "originalFileName",
                                message -> ((File) message.getPayload()).getName()
                        )
                        .headerFunction(
                                "transformationTimestamp",
                                message -> Instant.now().toString()
                        )
                        .header(
                                "status",
                                "RECEIVED IN TXT FLOW"
                        )
                )

                .handle(
                        Files.outboundGateway(
                                        new File("data/output/txt")
                                )
                                .autoCreateDirectory(true)
                                .fileNameGenerator(message ->
                                        "TRANSFORMED_" +
                                                ((File) message.getPayload()).getName()
                                )
                )

                .enrichHeaders(headers -> headers
                        .header(
                                "status",
                                "COMPLETE THE TXT FLOW"
                        )
                )

                .channel("auditChannel")

                .get();
    }
    @Bean
    public IntegrationFlow csvFlow(){

        return IntegrationFlow.from("csvChannel")

                .transform(file -> {

                    try{

                        return java.nio.file.Files.readString(
                                ((File) file).toPath()
                        );

                    } catch (IOException e){

                        throw new RuntimeException(e);
                    }

                })

                .transform(csvContent -> {

                    String content = (String) csvContent;

                    String[] lines = content.split("\n");

                    List<UserDto> users = new ArrayList<>();

                    for (int i = 1; i < lines.length; i++) {

                        String[] data = lines[i].split(",");

                        UserDto newUser = new UserDto(
                                data[0],
                                Integer.parseInt(data[1]),
                                data[2]
                        );

                        users.add(newUser);
                    }

                    return users;
                })

                .handle((payload, headers) -> {

                    System.out.println(
                            "CSV CONTENT: " + payload
                    );

                    return null;
                })

                .get();
    }
    @Bean
    public IntegrationFlow otherFlow(){
        return IntegrationFlow.from("otherChannel")
                .handle(
                        Files.outboundAdapter(new File ("data/output/other"))
                                .autoCreateDirectory(true)
                )
                .get();
    }

    @Bean
    public IntegrationFlow rejectFlow() {
        return IntegrationFlow.from("rejectChannel")
                .route(file -> {

                    File rejectedFile = (File) file;

                    String filename = rejectedFile.getName();

                    if (filename.endsWith("txt")) {
                        return "rejectTxtChannel";
                    }
                    if (filename.endsWith("csv")) {
                        return "rejectCsvChannel";
                    }
                    return "rejectOtherChannel";

                })
                .get();

    }
    @Bean
    public IntegrationFlow rejectTxtFlow(){
        return IntegrationFlow.from("rejectTxtChannel")
                .handle(
                        Files.outboundAdapter(new File("data/reject/txt"))
                                .autoCreateDirectory(true)
                )
                .get();
    }

    @Bean
    public IntegrationFlow rejectCsvFlow(){
        return IntegrationFlow.from("rejectCsvChannel")
                .handle(
                        Files.outboundAdapter(new File("data/reject/csv"))
                                .autoCreateDirectory(true)
                )
                .get();
    }

    @Bean
    public IntegrationFlow rejectCsvOther(){

        return IntegrationFlow.from("rejectOtherChannel")
                .filter((File file) -> {
                    String filename = file.getName();
                    return !filename.endsWith(".img");
                })
                .handle(
                        Files.outboundAdapter(new File("data/reject/other"))
                                .autoCreateDirectory(true)
                )
                .get();
    }

    @Bean
    public IntegrationFlow auditFlow() {

        return IntegrationFlow.from("auditChannel")
                .handle(message -> {

                    System.out.println(
                            "AUDIT | Original=" +
                                    message.getHeaders().get("originalFileName") +
                                    " | Current=" +
                                    ((File)message.getPayload()).getName() +
                                    " | Status=" +
                                    message.getHeaders().get("status")
                    );
                })
                .get();

    }

    @Bean
    public IntegrationFlow errorFlow(){
        return IntegrationFlow
                .from ("errorChannel")
                .handle(message -> {
                    System.out.println("ERROR DETECTED:" + message.getPayload());
                })
                .get();
    }
}

