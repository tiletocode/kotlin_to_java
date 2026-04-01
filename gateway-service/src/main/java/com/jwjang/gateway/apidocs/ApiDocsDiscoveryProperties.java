package com.jwjang.gateway.apidocs;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "apidocs.discovery")
public class ApiDocsDiscoveryProperties {

    private Mode mode = Mode.STATIC;
    private String serviceNamePattern = ".*-service";
    private List<String> excludedServices = new ArrayList<>(List.of("gateway-service"));
    private List<StaticService> staticServices = new ArrayList<>();
    private Kubernetes kubernetes = new Kubernetes();

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public String getServiceNamePattern() {
        return serviceNamePattern;
    }

    public void setServiceNamePattern(String serviceNamePattern) {
        this.serviceNamePattern = serviceNamePattern;
    }

    public List<String> getExcludedServices() {
        return excludedServices;
    }

    public void setExcludedServices(List<String> excludedServices) {
        this.excludedServices = excludedServices;
    }

    public List<StaticService> getStaticServices() {
        return staticServices;
    }

    public void setStaticServices(List<StaticService> staticServices) {
        this.staticServices = staticServices;
    }

    public Kubernetes getKubernetes() {
        return kubernetes;
    }

    public void setKubernetes(Kubernetes kubernetes) {
        this.kubernetes = kubernetes;
    }

    public enum Mode {
        AUTO,
        KUBERNETES,
        STATIC
    }

    public static class StaticService {
        private String name;
        private String url;
        private String displayName;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getDisplayName() {
            return displayName;
        }

        public void setDisplayName(String displayName) {
            this.displayName = displayName;
        }
    }

    public static class Kubernetes {
        private Map<String, String> requiredLabels = new LinkedHashMap<>();
        private String displayNameLabel = "apidocs-display-name";

        public Map<String, String> getRequiredLabels() {
            return requiredLabels;
        }

        public void setRequiredLabels(Map<String, String> requiredLabels) {
            this.requiredLabels = requiredLabels;
        }

        public String getDisplayNameLabel() {
            return displayNameLabel;
        }

        public void setDisplayNameLabel(String displayNameLabel) {
            this.displayNameLabel = displayNameLabel;
        }
    }
}