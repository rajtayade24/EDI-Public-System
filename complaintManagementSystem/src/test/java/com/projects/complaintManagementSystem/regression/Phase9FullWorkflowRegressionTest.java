package com.projects.complaintManagementSystem.regression;

import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import com.cloudinary.Cloudinary;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.gax.core.CredentialsProvider;
import com.google.cloud.vision.v1.ImageAnnotatorClient;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.maps.GeoApiContext;
import com.projects.complaintManagementSystem.config.CvStartupValidator;
import com.projects.complaintManagementSystem.dto.response.CloudUploadResult;
import com.projects.complaintManagementSystem.dto.response.CvAnalysisResponse;
import com.projects.complaintManagementSystem.entity.AIAnalysis;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.entity.search.ComplaintSearchDocument;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.messaging.AuditEventConsumer;
import com.projects.complaintManagementSystem.messaging.RabbitEventListener;
import com.projects.complaintManagementSystem.messaging.dto.AuditEvent;
import com.projects.complaintManagementSystem.messaging.dto.ComplaintEvent;
import com.projects.complaintManagementSystem.repository.AIAnalysisRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.repository.search.ComplaintSearchRepository;
import com.projects.complaintManagementSystem.service.CloudService;
import com.projects.complaintManagementSystem.service.ComplaintVisionService;
import com.projects.complaintManagementSystem.service.PythonAiService;
import com.projects.complaintManagementSystem.service.RedisOtpStoreService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequest;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full Phase 9 end-to-end backend + AI regression test executing all 16 workflows
 * against a live in-memory H2 (PostgreSQL-mode) database and a real Python Flask AI runtime.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("prod")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:phase9reg;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database=h2",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.main.allow-bean-definition-overriding=true",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "spring.data.redis.repositories.enabled=false",
        "management.health.elasticsearch.enabled=false",
        "management.health.rabbit.enabled=false",
        "management.health.redis.enabled=false",
        "spring.autoconfigure.exclude="
                + "org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.elasticsearch.ReactiveElasticsearchClientAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchRepositoriesAutoConfiguration,"
                + "org.springframework.boot.actuate.autoconfigure.data.elasticsearch.ElasticsearchReactiveHealthContributorAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration",
        "python.ai.base-url=http://127.0.0.1:15000",
        "python.ai.internal-token=phase9-internal-token",
        "jwt.secretkey=Phase9RegressionTestSecretKeyForSigning0123456789ABCDEF0123456789AB",
        "jwt.expirationMs=3600000",
        "app.cors.allowed-origins=http://localhost:5173",
        "cloudinary.cloud-name=demo-cloud",
        "cloudinary.api-key=demo-key",
        "cloudinary.api-secret=demo-secret",
        "firebase.config.path=classpath:models/complaint-image-labels.txt",
        "firebase.project-id=demo-firebase-project",
        "google.maps.api-key=demo-maps-key",
        "twilio.accountSid=",
        "twilio.authToken=",
        "twilio.fromNumber=",
        "spring.data.redis.host=127.0.0.1",
        "spring.data.redis.port=6379",
        "spring.mail.from=noreply@example.test",
        "cv.model.path=models/complaint-image-model.onnx",
        "cv.labels.path=models/complaint-image-labels.txt"
})
class Phase9FullWorkflowRegressionTest {

    private static final String AI_INTERNAL_TOKEN = "phase9-internal-token";
    private static final String LIVE_AI_BASE_URL = "http://127.0.0.1:15000";
    private static final String UNREACHABLE_AI_BASE_URL = "http://127.0.0.1:19999";
    private static final ObjectMapper STATIC_MAPPER = new ObjectMapper();

