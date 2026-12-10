package com.kousen.cert.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class QrCodeUtilTest {

    @BeforeEach
    @AfterEach
    void resetBaseUrl() {
        QrCodeUtil.setServerBaseUrl("https://example.test");
    }

    @Test
    void shouldUrlEncodeParametersInVerificationUrl() {
        // When
        String url = QrCodeUtil.getVerificationUrl("Jane Doe & Co", "Java: 21/Recipes");

        // Then
        assertThat(url).startsWith("https://example.test/verify-certificate?name=Jane+Doe+%26+Co");
        assertThat(url).contains("&book=Java%3A+21%2FRecipes").contains("&date=");
    }

    @Test
    void shouldStripTrailingSlashAndIgnoreEmptyBaseUrl() {
        // When
        QrCodeUtil.setServerBaseUrl("https://slash.test/");
        String stripped = QrCodeUtil.getVerificationUrl("a", "b");
        QrCodeUtil.setServerBaseUrl("");
        QrCodeUtil.setServerBaseUrl(null);
        String unchanged = QrCodeUtil.getVerificationUrl("a", "b");

        // Then
        assertThat(stripped).startsWith("https://slash.test/verify-certificate?");
        assertThat(unchanged).startsWith("https://slash.test/verify-certificate?");
    }

    @Test
    void shouldGenerateDecodablePngDataUriOfRequestedSize() throws Exception {
        // When
        String uri = QrCodeUtil.dataUri("Jane", "Book", 150);

        // Then
        assertThat(uri).startsWith("data:image/png;base64,");
        byte[] png = Base64.getDecoder().decode(uri.substring("data:image/png;base64,".length()));
        var image = ImageIO.read(new ByteArrayInputStream(png));
        assertThat(image.getWidth()).isEqualTo(150);
        assertThat(image.getHeight()).isEqualTo(150);
    }
}
