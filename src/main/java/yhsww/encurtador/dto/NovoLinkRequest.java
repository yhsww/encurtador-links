package yhsww.encurtador.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record NovoLinkRequest(@NotBlank @URL String url) {
}
