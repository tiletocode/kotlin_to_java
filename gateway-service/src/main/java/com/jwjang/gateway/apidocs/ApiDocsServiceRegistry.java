package com.jwjang.gateway.apidocs;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ApiDocsServiceRegistry {

    private final ObjectProvider<DiscoveryClient> discoveryClientProvider;
    private final ApiDocsDiscoveryProperties properties;

    public ApiDocsServiceRegistry(ObjectProvider<DiscoveryClient> discoveryClientProvider,
                                  ApiDocsDiscoveryProperties properties) {
        this.discoveryClientProvider = discoveryClientProvider;
        this.properties = properties;
    }

    public List<ApiDocsService> listServices() {
        List<ApiDocsService> discoveredServices = getDiscoveredServices();
        if (!discoveredServices.isEmpty()) {
            return discoveredServices;
        }
        return properties.getStaticServices().stream()
            .filter(service -> isAllowedServiceName(service.getName()))
            .map(service -> new ApiDocsService(service.getName(), displayNameFor(service)))
            .sorted(Comparator.comparing(ApiDocsService::serviceName))
            .toList();
    }

    public Optional<URI> resolveServiceUri(String serviceName) {
        Optional<URI> discoveredUri = getDiscoveredUri(serviceName);
        if (discoveredUri.isPresent()) {
            return discoveredUri;
        }

        return properties.getStaticServices().stream()
            .filter(service -> serviceName.equals(service.getName()))
            .findFirst()
            .map(ApiDocsDiscoveryProperties.StaticService::getUrl)
            .map(URI::create);
    }

    private List<ApiDocsService> getDiscoveredServices() {
        if (properties.getMode() == ApiDocsDiscoveryProperties.Mode.STATIC) {
            return List.of();
        }

        DiscoveryClient discoveryClient = discoveryClientProvider.getIfAvailable();
        if (discoveryClient == null) {
            return List.of();
        }

        List<String> services = discoveryClient.getServices();
        if (services == null || services.isEmpty()) {
            return List.of();
        }

        Map<String, String> displayNameOverrides = properties.getStaticServices().stream()
            .filter(service -> service.getName() != null)
            .collect(Collectors.toMap(
                ApiDocsDiscoveryProperties.StaticService::getName,
                this::displayNameFor,
                (left, right) -> left
            ));

        return services.stream()
            .filter(this::isAllowedServiceName)
            .map(serviceName -> toApiDocsService(serviceName, displayNameOverrides))
            .flatMap(Optional::stream)
            .sorted(Comparator.comparing(ApiDocsService::serviceName))
            .toList();
    }

    private Optional<URI> getDiscoveredUri(String serviceName) {
        if (properties.getMode() == ApiDocsDiscoveryProperties.Mode.STATIC) {
            return Optional.empty();
        }

        DiscoveryClient discoveryClient = discoveryClientProvider.getIfAvailable();
        if (discoveryClient == null) {
            return Optional.empty();
        }

        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);
        if (instances == null || instances.isEmpty()) {
            return Optional.empty();
        }

        return instances.stream()
            .map(ServiceInstance::getUri)
            .filter(uri -> uri != null)
            .findFirst();
    }

    private Optional<ApiDocsService> toApiDocsService(String serviceName, Map<String, String> displayNameOverrides) {
        List<ServiceInstance> instances = getServiceInstances(serviceName);
        if (!matchesKubernetesLabels(instances)) {
            return Optional.empty();
        }

        String displayName = resolveDiscoveredDisplayName(serviceName, instances)
            .orElseGet(() -> displayNameOverrides.getOrDefault(serviceName, toDisplayName(serviceName)));

        return Optional.of(new ApiDocsService(serviceName, displayName));
    }

    private boolean isAllowedServiceName(String serviceName) {
        if (serviceName == null || serviceName.isBlank()) {
            return false;
        }

        if (properties.getExcludedServices().contains(serviceName)) {
            return false;
        }

        Pattern pattern = Pattern.compile(properties.getServiceNamePattern());
        return pattern.matcher(serviceName).matches();
    }

    private boolean matchesKubernetesLabels(List<ServiceInstance> instances) {
        Map<String, String> requiredLabels = properties.getKubernetes().getRequiredLabels();
        if (requiredLabels == null || requiredLabels.isEmpty()) {
            return true;
        }

        return instances.stream().anyMatch(instance -> hasRequiredLabels(instance.getMetadata(), requiredLabels));
    }

    private boolean hasRequiredLabels(Map<String, String> metadata, Map<String, String> requiredLabels) {
        if (metadata == null || metadata.isEmpty()) {
            return false;
        }

        return requiredLabels.entrySet().stream()
            .allMatch(entry -> entry.getValue().equals(metadata.get(entry.getKey())));
    }

    private Optional<String> resolveDiscoveredDisplayName(String serviceName, List<ServiceInstance> instances) {
        String displayNameLabel = properties.getKubernetes().getDisplayNameLabel();
        if (displayNameLabel == null || displayNameLabel.isBlank()) {
            return Optional.empty();
        }

        return instances.stream()
            .map(ServiceInstance::getMetadata)
            .filter(metadata -> metadata != null && !metadata.isEmpty())
            .map(metadata -> metadata.get(displayNameLabel))
            .filter(value -> value != null && !value.isBlank())
            .findFirst()
            .or(() -> Optional.ofNullable(null));
    }

    private List<ServiceInstance> getServiceInstances(String serviceName) {
        DiscoveryClient discoveryClient = discoveryClientProvider.getIfAvailable();
        if (discoveryClient == null) {
            return List.of();
        }

        List<ServiceInstance> instances = discoveryClient.getInstances(serviceName);
        return instances != null ? instances : List.of();
    }

    private String displayNameFor(ApiDocsDiscoveryProperties.StaticService service) {
        if (service.getDisplayName() != null && !service.getDisplayName().isBlank()) {
            return service.getDisplayName();
        }
        return toDisplayName(service.getName());
    }

    private String toDisplayName(String serviceName) {
        if (serviceName == null || serviceName.isBlank()) {
            return "unknown-service";
        }

        String boundedContext = serviceName.replace("-service", "")
            .replace('-', ' ')
            .toLowerCase(Locale.ROOT);

        String titleCase = boundedContext.isBlank()
            ? serviceName
            : Character.toUpperCase(boundedContext.charAt(0)) + boundedContext.substring(1);

        return serviceName + " - " + titleCase;
    }

    public record ApiDocsService(String serviceName, String displayName) {
    }
}