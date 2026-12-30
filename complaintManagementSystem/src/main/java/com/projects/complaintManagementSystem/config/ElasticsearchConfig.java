//package com.projects.complaintManagementSystem.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.data.elasticsearch.client.ClientConfiguration;
//import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;
//import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
//
//@Configuration
//@EnableElasticsearchRepositories(basePackages = "com.projects.complaintManagementSystem.repository.search")
//public class ElasticsearchConfig extends ElasticsearchConfiguration {
//
//    @Value("${elastic.host:localhost}")
//    private String host;
//
//    @Value("${elastic.port:9200}")
//    private int port;
//
//    @Value("${elastic.username:}")
//    private String username;
//
//    @Value("${elastic.password:}")
//    private String password;
//
//    @Override
//    public ClientConfiguration clientConfiguration() {
//        ClientConfiguration.TerminalClientConfigurationBuilder builder =
//                ClientConfiguration.builder()
//                        .connectedTo(host + ":" + port);
//
//        if (username != null && !username.isBlank() && password != null && !password.isBlank()) {
//            builder = builder.withBasicAuth(username, password);
//        }
//
//        return builder.build();
//    }
//}