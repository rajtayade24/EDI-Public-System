package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.response.system.SystemHealthResponseDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.service.CloudService;
import com.projects.complaintManagementSystem.service.PythonAiService;
import com.projects.complaintManagementSystem.service.SystemHealthService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SystemHealthServiceImpl implements SystemHealthService {

    private final UserService userService;
    private final ObjectProvider<DataSource> dataSourceProvider;
    private final ObjectProvider<RedisConnectionFactory> redisConnectionFactoryProvider;
    private final ObjectProvider<PythonAiService> pythonAiServiceProvider;
    private final ObjectProvider<CloudService> cloudServiceProvider;

    @Override
    public SystemHealthResponseDto getSystemHealth() {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can access system health");
        }

        Map<String, SystemHealthResponseDto.DependencyHealthDto> dependencies = new LinkedHashMap<>();

        SystemHealthResponseDto.DependencyHealthDto dbHealth = checkDatabase();
        SystemHealthResponseDto.DependencyHealthDto redisHealth = checkRedis();
        SystemHealthResponseDto.DependencyHealthDto aiHealth = checkPythonAi();
        SystemHealthResponseDto.DependencyHealthDto storageHealth = checkStorage();

        dependencies.put("database", dbHealth);
        dependencies.put("redis", redisHealth);
        dependencies.put("pythonAi", aiHealth);
        dependencies.put("storage", storageHealth);

        String overallStatus;
        if (!"UP".equals(dbHealth.getStatus())) {
            overallStatus = "DOWN";
        } else if ("DOWN".equals(redisHealth.getStatus()) || "DOWN".equals(aiHealth.getStatus())) {
            overallStatus = "DEGRADED";
        } else {
            overallStatus = "UP";
        }

        return SystemHealthResponseDto.builder()
                .overallStatus(overallStatus)
                .checkedAt(LocalDateTime.now())
                .dependencies(dependencies)
                .build();
    }

    private SystemHealthResponseDto.DependencyHealthDto checkDatabase() {
        long start = System.nanoTime();
        DataSource ds = dataSourceProvider.getIfAvailable();
        if (ds == null) {
            return buildHealth("NOT_CONFIGURED", "DataSource not configured", start);
        }
        try (Connection connection = ds.getConnection()) {
            boolean valid = connection != null && connection.isValid(2);
            return buildHealth(valid ? "UP" : "DOWN", valid ? "Connected" : "Validation failed", start);
        } catch (Exception ex) {
            return buildHealth("DOWN", "Database check failed", start);
        }
    }

    private SystemHealthResponseDto.DependencyHealthDto checkRedis() {
        long start = System.nanoTime();
        RedisConnectionFactory factory = redisConnectionFactoryProvider.getIfAvailable();
        if (factory == null) {
            return buildHealth("NOT_CONFIGURED", "Redis not configured", start);
        }
        try (RedisConnection connection = factory.getConnection()) {
            String pong = connection.ping();
            boolean ok = pong != null && !pong.isBlank();
            return buildHealth(ok ? "UP" : "DOWN", ok ? "Reachable" : "Ping failed", start);
        } catch (Exception ex) {
            return buildHealth("DOWN", "Redis check failed", start);
        }
    }

    private SystemHealthResponseDto.DependencyHealthDto checkPythonAi() {
        long start = System.nanoTime();
        PythonAiService aiService = pythonAiServiceProvider.getIfAvailable();
        if (aiService == null) {
            return buildHealth("NOT_CONFIGURED", "AI client not configured", start);
        }
        try {
            boolean ready = aiService.checkHealth();
            return buildHealth(ready ? "UP" : "DOWN", ready ? "Models ready" : "Service unavailable or models not loaded", start);
        } catch (Exception ex) {
            return buildHealth("DOWN", "AI health check failed", start);
        }
    }

    private SystemHealthResponseDto.DependencyHealthDto checkStorage() {
        long start = System.nanoTime();
        CloudService storage = cloudServiceProvider.getIfAvailable();
        if (storage == null) {
            return buildHealth("NOT_CONFIGURED", "Cloud storage adapter not configured", start);
        }
        return buildHealth("UP", "Configured", start);
    }

    private SystemHealthResponseDto.DependencyHealthDto buildHealth(String status, String detail, long startNanos) {
        long elapsedMs = Math.max(0L, (System.nanoTime() - startNanos) / 1_000_000L);
        return SystemHealthResponseDto.DependencyHealthDto.builder()
                .status(status)
                .detail(detail)
                .responseTimeMs(elapsedMs)
                .build();
    }
}
