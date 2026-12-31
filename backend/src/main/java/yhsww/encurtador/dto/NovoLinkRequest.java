package yhsww.encurtador.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;

public record NovoLinkRequest(@NotBlank @URL @Pattern(
        regexp = "(?i)^https?://.*",
        message = "use um link http ou https"
) String url) {
}