    private static Process flaskWorkerProcess;
    private static BufferedWriter workerIn;
    private static BufferedReader workerOut;

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private ComplaintRepository complaintRepository;
    @Autowired private AIAnalysisRepository aiAnalysisRepository;
    @Autowired private FeedbackRepository feedbackRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private RedisOtpStoreService redisOtpStoreService;
    @Autowired private PythonAiService pythonAiService;
    @Autowired private RestTemplate restTemplate;
    @Autowired @Lazy private AuditEventConsumer auditEventConsumer;
    @Autowired @Lazy private RabbitEventListener rabbitEventListener;

    @MockitoBean private FirebaseApp firebaseApp;
    @MockitoBean private FirebaseMessaging firebaseMessaging;
    @MockitoBean private ImageAnnotatorClient imageAnnotatorClient;
    @MockitoBean private CredentialsProvider credentialsProvider;
    @MockitoBean private OrtEnvironment ortEnvironment;
    @MockitoBean private OrtSession ortSession;
    @MockitoBean private CvStartupValidator cvStartupValidator;
    @MockitoBean private Cloudinary cloudinary;
    @MockitoBean private GeoApiContext geoApiContext;
    @MockitoBean private CloudService cloudService;
    @MockitoBean private ComplaintVisionService complaintVisionService;
    @MockitoBean private JavaMailSender javaMailSender;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;
    @MockitoBean private ConnectionFactory rabbitConnectionFactory;
    @MockitoBean private RabbitTemplate rabbitTemplate;
    @MockitoBean private RedisConnectionFactory redisConnectionFactory;
    @MockitoBean private RedisTemplate<String, String> redisTemplate;
    @MockitoBean private ComplaintSearchRepository complaintSearchRepository;
    @MockitoBean private ElasticsearchOperations elasticsearchOperations;

    private final Map<String, String> inMemoryRedis = new ConcurrentHashMap<>();
    private final Map<String, ComplaintSearchDocument> inMemorySearchIndex = new ConcurrentHashMap<>();
    private String lastSentEmailBody = "";

    @BeforeAll
    static void startFlaskWsgiBridge() throws Exception {
        Path aiDir = Files.exists(Path.of("ai/app.py"))
                ? Path.of("ai").toAbsolutePath()
                : Path.of("../ai").toAbsolutePath();

        String pyBridge = """
                import base64, json, sys
                sys.path.insert(0, r'%s')
                import app as ai_app
                ai_app.initialize_models_at_startup(allow_train_fallback=True)
                client = ai_app.app.test_client()
                sys.stdout.write(json.dumps({"ready": True}) + "\\n")
                sys.stdout.flush()
                for line in sys.stdin:
                    line = line.strip()
                    if not line:
                        continue
                    req = json.loads(line)
                    body = base64.b64decode(req.get("body_b64", ""))
                    resp = client.open(
                        path=req["path"],
                        method=req["method"],
                        headers=req.get("headers", {}),
                        data=body,
                        environ_base={"REMOTE_ADDR": "127.0.0.1"},
                    )
                    out = {
                        "status": resp.status_code,
                        "headers": dict(resp.headers),
                        "body_b64": base64.b64encode(resp.get_data()).decode("ascii"),
                    }
                    sys.stdout.write(json.dumps(out) + "\\n")
                    sys.stdout.flush()
                """.formatted(aiDir.toString());

        Path bridgeScript = Files.createTempFile("flask-wsgi-bridge-", ".py");
        bridgeScript.toFile().deleteOnExit();
        Files.writeString(bridgeScript, pyBridge, StandardCharsets.UTF_8);

        ProcessBuilder pb = new ProcessBuilder("python", "-u", bridgeScript.toString());
        pb.directory(aiDir.toFile());
        pb.environment().put("AI_ENV", "test");
        pb.environment().put("AI_REQUIRE_INTERNAL_AUTH", "true");
        pb.environment().put("AI_INTERNAL_TOKEN", AI_INTERNAL_TOKEN);
        pb.environment().put("AI_ALLOW_RETRAIN", "true");
        pb.environment().put("HF_HUB_OFFLINE", "1");
        pb.environment().put("TRANSFORMERS_OFFLINE", "1");
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        flaskWorkerProcess = pb.start();

        workerIn = new BufferedWriter(new OutputStreamWriter(flaskWorkerProcess.getOutputStream(), StandardCharsets.UTF_8));
        workerOut = new BufferedReader(new InputStreamReader(flaskWorkerProcess.getInputStream(), StandardCharsets.UTF_8));

        String banner = workerOut.readLine();
        if (banner == null || !banner.contains("\"ready\": true")) {
            throw new IllegalStateException("Local Flask AI WSGI worker failed to initialize: " + banner);
        }
    }

