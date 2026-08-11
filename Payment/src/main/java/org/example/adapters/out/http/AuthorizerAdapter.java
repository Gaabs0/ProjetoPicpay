package org.example.adapters.out.http;

import lombok.extern.slf4j.Slf4j;
import org.example.application.port.out.AuthorizerPort;
import org.example.utils.Converter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedTrustManager;
import java.net.Socket;
import java.net.http.HttpClient;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;

@Slf4j
@Component
public class AuthorizerAdapter implements AuthorizerPort {

    private final RestClient restClient;
    private final Converter converter;
    private final String url;

    public AuthorizerAdapter(Converter converter,
                             @Value("${authorizer.url}") String url,
                             @Value("${authorizer.connect-timeout-ms:3000}") long connectTimeoutMs,
                             @Value("${authorizer.read-timeout-ms:5000}") long readTimeoutMs,
                             @Value("${authorizer.insecure-tls:false}") boolean insecureTls) {

        var httpClientBuilder = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(connectTimeoutMs));

        if (insecureTls) {
            log.warn("authorizer.insecure-tls=true: a validacao de certificado TLS esta DESATIVADA para {}. "
                + "Use apenas em desenvolvimento local.", url);
            httpClientBuilder.sslContext(insecureSslContext());
        }

        var requestFactory = new JdkClientHttpRequestFactory(httpClientBuilder.build());
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
        this.converter = converter;
        this.url = url;
    }

    @Override
    public boolean authorize() {

        try {
            var response = restClient.get()
                .uri(url)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, clientResponse) -> { })
                .toEntity(String.class);

            if (response.getStatusCode().is4xxClientError()) {
                log.info("Autorizador recusou a transferência: HTTP {}", response.getStatusCode().value());
                return false;
            }

            var body = response.getBody();
            if (body == null)
                return false;

            var parsed = converter.readValue(body, AuthorizerResponse.class);
            return parsed.data() != null && Boolean.TRUE.equals(parsed.data().authorization());

        } catch (RestClientException e) {
            throw new AuthorizerUnavailableException("Autorizador indisponível em " + url, e);
        }
    }

    private static SSLContext insecureSslContext() {
        try {
            var sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, new TrustManager[]{new TrustAllManager()}, new SecureRandom());
            return sslContext;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao construir o SSLContext permissivo", e);
        }
    }

    private static final class TrustAllManager extends X509ExtendedTrustManager {

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) {
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, Socket socket) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, Socket socket) {
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType, SSLEngine engine) {
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType, SSLEngine engine) {
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }
    }
}
