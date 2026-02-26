package br.com.isiflix.qrcode;


import java.net.URI;
import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class QRCodeController {

  private final QRCodeService qrCodeService;

  public QRCodeController(QRCodeService qrCodeService) {
    this.qrCodeService = qrCodeService;
  }

  @GetMapping(value = "/generate", produces = MediaType.IMAGE_PNG_VALUE)
  public ResponseEntity<byte[]> generate(
      @RequestParam("url") String url,
      @RequestParam(value = "size", defaultValue = "300") int size
  ) {
    // Validação básica: URL precisa ser absoluta (http/https)
    URI uri = URI.create(url);
    String scheme = uri.getScheme();
    if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
      return ResponseEntity.badRequest().body(null);
    }

    byte[] png = qrCodeService.generatePng(url, size);

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.IMAGE_PNG);

    // Como o QR depende do parâmetro, você pode controlar cache do client/CDN:
    // - no-store: nunca cacheia
    // - ou cache curto (ex: 1h) se você quiser economizar processamento
    headers.setCacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic());

    return ResponseEntity.ok()
        .headers(headers)
        .body(png);
  }
}