    @AfterAll
    static void stopFlaskWsgiBridge() {
        if (flaskWorkerProcess != null) {
            flaskWorkerProcess.destroyForcibly();
            try {
                flaskWorkerProcess.waitFor(5, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static synchronized JsonNode invokeFlaskWsgi(
            String method,
            String path,
            Map<String, String> headers,
            byte[] bodyBytes
    ) throws IOException {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("method", method);
        req.put("path", path);
        req.put("headers", headers);
        req.put("body_b64", Base64.getEncoder().encodeToString(bodyBytes != null ? bodyBytes : new byte[0]));
        workerIn.write(STATIC_MAPPER.writeValueAsString(req));
        workerIn.newLine();
        workerIn.flush();
        String respLine = workerOut.readLine();
        if (respLine == null) {
            throw new IOException("Flask WSGI bridge returned EOF");
        }
        return STATIC_MAPPER.readTree(respLine);
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setupInMemoryAdapters() throws IOException {
        inMemoryRedis.clear();
        inMemorySearchIndex.clear();
        lastSentEmailBody = "";

        // Wire RestTemplate to the live Python Flask WSGI runtime without TCP loopback sockets
        ClientHttpRequestFactory wsgiFactory = (URI uri, HttpMethod httpMethod) -> new ClientHttpRequest() {
            private final HttpHeaders headers = new HttpHeaders();
            private final ByteArrayOutputStream bodyOut = new ByteArrayOutputStream();

            @Override
            public HttpMethod getMethod() {
                return httpMethod;
            }

            @Override
            public URI getURI() {
                return uri;
            }

            @Override
            public Map<String, Object> getAttributes() {
                return Map.of();
            }

            @Override
            public HttpHeaders getHeaders() {
                return headers;
            }

            @Override
            public OutputStream getBody() {
                return bodyOut;
            }

            @Override
            public ClientHttpResponse execute() throws IOException {
                if (uri.toString().startsWith(UNREACHABLE_AI_BASE_URL)) {
                    throw new IOException("Connection refused: " + uri);
                }
                Map<String, String> flatHeaders = new LinkedHashMap<>();
                headers.forEach((k, vals) -> {
                    if (vals != null && !vals.isEmpty()) {
                        flatHeaders.put(k, String.join(",", vals));
                    }
                });
                String pathAndQuery = uri.getRawPath() + (uri.getRawQuery() != null ? "?" + uri.getRawQuery() : "");
                JsonNode resp = invokeFlaskWsgi(httpMethod.name(), pathAndQuery, flatHeaders, bodyOut.toByteArray());
                int status = resp.path("status").asInt();
                byte[] respBytes = Base64.getDecoder().decode(resp.path("body_b64").asText(""));
                HttpHeaders respHeaders = new HttpHeaders();
                resp.path("headers").fields().forEachRemaining(e -> respHeaders.add(e.getKey(), e.getValue().asText()));

                return new ClientHttpResponse() {
                    @Override
                    public HttpStatusCode getStatusCode() {
                        return HttpStatusCode.valueOf(status);
                    }

                    @Override
                    public String getStatusText() {
                        return String.valueOf(status);
                    }

                    @Override
                    public void close() {
                    }

                    @Override
                    public InputStream getBody() {
                        return new ByteArrayInputStream(respBytes);
                    }

                    @Override
                    public HttpHeaders getHeaders() {
                        return respHeaders;
                    }
                };
            }
        };
        restTemplate.setRequestFactory(wsgiFactory);

        // 1. In-memory Redis backing RedisOtpStoreService + SystemHealthService
        ValueOperations<String, String> valueOps = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        doAnswer(inv -> {
            inMemoryRedis.put(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(valueOps).set(anyString(), anyString(), any(Duration.class));
        when(valueOps.get(anyString())).thenAnswer(inv -> inMemoryRedis.get(inv.getArgument(0)));
        when(valueOps.increment(anyString())).thenAnswer(inv -> {
            String k = inv.getArgument(0);
            long next = Long.parseLong(inMemoryRedis.getOrDefault(k, "0")) + 1;
            inMemoryRedis.put(k, String.valueOf(next));
            return next;
        });
        when(redisTemplate.hasKey(anyString())).thenAnswer(inv -> inMemoryRedis.containsKey(inv.getArgument(0)));
        when(redisTemplate.delete(anyString())).thenAnswer(inv -> inMemoryRedis.remove(inv.getArgument(0)) != null);
        when(redisTemplate.getExpire(anyString())).thenReturn(300L);

        RedisConnection redisConn = mock(RedisConnection.class);
        when(redisConn.ping()).thenReturn("PONG");
        when(redisConnectionFactory.getConnection()).thenReturn(redisConn);

        // 2. Capture email OTP dispatched via JavaMailSender
        doAnswer(inv -> {
            SimpleMailMessage msg = inv.getArgument(0);
            lastSentEmailBody = msg.getText() != null ? msg.getText() : "";
            return null;
        }).when(javaMailSender).send(any(SimpleMailMessage.class));

        // 3. Dispatch RabbitMQ events synchronously into real consumers so AuditLog & Notification rows persist in H2
        doAnswer(inv -> {
            Object payload = inv.getArgument(2);
            if (payload instanceof AuditEvent auditEvent) {
                auditEventConsumer.consume(auditEvent);
            } else if (payload instanceof ComplaintEvent complaintEvent) {
                rabbitEventListener.handleComplaintEvent(complaintEvent);
            }
            return null;
        }).when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        // 4. In-memory search index repository synced via real ComplaintSearchSyncService
        when(complaintSearchRepository.save(any(ComplaintSearchDocument.class))).thenAnswer(inv -> {
            ComplaintSearchDocument doc = inv.getArgument(0);
            inMemorySearchIndex.put(doc.getId(), doc);
            return doc;
        });
        when(complaintSearchRepository.saveAll(any())).thenAnswer(inv -> {
            Iterable<ComplaintSearchDocument> docs = inv.getArgument(0);
            docs.forEach(d -> inMemorySearchIndex.put(d.getId(), d));
            return docs;
        });
        when(complaintSearchRepository.findById(anyString()))
                .thenAnswer(inv -> Optional.ofNullable(inMemorySearchIndex.get(inv.getArgument(0))));
        doAnswer(inv -> {
            ComplaintSearchDocument doc = inv.getArgument(0);
            if (doc != null) {
                inMemorySearchIndex.remove(doc.getId());
            }
            return null;
        }).when(complaintSearchRepository).delete(any(ComplaintSearchDocument.class));

        when(elasticsearchOperations.search(any(NativeQuery.class), any(Class.class))).thenAnswer(inv -> {
            List<SearchHit<ComplaintSearchDocument>> hits = inMemorySearchIndex.values().stream()
                    .map(doc -> new SearchHit<ComplaintSearchDocument>(
                            "complaints", doc.getId(), null, 1.0f, null, null, null, null, null, null, doc))
                    .toList();
            SearchHits<ComplaintSearchDocument> searchHits = mock(SearchHits.class);
            when(searchHits.getSearchHits()).thenReturn(hits);
            when(searchHits.getTotalHits()).thenReturn((long) hits.size());
            return searchHits;
        });

        // 5. Cloud & CV stubs for multipart image path (Flask AI image validation still runs for real!)
        when(cloudService.uploadFile(any(MultipartFile.class))).thenAnswer(inv -> new CloudUploadResult(
                "https://cdn.example.test/evidence/demo-image.png",
                "complaints/demo-image",
                "image"
        ));

        when(complaintVisionService.analyzeImage(any(MultipartFile.class), any())).thenReturn(
                CvAnalysisResponse.builder()
                        .predictedLabel("Roads")
                        .confidence(0.91)
                        .imageValid(true)
                        .blurry(false)
                        .duplicate(false)
                        .textMismatch(false)
                        .fraudScore(5)
                        .fraudLevel("SAFE")
                        .flags(List.of())
                        .build()
        );
    }

    @Test
    void executesAllSixteenBackendAndAiRegressionWorkflowsEndToEnd() throws Exception {
        Department waterDept = departmentRepository.findByNameIgnoreCase("Water").orElseThrow();
        Department electricityDept = departmentRepository.findByNameIgnoreCase("Electricity").orElseThrow();

        User superAdmin = saveUser("superadmin@example.test", "9000000010", RoleType.SUPER_ADMIN, null);
        User waterAdmin = saveUser("water.admin@example.test", "9000000011", RoleType.DEPARTMENT_ADMIN, waterDept);
        User elecAdmin = saveUser("elec.admin@example.test", "9000000012", RoleType.DEPARTMENT_ADMIN, electricityDept);
        User elecOfficer = saveUser("elec.officer@example.test", "9000000013", RoleType.OFFICER, electricityDept);
        User citizenB = saveUser("citizen.b@example.test", "9000000014", RoleType.CITIZEN, null);

        // WORKFLOW 1: Signup and OTP verification
        String citizenEmail = "citizen.reg@example.test";
        String citizenMobile = "9000000088";

        mockMvc.perform(post("/api/otp/email/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + citizenEmail + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        String emailOtp = extractOtp(lastSentEmailBody);
        assertThat(emailOtp).matches("\\d{6}");

        mockMvc.perform(post("/api/otp/email/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + citizenEmail + "\",\"otp\":\"000000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(post("/api/otp/email/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + citizenEmail + "\",\"otp\":\"" + emailOtp + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        redisOtpStoreService.saveOtp("+91" + citizenMobile, "654321", Duration.ofMinutes(5));
        mockMvc.perform(post("/api/otp/mobile/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"" + citizenMobile + "\",\"otp\":\"654321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(post("/api/auth/signup/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Aarav",
                                  "lastName": "Verma",
                                  "mobile": "%s",
                                  "email": "%s",
                                  "password": "RegPass#123"
                                }
                                """.formatted(citizenMobile, citizenEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value(citizenEmail));

        // WORKFLOW 2: Login and /me
        String citizenToken = loginAndGetToken(citizenEmail, "RegPass#123");
        String citizenBTok = loginAndGetToken(citizenB.getEmail(), "StaffPass#123");
        String waterAdminTok = loginAndGetToken(waterAdmin.getEmail(), "StaffPass#123");
        String elecAdminTok = loginAndGetToken(elecAdmin.getEmail(), "StaffPass#123");
        String superAdminTok = loginAndGetToken(superAdmin.getEmail(), "StaffPass#123");

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value(citizenEmail))
                .andExpect(jsonPath("$.user.role").value("CITIZEN"));

        // WORKFLOW 3 & 6: Citizen text-only complaint -> real Flask AI + model metadata stored
        String waterComplaintResp = mockMvc.perform(multipart("/api/complaints/analyze")
                        .param("complaint_text", "Severe water pipeline burst and water leakage near Ward 4 hospital urgent")
                        .param("latitude", "18.5204")
                        .param("longitude", "73.8567")
                        .param("location_hint", "Ward 4 Clinic Road")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complaintId").isNotEmpty())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        JsonNode waterNode = objectMapper.readTree(waterComplaintResp);
        String waterComplaintId = waterNode.path("complaintId").asText();
        assertThat(waterNode.path("department").asText()).isEqualToIgnoringCase("Water");

        String elecComplaintResp = mockMvc.perform(multipart("/api/complaints/analyze")
                        .param("complaint_text", "Main electricity power outage and transformer sparking on Station Street")
                        .param("latitude", "18.5210")
                        .param("longitude", "73.8570")
                        .param("location_hint", "Station Street")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String elecComplaintId = objectMapper.readTree(elecComplaintResp).path("complaintId").asText();

        // WORKFLOW 4: Citizen complaint submission with valid evidence image (256x256 PNG)
        MockMultipartFile validPng = new MockMultipartFile(
                "image",
                "road-damage.png",
                MediaType.IMAGE_PNG_VALUE,
                createSamplePngBytes(256, 256)
        );
        String imgComplaintResp = mockMvc.perform(multipart("/api/complaints/analyze")
                        .file(validPng)
                        .param("complaint_text", "Deep pothole and damaged road surface blocking Main Avenue")
                        .param("latitude", "18.5220")
                        .param("longitude", "73.8580")
                        .param("location_hint", "Main Avenue Crossing")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imageUrl").value("https://cdn.example.test/evidence/demo-image.png"))
                .andReturn().getResponse().getContentAsString();
        String imgComplaintId = objectMapper.readTree(imgComplaintResp).path("complaintId").asText();

        // WORKFLOW 6 verification: AIAnalysis persisted in H2 + Flask AI model_metadata verified
        Long waterDbId = complaintRepository.findByComplaintId(waterComplaintId).orElseThrow().getId();
        Long imgDbId = complaintRepository.findByComplaintId(imgComplaintId).orElseThrow().getId();
        Optional<AIAnalysis> storedAnalysis = aiAnalysisRepository.findByComplaint_Id(waterDbId);
        assertThat(storedAnalysis).isPresent();
        assertThat(storedAnalysis.get().getPredictedCategory()).isNotBlank();
        assertThat(storedAnalysis.get().getPredictedPriority()).isNotBlank();
        assertThat(storedAnalysis.get().getFraudLevel()).isNotBlank();
        Optional<AIAnalysis> imgAnalysis = aiAnalysisRepository.findByComplaint_Id(imgDbId);
        assertThat(imgAnalysis).isPresent();
        assertThat(imgAnalysis.get().getImageVerified()).isTrue();

        String directBoundary = "----Phase9Boundary123";
        String multipartBody = "--" + directBoundary + "\r\n"
                + "Content-Disposition: form-data; name=\"complaint_text\"\r\n\r\n"
                + "Water pipe burst near school gate urgent\r\n"
                + "--" + directBoundary + "--\r\n";
        JsonNode directFlaskResp = invokeFlaskWsgi(
                "POST",
                "/api/complaints/analyze",
                Map.of(
                        "X-Internal-Token", AI_INTERNAL_TOKEN,
                        "X-Request-Id", "phase9-meta-check",
                        "Content-Type", "multipart/form-data; boundary=" + directBoundary
                ),
                multipartBody.getBytes(StandardCharsets.UTF_8)
        );
        assertThat(directFlaskResp.path("status").asInt()).isEqualTo(200);
        JsonNode flaskBody = objectMapper.readTree(Base64.getDecoder().decode(directFlaskResp.path("body_b64").asText()));
        assertThat(flaskBody.path("model_metadata").path("department_model_version").asText()).isNotBlank();
        assertThat(flaskBody.path("model_metadata").path("priority_model_version").asText()).isNotBlank();
        assertThat(flaskBody.path("risk_assessment").path("advisory_only").asBoolean()).isTrue();
        assertThat(flaskBody.path("risk_assessment").path("rejection_permitted").asBoolean()).isFalse();

        // WORKFLOW 5: AI unavailable fallback behavior
        ReflectionTestUtils.setField(pythonAiService, "pythonBaseUrl", UNREACHABLE_AI_BASE_URL);
        try {
            mockMvc.perform(multipart("/api/complaints/analyze")
                            .param("complaint_text", "Fallback test when AI service is unreachable")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.error").value("SERVICE_UNAVAILABLE"));

            mockMvc.perform(get("/api/super-admin/system/health")
                            .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.overallStatus").value("DEGRADED"))
                    .andExpect(jsonPath("$.dependencies.pythonAi.status").value("DOWN"));
        } finally {
            ReflectionTestUtils.setField(pythonAiService, "pythonBaseUrl", LIVE_AI_BASE_URL);
        }

        // WORKFLOW 7: Citizen views own complaint and timeline
        mockMvc.perform(get("/api/citizen/complaints")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page.totalElements").value(3));

        mockMvc.perform(get("/api/citizen/complaints/" + waterComplaintId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complaintId").value(waterComplaintId));

        mockMvc.perform(get("/api/citizen/complaints/" + waterComplaintId + "/timeline")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        // WORKFLOW 8: Department Admin sees only department complaints
        String adminListJson = mockMvc.perform(get("/api/admin/complaints/my-department")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterAdminTok))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(adminListJson).contains(waterComplaintId);
        assertThat(adminListJson).doesNotContain(elecComplaintId);

        // WORKFLOW 9: Department Admin assigns eligible officer (and rejects cross-dept officer)
        User waterOfficer = saveUser("water.officer@example.test", "9000000015", RoleType.OFFICER, waterDept);
        String waterOfficerTok = loginAndGetToken(waterOfficer.getEmail(), "StaffPass#123");

        mockMvc.perform(post("/api/admin/complaints/" + waterComplaintId + "/reassign")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterAdminTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"officerId\":" + elecOfficer.getId() + ",\"remarks\":\"Wrong dept\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/complaints/" + waterComplaintId + "/reassign")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterAdminTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"officerId\":" + waterOfficer.getId() + ",\"remarks\":\"Assigned to Ward 4 plumber team\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.officer.id").value(waterOfficer.getId()));

        // WORKFLOW 15 intermediate check: search index updated to IN_PROGRESS after assignment
        assertThat(inMemorySearchIndex.values())
                .anySatisfy(doc -> {
                    if (waterComplaintId.equals(doc.getComplaintId())) {
                        assertThat(doc.getStatus()).isEqualTo("IN_PROGRESS");
                    }
                });

        String targetPriority = "HIGH".equalsIgnoreCase(waterNode.path("priority").asText()) ? "MEDIUM" : "HIGH";
        mockMvc.perform(patch("/api/admin/complaints/" + waterComplaintId + "/priority")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterAdminTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"" + targetPriority + "\",\"reason\":\"Department admin priority review\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value(targetPriority));

        assertThat(inMemorySearchIndex.values())
                .anySatisfy(doc -> {
                    if (waterComplaintId.equals(doc.getComplaintId())) {
                        assertThat(doc.getPriority()).isEqualTo(targetPriority);
                    }
                });

        // WORKFLOW 10: Officer sees assigned complaint and updates status to RESOLVED
        mockMvc.perform(get("/api/officer/complaints/assigned-to-me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterOfficerTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].complaintId").value(waterComplaintId));

        mockMvc.perform(multipart("/api/officer/complaints/" + waterComplaintId + "/status")
                        .param("status", "RESOLVED")
                        .param("remarks", "Pipeline joint replaced and supply restored")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterOfficerTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // WORKFLOW 11: Status history, audit log, and notifications created
        String historyJson = mockMvc.perform(get("/api/complaints/" + waterComplaintId + "/history")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(historyJson).contains("PENDING", "IN_PROGRESS", "RESOLVED");

        String logsJson = mockMvc.perform(get("/api/super-admin/logs")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(logsJson).contains("COMPLAINT");

        String citizenNotifs = mockMvc.perform(get("/api/notifications")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(citizenNotifs).contains(waterComplaintId);

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk());

        // WORKFLOW 12: Citizen sees updated RESOLVED status and submits feedback
        mockMvc.perform(get("/api/citizen/complaints/" + waterComplaintId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        mockMvc.perform(post("/api/citizen/complaints/" + waterComplaintId + "/feedback")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comment\":\"Restored promptly and cleanly\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        assertThat(feedbackRepository.count()).isGreaterThanOrEqualTo(1L);

        // WORKFLOW 13: Super Admin views global dashboards, users, departments, and PDF report
        mockMvc.perform(get("/api/super-admin/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/super-admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/api/super-admin/departments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").isNotEmpty());

        byte[] pdfBytes = mockMvc.perform(get("/api/reports/complaints/" + waterComplaintId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(new String(pdfBytes, 0, Math.min(pdfBytes.length, 5), StandardCharsets.US_ASCII))
                .isEqualTo("%PDF-");

        // WORKFLOW 14: Unauthorized cross-role / cross-department requests fail
        mockMvc.perform(get("/api/citizen/complaints/" + waterComplaintId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenBTok))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/complaints/" + elecComplaintId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterAdminTok))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/super-admin/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterAdminTok))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/officer/complaints/" + elecComplaintId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterOfficerTok))
                .andExpect(status().isForbidden());

        // WORKFLOW 15: Search index synchronized on RESOLVED + search endpoint
        assertThat(inMemorySearchIndex.values())
                .anySatisfy(doc -> {
                    if (waterComplaintId.equals(doc.getComplaintId())) {
                        assertThat(doc.getStatus()).isEqualTo("RESOLVED");
                    }
                });

        mockMvc.perform(get("/api/search/complaints")
                        .param("q", waterComplaintId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        // WORKFLOW 16: AI model status and retraining authorization
        JsonNode healthResp = invokeFlaskWsgi("GET", "/health", Map.of(), new byte[0]);
        assertThat(healthResp.path("status").asInt()).isEqualTo(200);
        JsonNode healthJson = objectMapper.readTree(Base64.getDecoder().decode(healthResp.path("body_b64").asText()));
        assertThat(healthJson.path("ready").asBoolean()).isTrue();

        JsonNode unauthTrain = invokeFlaskWsgi("POST", "/api/train", Map.of(), new byte[0]);
        assertThat(unauthTrain.path("status").asInt()).isEqualTo(401);

        mockMvc.perform(post("/api/super-admin/ai/retrain")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + waterAdminTok))
                .andExpect(status().isForbidden());

        String retrainResp = mockMvc.perform(post("/api/super-admin/ai/retrain")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.job_id").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String jobId = objectMapper.readTree(retrainResp).path("job_id").asText();
        mockMvc.perform(get("/api/super-admin/ai/retrain/" + jobId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.job_id").value(jobId));
    }

    private User saveUser(String email, String mobile, RoleType role, Department dept) {
        return userRepository.save(User.builder()
                .firstName("Test")
                .lastName(role.name())
                .email(email)
                .mobile(mobile)
                .password(passwordEncoder.encode("StaffPass#123"))
                .role(role)
                .department(dept)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build());
    }

    private String loginAndGetToken(String identifier, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"" + identifier + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).path("token").asText();
    }

    private String extractOtp(String text) {
        Matcher matcher = Pattern.compile("\\b(\\d{6})\\b").matcher(text);
        assertThat(matcher.find()).as("Expected 6-digit OTP in email body").isTrue();
        return matcher.group(1);
    }

    private byte[] createSamplePngBytes(int width, int height) throws IOException {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(30, 90, 160));
        g.fillRect(0, 0, width, height);
        g.setColor(new Color(220, 180, 40));
        g.fillOval(width / 4, height / 4, width / 2, height / 2);
        g.dispose();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }
}
