package com.jwjang.gateway.apidocs;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DocsUiController {

  @GetMapping({"/swagger-ui.html", "/swagger-ui/index.html"})
  public ResponseEntity<Void> legacySwaggerUiPath() {
    return ResponseEntity.status(HttpStatus.FOUND)
      .header(HttpHeaders.LOCATION, "/docs")
      .build();
  }

    @GetMapping(value = {"/docs", "/docs/"}, produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> docs() {
        String html = """
            <!doctype html>
            <html lang="ko">
            <head>
              <meta charset="UTF-8" />
              <meta name="viewport" content="width=device-width, initial-scale=1.0" />
              <title>API Docs</title>
              <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/swagger-ui-dist@5/swagger-ui.css" />
              <style>
                html, body { margin: 0; padding: 0; background: #f7f9fc; }
                #swagger-ui { max-width: 1200px; margin: 0 auto; }
              </style>
            </head>
            <body>
              <div id="swagger-ui"></div>
              <script src="https://cdn.jsdelivr.net/npm/swagger-ui-dist@5/swagger-ui-bundle.js"></script>
              <script src="https://cdn.jsdelivr.net/npm/swagger-ui-dist@5/swagger-ui-standalone-preset.js"></script>
              <script>
                fetch('/swagger-config')
                  .then(function(response) { return response.json(); })
                  .then(function(config) {
                    var urls = Array.isArray(config.urls) ? config.urls : [];
                    var primaryName = config['urls.primaryName'];
                    var primary = urls.find(function(item) { return item.name === primaryName; });
                    var defaultUrl = primary ? primary.url : (urls[0] ? urls[0].url : undefined);

                    SwaggerUIBundle({
                      dom_id: '#swagger-ui',
                      urls: urls,
                      'urls.primaryName': primaryName || (urls[0] ? urls[0].name : undefined),
                      url: defaultUrl,
                      presets: [
                        SwaggerUIBundle.presets.apis,
                        SwaggerUIStandalonePreset
                      ],
                      layout: 'StandaloneLayout',
                      deepLinking: true,
                      displayRequestDuration: true,
                      docExpansion: 'none',
                      persistAuthorization: true,
                    });
                  })
                  .catch(function() {
                    document.getElementById('swagger-ui').innerHTML = '<p style="padding:16px;color:#b00020;">swagger-config 로딩 실패</p>';
                  });
              </script>
            </body>
            </html>
            """;

        return ResponseEntity.ok()
            .contentType(MediaType.TEXT_HTML)
            .body(html);
    }
}
